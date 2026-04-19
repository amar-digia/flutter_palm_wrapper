import 'package:flutter/material.dart';
import 'dart:async';
import 'package:flutter_palm_wrapper/flutter_palm_wrapper.dart';
import 'package:flutter/services.dart';

void main() {
  runApp(const MyApp());
}

class MyApp extends StatefulWidget {
  const MyApp({super.key});

  @override
  State<MyApp> createState() => _MyAppState();
}

class _MyAppState extends State<MyApp> {
  String _platformVersion = 'Unknown';
  String? _scanResult = 'Not scanned yet';

  @override
  void initState() {
    super.initState();
    initPlatformState();
  }

  // Platform messages are asynchronous, so we initialize in an async method.
  Future<void> initPlatformState() async {
    String platformVersion;
    // Platform messages may fail, so we use a try/catch PlatformException.
    // We also handle the message potentially returning null.
    try {
      platformVersion =
          await FlutterPalmWrapper.getPlatformVersion() ??
          'Unknown platform version';
    } on PlatformException {
      platformVersion = 'Failed to get platform version.';
    }

    // If the widget was removed from the tree while the asynchronous platform
    // message was in flight, we want to discard the reply rather than calling
    // setState to update our non-existent appearance.
    if (!mounted) return;

    setState(() {
      _platformVersion = platformVersion;
    });
  }

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      home: Scaffold(
        appBar: AppBar(title: const Text('Plugin example app')),
        body: Center(
          child: Column(
            children: [
              Text('Running on: $_platformVersion\n'),

              Text('Palm Scan Result: $_scanResult\n'),

              ElevatedButton(
                onPressed: () async {
                  scanPalm();
                },
                child: Text("Scan Palm"),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Future<void> scanPalm() async {
    try {
      final result = await FlutterPalmWrapper.scanPalm();

      // result is a Map
      print('Auth type: ${result['authenticationType']}');
      print('Timestamp: ${result['timestamp']}');
      print('Message: ${result['message']}');
    } on PlatformException catch (e) {
      switch (e.code) {
        case 'NONE_ENROLLED':
          print('No fingerprint enrolled — go to Settings');
          break;
        case 'NO_HARDWARE':
          print('No biometric hardware found');
          break;
        default:
          print('Error: ${e.message}');
      }
    }
  }
}
