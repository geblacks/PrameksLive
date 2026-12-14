package com.geblacks.prameks;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.GeolocationPermissions;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.webkit.WebViewAssetLoader;

/** Menampilkan halaman assets/index.html. */
public class MainActivity extends Activity {

    private static final String ALAMAT_LOKAL = "appassets.androidplatform.net";
    private static final int MINTA_LOKASI = 1;
    private GeolocationPermissions.Callback jawabLokasi;
    private String asalLokasi;

    private boolean punyaIzinLokasi() {
        return checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int kode, String[] izin, int[] hasil) {
        super.onRequestPermissionsResult(kode, izin, hasil);
        if (kode == MINTA_LOKASI && jawabLokasi != null) {
            jawabLokasi.invoke(asalLokasi, punyaIzinLokasi(), false);
            jawabLokasi = null;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WebView web = new WebView(this);
        web.setBackgroundColor(0xFF07101F);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setTextZoom(100);

        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (ALAMAT_LOKAL.equals(u.getHost())) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (Exception ignored) { }
                return true;
            }
        });

        s.setGeolocationEnabled(true);
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String asal, GeolocationPermissions.Callback jawab) {
                if (!ALAMAT_LOKAL.equals(Uri.parse(asal).getHost())) {
                    jawab.invoke(asal, false, false);
                } else if (punyaIzinLokasi()) {
                    jawab.invoke(asal, true, false);
                } else {
                    asalLokasi = asal;
                    jawabLokasi = jawab;
                    requestPermissions(new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION}, MINTA_LOKASI);
                }
            }
        });

        web.loadUrl("https://" + ALAMAT_LOKAL + "/assets/index.html");
    }
}
