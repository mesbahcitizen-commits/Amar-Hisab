package com.example.amarhisab;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {
  private Uri soundFor(Context context, String sound) {
    String packageName = context.getPackageName();
    switch (sound) {
      case "azan1": return Uri.parse("android.resource://" + packageName + "/" + R.raw.azan1);
      case "azan2": return Uri.parse("android.resource://" + packageName + "/" + R.raw.azan2);
      case "azan3": return Uri.parse("android.resource://" + packageName + "/" + R.raw.azan3);
      case "azan4": return Uri.parse("android.resource://" + packageName + "/" + R.raw.azan4);
      case "general": return Uri.parse("android.resource://" + packageName + "/" + R.raw.general_ringtone);
      case "none": return null;
      default: return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
    }
  }

  @Override public void onReceive(Context context, Intent intent) {
    String title = intent.getStringExtra("alarm_title");
    String sound = intent.getStringExtra("alarm_sound");
    if (title == null) title = "নামাজের সময়";
    if (sound == null) sound = "bell";
    Uri soundUri = soundFor(context, sound);
    String channelId = "amar_hisab_alarm_" + sound;
    NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
    if (manager == null) return;
    if (Build.VERSION.SDK_INT >= 26) {
      NotificationChannel channel = manager.getNotificationChannel(channelId);
      if (channel == null) {
        channel = new NotificationChannel(channelId, "Amar Hisab - " + sound, NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription("Prayer and Ramadan reminders");
        channel.setSound(soundUri, new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
        manager.createNotificationChannel(channel);
      }
    }
    Intent open = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
    PendingIntent content = open == null ? null : PendingIntent.getActivity(context, 0, open,
        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    Notification.Builder builder = Build.VERSION.SDK_INT >= 26
        ? new Notification.Builder(context, channelId) : new Notification.Builder(context).setSound(soundUri);
    builder.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
        .setContentTitle(title)
        .setContentText("Amar Hisab")
        .setAutoCancel(true)
        .setCategory(Notification.CATEGORY_ALARM)
        .setPriority(Notification.PRIORITY_MAX);
    if (content != null) builder.setContentIntent(content);
    manager.notify((int) (System.currentTimeMillis() & 0x7fffffff), builder.build());
  }
}