package io.github.fahfaha.store;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * تطبيق متجر فحفحه: يعرض صفحة المتجر على الإنترنت داخل التطبيق.
 * أي تحديث في المتجر يظهر مباشرة دون الحاجة لتحديث التطبيق.
 * الروابط الخارجية (واتساب، البريد، شركات الشحن) تفتح في تطبيقاتها.
 */
public class MainActivity extends Activity {

    private static final String HOST = "2012m3m8-eng.github.io";
    private static final String BASE = "https://" + HOST + "/-/";
    private static final String HOME = BASE + "store.html";

    private WebView web;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        web = new WebView(this);
        web.setBackgroundColor(0xFFFFF8FA);
        setContentView(web, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSupportMultipleWindows(false);
        s.setMediaPlaybackRequiresUserGesture(true);
        s.setUserAgentString(s.getUserAgentString() + " FahfahaApp/1");
        CookieManager.getInstance().setAcceptCookie(true);

        web.setWebViewClient(new StoreClient());
        web.setWebChromeClient(new WebChromeClient());
        web.setDownloadListener(new DownloadListener() {
            @Override
            public void onDownloadStart(String url, String ua, String cd, String mime, long len) {
                openOutside(Uri.parse(url));
            }
        });

        if (saved != null && web.restoreState(saved) != null) {
            return;
        }
        web.loadUrl(startUrl(getIntent()));
    }

    /** الصفحات التي تبقى داخل التطبيق: المتجر فقط. */
    private static boolean inside(Uri u) {
        if (u == null || !"https".equals(u.getScheme()) || !HOST.equalsIgnoreCase(u.getHost())) {
            return false;
        }
        String p = u.getPath() == null ? "" : u.getPath();
        return p.equals("/-/") || p.equals("/-") || p.equals("/-/index.html") || p.equals("/-/store.html");
    }

    private String startUrl(Intent i) {
        Uri u = i == null ? null : i.getData();
        return inside(u) ? u.toString() : HOME;
    }

    private boolean route(Uri u) {
        if (inside(u)) {
            return false;
        }
        String scheme = u.getScheme() == null ? "" : u.getScheme();
        if (scheme.equals("about") || scheme.equals("data") || scheme.equals("blob") || scheme.equals("javascript")) {
            return false;
        }
        openOutside(u);
        return true;
    }

    private void openOutside(Uri u) {
        try {
            Intent it;
            if ("intent".equals(u.getScheme())) {
                it = Intent.parseUri(u.toString(), Intent.URI_INTENT_SCHEME);
                it.addCategory(Intent.CATEGORY_BROWSABLE);
                it.setComponent(null);
                it.setSelector(null);
            } else {
                it = new Intent(Intent.ACTION_VIEW, u);
            }
            startActivity(it);
        } catch (Exception ignored) {
            // لا يوجد تطبيق يفتح هذا الرابط
        }
    }

    private void showOffline() {
        String html = "<!doctype html><html lang='ar' dir='rtl'><head><meta charset='utf-8'>"
                + "<meta name='viewport' content='width=device-width,initial-scale=1'></head>"
                + "<body style='margin:0;min-height:100vh;display:flex;align-items:center;justify-content:center;"
                + "background:#FFF8FA;color:#6E2C44;font-family:sans-serif;text-align:center'>"
                + "<div style='padding:24px;max-width:320px'>"
                + "<h1 style='font-size:22px;margin:0 0 8px'>لا يوجد اتصال بالإنترنت</h1>"
                + "<p style='margin:0 0 20px;color:#55202F;line-height:1.7'>تأكّدي من الاتصال، ثم اضغطي الزر لفتح المتجر مرة أخرى.</p>"
                + "<a href='" + HOME + "' style='display:inline-block;padding:12px 28px;border-radius:999px;"
                + "background:#6E2C44;color:#fff;text-decoration:none;font-weight:bold'>حاولي مرة أخرى</a>"
                + "</div></body></html>";
        web.loadDataWithBaseURL(BASE, html, "text/html", "utf-8", null);
    }

    private class StoreClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest req) {
            return req.isForMainFrame() && route(req.getUrl());
        }

        @Override
        @SuppressWarnings("deprecation")
        public boolean shouldOverrideUrlLoading(WebView view, String url) {
            return route(Uri.parse(url));
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest req, WebResourceError err) {
            if (req.isForMainFrame()) {
                showOffline();
            }
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        Uri u = intent == null ? null : intent.getData();
        if (inside(u)) {
            web.loadUrl(u.toString());
        }
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        if (web != null) {
            web.saveState(out);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (web != null) {
            web.onPause();
        }
        CookieManager.getInstance().flush();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) {
            web.onResume();
        }
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
