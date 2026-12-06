package vn.habittracker.app;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.content.Intent;
import org.json.JSONObject;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.graphics.Color;
import android.view.View;
import android.view.Window;

public class MainActivity extends Activity {
    private WebView webView;
    private static final int NOTIFICATION_PERMISSION_REQUEST = 1401;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.setStatusBarColor(Color.rgb(247, 249, 247));
        window.setNavigationBarColor(Color.rgb(247, 249, 247));
        window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(247, 249, 247));
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setSupportZoom(false);
        webView.setWebViewClient(new WebViewClient() { @Override public void onPageFinished(WebView view, String url) { super.onPageFinished(view, url); deliverVocabularyIntent(getIntent()); } });
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new ReminderBridge(), "Android");
        setContentView(webView);
        if (savedInstanceState == null) webView.loadUrl("file:///android_asset/index.html");
        else webView.restoreState(savedInstanceState);
    }

    private void requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < 33
                || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return;
        android.content.SharedPreferences prefs = getSharedPreferences("vocabulary_reminders", MODE_PRIVATE);
        if (prefs.getBoolean("notification_permission_asked", false)) {
            showNotificationPermissionHelp();
            return;
        }
        prefs.edit().putBoolean("notification_permission_asked", true).apply();
        requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_REQUEST);
    }

    @Override public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == NOTIFICATION_PERMISSION_REQUEST
                && (grantResults.length == 0 || grantResults[0] != PackageManager.PERMISSION_GRANTED))
            showNotificationPermissionHelp();
    }

    private void showNotificationPermissionHelp() {
        if (webView != null) webView.post(() -> webView.evaluateJavascript(
                "if(window.showNotificationPermissionHelp)window.showNotificationPermissionHelp()", null));
    }

    private class ReminderBridge {
        @JavascriptInterface
        public void scheduleReminder(String date, String reminderId, String time, String message) {
            ReminderScheduler.schedule(MainActivity.this, date, reminderId, time, message);
            runOnUiThread(() -> requestNotificationPermissionIfNeeded());
        }

        @JavascriptInterface
        public void setVocabularyConfig(boolean enabled, String timesJson, String wordsJson) {
            VocabularyScheduler.configure(MainActivity.this, enabled, timesJson, wordsJson);
            runOnUiThread(() -> requestNotificationPermissionIfNeeded());
        }

        public void cancelReminder(String date, String reminderId) {
            ReminderScheduler.cancel(MainActivity.this, date, reminderId);
        }
    }

    @Override protected void onNewIntent(Intent intent) { super.onNewIntent(intent); setIntent(intent); deliverVocabularyIntent(intent); }

    private void deliverVocabularyIntent(Intent intent) { if (webView == null || intent == null || !intent.hasExtra("vocab_word")) return; String word=intent.getStringExtra("vocab_word"), meaning=intent.getStringExtra("vocab_meaning"); try { webView.evaluateJavascript("showVocabularyWord("+JSONObject.quote(word)+","+JSONObject.quote(meaning)+")", null); } catch (Exception ignored) {} intent.removeExtra("vocab_word"); intent.removeExtra("vocab_meaning"); }

    @Override protected void onSaveInstanceState(Bundle outState) {
        if (webView != null) webView.saveState(outState);
        super.onSaveInstanceState(outState);
    }

    @Override public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (webView != null) { webView.destroy(); webView = null; }
        super.onDestroy();
    }
}
