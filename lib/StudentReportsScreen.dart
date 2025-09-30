import 'package:flutter/material.dart';
import 'package:flutterprojects/StudentsReports/AttendanceFormScreen.dart';
import 'package:flutterprojects/StudentsReports/ChapterWiseReport/ChapterWiseReportForm.dart';
import 'package:flutterprojects/StudentsReports/HomeWorkFormScreen.dart';
import 'package:flutterprojects/StudentsReports/TakeTests/TakeTestForm.dart';
import 'package:flutterprojects/YourTasksScreen.dart';

class StudentReportsScreen extends StatefulWidget {


  @override
  _StudentReportsScreenState createState() => _StudentReportsScreenState();
}

class _StudentReportsScreenState extends State<StudentReportsScreen> {



  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text("Student Reports Page")),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          children: [

            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                reportCard("assets/taketest.png", "Attendance\nReport", Color(0xFFE29393) , AttendanceFormScreen()),
                reportCard("assets/taketest.png", "Homework\nReport", Color(0xFFEFE0B4),HomeWorkFormScreen()),
              ],
            ),

            SizedBox(height: 20),

            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                reportCard("assets/taketest.png", "Chapter wise\nReport", Color(0xFFB0F1F3), ChapterWiseReportForm()),
                reportCard("assets/taketest.png", "Take Test\nReport", Color(0xFFD4C2F4), TakeTestForm()),
              ],
            ),


          ],
        ),
      ),
    );
  }

  Widget reportCard(String iconPath, String label, Color bgColor, Widget destination) {
    return GestureDetector(
      onTap: () {
        Navigator.push(
          context,
          MaterialPageRoute(builder: (_) => destination),
        );
      },

      child: Container(
        width: MediaQuery.of(context).size.width * 0.4,
        padding: EdgeInsets.all(16),
        decoration: BoxDecoration(
          color: bgColor,
          borderRadius: BorderRadius.circular(20),
        ),
        child: Column(
          children: [
            Image.asset(iconPath, width: 54, height: 48),
            SizedBox(height: 10),
            Text(
              label,
              textAlign: TextAlign.center,
              style: TextStyle(fontSize: 16, fontWeight: FontWeight.w600),
            )
          ],
        ),
      ),
    );
  }



}
