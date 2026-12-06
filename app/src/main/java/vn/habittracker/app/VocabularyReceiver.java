package vn.habittracker.app;

import android.Manifest;
import android.app.*;
import android.content.*;
import android.content.pm.PackageManager;
import android.os.Build;

public class VocabularyReceiver extends BroadcastReceiver {
    private static final String CHANNEL="vocabulary_daily";
    @Override public void onReceive(Context context,Intent intent) {
        int slot=intent.getIntExtra("slot",0);
        String word=intent.getStringExtra("word"),meaning=intent.getStringExtra("meaning");
        if(word!=null&&!word.trim().isEmpty()&&meaning!=null&&!meaning.trim().isEmpty()
                &&(Build.VERSION.SDK_INT<33||context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)==PackageManager.PERMISSION_GRANTED)) {
            NotificationManager nm=(NotificationManager)context.getSystemService(Context.NOTIFICATION_SERVICE);
            if(nm!=null) {
                if(Build.VERSION.SDK_INT>=26)nm.createNotificationChannel(new NotificationChannel(CHANNEL,"Từ vựng hằng ngày",NotificationManager.IMPORTANCE_DEFAULT));
                Intent open=new Intent(context,MainActivity.class).putExtra("vocab_word",word).putExtra("vocab_meaning",meaning).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);
                int flags=PendingIntent.FLAG_UPDATE_CURRENT;
                if(Build.VERSION.SDK_INT>=23)flags|=PendingIntent.FLAG_IMMUTABLE;
                PendingIntent content=PendingIntent.getActivity(context,slot,open,flags);
                Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(context,CHANNEL):new Notification.Builder(context);
                nm.notify(100+slot,b.setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Từ vựng tiếng Anh mỗi ngày")
                        .setContentText(word+" — Nghĩa: "+meaning).setContentIntent(content).setAutoCancel(true).build());
            }
        }
        VocabularyScheduler.scheduleFollowingDay(context,slot);
    }
}
