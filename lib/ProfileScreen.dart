import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutterprojects/Configs/AppConfig.dart';
import 'package:flutterprojects/Configs/Constants.dart';
import 'package:flutterprojects/GetSet.dart';
import 'package:flutterprojects/network/Repository.dart';
import 'package:image_picker/image_picker.dart';
import 'package:photo_manager/photo_manager.dart';
import 'Configs/AlertDialogHelper.dart';
import 'Configs/ClearData.dart';
import 'Configs/LoaderHelper.dart';
import 'package:flutter_image_compress/flutter_image_compress.dart';
import 'package:path_provider/path_provider.dart';


class ProfileScreen extends StatefulWidget {
  @override
  _ProfileScreenState createState() => _ProfileScreenState();
}

class _ProfileScreenState extends State<ProfileScreen> {
  File? _selectedImage;
  String profileImage = "";

  final TextEditingController _nameController = TextEditingController();
  final TextEditingController _phoneController = TextEditingController();
  final TextEditingController _addressController = TextEditingController();
  final Repository repository = Repository();
  bool isLoading = false;


  Future<void> _pickImage() async {
    try {
      final ImagePicker picker = ImagePicker();
      final pickedFile = await picker.pickImage(source: ImageSource.gallery);

      if (pickedFile != null && mounted) {
        File originalFile = File(pickedFile.path);
        File finalFile = await _compressImage(originalFile);

        int fileSizeInKB = finalFile.lengthSync() ~/ 1024;
        if (fileSizeInKB > 2048) {
          finalFile = await _compressImage(originalFile);
        }

        setState(() {
          _selectedImage = finalFile;
        });

        print("Image selected: ${_selectedImage!.path}");
        print("Image size: ${_selectedImage!.lengthSync() / 1024} KB");

        updateProfile(_selectedImage!);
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

  Future<void> requestGalleryPermission() async {

    final PermissionState ps = await PhotoManager.requestPermissionExtend(); // the method can use optional param `permission`.
    if (ps.isAuth) {
      // Granted
      // You can to get assets here.
      print("Granted");
      _pickImage();
    } else if (ps.hasAccess) {
      print("ps.hasAccess");
      _pickImage();
      // Access will continue, but the amount visible depends on the user's selection.
    } else {
      print("PhotoManager.openSetting()");
      // Limited(iOS) or Rejected, use `==` for more precise judgements.
      // You can call `PhotoManager.openSetting()` to open settings for further steps.
    }

  }

  Future<void> logoutApi() async {

    LoaderHelper.showLoader(context); // ✅ Show loader

    try {
      print("logoutApi Request:: Token = ${GetSet.accessToken}");

      final response = await repository.logout(GetSet.accessToken);

      LoaderHelper.hideLoader();

      if (response["status"]== 200) {

        await ClearData.clearSessionAndNavigateToLogin(
          context,
          "User logged out successfully!",
        );
      }
      else if (response["status"]== 401) {

        AlertDialogHelper.showCustomAlertDialog(
          context: context,
          content: "Your account has used on another mobile, So we can't able to continue!",
          from: "",
          buttonText: "Logout",
        );
      } else {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(Constants.falseMessage)),
        );
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("logoutApi failed: $e")),
      );
    } finally {
      LoaderHelper.hideLoader(); // ✅ Hide loader
    }
  }

  Future<File> _compressImage(File file) async {
    final dir = await getTemporaryDirectory();
    final targetPath = '${dir.path}/${DateTime.now().millisecondsSinceEpoch}.jpg';

    final XFile? compressedXFile = await FlutterImageCompress.compressAndGetFile(
      file.absolute.path,
      targetPath,
      quality: 75,
    );

    final File? compressedFile = compressedXFile != null ? File(compressedXFile.path) : null;

    return compressedFile ?? file;
  }

