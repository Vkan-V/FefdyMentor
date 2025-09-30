import 'package:flutter/material.dart';
import 'package:flutterprojects/Configs/LoaderHelper.dart';
import 'package:flutterprojects/GetSet.dart';
import 'Configs/AlertDialogHelper.dart';
import 'Configs/Constants.dart';
import 'network/Repository.dart';
import 'ModelClass/YourTaskModel.dart';


void main() {
  runApp(MaterialApp(
    home: YourTaskScreen(),
  ));
}

class YourTaskScreen extends StatefulWidget {
  @override
  _YourTaskScreenState createState() => _YourTaskScreenState();
}

class _YourTaskScreenState extends State<YourTaskScreen> {

  bool isLoading = false;
  final Repository repository = Repository();
  List<Map<String, dynamic>> taskList = []; // List to store tasks
  bool isChecked = false; // Ensure default value
  List<bool> isCheckedList = []; // Tracks checkbox state for each item
  List<TaskDetails> yourtaskList = [];



  @override
  void initState() {
    super.initState();

    // Delay the API call until after the first frame is rendered
    WidgetsBinding.instance.addPostFrameCallback((_) {
      getTasks("get", "", "", "");
    });
  }


  Future<void> getTasks(String type,String taskid ,String status , String remarks) async {
    print("Notification Response::::200"+ type);
    print("Notification Response::::200"+ taskid);
    print("Notification Response::::200"+ status);
    print("Notification Response::::200"+ remarks);
    print("Notification Response::::200"+ GetSet.accessToken);



      LoaderHelper.showLoader(context);
      try {

      var response = await repository.getTasks(GetSet.accessToken, type , taskid, status, remarks);
      print("Notification Response::${response.toJson()}");

      LoaderHelper.hideLoader();

      if (response.status == 200) {
        print("Notification Response::::200");
        setState(() {
          yourtaskList = response.tasks;

          // ✅ Automatically check items where taskstatus is "Completed"
          isCheckedList = yourtaskList.map((task) {
            return task.taskstatus.toLowerCase() == "completed";
          }).toList();

          isLoading = false;
        });
      } else if (response.status == 401) {

        AlertDialogHelper.showCustomAlertDialog(
          context: context,
          content: "Your account has used on another mobile, So we can't able to continue!",
          from: "",
          buttonText: "Logout",
        );
      } else {
        setState(() => isLoading = false);
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(Constants.falseMessage)),
        );
      }
    } catch (e) {
        LoaderHelper.hideLoader();
      setState(() {
        isLoading = false;
      });

      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("Error fetching data: $e")),
      );
    }
  }



  void showCustomFeedbackDialog({
    required BuildContext context,
    required String taskId,
    required String taskName,
    required void Function(String taskId, String status, String remarks) onSubmit,
  }) {
    final TextEditingController _controller = TextEditingController();

    showDialog(
      context: context,
      builder: (BuildContext context) {
        return Dialog(
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
          child: Padding(
            padding: const EdgeInsets.all(20),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                Text(
                  "Task Name:",
                  style: TextStyle(fontWeight: FontWeight.bold, color: Colors.black),
                ),
                SizedBox(height: 8),
                Text(taskName),
                SizedBox(height: 16),
                TextField(
                  controller: _controller,
                  decoration: InputDecoration(
                    hintText: "Message",
                    border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
                    filled: true,
                    fillColor: Colors.grey[100],
                  ),
                  maxLines: 4,
                ),
                SizedBox(height: 20),

                ElevatedButton(
                  style: ElevatedButton.styleFrom(
                    backgroundColor: Color(0xFFED78F8),
                    shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(30)),
                    minimumSize: Size(double.infinity, 50),
                  ),
                  onPressed: () {
                    Navigator.of(context).pop(); // Close the dialog
                    String remarks = _controller.text;
                    onSubmit(taskId, "completed", remarks); // Call with proper status
                  },

                  child: Text("Submit", style: TextStyle(color: Colors.white)),
                ),
              ],
            ),
          ),
        );
      },
    );
  }



  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        backgroundColor: Colors.white,
        title: Text("Your tasks"),
        titleTextStyle: TextStyle( color: Colors.black, fontSize: 20 ),
      ),

      body: Column(
        children: [
          SizedBox(height: 20), // Space between AppBar and first card
          Container(
            margin: EdgeInsets.symmetric(horizontal: 10, vertical: 10), // Outer margin
            padding: EdgeInsets.all(5), // Padding inside the border
           /* decoration: BoxDecoration(
              border: Border.all(color: Colors.orange, width: 3), // Orange border
              borderRadius: BorderRadius.circular(10), // Rounded corners
            ),*/

            child: ListView.builder(
              shrinkWrap: true, // Wraps height to fit content
              physics: NeverScrollableScrollPhysics(), // Disables internal scrolling
              itemCount: yourtaskList.length,
              itemBuilder: (context, index) {
                return Card(
                  margin: EdgeInsets.symmetric( horizontal: 10, vertical: 5 ),
                  elevation: 10,
                  child: ListTile(

                    title: Text(
                        yourtaskList[index].taskname ?? "No task name",
                      style: TextStyle(fontSize: 14, color: Colors.black),
                    ),

                    trailing: Checkbox(
                      value: isCheckedList[index],
                        onChanged: (bool? newValue) {
                          // Only show dialog if the task is not yet completed
                          if (!isCheckedList[index]) {
                            String taskId = yourtaskList[index].taskid.toString();
                            String taskName = yourtaskList[index].taskname ?? "";

                            showCustomFeedbackDialog(
                              context: context,
                              taskId: taskId,
                              taskName: taskName,
                              onSubmit: (taskId, status, remarks) async {
                                await getTasks("put", taskId, status, remarks);
                                setState(() {
                                  isCheckedList[index] = true;
                                });
                              },
                            );
                          }
                          // Do not update checkbox state immediately!
                        },


                      side: const BorderSide(
                        color: Color(0xFFE07A4F),
                        width: 2,
                      ),
                    )

                  ),
                );

              },
            ),
          ),
        ],
      ),
    );
  }


}
