package com.example.social;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.*;
import android.widget.*;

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
            b.setOnClickListener(v -> show(index));
            bar.addView(b, new LinearLayout.LayoutParams(0, -2, 1));
        }
        root.addView(bar);
        setContentView(root);
        show(0);
    }

    private void show(int index) {
        if (views[index] == null) {
            WebView w = new WebView(this);
            WebSettings s = w.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            CookieManager.getInstance().setAcceptThirdPartyCookies(w, true);
            w.setWebViewClient(new WebViewClient() {
                @Override
                public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                    String scheme = r.getUrl().getScheme();
                    return !"https".equals(scheme) && !"http".equals(scheme);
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
        if (views[current].canGoBack()) views[current].goBack();
        else super.onBackPressed();
    }

    @Override
    protected void onPause() {
        super.onPause();
        CookieManager.getInstance().flush();
    }
}
