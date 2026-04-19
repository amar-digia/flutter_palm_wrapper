import 'package:plugin_platform_interface/plugin_platform_interface.dart';

import 'flutter_palm_wrapper_method_channel.dart';

abstract class FlutterPalmWrapperPlatform extends PlatformInterface {
  /// Constructs a FlutterPalmWrapperPlatform.
  FlutterPalmWrapperPlatform() : super(token: _token);

  static final Object _token = Object();

  static FlutterPalmWrapperPlatform _instance = MethodChannelFlutterPalmWrapper();

  /// The default instance of [FlutterPalmWrapperPlatform] to use.
  ///
  /// Defaults to [MethodChannelFlutterPalmWrapper].
  static FlutterPalmWrapperPlatform get instance => _instance;

  /// Platform-specific implementations should set this with their own
  /// platform-specific class that extends [FlutterPalmWrapperPlatform] when
  /// they register themselves.
  static set instance(FlutterPalmWrapperPlatform instance) {
    PlatformInterface.verifyToken(instance, _token);
    _instance = instance;
  }

  Future<String?> getPlatformVersion() {
    throw UnimplementedError('platformVersion() has not been implemented.');
  }
}
