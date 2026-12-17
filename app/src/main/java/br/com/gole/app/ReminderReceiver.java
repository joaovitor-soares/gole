package br.com.gole.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import org.json.JSONObject;

/** Recebe o alarme do lembrete e os botões da notificação. */
public class ReminderReceiver extends BroadcastReceiver {
    static final String REMIND = "br.com.gole.app.LEMBRAR";
    static final String DRINK = "br.com.gole.app.BEBI";
    static final String SNOOZE = "br.com.gole.app.ADIAR";

    @Override
    public void onReceive(Context c, Intent intent) {
        String action = intent.getAction();
        if (REMIND.equals(action)) {
            Store store = new Store(c);
            JSONObject s = store.settings();
            boolean paused = s.optBoolean("pause", true) && store.goalMet();
            if (s.optBoolean("on") && !paused) Notifier.remind(c);
            Scheduler.restart(c);
        } else if (DRINK.equals(action)) {
            int ml = intent.getIntExtra("ml", 200);
            new Store(c).add(ml, System.currentTimeMillis());
            Notifier.confirm(c, ml);
            Scheduler.restart(c);
        } else if (SNOOZE.equals(action)) {
            Notifier.clear(c);
            Scheduler.in(c, 15);
        }
    }
}
