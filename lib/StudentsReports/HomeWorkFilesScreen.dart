import 'package:flutter/material.dart';
import 'package:flutterprojects/ModelClass/HomeworkFileResponse.dart';
import 'package:flutterprojects/StudentsReports/ImagePreviewScreen.dart';
import 'package:lottie/lottie.dart';
import '../Configs/AppConfig.dart';
import '../Configs/Constants.dart';
import '../GetSet.dart';
import '../network/Repository.dart';


class HomeWorkFileScreen extends StatefulWidget {

  final String studentId;
  final String homeWorkId;
  final String currentStatus ;

  const HomeWorkFileScreen({
    Key? key,
    required this.studentId,
    required this.homeWorkId,
    required this.currentStatus,
  }) : super(key: key);
  
  @override
  State<HomeWorkFileScreen> createState() => _HomeWorkFileScreenState();
}

class _HomeWorkFileScreenState extends State<HomeWorkFileScreen> {


  final Repository repository = Repository();
  List<HomeworkFileItem> submittedList = [];
  String selectedStatus = '';
  bool isLoading = true;


  @override
  void initState() {
    super.initState();
    print("getSubmittedFiles"+ widget.homeWorkId);
    print("getSubmittedFiles"+ widget.studentId);
    print("getSubmittedFiles"+ widget.currentStatus);
    selectedStatus = widget.currentStatus == "0" ? "incomplete" : "completed";

    getSubmittedFiles(widget.homeWorkId, widget.studentId);
  }



