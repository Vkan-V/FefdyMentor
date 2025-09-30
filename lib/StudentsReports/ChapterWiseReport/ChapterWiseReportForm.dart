import 'package:flutter/material.dart';
import 'package:flutterprojects/Configs/AdminDataHolder.dart';
import 'package:flutterprojects/ModelClass/AdminDataResponse.dart';
import 'package:flutterprojects/ModelClass/ChapterListResponse.dart';
import 'package:flutterprojects/ModelClass/ContentItemModel.dart';
import '../../Configs/Constants.dart';
import '../../GetSet.dart';
import '../../network/Repository.dart';
import 'ChapterWiseStudentList.dart';

class ChapterWiseReportForm extends StatefulWidget {
  @override
  State<ChapterWiseReportForm> createState() => _ChapterWiseReportFormState();
}

class _ChapterWiseReportFormState extends State<ChapterWiseReportForm> {
  String? selectedStandard;
  String? selectedSection;
  String? selectedSubject;
  String? selectedReportType;
  String? selectedBookType;
  String? selectedChapter;

  int? selectedStandardId ;
  int? selectedSubjectId ;
  int? selectedBookTypeId ;

  List<String> standards = [];
  List<String> reportTypeList = ["Class teacher wise", "Subject Teacher wise"];
  List<String> subjectList = [];
  List<String> bookTypeList = [];

  List<Chapter> chapterObjects = []; // holds full objects with id and name
  List<String> chapterNames = [];    // only names for dropdown
  String? selectedChapterName;
  int? selectedChapterId;

  final Repository repository = Repository();
  bool isLoading = false;

  List<ClassTeacher> classteacherList = AdminDataHolder().classTeacherList;
  List<OtherClass> otherClassList = AdminDataHolder().otherClassesList;

  @override
  void initState() {
    super.initState();
    print("accesstoken::11${classteacherList}");
    print("accesstoken::22${otherClassList}");


  }



