import 'package:flutter/material.dart';
import 'package:flutterprojects/ModelClass/NotificationModel.dart';
import 'package:flutterprojects/network/Repository.dart';

import 'Configs/AlertDialogHelper.dart';
import 'Configs/Constants.dart';
import 'Configs/LoaderHelper.dart';
import 'GetSet.dart';


class NotificationScreen extends StatefulWidget {
  @override
  _NotificationScreenState createState() => _NotificationScreenState();
}

class _NotificationScreenState  extends State<NotificationScreen> {

  bool isLoading = false;

  final Repository repository = Repository();
   List<NotificationDetails> notificationList = [];



  @override
  void initState() {
    super.initState();

    WidgetsBinding.instance.addPostFrameCallback((_) {
      getNotifications(); // Safe to call now, context is available
    });

  }


  Future<void> getNotifications() async {
    LoaderHelper.showLoader(context); // ✅ Show loader before API call

    try {
      print("Notification Response::111:: ${GetSet.accessToken}");
      final response = await repository.getNotifications(GetSet.accessToken);
      print("Notification response:::: ${response}");
      LoaderHelper.hideLoader(); // ✅ Always hide loader


      if (response.status == 200) {
        // ✅ Update list on success
        notificationList = response.notifications ?? [];
        print("Notification Response::111:: ${notificationList}");

      } else if (response.status == 401) {
        // ✅ Show logout alert
        AlertDialogHelper.showCustomAlertDialog(
          context: context,
          content: "Your account has been used on another mobile, so we can't continue!",
          from: "",
          buttonText: "Logout",
        );

      } else {
        // ✅ Show message for other statuses
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(response.message ?? Constants.falseMessage)),
        );
      }
    } catch (e) {
      // ✅ Catch and show errors
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("Notification failed: $e")),
      );
    } finally {
      LoaderHelper.hideLoader(); // ✅ Always hide loader
      setState(() => isLoading = false); // Optional UI state cleanup
    }
  }


  @override
  Widget build(BuildContext context) {
    return Scaffold(

      appBar: AppBar(
        backgroundColor: Colors.white,
        title: Text("Notification"),
        titleTextStyle: TextStyle(color: Colors.black, fontSize: 20),
      ),

      body: Padding(
        padding: const EdgeInsets.all(10),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
           /* Text(
              "Today : 23-04-2025", // You can make this dynamic if needed
              style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
            ),
            SizedBox(height: 10),*/
            Expanded(

              child: ListView.builder(
                itemCount: notificationList.length,

                itemBuilder: (context, index) {

                  return Container(
                    margin: EdgeInsets.symmetric(vertical: 6),
                    decoration: BoxDecoration(
                      color: Colors.white,
                      borderRadius: BorderRadius.circular(12),
                      boxShadow: [
                        BoxShadow(
                          color: Colors.black12,
                          blurRadius: 5,
                          offset: Offset(0, 2),
                        ),
                      ],
                    ),
                    child: Stack(
                      children: [
                        Padding(
                          padding: const EdgeInsets.all(12),
                          child: Row(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              // Circle Avatar
                              Container(
                                width: 45,
                                height: 45,
                                decoration: BoxDecoration(
                                  shape: BoxShape.circle,
                                  color:Colors.red // Different colors
                                ),
                                child: Center(
                                  child: Text(
                                    'P',
                                    style: TextStyle(
                                      color: Colors.white,
                                      fontSize: 20,
                                      fontWeight: FontWeight.bold,
                                    ),
                                  ),
                                ),
                              ),
                              SizedBox(width: 12),
                              // Texts
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Text(
                                    notificationList[index].title,

                                      style: TextStyle(
                                        color: Colors.orange,
                                        fontSize: 16,
                                        fontWeight: FontWeight.bold,
                                      ),
                                    ),
                                    SizedBox(height: 4),
                                    Text(
                                      notificationList[index].message,

                                      style: TextStyle(
                                        color: Colors.black54,
                                        fontSize: 14,
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                            ],
                          ),
                        ),
                        // Time on Top Right
                        Positioned(
                          right: 10,
                          top: 10,
                          child: Container(
                            padding: EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                            decoration: BoxDecoration(
                              color: Colors.grey[200],
                              borderRadius: BorderRadius.circular(12),
                            ),
                            child: Text(
                               notificationList[index].date,
                              style: TextStyle(
                                fontSize: 12,
                                color: Colors.black54,
                              ),
                            ),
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

    );
  }


}
