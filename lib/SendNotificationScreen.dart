import 'package:flutter/material.dart';
import 'package:flutterprojects/GetSet.dart';
import 'package:flutterprojects/SendNotifyStudentListScreen.dart';
import 'package:flutterprojects/network/Repository.dart';
import 'package:permission_handler/permission_handler.dart';
import 'package:image_picker/image_picker.dart';
import 'dart:io';
import 'package:device_info_plus/device_info_plus.dart';
import 'dart:convert';
import 'Configs/AdminDataHolder.dart';
import 'ModelClass/AdminDataResponse.dart';



class SendNotificationScreen extends StatefulWidget {
  const SendNotificationScreen({Key? key}) : super(key: key);

  @override
  State<SendNotificationScreen> createState() => _SendNotificationScreenState();
}

class _SendNotificationScreenState extends State<SendNotificationScreen> {

  String? selectedStandard;
  String? selectedSection;
  final TextEditingController titleController = TextEditingController();
  final TextEditingController messageController = TextEditingController();

  String _pickedFile = '';
  final Repository repository = Repository();
  bool isLoading = false;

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

  final GlobalKey<NavigatorState> navigatorKey = GlobalKey<NavigatorState>();


  Future<bool> isAndroid13OrAbove() async {
    if (!Platform.isAndroid) return false;
    final deviceInfo = DeviceInfoPlugin();
    final androidInfo = await deviceInfo.androidInfo;
    return androidInfo.version.sdkInt >= 33;
  }

  Future<void> pickImageWithPermission() async {
    try {
      PermissionStatus status;

      if (Platform.isIOS) {
        status = await Permission.photos.request();

        if (!status.isGranted) {
          // Show rationale dialog
          await showDialog(
            context: navigatorKey.currentContext!,
            builder: (context) => AlertDialog(
              title: Text("Photo Permission Needed"),
              content: Text(
                "To select an image, please allow photo access from Settings.",
              ),
              actions: [
                TextButton(
                  onPressed: () => Navigator.pop(context),
                  child: Text("Cancel"),
                ),
                TextButton(
                  onPressed: () {
                    openAppSettings();
                    Navigator.pop(context);
                  },
                  child: Text("Open Settings"),
                ),
              ],
            ),
          );
          return;
        }

      } else if (Platform.isAndroid) {
        final is13OrAbove = await isAndroid13OrAbove();

        if (is13OrAbove) {
          status = await Permission.photos.request(); // For Android 13+
        } else {
          status = await Permission.storage.request(); // For Android <13
        }

        if (!status.isGranted) {
          await showDialog(
            context: navigatorKey.currentContext!,
            builder: (context) => AlertDialog(
              title: Text("Storage Permission Needed"),
              content: Text(
                "To select an image, please allow storage access from Settings.",
              ),
              actions: [
                TextButton(
                  onPressed: () => Navigator.pop(context),
                  child: Text("Cancel"),
                ),
                TextButton(
                  onPressed: () {
                    openAppSettings();
                    Navigator.pop(context);
                  },
                  child: Text("Open Settings"),
                ),
              ],
            ),
          );
          return;
        }
      }

      // Pick image
      final XFile? file = await ImagePicker().pickImage(source: ImageSource.gallery);
      if (file != null) {
        _pickedFile = file.path;
        print("Picked file: $_pickedFile");
      } else {
        print("User cancelled image picking");
      }

    } catch (e) {
      _pickedFile = e.toString();
      print("Error picking image: $_pickedFile");
    }
  }


