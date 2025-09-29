package com.webview.myapplication;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Helper class for testing FCM functionality
 */
public class FCMTestHelper {
    
    private static final String TAG = "FCMTestHelper";
    private static final String FCM_SEND_URL = "https://fcm.googleapis.com/fcm/send";
    
    private Context context;
    private OkHttpClient httpClient;
    
    public FCMTestHelper(Context context) {
        this.context = context;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
    }
    
    /**
     * Send a test notification to the app
     * Note: This requires a server key from Firebase Console
     * This is just for demonstration - in production, notifications should be sent from your server
     */
    public void sendTestNotification(String token, String serverKey) {
        try {
            JSONObject notification = new JSONObject();
            notification.put("title", "Test Notification");
            notification.put("body", "This is a test notification from your WebView app!");
            notification.put("icon", "ic_launcher");
            notification.put("sound", "default");
            
            JSONObject data = new JSONObject();
            data.put("title", "Test Data");
            data.put("body", "This is test data payload");
            data.put("url", "https://github.com/bishwassagar");
            
            JSONObject message = new JSONObject();
            message.put("to", token);
            message.put("notification", notification);
            message.put("data", data);
            message.put("priority", "high");
            
            RequestBody body = RequestBody.create(
                    message.toString(),
                    MediaType.parse("application/json; charset=utf-8")
            );
            
            Request request = new Request.Builder()
                    .url(FCM_SEND_URL)
                    .post(body)
                    .addHeader("Authorization", "key=" + serverKey)
                    .addHeader("Content-Type", "application/json")
                    .build();
            
            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "Failed to send test notification", e);
                    if (context instanceof MainActivity) {
                        ((MainActivity) context).runOnUiThread(() -> 
                            Toast.makeText(context, "Failed to send test notification", Toast.LENGTH_SHORT).show()
                        );
                    }
                }
                
                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "Test notification sent successfully");
                        if (context instanceof MainActivity) {
                            ((MainActivity) context).runOnUiThread(() -> 
                                Toast.makeText(context, "Test notification sent!", Toast.LENGTH_SHORT).show()
                            );
                        }
                    } else {
                        Log.e(TAG, "Failed to send test notification: " + response.code());
                        if (context instanceof MainActivity) {
                            ((MainActivity) context).runOnUiThread(() -> 
                                Toast.makeText(context, "Failed to send test notification", Toast.LENGTH_SHORT).show()
                            );
                        }
                    }
                    response.close();
                }
            });
            
        } catch (JSONException e) {
            Log.e(TAG, "Error creating test notification JSON", e);
        }
    }
    
    /**
     * Log current FCM status for debugging
     */
    public static void logFCMStatus(Context context) {
        FCMService fcmService = new FCMService(context);
        String token = fcmService.getStoredFCMToken();
        boolean isRegistered = fcmService.isTokenRegistered();
        
        Log.d(TAG, "=== FCM Status ===");
        Log.d(TAG, "Token: " + (token != null ? token.substring(0, 20) + "..." : "null"));
        Log.d(TAG, "Registered with server: " + isRegistered);
        Log.d(TAG, "==================");
        
        if (context instanceof MainActivity) {
            ((MainActivity) context).runOnUiThread(() -> {
                String message = "FCM Status - Token: " + 
                    (token != null ? "Available" : "Not available") + 
                    ", Registered: " + isRegistered;
                Toast.makeText(context, message, Toast.LENGTH_LONG).show();
            });
        }
    }
    
    /**
     * Test notification display locally (without sending through FCM)
     */
    public static void testLocalNotification(Context context) {
        NotificationHelper notificationHelper = new NotificationHelper(context);
        notificationHelper.showNotification(
            "Local Test Notification",
            "This is a local test notification to verify the notification system is working properly.",
            "https://github.com/bishwassagar"
        );
        
        Log.d(TAG, "Local test notification displayed");
    }
}