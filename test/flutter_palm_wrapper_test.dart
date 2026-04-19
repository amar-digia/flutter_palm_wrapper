import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_palm_wrapper/flutter_palm_wrapper.dart';
import 'package:plugin_platform_interface/plugin_platform_interface.dart';

class MockFlutterPalmWrapperPlatform
    with MockPlatformInterfaceMixin
    implements FlutterPalmWrapperPlatform {
  @override
  Future<String?> getPlatformVersion() => Future.value('42');
}

void main() {
  final FlutterPalmWrapperPlatform initialPlatform =
      FlutterPalmWrapperPlatform.instance;

  test('$MethodChannelFlutterPalmWrapper is the default instance', () {
    expect(initialPlatform, isInstanceOf<MethodChannelFlutterPalmWrapper>());
  });

  test('getPlatformVersion', () async {
    MockFlutterPalmWrapperPlatform fakePlatform =
        MockFlutterPalmWrapperPlatform();
    FlutterPalmWrapperPlatform.instance = fakePlatform;

    expect(await FlutterPalmWrapper.getPlatformVersion(), '42');
  });
}
