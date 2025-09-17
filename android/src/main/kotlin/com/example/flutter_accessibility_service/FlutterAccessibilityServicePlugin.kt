package com.example.flutter_accessibility_service

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.annotation.NonNull
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.plugin.common.EventChannel
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result
import java.util.Locale

class FlutterAccessibilityServicePlugin : FlutterPlugin, MethodCallHandler {
    private lateinit var context: Context
    private lateinit var methodChannel: MethodChannel
    private lateinit var eventChannel: EventChannel
    private var textToSpeech: TextToSpeech? = null
    private var isTtsInitialized = false

    override fun onAttachedToEngine(@NonNull flutterPluginBinding: FlutterPlugin.FlutterPluginBinding) {
        context = flutterPluginBinding.applicationContext
        methodChannel = MethodChannel(flutterPluginBinding.binaryMessenger, "flutter_accessibility_service/methods")
        methodChannel.setMethodCallHandler(this)

        eventChannel = EventChannel(flutterPluginBinding.binaryMessenger, "flutter_accessibility_service/events")
        eventChannel.setStreamHandler(object : EventChannel.StreamHandler {
            override fun onListen(arguments: Any?, events: EventChannel.EventSink?) {
                CustomAccessibilityService.eventSink = events
            }

            override fun onCancel(arguments: Any?) {
                CustomAccessibilityService.eventSink = null
            }
        })

        initializeTextToSpeech()
    }

    override fun onMethodCall(@NonNull call: MethodCall, @NonNull result: Result) {
        when (call.method) {
            "isAccessibilityPermissionEnabled" -> {
                result.success(isAccessibilityServiceEnabled())
            }
            "requestAccessibilityPermission" -> {
                openAccessibilitySettings()
                result.success(null)
            }
            "openAccessibilitySettings" -> {
                openAccessibilitySettings()
                result.success(null)
            }
            "getScreenText" -> {
                result.success(CustomAccessibilityService.getLastScreenText())
            }
            "isTalkBackEnabled" -> {
                result.success(isTalkBackEnabled())
            }
            "isScreenReaderEnabled" -> {
                result.success(isScreenReaderEnabled())
            }
            "speak" -> {
                val arguments = call.arguments as Map<*, *>
                val text = arguments["text"] as String
                val queueMode = arguments["queueMode"] as Int
                speak(text, queueMode)
                result.success(null)
            }
            "stopSpeaking" -> {
                stopSpeaking()
                result.success(null)
            }
            "vibrate" -> {
                val arguments = call.arguments as Map<*, *>
                val duration = arguments["duration"] as Int
                vibrate(duration)
                result.success(null)
            }
            "performGlobalAction" -> {
                val action = call.arguments as Int
                result.success(CustomAccessibilityService.performGlobalAction(action))
            }
            "getAccessibilityNodeInfo" -> {
                result.success(CustomAccessibilityService.getAccessibilityNodeInfo())
            }
            else -> {
                result.notImplemented()
            }
        }
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        return enabledServices?.contains(context.packageName) == true
    }

    private fun isTalkBackEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        )
        return enabledServices?.contains("com.google.android.marvin.talkback") == true ||
                enabledServices?.contains("com.android.talkback") == true
    }

    private fun isScreenReaderEnabled(): Boolean {
        return isAccessibilityServiceEnabled() || isTalkBackEnabled()
    }

    private fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    private fun initializeTextToSpeech() {
        textToSpeech = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isTtsInitialized = true
                val result = textToSpeech?.setLanguage(Locale.getDefault())
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    // Language not supported, handle error if needed
                }
            }
        }
    }

    private fun speak(text: String, queueMode: Int) {
        if (isTtsInitialized) {
            textToSpeech?.speak(text, queueMode, null, "utteranceId")
        }
    }

    private fun stopSpeaking() {
        if (isTtsInitialized) {
            textToSpeech?.stop()
        }
    }

    private fun vibrate(duration: Int) {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(duration.toLong(), VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(duration.toLong())
        }
    }

    override fun onDetachedFromEngine(@NonNull binding: FlutterPlugin.FlutterPluginBinding) {
        methodChannel.setMethodCallHandler(null)
        textToSpeech?.shutdown()
    }
}