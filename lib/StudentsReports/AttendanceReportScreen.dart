import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:flutterprojects/Configs/LoaderHelper.dart';

import '../Configs/AlertDialogHelper.dart';
import '../Configs/Constants.dart';
import '../GetSet.dart';
import '../ModelClass/AttendanceReportsResponse.dart';
import '../network/Repository.dart';

class AttendanceReportscreen extends StatefulWidget {

  final String batchId;
  final String standardId;
  final String section;
  final String monthId;
  final String year;

  const AttendanceReportscreen({super.key, required this.batchId,required this.standardId, required this.section, required this.monthId, required this.year });


  @override
  State<AttendanceReportscreen> createState() => _AttendanceReportscreenState();
}

class _AttendanceReportscreenState extends State<AttendanceReportscreen> {

   List<LeaveDetail> attendanceList = [];
   int totalWorkingDays = 0;
  final Repository repository = Repository();
  bool isLoading = false;


   Future<void> getAttendanceReports(String batchId, String standard, String section, String monthId, String year) async {
     LoaderHelper.showLoader(context);

     try {
       print("attendanceReports Request:: Token = ${GetSet.accessToken}");
       print("attendanceReports Params:: $batchId, $standard, $section, $monthId, $year");

       final response = await repository.attendanceReports(
           GetSet.accessToken, standard, section, batchId, monthId, year);

       print("attendanceReports Response:: ${response.toJson()}");

       LoaderHelper.hideLoader();

       if (response.status == 200) {
         if (response.leaveDetails == null || response.leaveDetails.isEmpty) {
           ScaffoldMessenger.of(context).showSnackBar(
             SnackBar(content: Text('No reports found')),
           );
         } else {
           setState(() {
             attendanceList = response.leaveDetails;
             totalWorkingDays = response.totalDays;
           });
         }
       } else if (response.status == 401) {
         AlertDialogHelper.showCustomAlertDialog(
           context: context,
           content: "Your account has used on another mobile, So we can't able to continue!",
           from: "",
           buttonText: "Logout",
         );
       } else {
         ScaffoldMessenger.of(context).showSnackBar(
           SnackBar(content: Text(response.message ?? Constants.falseMessage)),
         );
       }
     } catch (e) {
       LoaderHelper.hideLoader();
       ScaffoldMessenger.of(context).showSnackBar(
         SnackBar(content: Text("attendanceReports failed: $e")),
       );
     } finally {
       setState(() => isLoading = false); // ✅ Update state
     }
   }

   @override
   void initState() {
     super.initState();

     WidgetsBinding.instance.addPostFrameCallback((_) {
       getAttendanceReports(widget.batchId, widget.standardId, widget.section, widget.monthId, widget.year);
     });
   }


  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text("Attendance Reports")),
      body: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(height: 12),

          // Row descriptions
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16.0),
            child: Column(
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    _buildLegendItem("P", "Present"),
                    SizedBox(width: 16),
                    _buildLegendItem("A", "Absent"),
                    SizedBox(width: 16),
                    _buildLegendItem("L", "Leave"),
                  ],
                ),
                SizedBox(height: 6),
                Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    _buildLegendItem("FNA", "Forenoon Absent"),
                    SizedBox(width: 16),
                    _buildLegendItem("ANA", "Afternoon Absent"),
                  ],
                ),
              ],
            ),
          ),

          SizedBox(height: 12),

          // Total working days
          Center(
            child: Text(
              "Total working days: $totalWorkingDays",
              style: TextStyle(
                fontSize: 16,
                fontWeight: FontWeight.bold,
                color: Colors.blue,
              ),
            ),
          ),

          SizedBox(height: 8),

          // Header Row
          Container(
            padding: EdgeInsets.all(10),
            margin: EdgeInsets.all(10),
            decoration: BoxDecoration(
              color: Color(0xFFFFA37C),
              borderRadius: BorderRadius.circular(14),
            ),
            child: Row(
              children: [
                _buildHeaderCell("Name", flex: 3),
                _buildHeaderCell("P"),
                _buildHeaderCell("A"),
                _buildHeaderCell("L"),
                _buildHeaderCell("FNA"),
                _buildHeaderCell("ANA"),
              ],
            ),
          ),

          // Data list
          Expanded(
            child: ListView.builder(
              itemCount: attendanceList.length,
              itemBuilder: (context, index) {
                return Card(
                  elevation: 2,
                  margin: EdgeInsets.symmetric(horizontal: 8, vertical: 6),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(10),
                  ),
                  child: Padding(
                    padding: EdgeInsets.symmetric(vertical: 12, horizontal: 8),
                    child: Row(
                      children: [
                        _buildDataCell(attendanceList[index].name, flex: 3),
                        _buildDataCell(attendanceList[index].present.toString()),
                        _buildDataCell(attendanceList[index].absent.toString()),
                        _buildDataCell(attendanceList[index].late.toString()),
                        _buildDataCell(attendanceList[index].fna.toString()),
                        _buildDataCell(attendanceList[index].ana.toString()),
                      ],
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

// Legend item widget
  Widget _buildLegendItem(String shortForm, String description) {
    return Row(
      children: [
        Container(
          padding: EdgeInsets.symmetric(horizontal: 6, vertical: 2),
          decoration: BoxDecoration(
            color: Color(0xFFFFA37C),
            borderRadius: BorderRadius.circular(4),
          ),
          child: Text(
            shortForm,
            style: TextStyle(
              fontWeight: FontWeight.bold,
              color: Colors.white,
            ),
          ),
        ),
        SizedBox(width: 4),
        Text(description),
      ],
    );
  }

  Widget _buildHeaderCell(String title, {int flex = 1}) {
    return Expanded(
      flex: flex,
      child: Center(
        child: Text(
          title,
          style: TextStyle(color: Colors.white, fontWeight: FontWeight.bold),
        ),
      ),
    );
  }

  Widget _buildDataCell(String text, {int flex = 1}) {
    return Expanded(
      flex: flex,
      child: Center(
        child: Text(text, style: TextStyle(fontSize: 14)),
      ),
    );
  }
}
