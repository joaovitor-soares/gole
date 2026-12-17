package br.com.gole.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** O Android apaga os alarmes ao reiniciar; aqui eles são marcados de novo. */
public class SystemReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        String action = intent.getAction();
        if (Intent.ACTION_TIME_CHANGED.equals(action) || Intent.ACTION_TIMEZONE_CHANGED.equals(action)) {
            Scheduler.restart(c);
        } else {
            Scheduler.restore(c);
        }
    }
}
