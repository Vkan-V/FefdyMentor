import 'package:flutter/material.dart';

import 'Configs/AlertDialogHelper.dart';
import 'Configs/Constants.dart';
import 'Configs/LoaderHelper.dart';
import 'GetSet.dart';
import 'network/Repository.dart';

class LeaveRequestPage extends StatefulWidget {
  @override
  _LeaveRequestPageState createState() => _LeaveRequestPageState();
}

class _LeaveRequestPageState extends State<LeaveRequestPage> {
  String? _selectedLeaveType;
  DateTime? _fromDate;
  DateTime? _toDate;
  TextEditingController _reasonController = TextEditingController();
  TimeOfDay? _fromTime;
  TimeOfDay? _toTime;
  List<Map<String, String>> leaveRequests = [];
  final Repository repository = Repository();
  bool isLoading = false;

  // Function to show the Date Picker
  Future<void> _selectDate(BuildContext context, bool isFrom) async {
    DateTime? picked = await showDatePicker(
      context: context,
      initialDate: DateTime.now(),
      firstDate: DateTime(2000),
      lastDate: DateTime(2100),
    );

    if (picked != null) {
      setState(() {
        if (isFrom) {
          _fromDate = picked;
        } else {
          _toDate = picked;
        }
      });
    }
  }




  // Function to handle submit action
  void _handleSubmit() async {
    if (_selectedLeaveType != null && _fromDate != null && _toDate != null) {
      await putLeaveRequest(); // ✅ Call your API here

      // Clear fields after submission
      setState(() {
        _selectedLeaveType = null;
        _fromDate = null;
        _toDate = null;
        _reasonController.clear();
      });

    } else {
      // Show a warning if any field is empty
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("Please fill all fields!")),
      );
    }
  }



    Future<void> putLeaveRequest() async {

      LoaderHelper.showLoader(context);


      try {
        print("getLeaveRequests:::Token = ${GetSet.accessToken}");
        print("getLeaveRequests:::Token = ${_selectedLeaveType}");
        print("getLeaveRequests:::Token = ${_fromDate}");
         print("getLeaveRequests:::Token = ${_reasonController.text}");

        final response = await repository.putLeaveRequest(GetSet.accessToken, _selectedLeaveType! , _fromDate.toString(), _toDate.toString() ,_reasonController.text);
        print("getLeaveRequests Response::${response}");
        LoaderHelper.hideLoader();


        if (response["status"] == 200) {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(content: Text("Leave request submitted successfully!")),
          );

          Navigator.pop(context, true);
        } else if (response["status"]  == 401) {
          AlertDialogHelper.showCustomAlertDialog(
            context: context,
            content: "Your account has used on another mobile, So we can't able to continue!",
            from: "",
            buttonText: "Logout",
          );

        } else {
          // Handle other unknown statuses
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(content: Text( Constants.falseMessage)),
          );
        }
      } catch (e) {
        // Exception (like network or parsing error)
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text("getLeaveRequests failed: $e")),
        );
      } finally {
        LoaderHelper.hideLoader();
      }
    }


  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        backgroundColor: Colors.white,
        title: Text("Leave Request"),
        titleTextStyle: TextStyle(color: Colors.black, fontSize: 20),
      ),
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Dropdown for Leave Type
            Container(
              width: double.infinity,
              padding: EdgeInsets.symmetric(horizontal: 16, vertical: 4),
              decoration: BoxDecoration(
                border: Border.all(color: Color(0xFFEDEDED), width: 4),
                borderRadius: BorderRadius.circular(8),
              ),
              child: DropdownButtonHideUnderline(
                child: DropdownButton<String>(
                  isExpanded: true,
                  hint: Text("Select Leave Type"),
                  value: _selectedLeaveType,
                  onChanged: (String? newValue) {
                    setState(() {
                      _selectedLeaveType = newValue;
                    });
                  },
                  items: ["Full day", "Half day", "Permission"].map((String value) {
                    return DropdownMenuItem<String>(
                      value: value,
                      child: Text(value),
                    );
                  }).toList(),
                ),
              ),

            ),

            SizedBox(height: 20),

            Row(
              children: [
                Expanded(
                  child: GestureDetector(
                    onTap: () => _selectDate(context, true),
                    child: Container(
                      padding: EdgeInsets.symmetric(vertical: 12, horizontal: 16),
                      decoration: BoxDecoration(
                        border: Border.all(color: Color(0xFFEDEDED), width: 4),
                        borderRadius: BorderRadius.circular(8),
                      ),
                      child: Text(
                        _fromDate == null
                            ? "From date"
                            : "From date: ${_fromDate!.day}/${_fromDate!.month}/${_fromDate!.year}",
                        style: TextStyle(fontSize: 16),
                      ),
                    ),
                  ),
                ),
                SizedBox(width: 10),
                Expanded(
                  child: GestureDetector(
                    onTap: () => _selectDate(context, false),
                    child: Container(
                      padding: EdgeInsets.symmetric(vertical: 12, horizontal: 16),
                      decoration: BoxDecoration(
                        border: Border.all(color: Color(0xFFEDEDED), width: 4),
                        borderRadius: BorderRadius.circular(8),
                      ),
                      child: Text(
                        _toDate == null
                            ? "To date"
                            : "To date: ${_toDate!.day}/${_toDate!.month}/${_toDate!.year}",
                        style: TextStyle(fontSize: 16),
                      ),
                    ),
                  ),
                ),
              ],
            )
,

            SizedBox(height: 20),

            // Reason for Leave
            Container(
              width: double.infinity,
              padding: EdgeInsets.symmetric(horizontal: 16, vertical: 4),
              decoration: BoxDecoration(
                border: Border.all(color: Color(0xFFEDEDED), width: 4),
                borderRadius: BorderRadius.circular(8),
              ),
              child: TextField(
                controller: _reasonController,
                maxLines: 3,
                decoration: InputDecoration(
                  border: InputBorder.none,
                  hintText: "Enter reason for leave...",
                ),
              ),
            ),

            SizedBox(height: 20),

            // Submit Button
            Center(
              child: ElevatedButton(
                onPressed: _handleSubmit,
                style: ElevatedButton.styleFrom(
                  backgroundColor: Color(0xFFED78F8),
                  padding: EdgeInsets.symmetric(horizontal: 40, vertical: 15),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(10),
                  ),
                ),
                child: Text(
                  "Submit",
                  style: TextStyle(color: Colors.white, fontSize: 18),
                ),
              ),
            ),



          ],
        ),
      ),
    );
  }
}