  Future<void> updateProfile(File selectedImage) async {

    LoaderHelper.showLoader(context);

    try {
      print("updateProfile Request:: Token = ${GetSet.accessToken}");
      print("updateProfile Request:: image = ${selectedImage}");

      final response = await repository.updateProfile(GetSet.accessToken,selectedImage);

      LoaderHelper.hideLoader();

      if (response["status"] == 200) {

        setState(() {
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(content: Text(response["message"] ?? "")),
          );
        });
      }
      else if (response["status"] == 401) {
        AlertDialogHelper.showCustomAlertDialog(
          context: context,
          content: "Your account has used on another mobile, So we can't able to continue!",
          from: "",
          buttonText: "Logout",
        );
      } else {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(response["message"] ?? Constants.falseMessage)),
        );
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("updateProfile failed: $e")),
      );
    } finally {
      LoaderHelper.hideLoader();
    }
  }




  Future<void> profile() async {
    LoaderHelper.showLoader(context); // ✅ Show loader

    try {
      print("profile Request:: Token = ${GetSet.accessToken}");

      final response = await repository.profile(GetSet.accessToken);
      print("profile Response::::${response.toJson()}");

      LoaderHelper.hideLoader();

      if (response.status == 200) {

        setState(() {
          _nameController.text = response.name ?? '';
          _phoneController.text = response.phonenumber.toString();
          _addressController.text = response.address ?? '';
          profileImage = AppConfig.Liveprefixurl + (response.profileimage ?? '');

        });
      }
      else if (response.status == 401) {
        AlertDialogHelper.showCustomAlertDialog(
          context: context,
          content: "Your account has used on another mobile, So we can't able to continue!",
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
        SnackBar(content: Text("Profile failed: $e")),
      );
    } finally {
      LoaderHelper.hideLoader(); // ✅ Hide loader
    }
  }

  @override
  void initState() {
    super.initState();

    WidgetsBinding.instance.addPostFrameCallback((_) {
      profile();
    });
  }


  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text("Profile"),),
      backgroundColor: Color(0xFFF9F9F9), // Light background like image
      body: SingleChildScrollView(
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 20.0, vertical: 20),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              // Profile Picture with Camera Icon
              Stack(
                children: [

                  CircleAvatar(
                    radius: 60,
                    backgroundImage: _selectedImage != null
                        ? FileImage(_selectedImage!)
                        : NetworkImage(profileImage) as ImageProvider,
                  ),

                  //for edit profile picture camera icon
                  Positioned(
                    bottom: 0,
                    right: 0,
                    child: GestureDetector(
                      onTap: requestGalleryPermission,
                      child: Container(
                        decoration: BoxDecoration(
                          color: Colors.orange.shade200,
                          shape: BoxShape.circle,
                        ),
                        padding: EdgeInsets.all(8),
                        child: Icon(Icons.camera_alt, color: Colors.white, size: 20),
                      ),
                    ),
                  ),
                ],
              ),

              // Name
              Align(
                alignment: Alignment.centerLeft,
                child: Text("Name", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
              ),
              SizedBox(height: 8),
              TextField(
                controller: _nameController,
                readOnly: true, // <-- Make the field non-editable
                decoration: InputDecoration(
                  filled: true,
                  fillColor: Colors.white,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(10),
                    borderSide: BorderSide.none,
                  ),
                ),
              ),

              /*SizedBox(height: 20),

              // Subject
              Align(
                alignment: Alignment.centerLeft,
                child: Text("Subject", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
              ),
              SizedBox(height: 8),
              TextField(
                decoration: InputDecoration(
                  filled: true,
                  fillColor: Colors.white,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(10),
                    borderSide: BorderSide.none,
                  ),
                ),
              ),*/
              SizedBox(height: 20),

              // Phone
              Align(
                alignment: Alignment.centerLeft,
                child: Text("Phone", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
              ),
              SizedBox(height: 8),
              TextField(
                controller: _phoneController,
                readOnly: true,
                keyboardType: TextInputType.phone,
                decoration: InputDecoration(
                  filled: true,
                  fillColor: Colors.white,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(10),
                    borderSide: BorderSide.none,
                  ),
                ),
              ),
             /* SizedBox(height: 20),

              // Email
              Align(
                alignment: Alignment.centerLeft,
                child: Text("Email", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
              ),
              SizedBox(height: 8),
              TextField(
                controller: _addressController,
                decoration: InputDecoration(
                  filled: true,
                  fillColor: Colors.white,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(10),
                    borderSide: BorderSide.none,
                  ),
                ),
              ),*/
              SizedBox(height: 20),

              // Username
              Align(
                alignment: Alignment.centerLeft,
                child: Text("Address", style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
              ),
              SizedBox(height: 8),
              TextField(
                controller: _addressController,
                readOnly: true,
                decoration: InputDecoration(
                  hintText: "",
                  filled: true,
                  fillColor: Colors.white,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(10),
                    borderSide: BorderSide.none,
                  ),
                ),
              ),
              SizedBox(height: 30),

              // Submit Button
              SizedBox(
                width: double.infinity,
                child: ElevatedButton(
                  onPressed: () {
                    showDialog(
                      context: context,
                      builder: (context) {
                        return AlertDialog(
                          title: Text("Confirmation"),
                          content: Text("Are you sure you want to logout?"),
                          actions: [
                            TextButton(
                              onPressed: () => Navigator.pop(context),
                              child: Text(
                                "Cancel",
                                style: TextStyle(color: Colors.black),
                              ),
                            ),
                            TextButton(
                              onPressed: () {
                                Navigator.pop(context);
                                logoutApi();
                              },
                              child: Text(
                                "Yes",
                                style: TextStyle(color: Colors.red),
                              ),
                            ),
                          ],
                        );
                      },
                    );
                  },
                  style: ElevatedButton.styleFrom(
                    backgroundColor: Color(0xFFED78F8),
                    padding: EdgeInsets.symmetric(vertical: 16),
                    shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(10),
                    ),
                  ),
                  child: Text(
                    "Logout",
                    style: TextStyle(color: Colors.white, fontSize: 18),
                  ),
                ),
              ),

            ],
          ),
        ),
      ),
    );
  }


}
