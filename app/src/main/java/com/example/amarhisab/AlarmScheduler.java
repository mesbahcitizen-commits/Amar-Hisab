package com.example.amarhisab;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

public final class AlarmScheduler {
  private static final String PREFS = "amar_hisab_alarm_store";
  private static final String KEY = "scheduled_alarms";
  private AlarmScheduler() {}

  public static synchronized void schedule(Context context, String json) {
    Context app = context.getApplicationContext();
    SharedPreferences prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    cancelExisting(app, prefs.getString(KEY, "[]"));
    prefs.edit().putString(KEY, json == null ? "[]" : json).apply();
    AlarmManager manager = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
    if (manager == null) return;
    try {
      JSONArray alarms = new JSONArray(json == null ? "[]" : json);
      long now = System.currentTimeMillis();
      for (int i = 0; i < alarms.length(); i++) {
        JSONObject item = alarms.optJSONObject(i);
        if (item == null) continue;
        String id = item.optString("id", "alarm-" + i);
        long at = item.optLong("at", 0L);
        if (at <= now + 3000L) continue;
        Intent intent = new Intent(app, AlarmReceiver.class);
        intent.setAction("com.example.amarhisab.ALARM." + id);
        intent.putExtra("alarm_id", id);
        intent.putExtra("alarm_title", item.optString("title", "Amar Hisab Reminder"));
        intent.putExtra("alarm_sound", item.optString("sound", "bell"));
        int requestCode = id.hashCode();
        PendingIntent pending = PendingIntent.getBroadcast(app, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        if (Build.VERSION.SDK_INT >= 31 && manager.canScheduleExactAlarms()) {
          manager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending);
        } else if (Build.VERSION.SDK_INT >= 23) {
          manager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending);
        } else {
          manager.setExact(AlarmManager.RTC_WAKEUP, at, pending);
        }
      }
    } catch (Exception ignored) { }
  }

  private static void cancelExisting(Context context, String json) {
    AlarmManager manager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
    if (manager == null) return;
    try {
      JSONArray alarms = new JSONArray(json == null ? "[]" : json);
      for (int i = 0; i < alarms.length(); i++) {
        JSONObject item = alarms.optJSONObject(i);
        if (item == null) continue;
        String id = item.optString("id", "alarm-" + i);
        Intent intent = new Intent(context, AlarmReceiver.class);
        intent.setAction("com.example.amarhisab.ALARM." + id);
        PendingIntent pending = PendingIntent.getBroadcast(context, id.hashCode(), intent,
            PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
        if (pending != null) {
          manager.cancel(pending);
          pending.cancel();
        }
      }
    } catch (Exception ignored) { }
  }

  public static void restore(Context context) {
    SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    schedule(context, prefs.getString(KEY, "[]"));
  }
}