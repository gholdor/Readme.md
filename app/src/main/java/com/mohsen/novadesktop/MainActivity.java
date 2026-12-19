package com.mohsen.novadesktop;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.List;

public class MainActivity extends Activity {
    private WebView web;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(0xFF101827);
        getWindow().setNavigationBarColor(0xFF101827);
        web = new WebView(this);
        web.setBackgroundColor(0xFF101827);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new PhoneBridge(), "Nova");
        setContentView(web);
        web.loadUrl("file:///android_asset/desktop.html");
    }

    private class PhoneBridge {
        @JavascriptInterface public String getApps() {
            JSONArray arr = new JSONArray();
            Intent query = new Intent(Intent.ACTION_MAIN, null);
            query.addCategory(Intent.CATEGORY_LAUNCHER);
            PackageManager pm = getPackageManager();
            List<ResolveInfo> list = pm.queryIntentActivities(query, 0);
            for (ResolveInfo ri : list) {
                try {
                    JSONObject o = new JSONObject();
                    o.put("name", ri.loadLabel(pm).toString());
                    o.put("package", ri.activityInfo.packageName);
                    arr.put(o);
                } catch (Exception ignored) {}
            }
            return arr.toString();
        }

        @JavascriptInterface public void launchApp(String packageName) {
            runOnUiThread(() -> {
                Intent launch = getPackageManager().getLaunchIntentForPackage(packageName);
                if (launch != null) startActivity(launch);
            });
        }

        @JavascriptInterface public void exitDesktop() {
            runOnUiThread(() -> finish());
        }
    }

    @Override public void onBackPressed() {
        if (web != null) web.evaluateJavascript("showExitDialog()", null);
        else super.onBackPressed();
    }
}
