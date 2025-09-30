import 'package:flutter/material.dart';
import 'package:flutterprojects/ModelClass/AdminDataResponse.dart';
import 'package:flutterprojects/TimeTableDetailScreen.dart';

import 'Configs/AdminDataHolder.dart';
import 'TimeTableMyClassScreen.dart';


class TimeTableScreen extends StatefulWidget {

  @override
  _TimeTableScreenState createState() => _TimeTableScreenState();
}

class _TimeTableScreenState extends State<TimeTableScreen> {

  String? selectedStandard;
  String? selectedSection;
  String? selectedDayOrder;
  final TextEditingController titleController = TextEditingController();
  final TextEditingController messageController = TextEditingController();

  List<ClassTeacher> classteacherList = AdminDataHolder().classTeacherList;


  List<String> standards = AdminDataHolder().classTeacherList
      .map((e) => e.standardname ?? "")
      .where((name) => name.isNotEmpty)
      .toSet()
      .toList();

  List<String> sections = AdminDataHolder().classTeacherList
      .map((e) => e.section ?? "")
      .where((name) => name.isNotEmpty)
      .toSet()
      .toList();

  final GlobalKey<NavigatorState> navigatorKey = GlobalKey<NavigatorState>();






  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title:  Text('My Classes Timetable'),
      ),

      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Standard Dropdown
            const Text('Standard', style: TextStyle( fontWeight: FontWeight.w600 )),
            const SizedBox(height: 6),
            _buildDropdown(
              hint: "Select standard",
              value: selectedStandard,
              items: standards,
              onChanged: (value) {
                setState(() {
                  selectedStandard = value;
                });
              },
            ),

            const SizedBox(height: 16),

            // Section Dropdown
            const Text('Section', style: TextStyle(fontWeight: FontWeight.w600)),
            const SizedBox(height: 6),
            _buildDropdown(
              hint: "Select Section",
              value: selectedSection,
              items: sections,
              onChanged: (value) {
                setState(() {
                  selectedSection = value;
                });
              },
            ),

            const SizedBox(height: 16),
            // Day Dropdown
            const Text('Day Order', style: TextStyle(fontWeight: FontWeight.w600)),
            const SizedBox(height: 6),
            _buildDropdown(
              hint: "Select Day",
              value: selectedDayOrder,
              items: AdminDataHolder().dayOrderList,
              onChanged: (value) {
                setState(() {
                  selectedDayOrder = value;
                });
              },
            ),

            const SizedBox(height: 16),

            GestureDetector(
              onTap: () {

                if (selectedStandard == null) {
                  ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(content: Text("Please select a standard")),
                  );
                } else if (selectedSection == null) {
                  ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(content: Text("Please select a section")),
                  );
                } else if (selectedDayOrder == null) {
                  ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(content: Text("Please select a day order")),
                  );
                } else {
                  // All validations passed
                  final matchedClass = classteacherList.firstWhere(
                        (e) =>
                    e.standardname == selectedStandard &&
                        e.section == selectedSection,
                    orElse: () => ClassTeacher(standardid: null),
                  );

                  final selectedStandardId = matchedClass.standardid;

                  if (selectedStandardId == null) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(content: Text("Standard ID not found")),
                    );
                    return;
                  }

                  print("test::" + selectedStandard!);
                  print("test::" + selectedSection!);
                  print("test::" + selectedDayOrder!);
                  print("test::" + selectedStandardId.toString());

                  // Proceed with next screen or API
                  Navigator.push(
                    context,
                    MaterialPageRoute(builder: (_) => TimeTableMyClassScreen(selectedStandardId: selectedStandardId, selectedSection: selectedSection! , selectedDayOrder: selectedDayOrder!)),
                  );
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
            )


          ],
        ),
      ),
    );
  }

  Widget _buildDropdown({
    required String hint,
    required String? value,
    required List<String> items,
    required void Function(String?) onChanged,
  }) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12),
      decoration: BoxDecoration(
        color: Colors.white,
        border: Border.all(color: Colors.grey.shade300),
        borderRadius: BorderRadius.circular(10),
      ),
      child: DropdownButton<String>(
        value: value,
        hint: Text(hint),
        isExpanded: true,
        underline: const SizedBox(),
        items: items.map((String val) {
          return DropdownMenuItem<String>(
            value: val,
            child: Text(val),
          );
        }).toList(),
        onChanged: onChanged,
      ),
    );
  }

}
