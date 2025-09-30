import 'package:flutter/material.dart';
import 'package:flutterprojects/StudentsReports/TakeTests/TakeTestDetailScreen.dart';
import '../../Configs/AlertDialogHelper.dart';
import '../../Configs/Constants.dart';
import '../../Configs/LoaderHelper.dart';
import '../../GetSet.dart';
import '../../ModelClass/StudentModel.dart';
import '../../network/Repository.dart';

class TakeTestStudentListScreen extends StatefulWidget {


  final int standardId;
  final String section;
  final int subjectId;

  const TakeTestStudentListScreen({
    Key? key,
    required this.standardId,
    required this.section,
    required this.subjectId,
  }) : super(key: key);

  @override
  State<TakeTestStudentListScreen> createState() => _TakeTestStudentListScreenState();
}

class _TakeTestStudentListScreenState extends State<TakeTestStudentListScreen> {

  List<Student> usersList = [];
  final Repository repository = Repository();
  bool isLoading = false;




  @override
  void initState() {
    super.initState();

    WidgetsBinding.instance.addPostFrameCallback((_) {
      getStudentsAttendanceList();
    });

  }




  Future<void> getStudentsAttendanceList() async {
    LoaderHelper.showLoader(context); // ✅ Show custom loader

    try {
      final response = await repository.studentsList(
          GetSet.accessToken,
          widget.standardId.toString(),
          widget.section,
          "",
          ""
      );
      LoaderHelper.hideLoader();

      print("Student Attendance Response:: ${response.data}");

      if (response.status == 200) {
        print("Student Attendance Response::111 ${response.data}");

        if (response.data == null || response.data!.isEmpty) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(content: Text("No students found.")),
          );
        } else {
          setState(() {
            usersList = response.data!;
          });
        }

      } else if (response.status == 401) {
        print("Student Attendance Response::2222 ${response.data}");

        AlertDialogHelper.showCustomAlertDialog(
          context: context,
          content: "Your account has used on another mobile, So we can't able to continue!",
          from: "",
          buttonText: "Logout",
        );

      } else {
        print("Student Attendance Response::333 ${response.data}");
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(Constants.falseMessage)),
        );
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("Student Attendance List failed: $e")),
      );
    } finally {
      LoaderHelper.hideLoader(); // ✅ Always hide loader
    }
  }



  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text("Take test student list")),

      body: Padding(
        padding: const EdgeInsets.all(16.0), // Padding around the whole layout
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
       /*     // Header Info
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Column(
                  crossAxisAlignment: CrossAxisAlignment.start,

                  children: [
                    Text("Standard : LKG", style: TextStyle(fontSize: 16)),
                    Text("Subject : English", style: TextStyle(fontSize: 16)),
                  ],
                ),
                Text("Section : C", style: TextStyle(fontSize: 16)),
              ],
            ),*/

/*
            SizedBox(height: 16), // spacing between header and list
*/

            // List of students
            Expanded(
              child: ListView.builder(
                itemCount: usersList.length,
                itemBuilder: (context, index) {
                  final studentName = usersList[index].studentname ?? "Unknown Name";

                  return Padding(
                    padding: const EdgeInsets.symmetric(vertical: 6.0),
                    child: GestureDetector(
                      onTap: () {
                        final selectedStudentId = usersList[index].studentid;

                        Navigator.push(
                          context,
                          MaterialPageRoute(
                            builder: (context) => TakeTestDetailScreen(studentId: selectedStudentId! , subjectId: widget.subjectId),
                          ),
                        );

                      },
                      child: Card(
                        elevation: 3,
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(10),
                        ),
                        child: Padding(
                          padding: const EdgeInsets.all(16.0),
                          child: Text(
                            studentName,
                            style: TextStyle(fontSize: 16),
                          ),
                        ),
                      ),
                    ),
                  );
                },
              ),
            )
,
          ],
        ),
      ),
    );
  }
}
