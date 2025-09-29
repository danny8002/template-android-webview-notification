# Android WebView App with Firebase Push Notifications Template

A ready-to-use Android WebView application template with integrated Firebase Cloud Messaging (FCM) for push notifications. Perfect for rapid prototyping of web-based mobile applications.

## 🚀 Quick Start

This template allows you to quickly create an Android app that displays a website with push notification capabilities. The app automatically handles FCM token registration with your backend server.

## 📋 Prerequisites

- Android Studio Arctic Fox (2020.3.1) or later
- Android SDK (API 30+)
- Firebase project with Cloud Messaging enabled
- Backend server with notification registration endpoint

## ⚡ Essential Configuration (Required Changes)

### 1. Firebase Configuration - `app/google-services.json`

**⚠️ CRITICAL:** Replace the existing [`google-services.json`](app/google-services.json) with your Firebase project's configuration file.

```bash
# Download from Firebase Console:
# 1. Go to Firebase Console (https://console.firebase.google.com)
# 2. Select your project
# 3. Go to Project Settings > General
# 4. Download google-services.json for Android
# 5. Replace app/google-services.json with your file
```

Current placeholder values that need replacement:
```json
{
  "project_info": {
    "project_number": "976928802041",           // ← Your project number
    "project_id": "weather-chat-app-383ff",     // ← Your project ID
    "storage_bucket": "weather-chat-app-383ff.firebasestorage.app"
  },
  "client": [
    {
      "client_info": {
        "mobilesdk_app_id": "1:976928802041:android:a106e546c0c5bc4635ce28", // ← Your app ID
        "android_client_info": {
          "package_name": "com.webview.myapplication"  // ← Update if needed
        }
      }
    }
  ]
}
```

### 2. Server URL Configuration - `FCMService.java`

**⚠️ CRITICAL:** Update the [`SERVER_URL`](app/src/main/java/com/webview/myapplication/FCMService.java:33) in FCMService.java:

```java
// Line 33 in FCMService.java
private static final String SERVER_URL = "https://xxxx/api/user/registerNotification";
//                                              ↑
//                                    Replace with your actual endpoint
```

**Example:**
```java
private static final String SERVER_URL = "https://your-api.com/api/user/registerNotification";
```

## 🔧 Optional Customizations

### 3. WebView URL Configuration

Update the website URL in [`MainActivity.java`](app/src/main/java/com/webview/myapplication/MainActivity.java:35):

```java
// Line 35 in MainActivity.java
private static final String WEB_URL = "https://www.google.com";  // ← Your website
```

### 4. App Package Name (if needed)

If changing the package name, update:
- [`build.gradle`](app/build.gradle:10) → `applicationId`
- [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml:3) → `package`
- Rename Java package directories accordingly

### 5. Location Parameter

Update default location in [`MainActivity.java`](app/src/main/java/com/webview/myapplication/MainActivity.java:37):

```java
private static final String LOCATION = "Beijing,China";  // ← Your default location
```

## 🏗️ Project Structure

```
app/
├── src/main/
│   ├── java/com/webview/myapplication/
│   │   ├── MainActivity.java              # Main WebView activity
│   │   ├── FCMService.java               # FCM token management ⚠️
│   │   ├── MyFirebaseMessagingService.java # FCM message receiver
│   │   ├── NotificationHelper.java        # Notification utilities
│   │   └── FCMTestHelper.java            # Testing utilities
│   ├── res/
│   │   ├── layout/activity_main.xml      # Main layout
│   │   └── values/strings.xml            # App strings
│   └── AndroidManifest.xml               # App permissions & components
├── google-services.json                  # Firebase config ⚠️
└── build.gradle                         # Dependencies
```

## 📱 Features

### Core Functionality
- **WebView Integration**: Full-featured web browser with JavaScript support
- **Push Notifications**: Firebase Cloud Messaging with custom handling
- **Offline Support**: Displays offline page when network is unavailable
- **Download Manager**: Built-in file download support
- **Auto User ID**: Generates unique user identifier for tracking

