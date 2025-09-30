 import 'package:flutter/material.dart';
import 'package:flutter_svg/flutter_svg.dart';
import 'package:flutterprojects/Configs/LoaderHelper.dart';
import 'package:flutterprojects/GetSet.dart';
import 'package:flutterprojects/MainScreen.dart';
import 'package:shared_preferences/shared_preferences.dart';
import 'splash_screen.dart';
import 'network/Repository.dart';


import 'package:flutter/material.dart';
import 'package:flutter_svg/flutter_svg.dart';
import 'splash_screen.dart';

class LoginPage extends StatefulWidget {
  @override
  _LoginPageState createState() => _LoginPageState();
}

class _LoginPageState extends State<LoginPage> {
  final TextEditingController usernameController = TextEditingController();
  final TextEditingController passwordController = TextEditingController();
  final Repository repository = Repository();

  bool isLoading = false;


  Future<void> login( String logfornext) async {

    String username = usernameController.text.trim();
    String password = passwordController.text.trim();
    String devicetoken = ""; // Replace with actual device ID logic


    if (username.isEmpty || password.isEmpty) {

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("Please enter username and password")),
      );
      return;
    }

    LoaderHelper.showLoader(context);

    setState(() => isLoading = true); // Show loading indicator

    try {

      var response = await repository.login(username, password, devicetoken , logfornext);
      print("Login Response::111$response");
      LoaderHelper.hideLoader();


      setState(() => isLoading = false); // Hide loading indicator
      print("Login Response::2222$response");

      if (response["status"] == 200 ) {
        print("Login Response::33333$response");

        final prefs = await SharedPreferences.getInstance();
        await prefs.setBool("isLoggedIn", true);
        await prefs.setString("accesstoken", response["accesstoken"]);

        GetSet.accessToken = response['accesstoken'];

        Navigator.pushReplacement(
          context,
          MaterialPageRoute(builder: (context) => MainScreen()),
        );

      } else if (response["status"] == 400) {

        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(response['message'])),
        );

      }
      else{

        showDialog(
          context: context,
          barrierDismissible: false, // Prevent closing the dialog by tapping outside
          builder: (BuildContext context) {
            return AlertDialog(
              title: const Text("Login Alert"),
              content: const Text("Account already logged in another device. Do you want to continue to login?"),
              actions: <Widget>[
                TextButton(
                  child: const Text("Cancel"),
                  onPressed: () {
                    Navigator.of(context).pop(); // Close the dialog
                  },
                ),
                TextButton(
                  child: const Text("Continue"),
                  onPressed: () {
                    Navigator.of(context).pop(); // Close the dialog
                    login("1"); // ✅ Call your login method again here
                  },
                ),
              ],
            );
          },
        );



      }
    } catch (e) {
      LoaderHelper.hideLoader();
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("Login failed:::1111$e")),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Stack(
        children: [
          Positioned.fill(
            child: SvgPicture.asset(
              "assets/login_back.svg",
              fit: BoxFit.cover,
            ),

          ),
          Center(
            child: Padding(
              padding: EdgeInsets.symmetric(horizontal: 30),
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                crossAxisAlignment: CrossAxisAlignment.start,
                mainAxisSize: MainAxisSize.min,
                children: [
                  Align(
                    alignment: Alignment.center,
                    child: Text(
                      "Enter your details!",
                      style: TextStyle(color: Colors.white, fontSize: 22),
                      textAlign: TextAlign.center,
                    ),
                  ),
                  SizedBox(height: 20),
                  TextField(
                    controller: usernameController,
                    decoration: InputDecoration(
                      hintText: "Enter your username",
                      filled: true,
                      fillColor: Colors.white.withOpacity(0.8),
                      enabledBorder: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(10),
                        borderSide: BorderSide(color: Color(0xFF0B8E96), width: 2),
                      ),
                      focusedBorder: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(10),
                        borderSide: BorderSide(color: Colors.blueAccent, width: 3),
                      ),
                      prefixIcon: Icon(Icons.person, color: Colors.blue),
                    ),
                  ),
                  SizedBox(height: 20),

                  TextField(
                    obscureText: true,
                    controller: passwordController,
                    decoration: InputDecoration(
                      hintText: "Enter your password",
                      filled: true,
                      fillColor: Colors.white.withOpacity(0.8),
                      enabledBorder: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(10),
                        borderSide: BorderSide(color: Color(0xFF0B8E96), width: 2),
                      ),
                      focusedBorder: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(10),
                        borderSide: BorderSide(color: Colors.blueAccent, width: 3),
                      ),
                      prefixIcon: Icon(Icons.lock, color: Colors.blue),
                    ),
                  ),

                 /* SizedBox(height: 10),

                  Align(
                    alignment: Alignment.center ,
                    child: Text(
                      "Forgot password?",
                      style: TextStyle(
                        color: Colors.white,
                        fontSize: 16,
                        decoration: TextDecoration.underline,
                      ),
                      textAlign: TextAlign.center,
                    ),
                  ),*/

                  SizedBox(height: 20) ,

                  Align(
                    alignment: Alignment.center,
                    child: GestureDetector(
                      onTap: () {
                        login("0");
                      },
                      child: SvgPicture.asset(
                        "assets/login.svg", // Ensure the SVG file is placed in assets
                        fit: BoxFit.contain,
                      ),
                    ),
                  ),

                ],
              ),
            ),
          ),
        ],

      ),
    );
  }


}

