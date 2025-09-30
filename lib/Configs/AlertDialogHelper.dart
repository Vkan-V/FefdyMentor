import 'package:flutter/material.dart';
import 'ClearData.dart'; // adjust the path if needed
import 'package:flutterprojects/loginscreen.dart';      // adjust the path if needed

class AlertDialogHelper {
  static void showCustomAlertDialog({
    required BuildContext context,
    required String content,
    required String from,
    String? buttonText,
  }) {
    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (_) {
        return AlertDialog(
          contentPadding: EdgeInsets.zero,
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
          content: Container(
            padding: const EdgeInsets.all(20),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [

                Text(content, textAlign: TextAlign.center),
                const SizedBox(height: 20),
                Row(
                  mainAxisAlignment: MainAxisAlignment.end,
                  children: [
                    if (from == "login")
                      TextButton(
                        onPressed: () => Navigator.of(context).pop(),
                        child: const Text("Cancel"),
                      ),
                    TextButton(
                      onPressed: () async {
                        Navigator.of(context).pop(); // Dismiss dialog first
                        await ClearData.clearSessionAndNavigateToLogin(
                          context,
                          "Session expired. Please login again.",
                        );
                      },
                      child: Text(buttonText ?? "Continue"),
                    ),
                  ],
                ),
              ],
            ),
          ),
        );
      },
    );
  }
}