  Future<void> getSubmittedFiles(String homeworkId, String studentId) async {
    try {
      final response = await repository.getSubmittedFiles(
        GetSet.accessToken,
        widget.homeWorkId,
        widget.studentId,
      );

      if (response.status == 200) {
        setState(() {
          submittedList = response.data ?? [];
          isLoading = false;
        });
      } else if (response.status == 401) {
        setState(() => isLoading = false);
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(response.message?? Constants.unauthorizedMessage)),
        );
      } else {
        setState(() => isLoading = false);
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(response.message?? Constants.falseMessage)),
        );
      }
    } catch (e) {
      setState(() => isLoading = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("getSubmittedFiles failed: $e")),
      );
    }
  }


  Future<void> updateHomeWorkStatus(String homeworkId ,String studentId, String status) async {

    try {

      print("getSubmittedFiles::HomeworkId::"+ widget.homeWorkId);
      print("getSubmittedFiles::StudentId::"+ widget.studentId);
      print("getSubmittedFiles"+ GetSet.accessToken);

      final response = await repository.updateHomeWorkStatus(
          GetSet.accessToken,
          widget.homeWorkId,
          widget.studentId,
          status,
      );

      print("getSubmittedFiles::${response}");

      if (response["status"] == 200) {

        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text("Homework status updated successfully!")),
        );

        Navigator.of(context).pop();


      } else if (response["status"] == 401) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text( Constants.unauthorizedMessage)),
        );
      } else {

        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(response['message'])),
        );
      }
    } catch (e) {
      // Handle exception (e.g., network error)
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("getSubmittedFiles failed: $e")),
      );
    } finally {

    }
  }



  @override
  Widget build(BuildContext context) {

    return Scaffold(
      appBar: AppBar(title: Text("Files review screen")),
        body: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [

            SizedBox(height: 20),
            Center(
              child: Text(
                "Completion Status",
                style: TextStyle(color: Colors.black, fontSize: 20),
              ),
            ),


            Row(
              mainAxisAlignment: MainAxisAlignment.spaceEvenly,
              children: [
                Row(
                  children: [
                    Checkbox(
                      value: selectedStatus == "completed",
                      onChanged: (bool? value) {
                        if (value == true) {
                          showDialog(
                            context: context,
                            builder: (context) => AlertDialog(
                              content: Column(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  Text("Are you sure to mark this homework as completed?"),
                                  SizedBox(height: 16),
                                  Lottie.asset(
                                    'assets/lottie/confirmation.json',
                                    height: 100,
                                  ),
                                ],
                              ),
                              actions: [
                                TextButton(
                                  onPressed: () {
                                    Navigator.of(context).pop(); // Cancel
                                  },
                                  child: Text("Cancel"),
                                ),
                                TextButton(
                                  onPressed: () {
                                    Navigator.of(context).pop(); // Close dialog

                                    setState(() {
                                      selectedStatus = "completed";
                                    });

                                    updateHomeWorkStatus(
                                      widget.homeWorkId,
                                      widget.studentId,
                                      "completed",
                                    );
                                  },
                                  child: Text("Yes, update it"),
                                ),
                              ],
                            ),
                          );
                        } else {
                          setState(() {
                            selectedStatus = "";
                          });
                        }
                      },
                    ),
                    Text("Complete"),
                  ],
                ),
                Row(
                  children: [
                    Checkbox(
                      value: selectedStatus == "incomplete",
                      onChanged: (bool? value) {
                        if (value == true) {
                          showDialog(
                            context: context,
                            builder: (context) => AlertDialog(
                              content: Column(
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  Text("Are you sure to mark this homework as incomplete?"),
                                  SizedBox(height: 16),
                                  Lottie.asset(
                                    'assets/lottie/confirmation.json',
                                    height: 100,
                                  ),
                                ],
                              ),
                              actions: [
                                TextButton(
                                  onPressed: () {
                                    Navigator.of(context).pop(); // Cancel
                                  },
                                  child: Text("Cancel"),
                                ),
                                TextButton(
                                  onPressed: () {
                                    Navigator.of(context).pop(); // Close dialog

                                    setState(() {
                                      selectedStatus = "incomplete";
                                    });

                                    updateHomeWorkStatus(
                                      widget.homeWorkId,
                                      widget.studentId,
                                      "incomplete",
                                    );
                                  },
                                  child: Text("Yes, update it"),
                                ),
                              ],
                            ),
                          );
                        } else {
                          setState(() {
                            selectedStatus = "";
                          });
                        }
                      },
                    ),
                    Text("In-complete"),
                  ],
                ),

              ],
            ),


            SizedBox(height: 20),
            Center(

              child: Text(
                "Student's uploaded files",
                style: TextStyle(color: Colors.black, fontSize: 20),
              ),
            ),

            SizedBox(height: 10),


            Expanded(
              child: isLoading
                  ? Center() // show loader
                  : submittedList.isEmpty
                  ? Center(
                child: Text(
                  "No homework data found",
                  style: TextStyle(fontSize: 18, color: Colors.black),
                ),
              )
                  : GridView.builder(
                itemCount: submittedList.length,
                gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
                  crossAxisCount: 2,
                  crossAxisSpacing: 10,
                  mainAxisSpacing: 10,
                  childAspectRatio: 1,
                ),
                padding: const EdgeInsets.all(10),
                itemBuilder: (context, index) {
                  final item = submittedList[index];
                  final hasImage = item.files.isNotEmpty;

                  return GestureDetector(
                    onTap: () {
                      if (hasImage) {
                        Navigator.push(
                          context,
                          MaterialPageRoute(
                            builder: (context) => ImagePreviewScreen(
                              imagePath: AppConfig.LivehomeWorkPrefix + item.files[0],
                            ),
                          ),
                        );
                      }
                    },
                    child: Card(
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(12),
                      ),
                      elevation: 4,
                      clipBehavior: Clip.antiAlias,
                      child: hasImage
                          ? Image.network(
                        AppConfig.LivehomeWorkPrefix + item.files[0],
                        fit: BoxFit.cover,
                        errorBuilder: (context, error, stackTrace) =>
                            Icon(Icons.broken_image, size: 40),
                      )
                          : Center(
                        child: Icon(Icons.insert_drive_file, size: 40),
                      ),
                    ),
                  );
                },
              ),
            )
,



          ],
        )
    );

  }

}
