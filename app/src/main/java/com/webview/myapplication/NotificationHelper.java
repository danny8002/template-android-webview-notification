package com.webview.myapplication;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationHelper {

    private static final String CHANNEL_ID = "fcm_default_channel";
    private static final String CHANNEL_NAME = "FCM Notifications";
    private static final String CHANNEL_DESCRIPTION = "Channel for Firebase Cloud Messaging notifications";
    
    private Context context;
    private NotificationManager notificationManager;

    public NotificationHelper(Context context) {
        this.context = context;
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannel();
    }

    /**
     * Create notification channel for Android Oreo and above.
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            channel.setDescription(CHANNEL_DESCRIPTION);
            channel.enableLights(true);
            channel.enableVibration(true);
            
            notificationManager.createNotificationChannel(channel);
        }
    }

    /**
     * Display a notification with title and body.
     *
     * @param title The notification title
     * @param body The notification body
     */
    public void showNotification(String title, String body) {
        showNotification(title, body, null);
    }

    /**
     * Display a notification with title, body, and optional URL.
     *
     * @param title The notification title
     * @param body The notification body
     * @param url Optional URL to open when notification is clicked
     */
    public void showNotification(String title, String body, String url) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        
        if (url != null && !url.isEmpty()) {
            intent.putExtra("notification_url", url);
        }

        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 
                0, 
                intent, 
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Uri defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);

        NotificationCompat.Builder notificationBuilder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title != null ? title : "WebView App")
                .setContentText(body)
                .setAutoCancel(true)
                .setSound(defaultSoundUri)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body));

        notificationManager.notify(
                (int) System.currentTimeMillis(), 
                notificationBuilder.build()
        );
    }

    /**
     * Check if notifications are enabled for the app.
     *
     * @return true if notifications are enabled, false otherwise
     */
    public boolean areNotificationsEnabled() {
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    /**
     * Get the notification channel ID.
     *
     * @return The channel ID
     */
    public static String getChannelId() {
        return CHANNEL_ID;
    }
}