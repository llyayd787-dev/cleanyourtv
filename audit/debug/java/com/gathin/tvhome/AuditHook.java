package com.gathin.tvhome;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/** Emulator audit only. */
public class AuditHook extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        try {
            String what = String.valueOf(i.getStringExtra("do"));
            AuditStart.screen = String.valueOf(i.getStringExtra("screen"));
            if (what.equals("prefs")) {
                HomePrefs p = new HomePrefs(c);
                p.setInterfaceLanguage(i.getIntExtra("lang", 1));
                p.setWelcomeDone(i.getBooleanExtra("done", true));
            } else if (what.equals("open")) {
                Intent go = new Intent().setClassName(c, "com.gathin.tvhome." + i.getStringExtra("cls"))
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                for (String k : new String[]{"page", "mode"})
                    if (i.hasExtra(k)) {
                        String v = i.getStringExtra(k);
                        if (v.matches("\\d+")) go.putExtra(k, Integer.parseInt(v)); else go.putExtra(k, v);
                    }
                c.startActivity(go);
            }
            Log.i("HOOK", "ok " + what);
        } catch (Throwable t) {
            Log.e("HOOK", "fail", t);
        }
    }
}
