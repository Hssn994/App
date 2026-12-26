package com.example.social;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

public class MainActivity extends Activity {
    private final String[] names = {"فيسبوك", "إكس", "إنستغرام", "تيك توك"};
    private final String[] urls = {
        "https://m.facebook.com", "https://x.com",
        "https://www.instagram.com", "https://www.tiktok.com"
    };
    private final WebView[] views = new WebView[4];
    private FrameLayout container;
    private int current = 0;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        container = new FrameLayout(this);
        root.addView(container, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout bar = new LinearLayout(this);
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            Button b = new Button(this);
            b.setText(names[i]);
            b.setTextSize(12);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    show(index);
                }
            });
            bar.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(bar);
        setContentView(root);
        show(0);
    }

    private boolean shouldBlock(String url) {
        if (url == null) return true;
        String lower = url.toLowerCase();
        // حظر متجر جوجل وروابط فتح التطبيقات الخارجية
        if (lower.contains("play.google.com")
                || lower.startsWith("market://")
                || lower.startsWith("intent://")
                || lower.startsWith("fb://")
                || lower.startsWith("instagram://")
                || lower.startsWith("snssdk")) {
            return true;
        }
        // السماح فقط بروابط الويب العادية
        return !lower.startsWith("http://") && !lower.startsWith("https://");
    }

    private void show(int index) {
        if (views[index] == null) {
            WebView w = new WebView(this);
            WebSettings s = w.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);

            // تعريف المتصفح كأنه كروم موبايل عادي
            s.setUserAgentString("Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Mobile Safari/537.36");

            if (Build.VERSION.SDK_INT >= 21) {
                CookieManager.getInstance().setAcceptThirdPartyCookies(w, true);
                s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
            }
            if (Build.VERSION.SDK_INT >= 17) {
                s.setMediaPlaybackRequiresUserGesture(false);
            }

            w.setWebChromeClient(new WebChromeClient());
            w.setWebViewClient(new WebViewClient() {
                @SuppressWarnings("deprecation")
                @Override
                public boolean shouldOverrideUrlLoading(WebView v, String url) {
                    return shouldBlock(url);
                }
            });

            w.loadUrl(urls[index]);
            container.addView(w, new FrameLayout.LayoutParams(-1, -1));
            views[index] = w;
        }

        for (int i = 0; i < views.length; i++) {
            if (views[i] == null) continue;
            if (i == index) {
                views[i].setVisibility(View.VISIBLE);
                views[i].onResume();
            } else {
                views[i].setVisibility(View.GONE);
                views[i].onPause();
            }
        }
        current = index;
    }

    @Override
    public void onBackPressed() {
        if (views[current] != null && views[current].canGoBack()) {
            views[current].goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
    }
}
