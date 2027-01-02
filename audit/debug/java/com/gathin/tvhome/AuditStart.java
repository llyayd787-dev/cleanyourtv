package com.gathin.tvhome;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.Layout;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** Emulator audit only: looks for cut or overlapping things in every window, four times a second. */
public class AuditStart extends ContentProvider {
    static final HashSet<String> seen = new HashSet<>();
    static String screen = "";

    @Override public boolean onCreate() {
        Handler h = new Handler(Looper.getMainLooper());
        h.post(new Runnable() {
            @Override public void run() {
                try {
                    for (View root : android.view.inspector.WindowInspector.getGlobalWindowViews()) {
                        List<View> texts = new ArrayList<>();
                        walk(root, root, texts);
                        overlaps(root, texts);
                    }
                } catch (Throwable t) {
                    Log.e("AUDIT", "auditor failed", t);
                }
                h.postDelayed(this, 250);
            }
        });
        return true;
    }

    /** Where the view is really drawn inside its window: every scale and move of it and its parents. */
    static RectF rect(View v) {
        RectF r = new RectF(0, 0, v.getWidth(), v.getHeight());
        View x = v;
        while (true) {
            x.getMatrix().mapRect(r);
            r.offset(x.getLeft(), x.getTop());
            ViewParent p = x.getParent();
            if (!(p instanceof View)) break;
            x = (View) p;
            r.offset(-x.getScrollX(), -x.getScrollY());
        }
        return r;
    }

    private static boolean scrolls(View v) {
        return v instanceof android.widget.ScrollView || v instanceof android.widget.HorizontalScrollView
                || v instanceof android.widget.AbsListView || v.getClass().getName().contains("RecyclerView");
    }

