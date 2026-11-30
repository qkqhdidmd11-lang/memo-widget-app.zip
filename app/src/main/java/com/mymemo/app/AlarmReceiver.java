package com.mymemo.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

public class AlarmReceiver extends BroadcastReceiver {
    static Notification.Builder nb(Context c) {
        if (Build.VERSION.SDK_INT >= 26) return new Notification.Builder(c, "alarm");
        return new Notification.Builder(c).setPriority(Notification.PRIORITY_HIGH).setDefaults(Notification.DEFAULT_ALL);
    }

    @Override
    public void onReceive(Context c, Intent in) {
        String id = in.getStringExtra("id"), title = in.getStringExtra("title");
        if (id == null) return;
        c.getSharedPreferences("al", 0).edit().remove(id).apply();
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26)
            nm.createNotificationChannel(new NotificationChannel("alarm", "알림", NotificationManager.IMPORTANCE_HIGH));
        int icon = android.R.drawable.ic_popup_reminder;
        // 잠금화면에서는 내용을 숨기고 일반 문구만 보여줌
        Notification pub = nb(c).setSmallIcon(icon).setContentTitle("나만의 비밀").setContentText("알림이 있어요").build();
        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        Notification n = nb(c).setSmallIcon(icon).setContentTitle("🔔 알림")
            .setContentText(title == null || title.isEmpty() ? "알림" : title)
            .setAutoCancel(true).setContentIntent(open)
            .setVisibility(Notification.VISIBILITY_PRIVATE).setPublicVersion(pub).build();
        nm.notify(id.hashCode(), n);
    }
}
