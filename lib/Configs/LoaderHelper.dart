import 'package:flutter/material.dart';
import 'package:loading_animation_widget/loading_animation_widget.dart';

class LoaderHelper {
  static BuildContext? _dialogContext;

  /// Show loader with animation only (no text)
  static void showLoader(BuildContext context) {
    if (_dialogContext != null) return; // Prevent multiple loaders

    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (BuildContext dialogContext) {
        _dialogContext = dialogContext;
        return Dialog(
          backgroundColor: Colors.transparent,
          elevation: 0,
          child: Center(
            child: LoadingAnimationWidget.fourRotatingDots( // Use any animation you prefer
              color: Color(0xFFED78F8) ,
              size: 60,
            ),
          ),
        );
      },
    );

  }

  /// Dismiss the loader if showing
  static void hideLoader() {
    if (_dialogContext != null) {
      Navigator.of(_dialogContext!).pop();
      _dialogContext = null;
    }
  }
}
