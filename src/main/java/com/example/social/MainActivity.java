package com.example.social;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.net.URLDecoder;

public class MainActivity extends Activity {
    private final String[] names = {"فيسبوك", "إكس", "إنستغرام", "تيك توك"};
    private final String[] urls = {
        "https://m.facebook.com",
        "https://x.com",
        "https://www.instagram.com",
        "https://www.tiktok.com/foryou"
    };
    private final WebView[] views = new WebView[4];
    private FrameLayout container;
    private int current = 0;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Toast.makeText(this, "نسخة 1.2 - بدون متجر", Toast.LENGTH_LONG).show();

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

    private String extractFallback(String url) {
        try {
            String key = "browser_fallback_url=";
            int idx = url.indexOf(key);
            if (idx != -1) {
                String sub = url.substring(idx + key.length());
                int amp = sub.indexOf('&');
                if (amp != -1) sub = sub.substring(0, amp);
                return URLDecoder.decode(sub, "UTF-8");
            }
        } catch (Exception ignored) {}
        return null;
    }

    private boolean shouldBlock(String url, WebView w) {
        if (url == null) return true;
        String lower = url.toLowerCase();

        if (lower.contains("play.google.com")
                || lower.contains("market://")
                || lower.contains("intent://")
                || lower.startsWith("snssdk")
                || lower.startsWith("twitter://")
                || lower.startsWith("tiktok://")
                || lower.startsWith("fb://")
                || lower.startsWith("instagram://")) {

            String fallback = extractFallback(url);
            if (fallback != null && fallback.startsWith("http") && w != null) {
                w.loadUrl(fallback);
            }
            return true;
        }

        return !lower.startsWith("http://") && !lower.startsWith("https://");
    }

    private String makeUserAgent(WebSettings s, int index) {
        // X و TikTok: واجهة تابلت/كمبيوتر لتجنب فتح Google Play نهائياً
        if (index == 1 || index == 3) {
            return "Mozilla/5.0 (Linux; Android 10; SM-T870) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36";
        }
        // فيسبوك وإنستغرام: واجهة هاتف لكن بدون علامة wv الخاصة بـ WebView
        String ua = s.getUserAgentString();
        if (ua != null) {
            ua = ua.replace("; wv", "").replace("Version/4.0 ", "");
            return ua;
        }
        return "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Mobile Safari/537.36";
    }

    private void show(int index) {
        if (views[index] == null) {
            WebView w = new WebView(this);
            WebSettings s = w.getSettings();

            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setDatabaseEnabled(true);
            s.setUseWideViewPort(true);
            s.setLoadWithOverviewMode(true);
            s.setSupportZoom(true);
            s.setBuiltInZoomControls(true);
            s.setDisplayZoomControls(false);
            s.setSupportMultipleWindows(false);
            s.setJavaScriptCanOpenWindowsAutomatically(false);

            s.setUserAgentString(makeUserAgent(s, index));

            if (Build.VERSION.SDK_INT >= 21) {
                CookieManager.getInstance().setAcceptCookie(true);
                CookieManager.getInstance().setAcceptThirdPartyCookies(w, true);
                s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
            }
            if (Build.VERSION.SDK_INT >= 17) {
                s.setMediaPlaybackRequiresUserGesture(false);
            }

            w.setWebChromeClient(new WebChromeClient());

            w.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest request) {
                    return shouldBlock(request.getUrl().toString(), v);
                }

                @SuppressWarnings("deprecation")
                @Override
                public boolean shouldOverrideUrlLoading(WebView v, String url) {
                    return shouldBlock(url, v);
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
