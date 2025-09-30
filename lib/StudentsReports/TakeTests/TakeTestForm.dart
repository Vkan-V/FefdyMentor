import 'dart:io';

import 'package:flutter/material.dart';
import 'package:flutterprojects/StudentsReports/TakeTests/TakeTestStudentListScreen.dart';

import '../../Configs/AdminDataHolder.dart';
import '../../ModelClass/AdminDataResponse.dart';
import '../../ModelClass/ChapterListResponse.dart';


class TakeTestForm extends StatefulWidget {


  @override
  State<TakeTestForm> createState() => _TakeTestFormState();
}

class _TakeTestFormState extends State<TakeTestForm> {


  String? selectedStandard;
  String? selectedSection;
  String? selectedSubject;
  String? selectedBookType;
  String? selectedChapter;

  int? selectedStandardId;
  int? selectedSubjectId;
  int? selectedBookTypeId;
  int? selectedChapterId;

  List<File> selectedImages = [];


  List<String> standards = [];
  List<String> sections = [];
  List<String> subjectList = [];
  List<String> bookTypeList = [];
  List<Chapter> chapters = []; // Full objects (to get id later)
  List<String> chapterList = []; // Only names for dropdown


  final List<OtherClass> otherClassesList = AdminDataHolder().otherClassesList;

  @override
  void initState() {
    super.initState();
    print("selectedSection::::listMian${otherClassesList}");

    final uniqueStandards = otherClassesList.map((e) => e.standardname!).toSet();
    standards = uniqueStandards.toList();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text("Take Test Form")),

        body: SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // Standard Dropdown
              _buildLabel('Standard'),
              _buildDropdown(
                hint: "Select standard",
                value: selectedStandard,
                items: standards,
                onChanged: (value) {
                  setState(() {
                    selectedStandard = value;
                    selectedSection = null;
                    selectedSubject = null;
                    selectedBookType = null;
                    subjectList.clear();
                    bookTypeList.clear();

                    final filtered = otherClassesList.where((e) => e.standardname == value).toList();
                    selectedStandardId = filtered.first.standardid;
                    sections = filtered.map((e) => e.section!).toSet().toList();
                  });
                },
              ),
              _buildLabel('Section'),
              _buildDropdown(
                hint: "Select section",
                value: selectedSection,
                items: sections,
                onChanged: (value) {
                  setState(() {
                    selectedSection = value;
                    selectedSubject = null;
                    selectedBookType = null;
                    bookTypeList.clear();

                    final filtered = otherClassesList.where((e) => e.standardname == selectedStandard && e.section == selectedSection).toList();
                    subjectList = filtered.map((e) => e.subjectname!).toSet().toList();
                  });
                },
              ),
              _buildLabel('Subject'),
              _buildDropdown(
                hint: "Select subject",
                value: selectedSubject,
                items: subjectList,
                onChanged: (value) {
                  setState(() {
                    selectedSubject = value;
                    selectedBookType = null;

                    final match = otherClassesList.firstWhere((e) =>
                    e.standardname == selectedStandard &&
                        e.section == selectedSection &&
                        e.subjectname == value);

                    selectedSubjectId = match.test_report_sub;
                    bookTypeList = match.bookType?.map((e) => e.booktype!).toList() ?? [];
                  });
                },
              ),

              const SizedBox(height: 16),

              GestureDetector(

                onTap: () {
                  if (selectedStandardId == null || selectedStandard?.isEmpty == true) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(content: Text("Please select a Standard") ,backgroundColor: Color(0xFFED78F8)),
                    );
                    return;
                  }

                  if (selectedSection == null || selectedSection!.isEmpty) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(content: Text("Please select a Section"),backgroundColor: Color(0xFFED78F8)),
                    );
                    return;
                  }

                  if (selectedSubjectId == null || selectedSubject?.isEmpty == true) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(content: Text("Please select a Subject"),backgroundColor: Color(0xFFED78F8)),
                    );
                    return;
                  }

                  print("selectedSubjectId::::3333${selectedSubjectId}");
                  print("selectedStandardId::::3333${selectedStandardId}");
                  print("selectedSection::::3333${selectedSection}");


                  // All values selected, proceed to next screen
                  Navigator.push(
                    context,
                    MaterialPageRoute(
                      builder: (_) => TakeTestStudentListScreen(
                        standardId: selectedStandardId!,
                        section: selectedSection!,
                        subjectId: selectedSubjectId!,
                      ),
                    ),
                  );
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
        )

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


  Widget _buildLabel(String title) {
    return Padding(
      padding: const EdgeInsets.only(top: 16, bottom: 6),
      child: Text(title, style: TextStyle(fontWeight: FontWeight.w600)),
    );
  }


}
