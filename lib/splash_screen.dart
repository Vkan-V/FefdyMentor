import 'dart:async';
import 'package:flutter/material.dart';
import 'package:flutter_svg/flutter_svg.dart';
import 'package:flutterprojects/MainScreen.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'AttendanceSelectionScreen.dart';
import 'NotificationScreen.dart';
import 'loginscreen.dart';
import 'YourTasksScreen.dart';

class SplashScreen extends StatefulWidget {
  @override
  _SplashScreenState createState() => _SplashScreenState();
}

class _SplashScreenState extends State<SplashScreen> {
  @override
  void initState() {
    super.initState();
    Timer(Duration(seconds: 5), () {

      checkLoginStatus();


    });
  }

  Future<void> checkLoginStatus() async {
    final prefs = await SharedPreferences.getInstance();
    final bool isLoggedIn = prefs.getBool("isLoggedIn") ?? false;

    print("Splash isLoggin Check::$isLoggedIn");


    if (isLoggedIn) {
      // Navigate to Home/Main screen
      Navigator.pushReplacement(
        context,
        MaterialPageRoute(builder: (context) => MainScreen()),
      );
    } else {
      // Navigate to Login screen
      Navigator.pushReplacement(
        context,
        MaterialPageRoute(builder: (context) => LoginPage()),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Stack(children: [
        Positioned.fill(
          child: SvgPicture.asset("assets/home.svg", fit: BoxFit.cover),
        )
      ]),
    );
  }
}


