import 'package:flutter/material.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'package:flutterprojects/loginscreen.dart';
class ClearData {
  static Future<void> clearSessionAndNavigateToLogin(BuildContext context, String? message) async {
    final prefs = await SharedPreferences.getInstance();

    // Clear required keys
    await prefs.setBool("isLoggedIn", false);
    await prefs.setString("accesstoken", "");


    // Optional: clear all (if needed)
    // await prefs.clear();

    // Also reset your in-memory GetSet values if needed
    // For example:
    // GetSet.accessToken = "";
    // GetSet.userId = "";

    // Navigate to Login and remove all other routes
    Navigator.of(context).pushAndRemoveUntil(
      MaterialPageRoute(builder: (_) => LoginPage()),
          (route) => false,
    );

    // Show a message if available
    if (message != null && message.isNotEmpty) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(message)),
      );
    }
  }
}
