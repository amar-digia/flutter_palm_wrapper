package com.example.flutter_palm_wrapper

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.*
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import io.flutter.embedding.engine.plugins.FlutterPlugin
import io.flutter.embedding.engine.plugins.activity.ActivityAware
import io.flutter.embedding.engine.plugins.activity.ActivityPluginBinding
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel
import io.flutter.plugin.common.MethodChannel.MethodCallHandler
import io.flutter.plugin.common.MethodChannel.Result

class FlutterPalmWrapperPlugin : FlutterPlugin, MethodCallHandler, ActivityAware {

    private lateinit var channel: MethodChannel
    private var activity: Activity? = null
    private var context: Context? = null

    override fun onAttachedToEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        context = binding.applicationContext
        channel = MethodChannel(binding.binaryMessenger, "flutter_palm_wrapper")
        channel.setMethodCallHandler(this)
    }

    override fun onAttachedToActivity(binding: ActivityPluginBinding) {
        activity = binding.activity
    }

    override fun onReattachedToActivityForConfigChanges(binding: ActivityPluginBinding) {
        activity = binding.activity
    }

    override fun onDetachedFromActivity() {
        activity = null
    }

    override fun onDetachedFromActivityForConfigChanges() {
        activity = null
    }

    override fun onMethodCall(call: MethodCall, result: Result) {
        when (call.method) {

            "getPlatformVersion" -> {
                result.success("Android ${Build.VERSION.RELEASE}")
            }

            "scanPalm" -> {
                val currentActivity = activity
                if (currentActivity == null) {
                    result.error("NO_ACTIVITY", "Activity is not available", null)
                    return
                }

                val biometricManager = BiometricManager.from(currentActivity)

                // Check which authenticators are available
                // BIOMETRIC_STRONG includes fingerprint, face, palm (on supported hardware)
                val canAuthenticate = biometricManager.canAuthenticate(
                    BIOMETRIC_STRONG or DEVICE_CREDENTIAL
                )

                when (canAuthenticate) {
                    BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                        result.error("NO_HARDWARE", "No biometric hardware found", null)
                        return
                    }
                    BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                        result.error("HW_UNAVAILABLE", "Biometric hardware is unavailable", null)
                        return
                    }
                    BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                        result.error("NONE_ENROLLED", "No biometrics enrolled. Please set up fingerprint/face/palm in Settings.", null)
                        return
                    }
                }

                // Must be a FragmentActivity for BiometricPrompt
                if (currentActivity !is FragmentActivity) {
                    result.error("INCOMPATIBLE_ACTIVITY", "Activity must be a FragmentActivity", null)
                    return
                }

                val executor = ContextCompat.getMainExecutor(currentActivity)

                val callback = object : BiometricPrompt.AuthenticationCallback() {

                    override fun onAuthenticationSucceeded(
                        authResult: BiometricPrompt.AuthenticationResult
                    ) {
                        val type = when (authResult.authenticationType) {
                            BiometricPrompt.AUTHENTICATION_RESULT_TYPE_BIOMETRIC ->
                                "biometric"
                            BiometricPrompt.AUTHENTICATION_RESULT_TYPE_DEVICE_CREDENTIAL ->
                                "device_credential"
                            else -> "unknown"
                        }

                        // Return structured result to Flutter
                        result.success(mapOf(
                            "success" to true,
                            "authenticationType" to type,
                            "timestamp" to System.currentTimeMillis(),
                            "message" to "Scan verified successfully"
                        ))
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        result.error(
                            "AUTH_ERROR_$errorCode",
                            errString.toString(),
                            null
                        )
                    }

                    override fun onAuthenticationFailed() {
                        // Biometric not recognized — do NOT call result.error here,
                        // the prompt stays open and lets the user retry
                    }
                }

                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                    .setTitle("Palm / Fingerprint Scan")
                    .setSubtitle("Verify your identity to continue")
                    .setDescription("Place your finger or palm on the sensor")
                    .setAllowedAuthenticators(BIOMETRIC_STRONG or DEVICE_CREDENTIAL)
                    .build()

                val biometricPrompt = BiometricPrompt(
                    currentActivity as FragmentActivity,
                    executor,
                    callback
                )

                currentActivity.runOnUiThread {
                    biometricPrompt.authenticate(promptInfo)
                }
            }

            "checkRisk" -> {
                val ip = call.argument<String>("ip") ?: ""
                result.success("Risk checked for $ip (mock)")
            }

            "login" -> {
                val user = call.argument<String>("user")
                val pass = call.argument<String>("pass")
                if (user == null || pass == null) {
                    result.error("INVALID_ARGS", "Missing credentials", null)
                } else {
                    result.success("Login success (mock)")
                }
            }

            else -> result.notImplemented()
        }
    }

    override fun onDetachedFromEngine(binding: FlutterPlugin.FlutterPluginBinding) {
        channel.setMethodCallHandler(null)
    }
}