package com.example.flutter_palm_wrapper

class IPQSWrapper {

    fun checkRisk(ip: String, callback: (Result<String>) -> Unit) {
        try {
            callback(Result.success("Low risk for IP: $ip"))
        } catch (e: Exception) {
            callback(Result.failure(e))
        }
    }
}