  Future<void> sendNotificationToStudents() async {
    String standard = "13";
    String section = "A";

    List<String> studentIds = [

      "12" ,
      "13" ,
      "14" ,
      "13" ,
      "15" ,
      "16" ,

    ];

    String jsonEncoded = jsonEncode(studentIds);
    print("jsonEncoded:::${jsonEncoded}");


    setState(() => isLoading = true);

    try {

      print("sendNotificationToStudents:::"+ GetSet.accessToken);
      var response = await repository.sendNotificationToStudents(
        GetSet.accessToken,
          jsonEncoded
      );

      print("sendNotificationToStudents:::${response}");


      setState(() => isLoading = false);

    } catch (e) {
      setState(() => isLoading = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("Profile failed: $e")),
      );
    }
  }

  @override
  void initState() {
    super.initState();
    Future.delayed(Duration(milliseconds: 500), () {
      setState(() {
        initializeDropdownData();
      });
    });
  }



  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title:  Text('Send Notification'),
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
              hint: "Select Standard",
              value: selectedStandard,
              items: standards,
              onChanged: (value) {
                setState(() {
                  selectedStandard = value;
                  updateSectionsForStandard(value!);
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

            // Title TextField
            const Text('Title', style: TextStyle(fontWeight: FontWeight.w600)),
            const SizedBox(height: 6),
            _buildTextField(titleController, "Title"),

            const SizedBox(height: 16),

            // Message TextField
            const Text('Message', style: TextStyle(fontWeight: FontWeight.w600)),
            const SizedBox(height: 6),
            _buildTextField(messageController, "Message", maxLines: 5),

            const SizedBox(height: 20),

            /*// Choose Files Button (Just UI)
            GestureDetector(
              onTap: () {
                pickImageWithPermission();
              } ,

              child: Container(
                width: double.infinity,
                padding: const EdgeInsets.symmetric(vertical: 14),
                decoration: BoxDecoration(
                  border: Border.all(color: Colors.deepOrange),
                  borderRadius: BorderRadius.circular(10),
                ),
                child: const Center(
                  child: Text(
                    'Choose Files....',
                    style: TextStyle(
                      color: Colors.deepOrange,
                      fontWeight: FontWeight.w500,
                    ),
                  ),
                ),
              ),
            ),
            const SizedBox(height: 20),*/

            GestureDetector(
              onTap: () {
                String? standardId = selectedStandard;
                String? sectionId = selectedSection;
                String title = titleController.text.trim();
                String message = messageController.text.trim();

                print("standardId::$standardId");
                print("sectionId::$sectionId");
                print("title::$title");
                print("message::$message");


                if (standardId == null || standardId.isEmpty) {
                  _showError("Please select a standard.");
                } else if (sectionId == null || sectionId.isEmpty) {
                  _showError("Please select a section.");
                } else if (title.isEmpty) {
                  _showError("Please enter a title.");
                } else if (message.isEmpty) {
                  _showError("Please enter a message.");
                } else {

                  final matchedClass = classTeacherList.firstWhere(
                        (e) =>
                    e.standardname == selectedStandard &&
                        e.section == selectedSection,
                    orElse: () => ClassTeacher(standardid: null),
                  );

                  final selectedStandardId = matchedClass.standardid;
                  print("selectedStandardId::11::$selectedStandardId");


                  ScaffoldMessenger.of(context).showSnackBar(

                    SnackBar(
                      content: const Text(
                        "Notification sent successfully!",
                        style: TextStyle(color: Colors.white),
                      ),
                      backgroundColor: Color(0xFFED78F8), // your pink color
                      duration: const Duration(seconds: 2),
                    ),

                  );

                  // Call your real send logic here
                  // sendNotificationToStudents();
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

  Widget _buildTextField(TextEditingController controller, String hint,
      {int maxLines = 1}) {
    return TextField(
      controller: controller,
      maxLines: maxLines,
      decoration: InputDecoration(
        hintText: hint,
        filled: true,
        fillColor: Colors.white,
        contentPadding: const EdgeInsets.all(12),
        border: OutlineInputBorder(
          borderRadius: BorderRadius.circular(10),
          borderSide: BorderSide(color: Colors.grey.shade300),
        ),
      ),
    );
  }


  void _showError(String message) {
    ScaffoldMessenger.of(context).showSnackBar(
      SnackBar(
        content: Text(message),
        backgroundColor: Color(0xFFED78F8),
      ),
    );
  }



}
