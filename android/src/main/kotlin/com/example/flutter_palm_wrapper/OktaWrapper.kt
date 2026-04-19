package com.example.flutter_palm_wrapper

class OktaWrapper {

    fun login(user: String, pass: String, callback: (Result<String>) -> Unit) {
        try {
            callback(Result.success("Token_123"))
        } catch (e: Exception) {
            callback(Result.failure(e))
        }
    }
}