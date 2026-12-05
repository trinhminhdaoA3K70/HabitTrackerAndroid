package vn.habittracker.app;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

public class ReminderReceiver extends BroadcastReceiver {
    private static final String CHANNEL_ID = "habit_tracker_reminders";

    @Override public void onReceive(Context context, Intent intent) {
        String message = intent.getStringExtra("message");
        String date = intent.getStringExtra("date");
        String reminderId = intent.getStringExtra("reminderId");
        if (message == null || message.trim().isEmpty()) message = "Mở Habit Tracker để xem ghi chú ngày hôm nay.";

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager == null) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, "Nhắc nhở Habit Tracker", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Thông báo ghi chú theo ngày");
            manager.createNotificationChannel(channel);
        }
        if (Build.VERSION.SDK_INT >= 33
                && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent openApp = new Intent(context, MainActivity.class);
        openApp.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        int notificationId = ((date == null ? "" : date) + ":" + (reminderId == null ? "" : reminderId)).hashCode();
        PendingIntent contentIntent = PendingIntent.getActivity(context, notificationId, openApp, flags);

        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(context, CHANNEL_ID)
                : new Notification.Builder(context);
        Notification notification = builder
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Habit Tracker • Ghi chú hôm nay")
                .setContentText(message)
                .setStyle(new Notification.BigTextStyle().bigText(message))
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .build();
        manager.notify(notificationId, notification);
    }
}
