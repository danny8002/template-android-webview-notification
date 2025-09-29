package com.webview.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class FCMService {
    
    private static final String TAG = "FCMService";
    private static final String FCM_PREFS = "FCMToken";
    private static final String SERVER_URL = "https://xxxx/api/user/registerNotification";
    
    private Context context;
    private OkHttpClient httpClient;
    
    public FCMService(Context context) {
        this.context = context;
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();
    }
    
    /**
     * Initialize FCM and get the registration token
     */
    public void initializeFCM(String userId) {
        FirebaseMessaging.getInstance().getToken()
                .addOnCompleteListener(new OnCompleteListener<String>() {
                    @Override
                    public void onComplete(@NonNull Task<String> task) {
                        if (!task.isSuccessful()) {
                            Log.w(TAG, "Fetching FCM registration token failed", task.getException());
                            return;
                        }

                        // Get new FCM registration token
                        String token = task.getResult();
                        Log.d(TAG, "FCM Registration Token: " + token);

                        // Store token locally
                        storeFCMToken(token);
                        
                        // Send token to server
                        registerTokenWithServer(userId, token);
                    }
                });

        // Subscribe to a general topic for broadcast messages
        subscribeToTopic("general");
    }
    
    /**
     * Subscribe to a topic for receiving broadcast messages
     */
    public void subscribeToTopic(String topic) {
        FirebaseMessaging.getInstance().subscribeToTopic(topic)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        String msg = "Subscribed to " + topic + " topic";
                        if (!task.isSuccessful()) {
                            msg = "Failed to subscribe to " + topic + " topic";
                            Log.w(TAG, msg, task.getException());
                        } else {
                            Log.d(TAG, msg);
                        }
                    }
                });
    }
    
    /**
     * Unsubscribe from a topic
     */
    public void unsubscribeFromTopic(String topic) {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        String msg = "Unsubscribed from " + topic + " topic";
                        if (!task.isSuccessful()) {
                            msg = "Failed to unsubscribe from " + topic + " topic";
                            Log.w(TAG, msg, task.getException());
                        } else {
                            Log.d(TAG, msg);
                        }
                    }
                });
    }
    
    /**
     * Store FCM token locally
     */
    private void storeFCMToken(String token) {
        SharedPreferences prefs = context.getSharedPreferences(FCM_PREFS, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("token", token);
        editor.putLong("timestamp", System.currentTimeMillis());
        editor.apply();
        
        Log.d(TAG, "FCM Token stored locally");
    }
    
    /**
     * Get stored FCM token
     */
    public String getStoredFCMToken() {
        SharedPreferences prefs = context.getSharedPreferences(FCM_PREFS, Context.MODE_PRIVATE);
        return prefs.getString("token", null);
    }
    
    /**
     * Register FCM token with server
     */
    private void registerTokenWithServer(String userId, String token) {
        try {
            // Get device location and language
            String location = getDeviceLocation();
            String language = getDeviceLanguage();
            
            // Create JSON payload
            JSONObject payload = new JSONObject();
            payload.put("Location", location);
            payload.put("Language", language);
            payload.put("PnsHandle", token);
            
            JSONObject requestBody = new JSONObject();
            requestBody.put("UserId", userId);
            requestBody.put("Payload", payload);
            
            // Create HTTP request
            RequestBody body = RequestBody.create(
                    requestBody.toString(),
                    MediaType.parse("application/json; charset=utf-8")
            );
            
            Request request = new Request.Builder()
                    .url(SERVER_URL)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .build();
            
            // Execute request asynchronously
            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(@NonNull Call call, @NonNull IOException e) {
                    Log.e(TAG, "Failed to register FCM token with server", e);
                    
                    // Show error message on main thread
                    if (context instanceof MainActivity) {
                        ((MainActivity) context).runOnUiThread(() -> 
                            Toast.makeText(context, "Failed to register for push notifications", Toast.LENGTH_SHORT).show()
                        );
                    }
                }
                
                @Override
                public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "FCM token successfully registered with server");
                        
                        // Store registration success
                        SharedPreferences prefs = context.getSharedPreferences(FCM_PREFS, Context.MODE_PRIVATE);
                        prefs.edit().putBoolean("registered", true).apply();
                        
                        // Show success message on main thread
                        if (context instanceof MainActivity) {
                            ((MainActivity) context).runOnUiThread(() -> 
                                Toast.makeText(context, "Push notifications enabled", Toast.LENGTH_SHORT).show()
                            );
                        }
                    } else {
                        Log.e(TAG, "Server returned error: " + response.code() + " - " + response.message());
                        
                        // Show error message on main thread
                        if (context instanceof MainActivity) {
                            ((MainActivity) context).runOnUiThread(() -> 
                                Toast.makeText(context, "Failed to register for push notifications", Toast.LENGTH_SHORT).show()
                            );
                        }
                    }
                    response.close();
                }
            });
            
        } catch (JSONException e) {
            Log.e(TAG, "Error creating JSON payload", e);
        }
    }
    
    /**
     * Get device location (using the constant from MainActivity for now)
     */
    private String getDeviceLocation() {
        // For now, return the location constant from MainActivity
        // In a real implementation, you might want to get the actual device location
        return "Beijing,China";
    }
    
    /**
     * Get device language
     */
    private String getDeviceLanguage() {
        return Locale.getDefault().getLanguage();
    }
    
    /**
     * Check if token is registered with server
     */
    public boolean isTokenRegistered() {
        SharedPreferences prefs = context.getSharedPreferences(FCM_PREFS, Context.MODE_PRIVATE);
        return prefs.getBoolean("registered", false);
    }
    
    /**
     * Force refresh FCM token
     */
    public void refreshToken(String userId) {
        FirebaseMessaging.getInstance().deleteToken()
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Log.d(TAG, "FCM token deleted successfully");
                            // Get new token
                            initializeFCM(userId);
                        } else {
                            Log.e(TAG, "Failed to delete FCM token", task.getException());
                        }
                    }
                });
    }
}