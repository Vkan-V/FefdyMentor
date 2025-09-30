import 'package:flutter/material.dart';
import 'package:flutterprojects/StudentsReports/HomeWorkListScreen.dart';

import '../Configs/AdminDataHolder.dart';
import '../Configs/Constants.dart';
import '../GetSet.dart';
import '../ModelClass/AdminDataResponse.dart';
import '../ModelClass/ChapterListResponse.dart';
import '../network/Repository.dart';


class HomeWorkFormScreen extends StatefulWidget {

  @override
  State<HomeWorkFormScreen> createState() => _HomeWorkFormScreenState();
}

class _HomeWorkFormScreenState extends State<HomeWorkFormScreen> {

  String? selectedStandard;
  String? selectedSection;
  String? selectedSubject;
  String? selectedBookType;
  String? selectedChapter;

  int? selectedStandardId;
  int? selectedSubjectId;
  int? selectedBookTypeId;
  int? selectedChapterId;

/*  List<File> selectedImages = [];*/


  List<String> standards = [];
  List<String> sections = [];
  List<String> subjectList = [];
  List<String> bookTypeList = [];
  List<Chapter> chapters = []; // Full objects (to get id later)
  List<String> chapterList = []; // Only names for dropdown

  String? selectedBatch;
  int? selectedBatchId;
  List<String> batchDropdownItems = [];


  final List<OtherClass> otherClassesList = AdminDataHolder().otherClassesList;
  final List<BatchDetail> batchList = AdminDataHolder().batchDetailsList;
  final Repository repository = Repository();
  bool isLoading = false;
  final GlobalKey<NavigatorState> navigatorKey = GlobalKey<NavigatorState>();


  @override
  void initState() {
    super.initState();
    final uniqueStandards = otherClassesList.map((e) => e.standardname!).toSet();
    standards = uniqueStandards.toList();
    batchDropdownItems = batchList.map((b) => b.batch!).toList();
    print("batchList Response:: ${batchList}");
  }

  Future<void> getChaptersApi(int standardId, int subjectId, int bookTypeId) async {
    setState(() => isLoading = true);

    try {
      final response = await repository.getChapters(
        GetSet.accessToken,
        standardId,
        subjectId,
        bookTypeId,
      );
      print("profile Response:: ${response}");

      if (response.status == 200 && response.chapters != null) {
        setState(() {
          chapters = response.chapters!;
          chapterList = chapters.map((c) => c.chaptername).toList();
        });
      } else {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(response.message ?? "No chapters found")),
        );
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("GetChapters failed: $e")),
      );
    } finally {
      setState(() => isLoading = false);
    }
  }


  @override
  Widget build(BuildContext context) {
    return Scaffold(

      appBar: AppBar(title: Text("Home work report form"),),
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [


            _buildLabel('Batch'),
            _buildDropdown(
              hint: "Select batch",
              value: selectedBatch,
              items: batchDropdownItems,
              onChanged: (value) {
                setState(() {
                  selectedBatch = value;

                  // Get batch ID from name
                  final matched = batchList.firstWhere(
                        (b) => b.batch == value,
                    orElse: () => BatchDetail(id: 0, batch: '', isCurrent: ''),
                  );

                  selectedBatchId = matched.id;
                  print("Selected Batch ID: $selectedBatchId");
                });
              },
            ),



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

                  selectedSubjectId = match.subjectid;
                  bookTypeList = match.bookType?.map((e) => e.booktype!).toList() ?? [];
                });
              },
            ),
            _buildLabel('Book Type'),

            _buildDropdown(
              hint: "Select book type",
              value: selectedBookType,
              items: bookTypeList,
              onChanged: (value) async {
                setState(() {
                  selectedBookType = value;
                  selectedChapter = null;
                  selectedBookTypeId = null; // reset before reassigning
                  chapterList.clear();
                });

                // Find IDs for API call
                final selected = otherClassesList.firstWhere(
                      (e) =>
                  e.standardname == selectedStandard &&
                      e.section == selectedSection &&
                      e.subjectname == selectedSubject,
                  orElse: () => OtherClass(),
                );

                final book = selected.bookType?.firstWhere(
                      (e) => e.booktype == value,
                  orElse: () => BookType(id: null),
                );

                if (selected.standardid != null &&
                    selected.subjectid != null &&
                    book?.id != null) {
                  setState(() {
                    selectedBookTypeId = book!.id;
                  });

                  await getChaptersApi(
                    selected.standardid!,
                    selected.subjectid!,
                    book!.id!,
                  );
                }
              },
            ),

            const SizedBox(height: 20),

            const Text('Chapter', style: TextStyle(fontWeight: FontWeight.w600)),
            const SizedBox(height: 6),
            _buildDropdown(
              hint: "Select chapter",
              value: selectedChapter,
              items: chapterList,
              onChanged: (value) {
                setState(() {
                  selectedChapter = value;

                  // Find and assign the chapter ID
                  final selectedChapterObj = chapters.firstWhere(
                        (chapter) => chapter.chaptername == value,
                    orElse: () => Chapter(id: 0, chaptername: ''),
                  );
                  selectedChapterId = selectedChapterObj.id;

                  print("Selected Chapter ID: $selectedChapterId");
                });
              },
            ),

            const SizedBox(height: 20),


            GestureDetector(
              onTap: () {
                if (selectedBatchId == null || selectedBatchId == 0) {
                  showError("Please select a batch");
                  return;
                }
                if (selectedStandardId == null || selectedStandardId == 0) {
                  showError("Please select a standard");
                  return;
                }
                if (selectedSection == null || selectedSection!.isEmpty) {
                  showError("Please select a section");
                  return;
                }
                if (selectedSubjectId == null || selectedSubjectId == 0) {
                  showError("Please select a subject");
                  return;
                }
                if (selectedBookTypeId == null || selectedBookTypeId == 0) {
                  showError("Please select a book type");
                  return;
                }
                if (selectedChapterId == null || selectedChapterId == 0) {
                  showError("Please select a chapter");
                  return;
                }

                print("Batch ID       : $selectedBatchId");
                print("Standard ID    : $selectedStandardId");
                print("Section        : $selectedSection");
                print("Subject ID     : $selectedSubjectId");
                print("Book Type ID   : $selectedBookTypeId");
                print("Chapter ID     : $selectedChapterId");

                Navigator.push(
                  context,
                  MaterialPageRoute(builder: (context) => HomeWorkListScreen(selectedBatchId: selectedBatchId.toString(), selectedStandardId: selectedStandardId.toString(), selectedSection: selectedSection.toString(), selectedSubjectId: selectedSubjectId.toString(),selectedBookTypeId: selectedBookTypeId.toString(),selectedChapterId: selectedChapterId.toString())),
                );

              },


              child: Container(
                alignment: Alignment.center,
                padding: EdgeInsets.symmetric(vertical: 12, horizontal: 24),
                decoration: BoxDecoration(
                  color: Color(0xFFED78F8),
                  borderRadius: BorderRadius.circular(14),
                ),
                child: Text("Submit", style: TextStyle(color: Colors.white, fontSize: 16)),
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



  Widget _buildLabel(String title) {
    return Padding(
      padding: const EdgeInsets.only(top: 16, bottom: 6),
      child: Text(title, style: TextStyle(fontWeight: FontWeight.w600)),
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
