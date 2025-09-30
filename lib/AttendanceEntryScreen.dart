import 'package:flutter/material.dart';
import 'package:flutterprojects/GetSet.dart';
import 'package:flutterprojects/network/Repository.dart';
import 'dart:convert';
import 'ModelClass/StudentModel.dart';

  class AttendanceEntryScreen extends StatefulWidget {

    final String selectedStandard;
    final String selectedSection;
    final String selectedDate;
    final int standardId;

    const AttendanceEntryScreen({
      super.key,
      required this.selectedStandard,
      required this.selectedSection,
      required this.selectedDate,
      required this.standardId,
    });

    @override
    _AttendanceEntryScreenState createState() => _AttendanceEntryScreenState();
  }

  class _AttendanceEntryScreenState extends State<AttendanceEntryScreen> {

    List<Map<String, dynamic>> students = [];
    List<String> selectedStatuses = [];

    List<bool> isPresentList = [ ];
    final Repository repository = Repository();
    bool isLoading = false;


    final List<String> statusOptions = ['P', 'A', 'A-FN', 'A-AN',"Late"];

    final Map<String, Color> statusColors = {
      'P': Colors.green,
      'A': Colors.red,
      'A-FN': Colors.orange ,
      'A-AN': Colors.blue ,
      'Late': Colors.blue ,
    };


    int getStatusCode(String status) {
      switch (status) {
        case 'P': return 0;
        case 'A': return 1;
        case 'A-FN': return 2;
          case 'A-AN': return 3;
        case 'Late': return 4;
        default: return 0;
      }
    }


  Future<void> submitAttendanceEntry( List<Map<String, dynamic>> updatedList ) async {


    setState(() => isLoading = true);

    // Create a full JSON body
    Map<String, dynamic> requestBody = {
      "accesstoken": GetSet.accessToken,
      "date":  widget.selectedDate,
      "standard": widget.standardId,
      "section":  widget.selectedSection,
      "attendancedata": updatedList,
    };

    try {
      var response = await repository.attendanceEntry(requestBody);
      print("submitAttendanceEntry::: ${response}");

      setState(() => isLoading = false);

      if (response.status == 200) {
        // Success
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text("Attendance submitted successfully")),
        );
        Navigator.pop(context);
      } else if (response.status == 401) {
        // Unauthorized
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text("Unauthorized: Please login again")),
        );
      } else if (response.status == 400) {
        // Invalid data
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text("Invalid data submitted")),
        );
      } else {
        // Other failure
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text("Unexpected error occurred")),
        );
      }

    } catch (e) {
      setState(() => isLoading = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("Something went wrong: $e")),
      );
    }

  }




  Future<void> getStudentsAttendanceList(String standard , String section ,String date) async {


    setState(() => isLoading = true);

    try {
      var response = await repository.studentsList(
        GetSet.accessToken,
        standard,
        section,
        date,
        ""
      );


      List<Student> studentList = response.data;

      students.clear();
      selectedStatuses.clear();

      for (var student in studentList) {
        students.add({
          'id': student.studentid,
          'name': student.studentname,
        });

        print("Number of students: ${students.length}");
        print("Number of students: ${students.length}");




        String status;
        switch (student.attendancestatus) {
          case 0: status = 'P'; break;
          case 1: status = 'A'; break;
          case 2: status = 'A-FN'; break;
          case 3: status = 'A-AN'; break;
          case 4: status = 'Late'; break;
          default: status = '';
        }
        selectedStatuses.add(status);
      }


      isPresentList = List.generate(students.length, (index) => false);
      setState(() => isLoading = false);

    } catch (e) {
      setState(() => isLoading = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("getStudentsAttendanceList failed: $e")),
      );
    }
  }

  @override
  void initState() {
    super.initState();

    getStudentsAttendanceList(widget.standardId.toString() , widget.selectedSection, widget.selectedDate);

    // Check the values passed from the previous screen
    print("Selected Standard: ${widget.selectedStandard}");
    print("Selected Section: ${widget.selectedSection}");
    print("Selected Date: ${widget.selectedDate}");
    print("Selected access: ${GetSet.accessToken}");
    print("Selected access: ${widget.standardId}");
  }

  @override
  Widget build(BuildContext context) {
    Color borderColor = Color(0xFFB46B3D); // Light brown
    Color dotColor = Color(0xFFB46B3D);

    return Scaffold(
      backgroundColor: Colors.white,
      appBar: AppBar(
        title: Text("Attendance", style: TextStyle(color: Colors.black)),
        centerTitle: true,
        elevation: 3,
        backgroundColor: Colors.white,
        leading: IconButton(
          icon: Icon(Icons.arrow_back, color: Colors.black),
          onPressed: () {
            Navigator.pop(context); // Go back to previous screen
          },
        ),
      ),
        body: Stack(
          children: [
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,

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


                  SizedBox(height: 16),

                  /// Student list
// Inside your build method:
                  Expanded(
                    child: ListView.builder(
                      padding: EdgeInsets.only(bottom: 70),
                      itemCount: students.length,
                      itemBuilder: (context, index) {
                        return Container(
                          margin: EdgeInsets.only(bottom: 12),
                          padding: EdgeInsets.symmetric(horizontal: 16, vertical: 12),
                          decoration: BoxDecoration(
                            color: Colors.white,
                            borderRadius: BorderRadius.circular(12),
                            border: Border.all(color: Colors.grey.shade300),
                            boxShadow: [
                              BoxShadow(
                                color: Colors.black12,
                                blurRadius: 3,
                                offset: Offset(0, 2),
                              ),
                            ],
                          ),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(students[index]['name'] , style: TextStyle(fontSize: 16)),
                              SizedBox(height: 8),

                              SingleChildScrollView(
                                scrollDirection: Axis.horizontal,
                                child: Row(
                                  mainAxisAlignment: MainAxisAlignment.start,
                                  children: statusOptions.map((option) {
                                    final isSelected = selectedStatuses[index] == option;
                                    return GestureDetector(
                                      onTap: () {
                                        setState(() {
                                          selectedStatuses[index] = option;
                                        });
                                      },

                                      child: Container(
                                        margin: EdgeInsets.only(right: 12), // spacing between buttons
                                        child: Column(
                                          children: [
                                            Container(
                                              width: 24,
                                              height: 24,
                                              decoration: BoxDecoration(
                                                shape: BoxShape.circle,
                                                border: Border.all(
                                                  color: statusColors[option]!,
                                                  width: 2,
                                                ),
                                                color: isSelected ? statusColors[option] : Colors.transparent,
                                              ),
                                            ),
                                            SizedBox(height: 4),
                                            Text(option, style: TextStyle(fontSize: 12)),
                                          ],
                                        ),
                                      ),


                                    );
                                  }).toList(),
                                ),


                              ),

                            ],
                          ),


                        );
                      },
                    ),
                  ),



                ],

              ),
            ),

            /// Submit Button Overlaid at Bottom
            Positioned(
              bottom: 10,
              left: 16,
              right: 16,

              child: ElevatedButton(
                onPressed: () {

                  List<Map<String, dynamic>> updatedList = [];

                  for (int i = 0; i < students.length; i++) {
                    updatedList.add({
                      'studentid': students[i]['id'].toString(),
                      'status': getStatusCode(selectedStatuses[i]),
                    });

                  }

                  String jsonData = jsonEncode(updatedList);
                  print("Number of jsonData::jsonData:: ${jsonData}");


                  submitAttendanceEntry(updatedList);

                },

                style: ElevatedButton.styleFrom(
                  padding: EdgeInsets.symmetric(vertical: 14),
                  backgroundColor: Colors.deepPurpleAccent,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),

                child: Text(
                  "Submit",
                  style: TextStyle(fontSize: 16, color: Colors.white),
                ),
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
              color: Colors.deepPurpleAccent,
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
}
