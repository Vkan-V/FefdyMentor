import 'dart:io';

import 'package:file_picker/file_picker.dart';
import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';
import 'package:permission_handler/permission_handler.dart';
import 'package:photo_manager/photo_manager.dart';

import 'Configs/AdminDataHolder.dart';
import 'GetSet.dart';
import 'ModelClass/AdminDataResponse.dart';
import 'ModelClass/ChapterListResponse.dart';
import 'network/Repository.dart';

class CreateHomeWorkScreen extends StatefulWidget {

  @override
  State<CreateHomeWorkScreen> createState() => _CreateHomeWorkScreenState();
}

class _CreateHomeWorkScreenState extends State<CreateHomeWorkScreen> {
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
  final Repository repository = Repository();
  bool isLoading = false;
  TextEditingController titleController = TextEditingController();
  TextEditingController messageController = TextEditingController();
  File? _selectedImage;


  @override
  void initState() {
    super.initState();
    final uniqueStandards = otherClassesList.map((e) => e.standardname!).toSet();
    standards = uniqueStandards.toList();
  }

  Future<void> requestAndPickFiles() async {
    bool isGranted = false;

    if (Platform.isAndroid) {
      // Android permission handling
      if (await Permission.photos.request().isGranted) {
        isGranted = true;
      } else if (await Permission.storage.request().isGranted) {
        isGranted = true;
      } else {
        final managePermission = await Permission.manageExternalStorage.request();
        isGranted = managePermission.isGranted;
      }
    } else if (Platform.isIOS) {
      final PermissionState ps = await PhotoManager.requestPermissionExtend();

      if (ps.isAuth || ps.hasAccess) {
        isGranted = true;
      } else {
        // Limited/Rejected
        PhotoManager.openSetting();
      }
    }


    // ✅ Pick images (same for Android & iOS)
    final result = await FilePicker.platform.pickFiles(
      type: FileType.image,
      allowMultiple: true,
    );

    if (result != null) {
      setState(() {
        selectedImages.addAll(
          result.paths
              .whereType<String>()
              .map((path) => File(path))
              .toList(),
        );
      });
    }

  }


  Future<void> _pickImage() async {
    try {
      final ImagePicker picker = ImagePicker();
      final pickedFile = await picker.pickImage(source: ImageSource.gallery);

      if (pickedFile != null && mounted) {
        File originalFile = File(pickedFile.path);


      /*  int fileSizeInKB = finalFile.lengthSync() ~/ 1024;
        if (fileSizeInKB > 2048) {
          finalFile = await _compressImage(originalFile);
        }
*/
        setState(() {
          _selectedImage = originalFile;
        });

        print("Image selected: ${_selectedImage!.path}");
        print("Image size: ${_selectedImage!.lengthSync() / 1024} KB");

      } else {
        if (mounted) {

        }
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text("Failed to pick image: $e")),
        );
      }
    }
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
      body: SingleChildScrollView(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [

            //_buildLabel('Standard'),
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
            const SizedBox(height: 10),


            //  _buildLabel('Section'),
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
            const SizedBox(height: 10),
           // _buildLabel('Subject'),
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
           // _buildLabel('Book Type'),
            const SizedBox(height: 10),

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

            const SizedBox(height: 10),

           // const Text('Chapter', style: TextStyle(fontWeight: FontWeight.w600)),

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

            Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [

                ElevatedButton(
                  onPressed: requestAndPickFiles,
                  child: Text("Choose Files"),
                ),

                SizedBox(height: 10),

                if (selectedImages.isNotEmpty)
                  SizedBox(
                    height: 70,
                    child: ListView.builder(
                      scrollDirection: Axis.horizontal,
                      itemCount: selectedImages.length,
                      itemBuilder: (context, index) {
                        final file = selectedImages[index];
                        return Padding(
                          padding: const EdgeInsets.only(right: 8.0),
                          child: ClipRRect(
                            borderRadius: BorderRadius.circular(12),
                            child: Image.file(
                              file,
                              width: 60,
                              height: 60,
                              fit: BoxFit.cover,
                            ),
                          ),
                        );
                      },
                    ),
                  ),
              ],
            )
,


            const SizedBox(height: 10),

           // _buildLabel('Title'),
            TextField(
              controller: titleController,
              decoration: InputDecoration(
                hintText: "Enter title",
                hintStyle: TextStyle(color: Colors.black.withOpacity(0.6)), // matches dropdown text style
                filled: true,
                fillColor: Colors.white, // background same as dropdown
                contentPadding: EdgeInsets.symmetric(horizontal: 12, vertical: 14),
                enabledBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(8),
                  borderSide: BorderSide(color: Colors.grey.shade400, width: 1),
                ),
                focusedBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(8),
                  borderSide: BorderSide(color: Colors.black, width: 1),
                ),
              ),
            ),

            const SizedBox(height: 10),

           // _buildLabel('Message'),
            TextField(
              controller: messageController,
              maxLines: 2,
              decoration: InputDecoration(
                hintText: "Enter message",
                hintStyle: TextStyle(color: Colors.black.withOpacity(0.6)), // matches dropdown text style
                filled: true,
                fillColor: Colors.white, // background same as dropdown
                contentPadding: EdgeInsets.symmetric(horizontal: 12, vertical: 14),
                enabledBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(8),
                  borderSide: BorderSide(color: Colors.grey.shade400, width: 1),
                ),
                focusedBorder: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(8),
                  borderSide: BorderSide(color: Colors.black, width: 1),
                ),
              ),
            ),


            const SizedBox(height: 10),

            GestureDetector(

              onTap: () {
                if (selectedStandardId == null || selectedStandardId!.toString().isEmpty) {
                  _showSnackBar(context, "Choose standard");
                }
                else if (selectedSection == null || selectedSection!.isEmpty) {
                  _showSnackBar(context, "Choose section");
                }
                else if (selectedSubjectId == null || selectedSubjectId!.toString().isEmpty) {
                  _showSnackBar(context, "Choose subject");
                }
                else if (selectedBookTypeId == null || selectedBookTypeId!.toString().isEmpty) {
                  _showSnackBar(context, "Choose book type");
                }
                else if (selectedChapterId == null || selectedChapterId!.toString().isEmpty) {
                  _showSnackBar(context, "Choose chapter");
                }
                else if (titleController.text.trim().isEmpty) {
                  _showSnackBar(context, "Enter title");
                }
                else if (messageController.text.trim().isEmpty) {
                  _showSnackBar(context, "Enter message");
                }
                else {
                  // ✅ All validations passed, submit data here
                  print("Standard ID: $selectedStandardId");
                  print("Section: $selectedSection");
                  print("Subject ID: $selectedSubjectId");
                  print("Book Type ID: $selectedBookTypeId");
                  print("Chapter ID: $selectedChapterId");
                  print("Title: ${titleController.text}");
                  print("Message: ${messageController.text}");

                  ScaffoldMessenger.of(context).showSnackBar(
                    SnackBar(
                      content: const Text(
                        "Homework sent successfully!",
                        style: TextStyle(color: Colors.white),
                      ),
                      backgroundColor: Color(0xFFED78F8),
                      duration: const Duration(seconds: 2),
                    ),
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
                child: Text("Submit", style: TextStyle(color: Colors.white, fontSize: 16)),
              ),
            )
          ],
        ),
      ),
    );
  }

  // Helper method
  void _showSnackBar(BuildContext context, String message) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(content: Text(message)),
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