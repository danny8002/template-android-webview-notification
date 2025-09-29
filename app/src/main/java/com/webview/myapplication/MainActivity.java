package com.webview.myapplication;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.DownloadManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.ConnectivityManager.NetworkCallback;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.webkit.CookieManager;
import android.webkit.URLUtil;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.UUID;

public class MainActivity extends Activity {
    private static final String WEB_URL = "https://www.google.com";
    private static final String OFFLINE_URL = "file:///android_asset/offline.html";
    private static final String LOCATION = "Beijing,China";
    private static final String PREFS_NAME = "WebViewAppPrefs";
    private static final String USER_ID_KEY = "user_id";
    private static final String TAG = "MainActivity";
    
    private WebView mWebView;
    private NetworkCallback networkCallback;
    private String userId;
    private NotificationHelper notificationHelper;
    private FCMService fcmService;
    private static final int NOTIFICATION_PERMISSION_CODE = 1001;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize user ID
        initializeUserId();

        // Initialize notification helper
        notificationHelper = new NotificationHelper(this);

        // Initialize FCM service
        fcmService = new FCMService(this);

        // Request notification permission for Android 13+
        requestNotificationPermission();

        // Initialize Firebase and get FCM token
        fcmService.initializeFCM(userId);

        mWebView = findViewById(R.id.activity_main_webview);
        WebSettings webSettings = mWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        mWebView.setWebViewClient(new HelloWebViewClient());

        mWebView.setDownloadListener((url, userAgent, contentDisposition, mimetype, contentLength) -> {
            DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
            request.setMimeType(mimetype);
            request.addRequestHeader("cookie", CookieManager.getInstance().getCookie(url));
            request.addRequestHeader("User-Agent", userAgent);
            request.setDescription("Downloading file...");
            request.setTitle(URLUtil.guessFileName(url, contentDisposition, mimetype));
            request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(url, contentDisposition, mimetype));
            DownloadManager dm = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
            dm.enqueue(request);
            Toast.makeText(getApplicationContext(), "Downloading File", Toast.LENGTH_LONG).show();
        });

        String urlWithParams = WEB_URL + "?user=" + userId + "&location=" + LOCATION;

        if (isNetworkAvailable()) {
            mWebView.loadUrl(urlWithParams);
        } else {
            mWebView.loadUrl(OFFLINE_URL);
        }

        networkCallback = new NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                runOnUiThread(() -> {
                    if (!mWebView.getUrl().startsWith("file:///android_asset")) {
                        mWebView.loadUrl(urlWithParams);
                    }
                });
            }
            @Override
            public void onLost(Network network) {
                runOnUiThread(() -> {
                    if (mWebView.getUrl() != null) {
                        mWebView.loadUrl(OFFLINE_URL);
                    }
                });
            }
        };
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        connectivityManager.registerDefaultNetworkCallback(networkCallback);

        // Handle notification intent if app was opened from notification
        handleNotificationIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleNotificationIntent(intent);
    }

    private void handleNotificationIntent(Intent intent) {
        if (intent != null && intent.getExtras() != null) {
            String notificationUrl = intent.getStringExtra("notification_url");
            String url = intent.getStringExtra("url");
            
            if (notificationUrl != null && !notificationUrl.isEmpty()) {
                Log.d(TAG, "Loading URL from notification: " + notificationUrl);
                mWebView.loadUrl(notificationUrl);
            } else if (url != null && !url.isEmpty()) {
                Log.d(TAG, "Loading URL from FCM data: " + url);
                mWebView.loadUrl(url);
            }
        }
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    NOTIFICATION_PERMISSION_CODE);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (requestCode == NOTIFICATION_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d(TAG, "Notification permission granted");
                Toast.makeText(this, "Notification permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Log.d(TAG, "Notification permission denied");
                Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Get the FCM service instance
     */
    public FCMService getFCMService() {
        return fcmService;
    }

    /**
     * Refresh FCM token - useful for testing or when user logs out/in
     */
    public void refreshFCMToken() {
        if (fcmService != null) {
            fcmService.refreshToken(userId);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Add menu items for testing FCM functionality
        menu.add(0, 1, 0, "Test Local Notification");
        menu.add(0, 2, 0, "Check FCM Status");
        menu.add(0, 3, 0, "Refresh FCM Token");
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        switch (item.getItemId()) {
            case 1:
                // Test local notification
                FCMTestHelper.testLocalNotification(this);
                return true;
            case 2:
                // Check FCM status
                FCMTestHelper.logFCMStatus(this);
                return true;
            case 3:
                // Refresh FCM token
                refreshFCMToken();
                Toast.makeText(this, "Refreshing FCM token...", Toast.LENGTH_SHORT).show();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        Network nw = connectivityManager.getActiveNetwork();
        if (nw == null) return false;
        NetworkCapabilities actNw = connectivityManager.getNetworkCapabilities(nw);
        return actNw != null && (actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) || actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) || actNw.hasTransport(NetworkCapabilities.TRANSPORT_VPN));
    }

    private static class HelloWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            view.loadUrl(request.getUrl().toString());
            return true;
        }
    }

    @Override
    public void onBackPressed() {
        if (mWebView.canGoBack()) {
            mWebView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    private void initializeUserId() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        userId = prefs.getString(USER_ID_KEY, null);
        
        if (userId == null) {
            // Generate new user ID - uppercase without dashes
            userId = UUID.randomUUID().toString().replace("-", "").toUpperCase();
            
            // Save to SharedPreferences
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(USER_ID_KEY, userId);
            editor.apply();
            
            Log.d(TAG, "Generated new user ID: " + userId);
            Toast.makeText(this, "Welcome! New user ID generated.", Toast.LENGTH_SHORT).show();
        } else {
            Log.d(TAG, "Using existing user ID: " + userId);
            Toast.makeText(this, "Welcome back! User ID: " + userId.substring(0, 8) + "...", Toast.LENGTH_SHORT).show();
        }
    }
    
    public String getUserId() {
        return userId;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (networkCallback != null) {
            ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            connectivityManager.unregisterNetworkCallback(networkCallback);
        }
    }
}
