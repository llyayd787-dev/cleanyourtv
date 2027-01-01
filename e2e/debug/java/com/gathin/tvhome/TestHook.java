package com.gathin.tvhome;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Person;
import android.app.RemoteInput;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

import org.json.JSONObject;

import java.io.File;

/** Emulator test only: never part of a build people install. */
public class TestHook extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        String what = String.valueOf(i.getStringExtra("do"));
        try {
            switch (what) {
                case "setup": setup(c); break;
                case "pairing": Log.i("E2E", "PAIR " + PulseConnect.pairing(c)); break;
                case "message": message(c); break;
                case "pages": c.startActivity(new Intent(c, DynamicIslandActivity.class).putExtra("page", 12).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); break;
                case "call": call(c); break;
                case "cancel": ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).cancel(i.getIntExtra("id", 2)); break;
                case "command": command(c, i.getStringExtra("cmd"), i.getIntExtra("index", 1), i.getStringExtra("text")); break;
                case "pressed": {
                    Bundle reply = RemoteInput.getResultsFromIntent(i);
                    Log.i("E2E", "PRESSED " + i.getStringExtra("name") + (reply == null ? "" : " " + reply.getCharSequence("words")));
                    break;
                }
                default: Log.i("E2E", "unknown " + what);
            }
        } catch (Throwable t) {
            Log.e("E2E", "FAIL " + what, t);
        }
    }

    private static void setup(Context c) throws Exception {
        PulsePackage p = PulsePackage.read(new File(c.getFilesDir(), "test.pulse"));
        PulseStore.install(c, p);
        PulseStore.setEnabled(c, p.id, true);
        PulseStore.Installed in = PulseStore.get(c, p.id);
        for (PulseAbilities.Ability a : PulseAbilities.of(in)) {
            PulseAbilities.set(c, p.id, a, true);
            Log.i("E2E", "granted " + a.id);
        }
        PulseConnect.offering = true;
        PulseEngine.linksChanged();
        Log.i("E2E", "SETUP OK " + p.id);
    }

    private static PendingIntent press(Context c, String name, int code, boolean mutable) {
        Intent i = new Intent(c, TestHook.class).putExtra("do", "pressed").putExtra("name", name);
        return PendingIntent.getBroadcast(c, code, i, mutable ? PendingIntent.FLAG_MUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
                : PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private static Notification.Builder builder(Context c) {
        NotificationManager m = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        m.createNotificationChannel(new NotificationChannel("e2e", "e2e", NotificationManager.IMPORTANCE_HIGH));
        return new Notification.Builder(c, "e2e").setSmallIcon(android.R.drawable.ic_dialog_email);
    }

    private static void message(Context c) {
        Notification.Action read = new Notification.Action.Builder(null, "تمت القراءة", press(c, "read", 1, false)).build();
        Notification.Action reply = new Notification.Action.Builder(null, "رد", press(c, "reply", 2, true))
                .addRemoteInput(new RemoteInput.Builder("words").setLabel("رد").build()).build();
        Notification n = builder(c).setContentTitle("أحمد علي")
                .setContentText("مرحبا، هل أنت في البيت؟ أرسلت لك الصور التي طلبتها قبل قليل ويمكنك مشاهدتها متى أردت")
                .setCategory(Notification.CATEGORY_MESSAGE).addAction(read).addAction(reply).build();
        ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(1, n);
    }

    private static void call(Context c) {
        Notification n = builder(c).setContentTitle("سارة").setContentText("مكالمة واردة")
                .setCategory(Notification.CATEGORY_CALL).setOngoing(true)
                .addAction(new Notification.Action.Builder(null, "رفض", press(c, "decline", 3, false)).build())
                .addAction(new Notification.Action.Builder(null, "رد", press(c, "answer", 4, false)).build()).build();
        ((NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE)).notify(2, n);
    }

    /** A sealed command straight to the phone app; on one emulator both share the address. */
    private void command(Context c, String cmd, int index, String text) throws Exception {
        String phone = c.getSharedPreferences("pulse_connect", 0).getString("phone", "");
        String key = i(c);
        java.lang.reflect.Method seal = PulseConnect.class.getDeclaredMethod("seal", Context.class, String.class);
        seal.setAccessible(true);
        byte[] body = ((String) seal.invoke(null, c, new JSONObject().put("do", cmd).put("index", index)
                .put("text", text == null ? "" : text).put("app", c.getPackageName()).put("key", key)
                .put("at", System.currentTimeMillis()).toString())).getBytes("US-ASCII");
        int port = Integer.parseInt(phone.substring(phone.indexOf(':') + 1));
        PendingResult pending = goAsync();
        new Thread(() -> {
            try {
                java.net.HttpURLConnection h = (java.net.HttpURLConnection) new java.net.URL("http://127.0.0.1:" + port + "/tv").openConnection();
                h.setDoOutput(true);
                h.setReadTimeout(5000);
                try (java.io.OutputStream o = h.getOutputStream()) { o.write(body); }
                Log.i("E2E", "COMMAND " + cmd + " -> " + h.getResponseCode() + " (phone " + phone + ")");
            } catch (Exception e) {
                Log.e("E2E", "COMMAND " + cmd + " failed", e);
            }
            pending.finish();
        }).start();
    }

    /** The key Android gives the message notification posted above. */
    private static String i(Context c) {
        return "0|" + c.getPackageName() + "|1|null|" + android.os.Process.myUid();
    }
}