    private void walk(View root, View v, List<View> texts) {
        if (v.getVisibility() != View.VISIBLE || v.getAlpha() < .1f) return;
        if (v.getWidth() > 0 && v.getHeight() > 0) check(root, v);
        if (v instanceof TextView && ((TextView) v).length() > 0 && v.getWidth() > 0) texts.add(v);
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) walk(root, g.getChildAt(i), texts);
        }
    }

    private void check(View root, View v) {
        float d = v.getResources().getDisplayMetrics().density;
        boolean focused = v.isFocused();
        boolean text = v instanceof TextView && ((TextView) v).length() > 0;
        boolean icon = v instanceof ImageView && ((ImageView) v).getDrawable() != null && v.getWidth() < 200 * d && v.getHeight() < 200 * d;
        if (text) text((TextView) v);
        if (icon) icon((ImageView) v);
        if (!focused && !text && !icon) return;
        RectF r = rect(v);
        RectF window = new RectF(0, 0, root.getWidth(), root.getHeight());
        if (!RectF.intersects(r, window)) return;   // scrolled or waiting off screen
        boolean inScroll = false;
        View c = v;
        while (c.getParent() instanceof ViewGroup) {
            ViewGroup p = (ViewGroup) c.getParent();
            if (scrolls(p)) inScroll = true;
            if (c != v && (p.getClipChildren() || c.getClipToOutline())) {
                String how = outside(r, rect(c), 2);
                if (how != null && (!inScroll || focused)) { report(v, "cut", how + " by " + name(c) + " in " + name(p)); return; }
            }
            if (p.getClipToPadding() && (p.getPaddingTop() | p.getPaddingLeft() | p.getPaddingRight() | p.getPaddingBottom()) != 0) {
                RectF box = rect(p);
                box.set(box.left + p.getPaddingLeft(), box.top + p.getPaddingTop(), box.right - p.getPaddingRight(), box.bottom - p.getPaddingBottom());
                String how = outside(r, box, 2);
                if (how != null && (!inScroll && !scrolls(p) || focused)) { report(v, "cut-padding", how + " in " + name(p)); return; }
            }
            c = p;
        }
        String how = outside(r, window, 2);
        if (how != null && (!inScroll || focused)) report(v, "off-screen", how);
    }

    private static String outside(RectF r, RectF box, float slack) {
        StringBuilder s = new StringBuilder();
        if (box.left - r.left > slack) s.append("left ").append(Math.round(box.left - r.left)).append("px ");
        if (box.top - r.top > slack) s.append("top ").append(Math.round(box.top - r.top)).append("px ");
        if (r.right - box.right > slack) s.append("right ").append(Math.round(r.right - box.right)).append("px ");
        if (r.bottom - box.bottom > slack) s.append("bottom ").append(Math.round(r.bottom - box.bottom)).append("px ");
        return s.length() == 0 ? null : s.toString().trim();
    }

    private void text(TextView t) {
        Layout l = t.getLayout();
        if (l == null) return;
        int lines = l.getLineCount();
        int shown = Math.min(lines, t.getMaxLines() > 0 ? t.getMaxLines() : lines);
        for (int i = 0; i < shown; i++)
            if (l.getEllipsisCount(i) > 0) { report(t, "ellipsis", ""); return; }
        if (lines > shown) { report(t, "lines-hidden", lines + " lines, " + shown + " shown"); return; }
        int room = t.getHeight() - t.getCompoundPaddingTop() - t.getCompoundPaddingBottom();
        if (l.getHeight() - room > 3 && t.getMovementMethod() == null)
            report(t, "text-too-tall", "needs " + l.getHeight() + "px has " + room);
        int wide = t.getWidth() - t.getCompoundPaddingLeft() - t.getCompoundPaddingRight();
        for (int i = 0; i < shown; i++)
            if (l.getLineWidth(i) - wide > 3 && t.getEllipsize() != TextUtilsMarquee()) {
                report(t, "text-too-wide", "needs " + Math.round(l.getLineWidth(i)) + "px has " + wide);
                return;
            }
    }

    private static android.text.TextUtils.TruncateAt TextUtilsMarquee() { return android.text.TextUtils.TruncateAt.MARQUEE; }

    private void icon(ImageView i) {
        ImageView.ScaleType s = i.getScaleType();
        android.graphics.drawable.Drawable d = i.getDrawable();
        int w = i.getWidth() - i.getPaddingLeft() - i.getPaddingRight(), h = i.getHeight() - i.getPaddingTop() - i.getPaddingBottom();
        if (s == ImageView.ScaleType.CENTER && (d.getIntrinsicWidth() > w + 2 || d.getIntrinsicHeight() > h + 2))
            report(i, "icon-cropped", "drawable " + d.getIntrinsicWidth() + "x" + d.getIntrinsicHeight() + " in " + w + "x" + h);
        if (s == ImageView.ScaleType.CENTER_CROP && d.getIntrinsicWidth() > 0 && w > 0 && h > 0 && w < 64 * i.getResources().getDisplayMetrics().density) {
            float a = (float) d.getIntrinsicWidth() / d.getIntrinsicHeight(), b = (float) w / h;
            if (Math.abs(a - b) > .15f) report(i, "icon-cropped", "shape " + a + " in " + b);
        }
    }

    private void overlaps(View root, List<View> texts) {
        for (int i = 0; i < texts.size(); i++)
            for (int j = i + 1; j < texts.size(); j++) {
                View a = texts.get(i), b = texts.get(j);
                if (a.getParent() != b.getParent()) continue;
                RectF x = ink((TextView) a), y = ink((TextView) b);
                if (x != null && y != null && x.intersect(y) && x.width() > 4 && x.height() > 4)
                    report(a, "overlap", "with '" + cut(((TextView) b).getText()) + "' by " + Math.round(x.width()) + "x" + Math.round(x.height()));
            }
    }

    private static RectF ink(TextView t) {
        Layout l = t.getLayout();
        if (l == null) return null;
        float left = Float.MAX_VALUE, right = 0;
        for (int i = 0; i < l.getLineCount(); i++) { left = Math.min(left, l.getLineLeft(i)); right = Math.max(right, l.getLineRight(i)); }
        RectF r = rect(t);
        float top = (t.getHeight() - l.getHeight()) / 2f, ox = t.getCompoundPaddingLeft();
        if ((t.getGravity() & android.view.Gravity.VERTICAL_GRAVITY_MASK) == android.view.Gravity.TOP) top = t.getCompoundPaddingTop();
        return new RectF(r.left + ox + left, r.top + top, Math.min(r.right, r.left + ox + right), Math.min(r.bottom, r.top + top + l.getHeight()));
    }

    private static String cut(CharSequence s) {
        String t = String.valueOf(s).replace('\n', ' ');
        return t.length() > 40 ? t.substring(0, 40) : t;
    }

    private static String name(View v) {
        String id = "";
        try { if (v.getId() > 0) id = "#" + v.getResources().getResourceEntryName(v.getId()); } catch (Exception ignored) { }
        return v.getClass().getSimpleName() + id;
    }

    private static void report(View v, String kind, String detail) {
        String what = v instanceof TextView ? cut(((TextView) v).getText())
                : v instanceof ViewGroup ? firstText((ViewGroup) v) : String.valueOf(v.getContentDescription());
        boolean moving = false;
        for (View x = v; x != null; x = x.getParent() instanceof View ? (View) x.getParent() : null)
            if (x.getAnimation() != null || x.getTranslationY() != 0 || x.getTranslationX() != 0) moving = true;
        String owner = v.getContext().getClass().getSimpleName();
        String key = screen + "|" + kind + "|" + name(v) + "|" + what;
        if (!seen.add(key)) return;
        Log.i("AUDIT", screen + "\t" + kind + "\t" + name(v) + "\t" + what + "\t" + detail + (v.isFocused() ? " [focused]" : "")
                + (moving ? " [moving]" : "") + "\t" + owner);
    }

    private static String firstText(ViewGroup g) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View c = g.getChildAt(i);
            if (c instanceof TextView && ((TextView) c).length() > 0) return cut(((TextView) c).getText());
            if (c instanceof ViewGroup) { String s = firstText((ViewGroup) c); if (!s.isEmpty()) return s; }
        }
        return "";
    }

    @Override public Cursor query(Uri u, String[] a, String b, String[] c, String d) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