### FCM Features
- **Token Management**: Automatic FCM token generation and renewal
- **Server Registration**: Auto-registers tokens with your backend
- **Topic Subscriptions**: Support for topic-based messaging
- **Notification Handling**: Custom notification display and URL handling
- **Testing Tools**: Built-in menu for FCM testing and debugging

## 🔔 Server Integration

### Expected API Endpoint

Your server should implement the following endpoint to receive FCM token registrations:

```
POST /api/user/registerNotification
Content-Type: application/json

{
    "UserId": "GENERATED_USER_UUID",
    "Payload": {
        "Location": "Beijing,China",
        "Language": "en",
        "PnsHandle": "FCM_TOKEN_HERE"
    }
}
```

### Sending Notifications

Use Firebase Admin SDK or REST API to send notifications:

```bash
curl -X POST https://fcm.googleapis.com/fcm/send \
  -H "Authorization: key=YOUR_SERVER_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "to": "FCM_TOKEN",
    "notification": {
      "title": "Your Title",
      "body": "Your message"
    },
    "data": {
      "url": "https://your-website.com/specific-page"
    }
  }'
```

## 🛠️ Build & Run

1. **Clone and configure:**
   ```bash
   git clone <repository-url>
   cd Android-Webview-App
   ```

2. **Replace configuration files:**
   - Add your `google-services.json`
   - Update `SERVER_URL` in `FCMService.java`

3. **Build and run:**
   ```bash
   ./gradlew assembleDebug
   # or open in Android Studio and run
   ```

## 🧪 Testing

### Built-in Test Menu
The app includes a test menu accessible via the options menu:
- **Test Local Notification**: Verify notification display
- **Check FCM Status**: View current token and registration status
- **Refresh FCM Token**: Force token refresh

### Debug Information
Monitor these logcat tags:
```
MainActivity: App lifecycle and user interactions
FCMService: Token generation and server communication
MyFirebaseMsgService: Incoming message processing
NotificationHelper: Notification display
```

## 📝 Dependencies

### Core Dependencies
```gradle
// Firebase
implementation platform('com.google.firebase:firebase-bom:32.7.0')
implementation 'com.google.firebase:firebase-messaging'
implementation 'com.google.firebase:firebase-analytics'

// HTTP Client
implementation 'com.squareup.okhttp3:okhttp:4.12.0'

// Android Support
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.11.0'
```

### Required Permissions
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="com.google.android.c2dm.permission.RECEIVE" />
```

## 🔍 Troubleshooting

### Common Issues

**FCM Token Not Generated:**
- Verify `google-services.json` is correct and placed in `app/` directory
- Check internet connection
- Ensure Firebase project has Cloud Messaging enabled

**Notifications Not Received:**
- Check notification permissions (Android 13+)
- Verify FCM service is properly registered in `AndroidManifest.xml`
- Test with Firebase Console first

**Server Registration Failed:**
- Verify `SERVER_URL` is accessible
- Check network permissions
- Monitor logcat for HTTP error codes

### Debug Commands
```bash
# View app logs
adb logcat -s MainActivity FCMService MyFirebaseMsgService

# Check notification channels
adb shell cmd notification list_channels com.webview.myapplication

# Clear app data for fresh start
adb shell pm clear com.webview.myapplication
```

## 📚 Additional Documentation

- [FCM_IMPLEMENTATION.md](FCM_IMPLEMENTATION.md) - Detailed FCM implementation guide
- [Firebase Documentation](https://firebase.google.com/docs/cloud-messaging)
- [Android WebView Guide](https://developer.android.com/guide/webapps/webview)

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch
3. Make your changes
4. Update documentation if needed
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## ⚠️ Important Notes

- **Security**: Never commit your actual `google-services.json` to version control
- **Testing**: Always test push notifications on physical devices
- **Permissions**: The app requests notification permissions on Android 13+
- **Network**: Ensure your server endpoint supports HTTPS
- **Tokens**: FCM tokens can change, so implement proper refresh logic

---

**Ready to prototype?** Just update the two critical configuration items above and you're ready to build!