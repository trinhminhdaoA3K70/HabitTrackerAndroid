package vn.habittracker.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

final class ReminderScheduler {
    static final String ACTION_REMINDER = "vn.habittracker.app.ACTION_REMINDER";
    private static final String PREFS = "habit_tracker_reminders";
    private static final String PREFIX = "reminder:";

    private ReminderScheduler() {}

    static void schedule(Context context, String date, String reminderId, String time, String message) {
        if (date == null || reminderId == null || time == null) return;
        long triggerAt;
        try {
            SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
            format.setLenient(false);
            Date parsed = format.parse(date + " " + time);
            if (parsed == null) return;
            triggerAt = parsed.getTime();
        } catch (ParseException e) {
            return;
        }

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        if (date.compareTo(today) < 0) return;
        if (triggerAt <= System.currentTimeMillis()) {
            triggerAt = System.currentTimeMillis() + 60_000L;
        }

        try {
            JSONObject value = new JSONObject();
            value.put("time", time);
            value.put("message", message == null ? "" : message);
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putString(PREFIX + date + ":" + reminderId, value.toString()).apply();
        } catch (Exception ignored) {
            return;
        }
        setAlarm(context, date, reminderId, triggerAt, message);
    }

    static void cancel(Context context, String date, String reminderId) {
        if (date == null) return;
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms != null) alarms.cancel(pendingIntent(context, date, reminderId, ""));
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().remove(PREFIX + date + ":" + reminderId).apply();
    }

    static void scheduleAll(Context context) {
        for (String key : context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getAll().keySet()) {
            if (!key.startsWith(PREFIX)) continue;
            String scheduleKey = key.substring(PREFIX.length());\n            int split = scheduleKey.lastIndexOf(":");\n            if (split < 0) continue;\n            String date = scheduleKey.substring(0, split);\n            String reminderId = scheduleKey.substring(split + 1);
            String stored = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(key, null);
            if (stored == null) continue;
            try {
                JSONObject value = new JSONObject(stored);
                schedule(context, date, reminderId, value.optString("time", "09:00"), value.optString("message", ""));
            } catch (Exception ignored) {
                cancel(context, date, reminderId);
            }
        }
    }

    private static void setAlarm(Context context, String date, String reminderId, long triggerAt, String message) {
        AlarmManager alarms = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarms == null) return;
        PendingIntent intent = pendingIntent(context, date, reminderId, message);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent);
        } else {
            alarms.set(AlarmManager.RTC_WAKEUP, triggerAt, intent);
        }
    }

    private static PendingIntent pendingIntent(Context context, String date, String reminderId, String message) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        intent.setAction(ACTION_REMINDER);
        intent.putExtra("date", date);\n        intent.putExtra("reminderId", reminderId);
        intent.putExtra("message", message);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context, (date + ":" + reminderId).hashCode(), intent, flags);
    }
}
