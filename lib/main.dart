import 'package:flutter/material.dart';
import 'splash_screen.dart'; //

void main() {
  runApp(MyApp());
}

final GlobalKey<NavigatorState> navigatorKey = GlobalKey<NavigatorState>();


class MyApp extends StatelessWidget {

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      navigatorKey: navigatorKey,
      debugShowCheckedModeBanner: false,
      title: 'Flutter App',
      home: SplashScreen(),
    );
  }

}

/*SplashScreen()*/
