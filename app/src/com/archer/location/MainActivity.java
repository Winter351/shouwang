package com.archer.location;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
public class MainActivity extends Activity {
    private WebView web;
    private LocationManager lm;
    private LocationListener listener;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.addJavascriptInterface(new Bridge(), "AndroidBridge");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
        requestPermissions(new String[]{
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.ACCESS_COARSE_LOCATION","android.permission.POST_NOTIFICATIONS"}, 1);
    }
    @Override public void onBackPressed() {
        web.evaluateJavascript("back();true", null);
    }
    public class Bridge {
        @JavascriptInterface public int battery() {
            Intent i = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (i == null) return -1;
            int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            return level * 100 / scale;
        }
        @JavascriptInterface public void startLocation() {
            runOnUiThread(() -> {
                lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
                listener = loc -> {
                    String js = "window.onLocation&&window.onLocation("
                        + loc.getLatitude() + "," + loc.getLongitude() + ","
                        + loc.getAccuracy() + "," + battery() + ")";
                    web.evaluateJavascript(js, null);
                };
                try {
                    lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 10000, 10, listener);
                    lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 10000, 10, listener);
                    Location last = lm.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                    if (last == null) last = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
                    if (last != null) listener.onLocationChanged(last);
                } catch (SecurityException ignored) {}
            });
        }
        @JavascriptInterface public void startService(String room, String name) {
            Intent i = new Intent(MainActivity.this, LocationService.class);
            i.putExtra("room", room); i.putExtra("name", name);
            getSharedPreferences("shouwang", MODE_PRIVATE).edit()
                .putString("room", room).putString("name", name).apply();
            startForegroundService(i);
        }
        @JavascriptInterface public void stopService() {
            MainActivity.this.stopService(new Intent(MainActivity.this, LocationService.class));
        }
        @JavascriptInterface public void stopLocation() {
            runOnUiThread(() -> {
                if (lm != null && listener != null) lm.removeUpdates(listener);
            });
        }
    }
}
