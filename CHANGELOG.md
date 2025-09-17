# Flutter Accessibility Service - Initial Release (1.0.0)

## Initial Release Description

The initial release (0.0.1) of Flutter Accessibility Service provides a comprehensive set of accessibility features for Android devices. This release focuses on delivering core accessibility functionality with a stable API surface.

### Features Included in v0.0.1:

1. **Permission Management**
   - Check if accessibility service permission is enabled
   - Request accessibility permissions
   - Open accessibility settings

2. **Screen Content Access**
   - Retrieve text content from the current screen
   - Stream real-time screen text changes
   - Get detailed accessibility node information

3. **Screen Reader Detection**
   - Detect if TalkBack is enabled
   - Check if any screen reader is active

4. **Text-to-Speech**
   - Speak text using device's TTS engine
   - Stop ongoing speech
   - Control speech queue mode

5. **Haptic Feedback**
   - Trigger device vibration with customizable duration

6. **Global Actions** (Android-specific)
   - Perform system actions (back, home, recents, notifications, etc.)
   - Constants for all standard global actions

### Platform Support:
- ✅ Android (full feature support)
- ⏳ iOS (limited support - planned for future releases)

### Usage Example:
```dart
// Check permission status
bool isEnabled = await FlutterAccessibilityService.isAccessibilityPermissionEnabled();

// Get screen text
String screenText = await FlutterAccessibilityService.getScreenText();

// Speak text
await FlutterAccessibilityService.speak('Hello World');

// Listen for screen changes
StreamSubscription<String> subscription = 
    FlutterAccessibilityService.onScreenTextChanged.listen((text) {
  print('Screen updated: $text');
});
```

### Android Setup Required:
Add to your AndroidManifest.xml:
```xml
<uses-permission android:name="android.permission.VIBRATE" />
<service
    android:name="com.example.flutter_accessibility_service.CustomAccessibilityService"
    android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE"
    android:label="Flutter Accessibility Service"
    android:exported="true">
    <intent-filter>
        <action android:name="android.accessibilityservice.AccessibilityService" />
    </intent-filter>
    <meta-data
        android:name="android.accessibilityservice"
        android:resource="@xml/accessibility_service_config" />
</service>
```

This initial release provides a solid foundation for accessibility features in Flutter apps, with future updates planned to expand iOS support and add additional functionality.