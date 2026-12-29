package com.archer.location;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.BatteryManager;
import android.os.IBinder;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
public class LocationService extends Service {
    private LocationManager lm;
    private LocationListener listener;
    private String room = "";
    private String name = "家人";
    private int lastBattery = 100;
    @Override public IBinder onBind(Intent i) { return null; }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            room = intent.getStringExtra("room");
            name = intent.getStringExtra("name");
            if (room == null) room = "";
            if (name == null) name = "家人";
        }
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        nm.createNotificationChannel(new NotificationChannel("loc", "守望", NotificationManager.IMPORTANCE_LOW));
        Notification n = new Notification.Builder(this, "loc")
            .setContentTitle("守望共享中")
            .setContentText("正在共享位置")
            .setSmallIcon(android.R.drawable.ic_dialog_map)
            .build();
        startForeground(1, n);
        lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        listener = loc -> send(loc);
        try {
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1800000, 100, listener);
            lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 1800000, 100, listener);
        } catch (SecurityException ignored) {}
        return START_STICKY;
    }
    private int battery() {
        Intent i = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return -1;
        return i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) * 100
            / i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
    }
    private void send(Location loc) {
        int bat = battery();
        boolean low = bat <= 5 && bat < lastBattery;
        lastBattery = bat;
        if (room.isEmpty()) return;
        new Thread(() -> {
            try {
                String json = "{\"name\":\"" + name + "\",\"lat\":" + loc.getLatitude()
                    + ",\"lng\":" + loc.getLongitude() + ",\"acc\":" + loc.getAccuracy()
                    + ",\"bat\":" + bat + ",\"ts\":" + System.currentTimeMillis() + "}";
                HttpURLConnection c = (HttpURLConnection)
                    new URL("https://ntfy.sh/shouwang-" + room).openConnection();
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                OutputStream os = c.getOutputStream();
                os.write(json.getBytes(StandardCharsets.UTF_8));
                os.close();
                c.getResponseCode();
            } catch (Exception ignored) {}
        }).start();
    }
    @Override public void onDestroy() {
        if (lm != null && listener != null) lm.removeUpdates(listener);
        super.onDestroy();
    }
}
