import 'package:flutter/foundation.dart';
import 'package:flutter/services.dart';

import 'flutter_palm_wrapper_platform_interface.dart';

/// An implementation of [FlutterPalmWrapperPlatform] that uses method channels.
class MethodChannelFlutterPalmWrapper extends FlutterPalmWrapperPlatform {
  /// The method channel used to interact with the native platform.
  @visibleForTesting
  final methodChannel = const MethodChannel('flutter_palm_wrapper');

  @override
  Future<String?> getPlatformVersion() async {
    final version = await methodChannel.invokeMethod<String>(
      'getPlatformVersion',
    );
    return version;
  }
}
