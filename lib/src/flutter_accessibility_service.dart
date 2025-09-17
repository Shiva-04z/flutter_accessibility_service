import 'dart:async';
import 'package:flutter/services.dart';

/// A comprehensive Flutter plugin for accessibility services.
///
/// This plugin provides methods to interact with device accessibility features,
/// including screen reading, permission management, and accessibility events.
class FlutterAccessibilityService {
  static const MethodChannel _methodChannel = MethodChannel(
    'flutter_accessibility_service/methods',
  );

  static const EventChannel _eventChannel = EventChannel(
    'flutter_accessibility_service/events',
  );

  /// Checks if the accessibility service permission is enabled
  ///
  /// Returns `true` if the accessibility service is enabled, `false` otherwise.
  static Future<bool> isAccessibilityPermissionEnabled() async {
    return await _methodChannel.invokeMethod('isAccessibilityPermissionEnabled');
  }

  /// Requests accessibility service permission by opening settings
  static Future<void> requestAccessibilityPermission() async {
    await _methodChannel.invokeMethod('requestAccessibilityPermission');
  }

  /// Opens accessibility settings screen
  static Future<void> openAccessibilitySettings() async {
    await _methodChannel.invokeMethod('openAccessibilitySettings');
  }

  /// Retrieves text content from the current screen
  ///
  /// Returns a String containing the text content of the current screen.
  static Future<String> getScreenText() async {
    return await _methodChannel.invokeMethod('getScreenText');
  }

  /// Checks if TalkBack screen reader is enabled
  ///
  /// Returns `true` if TalkBack is enabled, `false` otherwise.
  static Future<bool> isTalkBackEnabled() async {
    return await _methodChannel.invokeMethod('isTalkBackEnabled');
  }

  /// Checks if any screen reader is enabled
  ///
  /// Returns `true` if any screen reader is enabled, `false` otherwise.
  static Future<bool> isScreenReaderEnabled() async {
    return await _methodChannel.invokeMethod('isScreenReaderEnabled');
  }

  /// Speaks the provided text using the device's text-to-speech engine
  ///
  /// [text]: The text to speak
  /// [queueMode]: The queue mode for the speech (0 = flush, 1 = add to queue)
  static Future<void> speak(String text, {int queueMode = 0}) async {
    await _methodChannel.invokeMethod('speak', {
      'text': text,
      'queueMode': queueMode,
    });
  }

  /// Stops any ongoing speech
  static Future<void> stopSpeaking() async {
    await _methodChannel.invokeMethod('stopSpeaking');
  }

  /// Triggers device vibration
  ///
  /// [duration]: Vibration duration in milliseconds
  static Future<void> vibrate({int duration = 200}) async {
    await _methodChannel.invokeMethod('vibrate', {
      'duration': duration,
    });
  }

  /// Performs a global accessibility action
  ///
  /// [action]: The action to perform (use constants from this class)
  /// Returns `true` if the action was successful, `false` otherwise.
  static Future<bool> performGlobalAction(int action) async {
    return await _methodChannel.invokeMethod('performGlobalAction', action);
  }

  /// Retrieves accessibility node information from the current screen
  ///
  /// Returns a List of Maps containing node information.
  static Future<List<Map<String, dynamic>>> getAccessibilityNodeInfo() async {
    final result = await _methodChannel.invokeMethod('getAccessibilityNodeInfo');
    return List<Map<String, dynamic>>.from(result);
  }

  /// Stream of screen text changes
  ///
  /// Listens for changes in screen content and emits the new text.
  static Stream<String> get onScreenTextChanged {
    return _eventChannel.receiveBroadcastStream().map((event) => event.toString());
  }

  // Global action constants
  static const int GLOBAL_ACTION_BACK = 1;
  static const int GLOBAL_ACTION_HOME = 2;
  static const int GLOBAL_ACTION_RECENTS = 3;
  static const int GLOBAL_ACTION_NOTIFICATIONS = 4;
  static const int GLOBAL_ACTION_QUICK_SETTINGS = 5;
  static const int GLOBAL_ACTION_POWER_DIALOG = 6;
  static const int GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN = 7;
  static const int GLOBAL_ACTION_LOCK_SCREEN = 8;
  static const int GLOBAL_ACTION_TAKE_SCREENSHOT = 9;
}