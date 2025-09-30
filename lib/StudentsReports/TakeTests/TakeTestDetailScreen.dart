import 'package:flutter/material.dart';
import 'package:flutterprojects/Configs/LoaderHelper.dart';
import '../../Configs/AlertDialogHelper.dart';
import '../../Configs/Constants.dart';
import '../../GetSet.dart';
import '../../ModelClass/TaketestResponse.dart';
import '../../network/Repository.dart';

class TakeTestDetailScreen extends StatefulWidget {

  final int studentId;
  final int subjectId;

  const TakeTestDetailScreen({
    Key? key,
    required this.studentId,
    required this.subjectId,
  }) : super(key: key);


  @override
  State<TakeTestDetailScreen> createState() => _TakeTestDetailScreenState();
}

class _TakeTestDetailScreenState extends State<TakeTestDetailScreen> {

  final Repository repository = Repository();
  bool isLoading = false;
  List<ParentTestReport> reportList = [];


  Future<void> takeTestReports(int studentId, int subjectId) async {

    LoaderHelper.showLoader(context);
    print("takeTestReports::111 ${GetSet.accessToken}");
    print("takeTestReports::2222 = ${studentId}");
    print("takeTestReports::2222 = ${subjectId}");


    try {
      print("takeTestReports Request:: Token = ${GetSet.accessToken}");

      final response = await repository.takeTestReports(GetSet.accessToken,studentId ,subjectId );
      print("takeTestReports Response::::1111${response.toJson()}");

      final status = response.status;

      LoaderHelper.hideLoader();

      if (status == 200) {

        if(response.parentTestReport == null || response.parentTestReport.isEmpty){
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(content: Text("No reports found") ,backgroundColor: Color(0xFFED78F8)),
          );
        } else {
          setState(() {
            reportList= response.parentTestReport;
          });
        }


      } else if (status == 401) {
        // Show appropriate message from API

        AlertDialogHelper.showCustomAlertDialog(
          context: context,
          content: "Your account has used on another mobile, So we can't able to continue!",
          from: "",
          buttonText: "Logout",
        );



      } else {
        // Handle other unknown statuses
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text( Constants.falseMessage),backgroundColor: Color(0xFFED78F8)),
        );
      }
    } catch (e) {
      // Exception (like network or parsing error)
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("TakeTestReports failed::$e"),backgroundColor: Color(0xFFED78F8)),
      );
    } finally {
      LoaderHelper.hideLoader();
    }
  }



  @override
  void initState() {
    super.initState();

    WidgetsBinding.instance.addPostFrameCallback((_) {
      takeTestReports(widget.studentId , widget.subjectId);
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text("Take test details"),
      ),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Legend / description row
          Container(
            color: Colors.white,
            padding: EdgeInsets.symmetric(horizontal: 16, vertical: 8),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceEvenly,
              children: [
                Row(
                  children: [
                    Icon(Icons.close, color: Colors.red, size: 18),
                    SizedBox(width: 4),
                    Text("0-50 Marks", style: TextStyle(fontSize: 12)),
                  ],
                ),
                Row(
                  children: [
                    Icon(Icons.thumb_up, color: Colors.green, size: 18),
                    SizedBox(width: 4),
                    Text("50-75 Marks", style: TextStyle(fontSize: 12)),
                  ],
                ),
                Row(
                  children: [
                    Icon(Icons.emoji_events, color: Colors.amber, size: 18),
                    SizedBox(width: 4),
                    Text("75-100 Marks", style: TextStyle(fontSize: 12)),
                  ],
                ),
              ],
            ),
          ),

          // Your list
          Expanded(
            child: isLoading
                ? Center(child: CircularProgressIndicator())
                : ListView.builder(
              itemCount: reportList.length,
              itemBuilder: (context, index) {
                var chapter = reportList[index];
                return Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 12.0, vertical: 6),
                  child: Card(
                    color: Color(0xFFFFA37C),
                    shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
                    child: Theme(
                      data: Theme.of(context).copyWith(dividerColor: Colors.transparent),
                      child: ExpansionTile(
                        tilePadding: EdgeInsets.symmetric(horizontal: 16),
                        collapsedIconColor: Colors.white,
                        iconColor: Colors.white,
                        title: Text(
                          chapter.chaptername,
                          style: TextStyle(
                            color: Colors.white,
                            fontSize: 16,
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                        children: chapter.subchapters.map<Widget>((sub) {
                          return ListTile(
                            leading: Icon(
                              getIconForPercentage(sub.percentage),
                              color: getColorForPercentage(sub.percentage),
                            ),
                            title: Text(
                              sub.subchapterName,
                              style: TextStyle(fontSize: 14, fontWeight: FontWeight.w500),
                            ),
                            subtitle: Text(
                              "Marks: ${sub.maxMarksObtained} | Attempts: ${sub.numAttempts} | ${sub.percentage}%",
                              style: TextStyle(fontSize: 12),
                            ),
                            onTap: () {
                              print("Tapped on: ${sub.subchapterName}");
                            },
                          );
                        }).toList(),
                      ),
                    ),
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }

  IconData getIconForPercentage(int percentage) {
    if (percentage == 100) {
      return Icons.emoji_events; // 🏆 Cup icon
    } else if (percentage >= 75) {
      return Icons.thumb_up; // 👍 Thumbs up
    } else if (percentage >= 50) {
      return Icons.warning; // ⚠️ Warning
    } else {
      return Icons.close;
    }
  }

  Color getColorForPercentage( int percentage ) {
    if (percentage == 100) {
      return Colors.amber; // Cup color
    } else if (percentage >= 75) {
      return Colors.green;
    } else if (percentage >= 50) {
      return Colors.white;
    } else {
      return Colors.white;
    }
  }

}



