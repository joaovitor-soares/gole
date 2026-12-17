package br.com.gole.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import org.json.JSONObject;

import java.util.TimeZone;

/** Mantém sempre um único alarme marcado: o do próximo lembrete. */
final class Scheduler {
    private Scheduler() {}

    /** Recomeça a contagem: próximo lembrete daqui a um intervalo. */
    static void restart(Context c) {
        in(c, new Store(c).settings().optInt("every", 60));
    }

    static void in(Context c, int minutes) {
        Store store = new Store(c);
        JSONObject s = store.settings();
        long now = System.currentTimeMillis();
        long when = -1;
        if (s.optBoolean("on")) {
            long candidate = now + minutes * 60000L;
            TimeZone tz = TimeZone.getDefault();
            if (s.optBoolean("pause", true) && store.goalMet()) {
                candidate = Math.max(candidate, ReminderTimes.tomorrow(now, tz));
            }
            when = ReminderTimes.next(candidate, s.optInt("from", 480), s.optInt("to", 1320),
                    s.optString("days", "1111111"), tz);
        }
        store.setNextAt(when);
        arm(c, when);
    }

    /** Depois de reiniciar o aparelho ou reabrir o app: mantém o horário marcado, se ainda valer. */
    static void restore(Context c) {
        long when = new Store(c).nextAt();
        if (when > System.currentTimeMillis()) arm(c, when);
        else restart(c);
    }

    static boolean canExact(Context c) {
        if (Build.VERSION.SDK_INT < 31) return true;
        return c.getSystemService(AlarmManager.class).canScheduleExactAlarms();
    }

    private static void arm(Context c, long when) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        Intent i = new Intent(c, ReminderReceiver.class).setAction(ReminderReceiver.REMIND);
        PendingIntent pi = PendingIntent.getBroadcast(c, 1, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
        if (when <= 0) return;
        if (canExact(c)) {
            try {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pi);
                return;
            } catch (SecurityException ignored) { }
        }
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when, pi);
    }
}
