package br.com.gole.app;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.WindowInsets;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.FrameLayout;

import org.json.JSONException;
import org.json.JSONObject;

/** Mostra a interface (assets/index.html) e liga os botões dela aos recursos do Android. */
public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setBackgroundColor(Color.TRANSPARENT);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setTextZoom(Math.round(100 * Math.min(1.3f,
                getResources().getConfiguration().fontScale)));
        web.addJavascriptInterface(new Bridge(), "Native");

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(getColor(R.color.ground));
        root.addView(web, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            if (Build.VERSION.SDK_INT >= 30) {
                android.graphics.Insets i = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                v.setPadding(i.left, i.top, i.right, i.bottom);
            } else {
                v.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                        insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            }
            return insets;
        });
        setContentView(root);
        web.loadUrl("file:///android_asset/index.html");
        Scheduler.restore(this);
    }

    private void refresh() {
        web.evaluateJavascript("window.refresh && window.refresh()", null);
    }

    @Override
    public void onWindowFocusChanged(boolean focus) {
        super.onWindowFocusChanged(focus);
        if (focus) refresh();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        refresh();
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("!!(window.goBack && window.goBack())", handled -> {
            if (!"true".equals(handled)) finish();
        });
    }

    @Override
    protected void onDestroy() {
        ((FrameLayout) web.getParent()).removeView(web);
        web.destroy();
        super.onDestroy();
    }

    private void open(Intent i) {
        runOnUiThread(() -> {
            try {
                startActivity(i);
            } catch (ActivityNotFoundException e) {
                startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:" + getPackageName())));
            }
        });
    }

    /** Métodos chamados pela interface como Native.xxx(). */
    private final class Bridge {
        private Store store() { return new Store(MainActivity.this); }

        @JavascriptInterface
        public String getState() {
            try {
                Store store = store();
                return new JSONObject()
                        .put("settings", store.settings())
                        .put("days", store.allDays())
                        .put("goals", store.goals())
                        .put("nextAt", store.nextAt())
                        .put("allowed", Notifier.allowed(MainActivity.this))
                        .put("exact", Scheduler.canExact(MainActivity.this))
                        .toString();
            } catch (JSONException e) {
                return "{}";
            }
        }

        @JavascriptInterface
        public void add(int ml, String time) {
            Store store = store();
            if (time.isEmpty()) {
                store.add(ml, System.currentTimeMillis());
                Notifier.clear(MainActivity.this);
                Scheduler.restart(MainActivity.this);
                return;
            }
            // Anotação com horário escolhido: só mexe no lembrete se mudar a situação da meta.
            boolean before = store.goalMet();
            store.add(ml, Long.parseLong(time));
            if (before != store.goalMet()) Scheduler.restart(MainActivity.this);
        }

        @JavascriptInterface
        public void remove(String time) {
            Store store = store();
            boolean before = store.goalMet();
            store.remove(Long.parseLong(time));
            if (before != store.goalMet()) Scheduler.restart(MainActivity.this);
        }

        @JavascriptInterface
        public void saveSettings(String json, boolean restart) {
            try {
                store().saveSettings(json);
                if (restart) Scheduler.restart(MainActivity.this);
            } catch (JSONException ignored) { }
        }

        @JavascriptInterface
        public void askPermission() {
            if (Build.VERSION.SDK_INT >= 33) {
                runOnUiThread(() -> requestPermissions(
                        new String[]{"android.permission.POST_NOTIFICATIONS"}, 1));
            } else {
                openNotificationSettings();
            }
        }

        @JavascriptInterface
        public void openNotificationSettings() {
            open(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
        }

        @JavascriptInterface
        public void openExactSettings() {
            if (Build.VERSION.SDK_INT >= 31) {
                open(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                        Uri.parse("package:" + getPackageName())));
            }
        }

        @JavascriptInterface
        public void test() {
            Notifier.remind(MainActivity.this);
        }
    }
}
