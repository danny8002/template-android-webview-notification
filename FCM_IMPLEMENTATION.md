# Firebase Cloud Messaging (FCM) Implementation Guide

## Overview
This document outlines the Firebase Cloud Messaging implementation for the Android WebView App, including push notification functionality and server integration.

## Features Implemented

### 1. Core FCM Functionality
- ✅ Firebase Cloud Messaging integration
- ✅ FCM token generation and management
- ✅ Push notification reception and display
- ✅ Notification channels for Android 8+ compatibility
- ✅ Server registration with token API

### 2. Architecture
```
MainActivity
├── FCMService (handles FCM logic)
├── NotificationHelper (manages notifications)
├── MyFirebaseMessagingService (receives FCM messages)
└── FCMTestHelper (testing utilities)
```

## Files Added/Modified

### New Files Created:
1. **`app/google-services.json`** - Firebase configuration file
2. **`FCMService.java`** - Main FCM service class
3. **`NotificationHelper.java`** - Notification management utility
4. **`MyFirebaseMessagingService.java`** - FCM message receiver
5. **`FCMTestHelper.java`** - Testing utilities

### Modified Files:
1. **`build.gradle`** (project level) - Added Google services plugin
2. **`app/build.gradle`** - Added Firebase and OkHttp dependencies
3. **`AndroidManifest.xml`** - Added permissions and service declarations
4. **`MainActivity.java`** - Integrated FCM functionality and test menu

## Configuration Details

### Dependencies Added
```gradle
// Firebase dependencies
implementation platform('com.google.firebase:firebase-bom:32.7.0')
implementation 'com.google.firebase:firebase-messaging'
implementation 'com.google.firebase:firebase-analytics'

// HTTP client for server communication
implementation 'com.squareup.okhttp3:okhttp:4.12.0'
```

### Permissions Added
```xml
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="com.google.android.c2dm.permission.RECEIVE" />
```

## Server Integration

### Token Registration Endpoint
```
POST https://xxxx/api/user/registerNotification

Request Body:
{
    "User": "user_uuid_here",
    "Payload": {
        "Location": "Beijing,China",
        "Language": "en",
        "PnsHandle": "fcm_token_here"
    }
}
```

### Automatic Registration Process
1. App starts and initializes FCM service
2. FCM token is generated/retrieved
3. Token is automatically sent to the server with user info
4. Registration status is stored locally
5. User receives confirmation toast message

## Usage Instructions

### For Developers

#### 1. Initialize FCM Service
```java
FCMService fcmService = new FCMService(context);
fcmService.initializeFCM(userId);
```

#### 2. Send Test Notifications
Use the in-app menu:
- "Test Local Notification" - Test notification display
- "Check FCM Status" - View current token and registration status
- "Refresh FCM Token" - Force token refresh

#### 3. Handle Notifications in WebView
```java
// Notifications can include URLs that will be loaded in the WebView
// The app automatically handles notification intents and loads specified URLs
```

### For Server-side Integration

#### 1. Send Notifications via FCM API
```bash
curl -X POST https://fcm.googleapis.com/fcm/send \
  -H "Authorization: key=YOUR_SERVER_KEY" \
  -H "Content-Type: application/json" \
  -d '{
    "to": "FCM_TOKEN_HERE",
    "notification": {
      "title": "Your Title",
      "body": "Your message",
      "icon": "ic_launcher"
    },
    "data": {
      "url": "https://your-website.com"
    }
  }'
```

#### 2. Topic-based Messaging
```java
// Subscribe to topics
fcmService.subscribeToTopic("general");
fcmService.subscribeToTopic("news");

// Unsubscribe
fcmService.unsubscribeFromTopic("general");
```

## Testing Guide

### 1. Local Testing
- Build and run the app
- Check logcat for FCM token generation
- Use in-app menu to test local notifications
- Verify notification channels are created

### 2. End-to-End Testing
- Ensure server endpoint is accessible
- Check server logs for token registration
- Send test notification from Firebase Console
- Verify notification appears and opens correct URL

### 3. Debug Information
```
# Logcat tags to monitor:
- MainActivity: App lifecycle and user interactions
- FCMService: Token generation and server communication
- MyFirebaseMsgService: Incoming message processing
- NotificationHelper: Notification display
- FCMTestHelper: Testing utilities
```

## Troubleshooting

### Common Issues

#### 1. Token Not Generated
- Check internet connection
- Verify google-services.json is correct
- Ensure Firebase project is properly configured

#### 2. Notifications Not Received
- Check notification permissions (Android 13+)
- Verify FCM service is running
- Check notification channels are created

#### 3. Server Registration Failed
- Check server endpoint availability
- Verify JSON payload format
- Check OkHttp network permissions

#### 4. App Crashes on Notification
- Verify all dependencies are included
- Check AndroidManifest.xml service declarations
- Ensure proper exception handling

### Debug Commands
```bash
# Check if Google Play Services is available
adb shell pm list packages | grep google

# View notification settings
adb shell cmd notification list_channels com.webview.myapplication

# Clear app data for fresh start
adb shell pm clear com.webview.myapplication
```

## Security Considerations

1. **Server Key Protection**: Never expose Firebase server key in client code
2. **Token Security**: FCM tokens should be treated as sensitive data
3. **Network Security**: Use HTTPS for all server communications
4. **Permissions**: Request only necessary permissions

## Future Enhancements

### Planned Features
- [ ] Rich push notifications with images
- [ ] Notification categories and priority levels
- [ ] Analytics integration for notification engagement
- [ ] User preference management for notification types
- [ ] Deep linking improvements

### Optional Improvements
- [ ] Background sync for offline notifications
- [ ] Notification scheduling
- [ ] Custom notification sounds
- [ ] Notification templates

## Support

For issues and questions:
1. Check logcat output for error messages
2. Verify all configuration steps are completed
3. Test with Firebase Console first
4. Check server endpoint functionality

## Version History

- **v1.0**: Initial FCM implementation with basic push notifications
- **v1.1**: Added server integration and token registration
- **v1.2**: Added testing utilities and debug menu