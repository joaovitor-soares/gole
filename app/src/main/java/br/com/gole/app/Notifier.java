package br.com.gole.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Locale;

final class Notifier {
    private static final int ID = 10;
    private Notifier() {}

    static String ml(int v) {
        return String.format(new Locale("pt", "BR"), "%,d ml", v);
    }

    static boolean allowed(Context c) {
        return c.getSystemService(NotificationManager.class).areNotificationsEnabled();
    }

    /** O Android guarda som e vibração no canal; por isso há um canal por modo. */
    private static void createChannels(Context c) {
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        NotificationChannel som = new NotificationChannel("som", "Lembretes com som",
                NotificationManager.IMPORTANCE_HIGH);
        som.enableVibration(true);
        NotificationChannel vibrar = new NotificationChannel("vibrar", "Lembretes só com vibração",
                NotificationManager.IMPORTANCE_HIGH);
        vibrar.setSound(null, null);
        vibrar.enableVibration(true);
        NotificationChannel silencio = new NotificationChannel("silencio", "Lembretes silenciosos",
                NotificationManager.IMPORTANCE_LOW);
        nm.createNotificationChannel(som);
        nm.createNotificationChannel(vibrar);
        nm.createNotificationChannel(silencio);
    }

    static void remind(Context c) {
        Store store = new Store(c);
        JSONObject s = store.settings();
        JSONArray cups = s.optJSONArray("cups");
        int cup = cups == null ? 200 : cups.optInt(0, 200);
        int left = s.optInt("goal", 2000) - store.totalToday();
        String text = left > 0
                ? "Faltam " + ml(left) + " para a sua meta de hoje."
                : "Você já bateu a meta de hoje.";

        Notification n = base(c, s.optString("mode", "som"))
                .setContentTitle("Hora de beber água")
                .setContentText(text)
                .setCategory(Notification.CATEGORY_REMINDER)
                .addAction(action(c, "Bebi " + ml(cup), ReminderReceiver.DRINK, cup, 2))
                .addAction(action(c, "Adiar 15 min", ReminderReceiver.SNOOZE, 0, 3))
                .build();
        c.getSystemService(NotificationManager.class).notify(ID, n);
    }

    static void confirm(Context c, int added) {
        Store store = new Store(c);
        Notification n = base(c, "silencio")
                .setContentTitle(ml(added) + " anotados")
                .setContentText("Hoje: " + ml(store.totalToday()) + " de "
                        + ml(store.settings().optInt("goal", 2000)))
                .setTimeoutAfter(5000)
                .build();
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.cancel(ID);
        nm.notify(ID + 1, n);
    }

    static void clear(Context c) {
        c.getSystemService(NotificationManager.class).cancel(ID);
    }

    private static Notification.Builder base(Context c, String channel) {
        createChannels(c);
        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Builder(c, channel)
                .setSmallIcon(R.drawable.ic_drop)
                .setColor(c.getColor(R.color.water))
                .setContentIntent(open)
                .setAutoCancel(true);
    }

    private static Notification.Action action(Context c, String label, String what, int ml, int code) {
        Intent i = new Intent(c, ReminderReceiver.class).setAction(what).putExtra("ml", ml);
        PendingIntent pi = PendingIntent.getBroadcast(c, code, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        return new Notification.Action.Builder(null, label, pi).build();
    }
}
