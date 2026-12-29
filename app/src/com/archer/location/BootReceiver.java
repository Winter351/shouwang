package com.archer.location;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
public class BootReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context ctx, Intent intent) {
        SharedPreferences sp = ctx.getSharedPreferences("shouwang", Context.MODE_PRIVATE);
        String room = sp.getString("room", "");
        if (room.isEmpty()) return;
        Intent i = new Intent(ctx, LocationService.class);
        i.putExtra("room", room);
        i.putExtra("name", sp.getString("name", "家人"));
        ctx.startForegroundService(i);
    }
}
