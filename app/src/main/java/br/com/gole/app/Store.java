package br.com.gole.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

/** Tudo fica salvo só no aparelho. Cada dia é uma lista [{t: instante, ml: quantidade}]. */
final class Store {
    private static final String DAY = "dia_";
    private static final String GOAL = "meta_";
    private final SharedPreferences prefs;

    Store(Context c) {
        prefs = c.getApplicationContext().getSharedPreferences("gole", Context.MODE_PRIVATE);
    }

    static String dayKey(long t) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(t));
    }

    JSONObject settings() {
        JSONObject s = new JSONObject();
        try {
            s.put("goal", 2000);
            s.put("cups", new JSONArray("[200,300,500]"));
            s.put("on", false);
            s.put("every", 60);
            s.put("from", 8 * 60);
            s.put("to", 22 * 60);
            s.put("days", "1111111");
            s.put("mode", "som");
            s.put("pause", true);
            JSONObject saved = new JSONObject(prefs.getString("ajustes", "{}"));
            java.util.Iterator<String> keys = saved.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                s.put(k, saved.get(k));
            }
        } catch (JSONException ignored) { }
        return s;
    }

    void saveSettings(String json) throws JSONException {
        prefs.edit().putString("ajustes", new JSONObject(json).toString()).commit();
        keepGoal(System.currentTimeMillis());
    }

    /** Guarda a meta que valia naquele dia, para uma mudança futura não alterar o histórico. */
    private void keepGoal(long t) {
        String key = GOAL + dayKey(t);
        boolean today = dayKey(t).equals(dayKey(System.currentTimeMillis()));
        if (today || !prefs.contains(key)) {
            prefs.edit().putLong(key, settings().optInt("goal", 2000)).commit();
        }
    }

    JSONObject goals() throws JSONException {
        JSONObject out = new JSONObject();
        for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            if (e.getKey().startsWith(GOAL)) {
                out.put(e.getKey().substring(GOAL.length()), e.getValue());
            }
        }
        return out;
    }

    private JSONArray day(String key) {
        try {
            return new JSONArray(prefs.getString(DAY + key, "[]"));
        } catch (JSONException e) {
            return new JSONArray();
        }
    }

    void add(int ml, long t) {
        synchronized (Store.class) {
            if (ml <= 0) return;
            JSONArray d = day(dayKey(t));
            try {
                d.put(new JSONObject().put("t", t).put("ml", ml));
            } catch (JSONException ignored) { }
            prefs.edit().putString(DAY + dayKey(t), d.toString()).commit();
            keepGoal(t);
        }
    }

    void remove(long t) {
        synchronized (Store.class) {
            JSONArray old = day(dayKey(t));
            JSONArray kept = new JSONArray();
            boolean removed = false;
            for (int i = 0; i < old.length(); i++) {
                JSONObject e = old.optJSONObject(i);
                if (!removed && e != null && e.optLong("t") == t) removed = true;
                else kept.put(e);
            }
            prefs.edit().putString(DAY + dayKey(t), kept.toString()).commit();
        }
    }

    int totalToday() {
        JSONArray d = day(dayKey(System.currentTimeMillis()));
        int sum = 0;
        for (int i = 0; i < d.length(); i++) {
            JSONObject e = d.optJSONObject(i);
            if (e != null) sum += e.optInt("ml");
        }
        return sum;
    }

    boolean goalMet() {
        return totalToday() >= settings().optInt("goal", 2000);
    }

    JSONObject allDays() throws JSONException {
        JSONObject out = new JSONObject();
        for (Map.Entry<String, ?> e : prefs.getAll().entrySet()) {
            if (e.getKey().startsWith(DAY)) {
                out.put(e.getKey().substring(DAY.length()), new JSONArray(String.valueOf(e.getValue())));
            }
        }
        return out;
    }

    long nextAt() { return prefs.getLong("proximo", 0); }

    void setNextAt(long t) { prefs.edit().putLong("proximo", t).commit(); }
}
