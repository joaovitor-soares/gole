package br.com.gole.app;

import java.util.Calendar;
import java.util.TimeZone;

/** Calcula quando o próximo lembrete deve tocar. Sem dependências do Android. */
final class ReminderTimes {
    private ReminderTimes() {}

    /**
     * Primeiro instante igual ou posterior a "candidate" que cai dentro do horário ativo.
     * startMin/endMin: minutos desde a meia-noite; se end <= start, o período vira a noite.
     * days: 7 caracteres, domingo a sábado, '1' = ativo. Devolve -1 se nenhum dia estiver ativo.
     */
    static long next(long candidate, int startMin, int endMin, String days, TimeZone tz) {
        for (int offset = -1; offset <= 8; offset++) {
            Calendar day = midnight(candidate, tz);
            day.add(Calendar.DAY_OF_MONTH, offset);
            if (days.charAt(day.get(Calendar.DAY_OF_WEEK) - 1) != '1') continue;

            Calendar start = (Calendar) day.clone();
            start.set(Calendar.HOUR_OF_DAY, startMin / 60);
            start.set(Calendar.MINUTE, startMin % 60);
            Calendar end = (Calendar) day.clone();
            if (endMin <= startMin) end.add(Calendar.DAY_OF_MONTH, 1);
            end.set(Calendar.HOUR_OF_DAY, endMin / 60);
            end.set(Calendar.MINUTE, endMin % 60);

            if (candidate <= end.getTimeInMillis()) {
                return Math.max(candidate, start.getTimeInMillis());
            }
        }
        return -1;
    }

    static long tomorrow(long now, TimeZone tz) {
        Calendar c = midnight(now, tz);
        c.add(Calendar.DAY_OF_MONTH, 1);
        return c.getTimeInMillis();
    }

    private static Calendar midnight(long t, TimeZone tz) {
        Calendar c = Calendar.getInstance(tz);
        c.setTimeInMillis(t);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }
}
