import 'package:flutter/material.dart';
import 'package:flutterprojects/AttendanceEntryScreen.dart';
import 'Configs/AdminDataHolder.dart';
import 'ModelClass/AdminDataResponse.dart';
import 'network/Repository.dart';

class AttendanceSelectionScreen extends StatefulWidget {


  @override
  _AttendanceSelectionScreenState createState() => _AttendanceSelectionScreenState();
}

class _AttendanceSelectionScreenState extends State<AttendanceSelectionScreen> {
  String? selectedStandard;
  String? selectedSection;
  final Repository repository = Repository();
  DateTime? selectedDate;

  bool showList = false;

  List<String> standards = [];
  List<String> sections = [];

  List<ClassTeacher> classTeacherList = AdminDataHolder().classTeacherList;

  void initializeDropdownData() {
    standards = classTeacherList
        .map((e) => e.standardname ?? "")
        .where((e) => e.isNotEmpty)
        .toSet()
        .toList();
  }

  void updateSectionsForStandard(String standard) {
    sections = classTeacherList
        .where((e) => e.standardname == standard)
        .map((e) => e.section ?? "")
        .where((e) => e.isNotEmpty)
        .toSet()
        .toList();
    selectedSection = null; // Reset selected section when standard changes
  }

  @override
  void initState() {
    super.initState();


    Future.delayed(Duration(milliseconds: 500), () {
      setState(() {
        initializeDropdownData();
      });
    });
    print("AttendanceSelectionScreen::${standards}");
    print("AttendanceSelectionScreen::${sections}");
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            SizedBox(height: 10),

            Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                // Standard Dropdown
                Container(
                  padding: EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(10),
                    border: Border.all(color: Color(0xFFEDEDED), width: 3),
                  ),
                  child: DropdownButtonFormField<String>(
                    value: selectedStandard,
                    decoration: InputDecoration(
                      border: InputBorder.none,
                      contentPadding: EdgeInsets.symmetric(horizontal: 10, vertical: 10),
                    ),
                    items: standards.map((item) => DropdownMenuItem(
                      value: item,
                      child: Text(item, style: TextStyle(fontSize: 16, color: Colors.black)),
                    )).toList(),
                    onChanged: (newValue) {
                      setState(() {
                        selectedStandard = newValue;
                        updateSectionsForStandard(newValue!);
                      });
                    },
                    hint: Text("Select Standard"),
                  ),
                ),

                SizedBox(height: 12),

                // Section Dropdown
                Container(
                  padding: EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(10),
                    border: Border.all(color: Color(0xFFEDEDED), width: 3),
                  ),
                  child: DropdownButtonFormField<String>(
                    value: selectedSection,
                    decoration: InputDecoration(
                      border: InputBorder.none,
                      contentPadding: EdgeInsets.symmetric(horizontal: 10, vertical: 10),
                    ),
                    items: sections.map((item) => DropdownMenuItem(
                      value: item,
                      child: Text(item, style: TextStyle(fontSize: 16, color: Colors.black)),
                    )).toList(),
                    onChanged: (newValue) => setState(() => selectedSection = newValue),
                    hint: Text("Select Section"),
                  ),
                ),
              ],
            ),

            SizedBox(height: 10),

            // Date Picker
            GestureDetector(
              onTap: () async {
                final DateTime? picked = await showDatePicker(
                  context: context,
                  initialDate: selectedDate ?? DateTime.now(),
                  firstDate: DateTime(2000),
                  lastDate: DateTime(2101),
                );
                if (picked != null) {
                  setState(() {
                    selectedDate = picked;
                  });
                }
              },
              child: Container(
                width: double.infinity,
                padding: EdgeInsets.symmetric(horizontal: 15, vertical: 15),
                decoration: BoxDecoration(
                  color: Colors.white,
                  borderRadius: BorderRadius.circular(10),
                  border: Border.all(color: Color(0xFFEDEDED), width: 3),
                ),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      selectedDate == null
                          ? 'Select Date'
                          : '${selectedDate!.day}/${selectedDate!.month}/${selectedDate!.year}',
                      style: TextStyle(fontSize: 16, color: Colors.black),
                    ),
                    Icon(Icons.calendar_today, color: Color(0xFFEDEDED)),
                  ],
                ),
              ),
            ),

            SizedBox(height: 10),

            // Submit Button
            GestureDetector(
              onTap: () {

                final matchingItem = classTeacherList.firstWhere(
                      (item) => item.standardname == selectedStandard && item.section == selectedSection,
                  orElse: () => ClassTeacher(standardid: 0), // fallback to avoid crash
                );
                int standardId = matchingItem.standardid ?? 0;


                if (selectedStandard == null || selectedStandard!.isEmpty) {
                  ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(content: Text("Please select a standard")),
                  );
                } else if (selectedSection == null || selectedSection!.isEmpty) {
                  ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(content: Text("Please select a section")),
                  );
                } else if (selectedDate == null) {
                  ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(content: Text("Please select a date")),
                  );
                } else {
                  Navigator.push(
                    context,
                    MaterialPageRoute(
                      builder: (context) => AttendanceEntryScreen(
                        selectedStandard: selectedStandard!,
                        selectedSection: selectedSection!,
                        selectedDate:
                        "${selectedDate!.day}-${selectedDate!.month}-${selectedDate!.year}",
                        standardId: standardId,
                      ),
                    ),
                  );

                  setState(() {
                    showList = true;
                  });
                }
              },
              child: Container(
                alignment: Alignment.center,
                padding: EdgeInsets.symmetric(vertical: 12, horizontal: 24),
                decoration: BoxDecoration(
                  color: Color(0xFFED78F8),
                  borderRadius: BorderRadius.circular(14),
                ),
                child: Text(
                  "Submit",
                  style: TextStyle(color: Colors.white, fontSize: 16),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
