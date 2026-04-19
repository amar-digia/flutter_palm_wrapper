import 'package:flutter/services.dart';
export 'flutter_palm_wrapper.dart';
export 'flutter_palm_wrapper_method_channel.dart';
export 'flutter_palm_wrapper_platform_interface.dart';

class FlutterPalmWrapper {
  static const MethodChannel _channel = MethodChannel('flutter_palm_wrapper');

  static Future<String?> getPlatformVersion() async {
    return await _channel.invokeMethod('getPlatformVersion');
  }

  static Future<dynamic?> scanPalm() async {
    return await _channel.invokeMethod('scanPalm');
  }

  static Future<String?> checkRisk(String ip) async {
    return await _channel.invokeMethod('checkRisk', {"ip": ip});
  }

  static Future<String?> login(String user, String pass) async {
    return await _channel.invokeMethod('login', {"user": user, "pass": pass});
  }
}
