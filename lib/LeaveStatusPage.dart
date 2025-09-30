import 'package:flutter/material.dart';
import 'package:flutterprojects/Configs/LoaderHelper.dart';
import 'package:flutterprojects/LeaveRequestPage.dart';
import 'package:flutterprojects/ModelClass/AttendanceReportsResponse.dart';
import 'package:flutterprojects/ModelClass/LeaveResponse.dart';

import 'Configs/AlertDialogHelper.dart';
import 'Configs/Constants.dart';
import 'GetSet.dart';
import 'network/Repository.dart';

class LeaveStatusPage extends StatefulWidget {
  @override
  _LeaveStatusPageState createState() => _LeaveStatusPageState();
}

class _LeaveStatusPageState extends State<LeaveStatusPage> {

  List<LeaveData> leaveList =[];

  final Repository repository = Repository();




  Color getBorderColor(String status) {
    switch (status) {
      case "Accepted":
        return Colors.green;
      case "Pending":
        return Colors.orange;
      case "Rejetced":
        return Colors.red;
      default:
        return Colors.grey;
    }
  }

  @override
  void initState() {
    super.initState();

    WidgetsBinding.instance.addPostFrameCallback((_) {
      getLeaveRequests();
    });
  }



  Future<void> getLeaveRequests() async {
    LoaderHelper.showLoader(context);

    try {
      print("getLeaveRequests:::Token = ${GetSet.accessToken}");

      final response = await repository.getleaveRequest(GetSet.accessToken);
      print("getLeaveRequests Response::${response}");
      LoaderHelper.hideLoader();


      if (response.status == 200) {
        setState(() {
          leaveList = response.leavedetails ?? [];
        });
      } else if (response.status == 401) {

        AlertDialogHelper.showCustomAlertDialog(
          context: context,
          content: "Your account has used on another mobile, so we can't continue!",
          from: "",
          buttonText: "Logout",
        );
      } else {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(response.message ?? Constants.falseMessage)),
        );
      }

    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("getLeaveRequests failed: $e")),
      );

    } finally {
      LoaderHelper.hideLoader(); // ✅ Called only once
    }
  }


  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: Text('Leave Status'),
      ),


      floatingActionButton: FloatingActionButton.extended(
        onPressed: () async {
          final result = await Navigator.push(
            context,
            MaterialPageRoute(builder: (context) => LeaveRequestPage()),
          );

          if (result == true) {
            getLeaveRequests(); // ✅ Call API again when a leave request was successfully submitted
          }
        },
        backgroundColor: Colors.orange.shade300,
        label: Text('Request'),
      ),


      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: ListView.builder(
          itemCount: leaveList.length,
          itemBuilder: (context, index) {
            final leave = leaveList[index];
            final borderColor = getBorderColor(leaveList[index].status ?? "");

            return Container(
              margin: EdgeInsets.only(bottom: 12),
              padding: EdgeInsets.all(12),
              decoration: BoxDecoration(
                border: Border.all(color: borderColor, width: 1.5),
                borderRadius: BorderRadius.circular(8),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Text(
                        leaveList[index].leavetype ?? "",
                        style: TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                      Text(
                        leaveList[index].status ?? "",
                        style: TextStyle(
                          fontSize: 14,
                          color: borderColor,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ],
                  ),
                  SizedBox(height: 8),
                  Row(
                    children: [
                      Text(
                        "From: ${leaveList[index].fromdate ?? ""}",
                        style: TextStyle(fontSize: 14),
                      ),
                      SizedBox(width: 20),
                      if (leaveList[index].status!.isNotEmpty)
                        Text(
                          "To: ${leaveList[index].todate ?? ""}",
                          style: TextStyle(fontSize: 14),
                        ),
                    ],
                  ),
                ],
              ),
            );
          },
        ),
      ),

    );
  }


}
