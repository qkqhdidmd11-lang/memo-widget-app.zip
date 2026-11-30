package com.mymemo.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.WindowManager;
import android.webkit.*;
import androidx.webkit.WebViewAssetLoader;

public class MainActivity extends Activity {
    WebView w;

    static class Bridge {
        Context c;
        Bridge(Context c) { this.c = c; }
        @JavascriptInterface
        public void setAlarm(String id, String time, String title) {
            try { Alarms.set(c, id, Long.parseLong(time), title); } catch (Exception e) { }
        }
        @JavascriptInterface
        public void saveTodos(String t) {
            c.getSharedPreferences("w", 0).edit().putString("t", t).apply();
            TodoWidget.refresh(c);
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        // 최근 앱 화면/스크린샷에서 메모가 보이지 않게 막음
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
        if (android.os.Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        w = new WebView(this);
        setContentView(w);
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this)).build();
        w.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                return loader.shouldInterceptRequest(r.getUrl());
            }
        });
        w.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onJsConfirm(WebView v, String url, String msg, final JsResult r) {
                new AlertDialog.Builder(MainActivity.this).setMessage(msg)
                    .setPositiveButton("확인", (d, i) -> r.confirm())
                    .setNegativeButton("취소", (d, i) -> r.cancel())
                    .setOnCancelListener(d -> r.cancel()).show();
                return true;
            }
        });
        w.addJavascriptInterface(new Bridge(getApplicationContext()), "Android");
        w.loadUrl("https://appassets.androidplatform.net/assets/index.html");
    }
}
