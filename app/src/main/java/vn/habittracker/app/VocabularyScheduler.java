package vn.habittracker.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONArray;

import java.util.Calendar;
import java.util.Locale;

final class VocabularyScheduler {
    static final String PREFS = "vocabulary_reminders";
    static final String ACTION = "vn.habittracker.app.VOCABULARY_REMINDER";
    private static final String ENABLED = "enabled";
    private static final String TIMES = "times";
    private static final String WORDS = "words";

    private VocabularyScheduler() {}

    static void configure(Context context, boolean enabled, String timesJson, String wordsJson) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean(ENABLED, enabled).putString(TIMES, timesJson).putString(WORDS, wordsJson).apply();
        cancelAll(context);
        if (enabled) for (int slot = 0; slot < 4; slot++) scheduleNext(context, slot, true);
    }

    static void restore(Context context) {
        if (context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(ENABLED, false))
            for (int slot = 0; slot < 4; slot++) scheduleNext(context, slot, true);
    }

    static void scheduleFollowingDay(Context context, int slot) {
        if (context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(ENABLED, false))
            scheduleNext(context, slot, false);
    }

    private static void cancelAll(Context context) {
        AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarm != null) for (int i = 0; i < 4; i++) alarm.cancel(pending(context, i));
    }

    private static void scheduleNext(Context context, int slot, boolean findToday) {
        try {
            JSONArray prefs = new JSONArray(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(TIMES, "[]"));
            JSONArray words = new JSONArray(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(WORDS, "[]"));
            if (slot >= words.length() || words.length() == 0) return;
            JSONObject word = words.getJSONObject(wordIndex(words.length(), slot));
            String english = word.optString("english", "").trim();
            String meaning = word.optString("meaning", "").trim();
            if (english.isEmpty() || meaning.isEmpty()) return;
            String time = prefs.optString(slot, new String[]{"06:00","11:00","17:00","22:00"}[slot]);
            String[] hm = time.split(":");
            int hour = Integer.parseInt(hm[0]), minute = Integer.parseInt(hm[1]);
            if (hour < 6 || hour > 23 || minute < 0 || minute > 59) return;
            Calendar when = Calendar.getInstance();
            when.set(Calendar.HOUR_OF_DAY, hour); when.set(Calendar.MINUTE, minute);
            when.set(Calendar.SECOND, 0); when.set(Calendar.MILLISECOND, 0);
            if (!findToday || when.getTimeInMillis() <= System.currentTimeMillis()) when.add(Calendar.DAY_OF_YEAR, 1);
            Intent intent = new Intent(context, VocabularyReceiver.class).setAction(ACTION)
                    .putExtra("slot", slot).putExtra("word", english).putExtra("meaning", meaning);
            PendingIntent pi = pending(context, slot, intent);
            AlarmManager alarm = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (alarm != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, when.getTimeInMillis(), pi);
                else alarm.set(AlarmManager.RTC_WAKEUP, when.getTimeInMillis(), pi);
            }
        } catch (Exception ignored) {}
    }

    static int wordIndex(int count, int slot) {
        Calendar c=Calendar.getInstance();
        long day=c.get(Calendar.DAY_OF_YEAR)+(long)(c.get(Calendar.YEAR)-2000)*366L;
        int eligible=Math.min(4,count);
        return (int)((Math.floorMod(day*eligible, count)+slot)%count);
    }

    private static PendingIntent pending(Context c,int slot) {
        return pending(c,slot,new Intent(c,VocabularyReceiver.class).setAction(ACTION).putExtra("slot",slot));
    }
    private static PendingIntent pending(Context c,int slot,Intent i) {
        int flags=PendingIntent.FLAG_UPDATE_CURRENT;
        if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.M) flags|=PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(c,100+slot,i,flags);
    }
}