  Future<void> getChaptersApi(int standardId, int subjectId, int bookTypeId) async {
    setState(() => isLoading = true);

    try {
      final response = await repository.getChapters(GetSet.accessToken, standardId, subjectId, bookTypeId);

      if (response.status == 200 && response.chapters != null) {
        setState(() {
          chapterObjects = response.chapters!;
          chapterNames = chapterObjects.map((chapter) => chapter.chaptername).toList();
          selectedChapterName = null;
          selectedChapterId = null;
        });
      } else {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(response.message ?? Constants.falseMessage)));
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text("GetChapters failed: $e")));
    } finally {
      setState(() => isLoading = false);
    }
  }

  List<String> getSectionsForStandard(String standard) {
    return classteacherList
        .where((e) => e.standardname == standard)
        .map((e) => e.section ?? "")
        .where((s) => s.isNotEmpty)
        .toSet()
        .toList();
  }


  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text("Chapter Wise Form")),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            buildLabel("Report Type"),
            _buildDropdown(
              hint: "Select report type",
              value: selectedReportType,
              items: reportTypeList,
                onChanged: (value) {
                  setState(() {
                    selectedReportType = value;

                    if (selectedReportType == "Class teacher wise") {
                      final classTeacher = classteacherList.isNotEmpty ? classteacherList.first : null;
                      if (classTeacher != null) {
                        selectedStandard = classTeacher.standardname;
                        selectedStandardId = classTeacher.standardid;

                        final availableSections = getSectionsForStandard(selectedStandard!);
                        selectedSection = availableSections.isNotEmpty ? availableSections.first : null;

                        standards = classteacherList.map((e) => e.standardname).whereType<String>().toSet().toList();
                        subjectList = getSubjectsForClass(selectedStandard!, selectedSection!);
                      }
                    } else {
                      // Subject Teacher Wise
                      standards = otherClassList.map((e) => e.standardname ?? "").where((s) => s.isNotEmpty).toSet().toList();
                      selectedStandard = null;
                      selectedSection = null;
                      selectedSubject = null;
                      selectedBookType = null;
                      subjectList = [];
                      bookTypeList = [];
                    }
                  });
                },

            ),

            const SizedBox(height: 16),
            buildLabel("Standard"),
            _buildDropdown(
              hint: "Select standard",
              value: standards.contains(selectedStandard) ? selectedStandard : null,
              items: standards,
                onChanged: (value) {
                  setState(() {
                    selectedStandard = value;

                    if (selectedReportType == "Class teacher wise") {
                      final match = classteacherList.firstWhere(
                            (ct) => ct.standardname == value,
                        orElse: () => ClassTeacher(standardid: 0, standardname: '', section: ''),
                      );
                      selectedStandardId = match.standardid;

                      selectedSection = null;
                      subjectList = [];
                      bookTypeList = [];
                    } else {
                      final match = otherClassList.firstWhere(
                            (oc) => oc.standardname == value,
                        orElse: () => OtherClass(id: 0, standardname: '', section: '', subjectname: ''),
                      );
                      selectedStandardId = match.standardid;

                      selectedSection = null;
                      subjectList = [];
                      bookTypeList = [];
                    }
                  });
                },

            ),

            const SizedBox(height: 16),
            buildLabel("Section"),
            _buildDropdown(
              hint: "Select section",
              value: selectedSection,
              items: selectedStandard != null
                  ? (selectedReportType == "Class teacher wise"
                  ? getSectionsForStandard(selectedStandard!)
                  : otherClassList
                  .where((e) => e.standardname == selectedStandard)
                  .map((e) => e.section ?? "")
                  .where((s) => s.isNotEmpty)
                  .toSet()
                  .toList())
                  : [],
              onChanged: (value) {
                setState(() {
                  selectedSection = value;
                  selectedSubject = null;
                  bookTypeList = [];

                  subjectList = (selectedReportType == "Class teacher wise")
                      ? getSubjectsForClass(selectedStandard!, selectedSection!)
                      : otherClassList
                      .where((e) => e.standardname == selectedStandard && e.section == selectedSection)
                      .map((e) => e.subjectname ?? "")
                      .toSet()
                      .toList();
                });
              },

            ),


            const SizedBox(height: 16),
            buildLabel("Subject"),
            _buildDropdown(
              hint: "Select subject",
              value: subjectList.contains(selectedSubject) ? selectedSubject : null,
              items: subjectList,
                onChanged: (value) {
                  setState(() {
                    selectedSubject = value;

                    if (selectedReportType == "Class teacher wise") {
                      final match = otherClassList.firstWhere(
                            (oc) => oc.standardname == selectedStandard && oc.section == selectedSection && oc.subjectname == value,
                        orElse: () => OtherClass(id: 0, standardname: '', section: '', subjectname: ''),
                      );
                      selectedSubjectId = match.subjectid;
                      bookTypeList = getBookTypesForSubject(selectedStandard!, selectedSection!, selectedSubject!);
                    } else {
                      final match = otherClassList.firstWhere(
                            (oc) => oc.standardname == selectedStandard && oc.section == selectedSection && oc.subjectname == value,
                        orElse: () => OtherClass(id: 0, standardname: '', section: '', subjectname: ''),
                      );
                      selectedSubjectId = match.subjectid;
                      bookTypeList = match.bookType?.map((bt) => bt.booktype ?? "").toList() ?? [];
                    }
                  });
                },

            ),

            const SizedBox(height: 16),
            buildLabel("Book Type"),
            _buildDropdown(
              hint: "Select book type",
              value: bookTypeList.contains(selectedBookType) ? selectedBookType : null,
              items: bookTypeList,
              onChanged: (value) {
                setState(() {
                  selectedBookType = value;

                  final match = otherClassList.firstWhere(
                        (oc) => oc.standardname == selectedStandard && oc.section == selectedSection && oc.subjectname == selectedSubject,
                    orElse: () => OtherClass(id: 0, standardname: '', section: '', subjectname: ''),
                  );

                  final matchBT = match.bookType?.firstWhere(
                        (bt) => bt.booktype == value,
                    orElse: () => BookType(id: 0, booktype: ''),
                  );

                  selectedBookTypeId = matchBT?.id ?? 0;
                });

                if (selectedStandardId != null && selectedSubjectId != null && selectedBookTypeId != null) {
                  getChaptersApi(selectedStandardId!, selectedSubjectId!, selectedBookTypeId!);
                }
              },

            ),

            const SizedBox(height: 16),
            buildLabel("Chapter"),
            _buildDropdown(
              hint: "Select chapter",
              value: selectedChapterName,
              items: chapterNames,
              onChanged: (value) {
                setState(() {
                  selectedChapterName = value;

                  // Get ID of selected chapter
                  final selectedChapter = chapterObjects.firstWhere(
                        (chapter) => chapter.chaptername == value,
                    orElse: () => Chapter(id: 0, chaptername: ''),
                  );

                  selectedChapterId = selectedChapter.id;

                  print("✅ Selected Chapter Name: $selectedChapterName");
                  print("✅ Selected Chapter ID: $selectedChapterId");
                });
              },
            ),


            const SizedBox(height: 20),
            Center(
              child: GestureDetector(

                onTap: () {
                  if (selectedReportType == null || selectedReportType!.isEmpty) {
                    showError("Please select report type");
                    return;
                  }

                  if (selectedStandard == null || selectedStandard!.isEmpty) {
                    showError("Please select standard");
                    return;
                  }

                  if (selectedSection == null || selectedSection!.isEmpty) {
                    showError("Please select section");
                    return;
                  }

                  if (selectedSubject == null || selectedSubject!.isEmpty) {
                    showError("Please select subject");
                    return;
                  }

                  if (selectedBookType == null || selectedBookType!.isEmpty) {
                    showError("Please select book type");
                    return;
                  }

                  if (selectedChapterName == null || selectedChapterName!.isEmpty) {
                    showError("Please select chapter");
                    return;
                  }

                  // All validations passed —> Proceed

                  print("✅ All validations passed");

                  Navigator.push(
                    context,
                    MaterialPageRoute(
                      builder: (_) => ChapterWiseStudentList(
                        chapterId: selectedChapterId.toString(),
                        standardId: selectedStandardId.toString(),
                        section: selectedSection.toString(),
                      ),
                    ),
                  );
                }
,


                child: Container(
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
            )
          ],
        ),
      ),
    );
  }

  void showError(String message) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(message), backgroundColor:Color(0xFFED78F8)),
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
        value: items.contains(value) ? value : null,
        hint: Text(hint),
        isExpanded: true,
        underline: const SizedBox(),
        items: items.toSet().map((String val) {
          return DropdownMenuItem<String>(
            value: val,
            child: Text(val),
          );
        }).toList(),
        onChanged: onChanged,
      ),
    );
  }

  Widget buildLabel(String text) => Text(text, style: TextStyle(fontWeight: FontWeight.w600));

  List<String> getSubjectsForClass(String standard, String section) {
    return otherClassList
        .where((e) => e.standardname == standard && e.section == section)
        .map((e) => e.subjectname ?? "")
        .toSet()
        .toList();
  }

  List<String> getBookTypesForSubject(String standard, String section, String subject) {
    return otherClassList
        .where((e) =>
    e.standardname == standard &&
        e.section == section &&
        e.subjectname == subject)
        .expand((e) => e.bookType ?? <BookType>[])
        .map<String>((bt) => bt.booktype ?? "")
        .where((bt) => bt.isNotEmpty)
        .toSet()
        .toList();
  }
}
