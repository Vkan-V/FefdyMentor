import 'package:flutter/material.dart';
import 'package:flutterprojects/StudentsReports/ChapterWiseReport/ChapterWiseDetailScreen.dart';

import '../../Configs/AlertDialogHelper.dart';
import '../../Configs/Constants.dart';
import '../../Configs/LoaderHelper.dart';
import '../../GetSet.dart';
import '../../ModelClass/StudentModel.dart';
import '../../network/Repository.dart';


class ChapterWiseStudentList extends StatefulWidget {

  final String chapterId;
  final String standardId;
  final String section;

  const ChapterWiseStudentList({Key? key, required this.chapterId , required this.standardId, required this.section}) : super(key: key);


  @override
  State<ChapterWiseStudentList> createState() => _ChapterWiseStudentListState();
}

class _ChapterWiseStudentListState extends State<ChapterWiseStudentList> {


  final Repository repository = Repository();
  bool isLoading = false;

  List<Student> usersList = [ ];


  @override
  void initState() {
    super.initState();

    WidgetsBinding.instance.addPostFrameCallback((_) {
      getStudentsList(  widget.standardId , widget.section );
    });
  }

  Future<void> getStudentsList(String standard, String section) async {
    LoaderHelper.showLoader(context); // ✅ Show custom loader

    try {

      print("getStudentsList::Token = ${GetSet.accessToken}, Standard = $standard, Section = $section");

      final response = await repository.studentsList(
          GetSet.accessToken,
          standard,
          section,
          "",
          ""
      );

      print("getStudentsList Response::${response}");

      LoaderHelper.hideLoader();

      if (response.status == 200) {
        usersList = response.data ?? [];

      } else if (response.status == 401) {

        AlertDialogHelper.showCustomAlertDialog(
          context: context,
          content: "Your account has used on another mobile, So we can't able to continue!",
          from: "",
          buttonText: "Logout",
        );


      }
        else {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(Constants.falseMessage)),
        );
      }
    } catch (e) {

      print("getStudentsList Response::${e}");
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("getStudentsList failed: $e")),
      );
    } finally {
      LoaderHelper.hideLoader(); // ✅ Always hide loader
      setState(() {}); // Refresh the UI
    }
  }

  @override
  Widget build(BuildContext context) {

    Color borderColor = Color(0xFFB46B3D); // Light brown
    return Scaffold(
        appBar: AppBar(title: Text("Chapter wise student List")
        ),

        body: Stack(
          children: [
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  /// Top Section
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                      ),
                    ],
                  ),

                  SizedBox(height: 16),

                  /// Student list
                  Expanded(
                    child: ListView.builder(
                      padding: EdgeInsets.only(bottom: 70), // give space for button
                      itemCount: usersList.length,
                        itemBuilder: (context, index) {
                          return GestureDetector(
                            onTap: () {

                              Navigator.push(
                                context,
                                MaterialPageRoute(
                                  builder: (context) => ChapterWiseDetailScreen( chapterId: widget.chapterId, studentId: usersList[index].studentid.toString(), ),
                                ),
                              );

                            },

                            child: Container(
                              margin: EdgeInsets.only(bottom: 12),
                              padding: EdgeInsets.symmetric(horizontal: 16, vertical: 12),
                              decoration: BoxDecoration(
                                color: Colors.white,
                                borderRadius: BorderRadius.circular(12),
                                border: Border.all(color: borderColor),
                                boxShadow: [
                                  BoxShadow(
                                    color: Colors.black12,
                                    blurRadius: 3,
                                    offset: Offset(0, 2),
                                  ),
                                ],
                              ),
                              child: Row(
                                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                                children: [
                                  Text(usersList[index].studentname??"", style: TextStyle(fontSize: 16)),
                                  Icon(Icons.arrow_forward_ios, size: 16, color: Colors.grey),
                                ],
                              ),
                            ),

                          );
                        },

                    ),
                  ),

                ],

              ),
            ),

          ],
        )
    );

  }
}
