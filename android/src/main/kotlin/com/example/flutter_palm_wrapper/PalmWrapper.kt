package com.example.flutter_palm_wrapper

import android.content.Context

class PalmWrapper(private val context: Context) {

    fun scanPalm(callback: (Result<String>) -> Unit) {
        try {
            // Replace with real Palm SDK call later
            callback(Result.success("Palm scan success"))
        } catch (e: Exception) {
            callback(Result.failure(e))
        }
    }
}