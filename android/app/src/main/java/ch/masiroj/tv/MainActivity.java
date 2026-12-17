package ch.masiroj.tv;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Masiroj TV: zeigt den Kunden-Bildschirm im Vollbild.
 * - Startseite: start.html (dort wird einmalig der Kundencode gewählt, danach direkt der Bildschirm)
 * - Bildschirm bleibt immer an, kein Zurück-Knopf
 * - 5x schnell "Zurück" drücken = Kundencode neu wählen
 * - Bei fehlendem Internet: alle 15 s neu versuchen
 */
public class MainActivity extends Activity {
    private static final String START = "https://masirojtv.github.io/start.html";
    private WebView web;
    private final Handler h = new Handler(Looper.getMainLooper());
    private int backCount = 0;
    private long backFirst = 0;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_FULLSCREEN);
        web = new WebView(this);
        setContentView(web);
        hideBars();

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        web.setBackgroundColor(0xFF000000);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame()) {
                    v.loadData("<html><body style='background:#000;color:#888;font:28px sans-serif;display:flex;align-items:center;justify-content:center;height:100vh;margin:0'>Masiroj TV · Verbindung wird hergestellt …</body></html>", "text/html", "utf-8");
                    h.postDelayed(() -> web.loadUrl(START), 15000);
                }
            }
        });
        if (savedInstanceState == null) web.loadUrl(START); else web.restoreState(savedInstanceState);
        askOverlayOnce();
    }

    /** Ab Android 10 darf eine App nach dem Einschalten nur mit "Über anderen Apps anzeigen" selbst starten. */
    private void askOverlayOnce() {
        if (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this)) return;
        if (getPreferences(MODE_PRIVATE).getBoolean("askedOverlay", false)) return;
        getPreferences(MODE_PRIVATE).edit().putBoolean("askedOverlay", true).apply();
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
        } catch (Exception ignored) { }
    }

    private void hideBars() {
        web.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideBars();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            long now = System.currentTimeMillis();
            if (now - backFirst > 3000) { backFirst = now; backCount = 0; }
            if (++backCount >= 5) { backCount = 0; web.loadUrl(START + "?reset=1"); }
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        web.saveState(out);
    }
}
