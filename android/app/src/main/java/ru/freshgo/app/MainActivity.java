package ru.freshgo.app;

import android.app.*;
import android.os.Bundle;
import android.webkit.*;
import android.widget.*;
import android.net.Uri;

public class MainActivity extends Activity {
    WebView web;
    String host = "";

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);
        root.setFitsSystemWindows(true);

        Button settings = new Button(this);
        settings.setText("FreshGo · Адрес сервера");
        root.addView(settings);

        web = new WebView(this);
        root.addView(web,
            new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);

        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(
                WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                String scheme = u.getScheme();

                return !("http".equals(scheme)
                    || "https".equals(scheme))
                    || !host.equals(u.getHost());
            }
        });

        web.setWebChromeClient(new WebChromeClient());
        settings.setOnClickListener(v -> configure());

        String url = getPreferences(0)
            .getString("url", "");

        if (url.isEmpty()) configure();
        else load(url);
    }

    void load(String url) {
        host = Uri.parse(url).getHost();
        web.loadUrl(url);
    }

    void configure() {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint("http://192.168.1.105:3000");
        e.setText(getPreferences(0)
            .getString("url", ""));

        new AlertDialog.Builder(this)
            .setTitle("Адрес сервера FreshGo")
            .setView(e)
            .setPositiveButton("Подключить", (d, w) -> {
                String u = e.getText().toString().trim();
                Uri a = Uri.parse(u);

                if (!("http".equals(a.getScheme())
                    || "https".equals(a.getScheme()))
                    || a.getHost() == null) {

                    Toast.makeText(this,
                        "Введите корректный адрес сервера",
                        Toast.LENGTH_LONG).show();
                    return;
                }

                getPreferences(0).edit()
                    .putString("url", u).apply();

                load(u);
            })
            .setNegativeButton("Отмена", null)
            .show();
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
