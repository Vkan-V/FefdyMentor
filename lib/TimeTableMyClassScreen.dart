import 'package:flutter/material.dart';
import 'package:flutterprojects/Configs/LoaderHelper.dart';

import 'Configs/AlertDialogHelper.dart';
import 'GetSet.dart';
import 'ModelClass/MyClassTimeTableResponse.dart';
import 'network/Repository.dart';


class TimeTableMyClassScreen extends StatefulWidget {

  final int selectedStandardId;
  final String selectedSection;
  final String selectedDayOrder;

  const TimeTableMyClassScreen({
    Key? key,
    required this.selectedStandardId,
    required this.selectedSection,
    required this.selectedDayOrder,
  }) : super(key: key);

  @override
  State<TimeTableMyClassScreen> createState() => _TimeTableMyClassScreenState();
}

class _TimeTableMyClassScreenState extends State<TimeTableMyClassScreen> {

  final Repository repository = Repository();
  bool isLoading = false;
  List<MyClassPeriodData> myClassTimetableData = [];

  Color getColor(int index) {
    final colors = [
      Color(0xFFFF8A65), // P1 - Orange
      Color(0xFF81C784), // P2 - Green
      Color(0xFF7986CB), // P3 - Purple
      Color(0xFFBA68C8), // P4 - Pink
      Color(0xFF4FC3F7), // P5 - Blue
      Color(0xFFAED581), // P6 - Light Green
      Color(0xFFE57373), // P7 - Red
      Color(0xFFFFD54F), // P8 - Yellow
    ];
    return colors[index % colors.length];
  }


  Future<void> myClassTimeTable() async {
    LoaderHelper.showLoader(context);

    try {
      var response = await repository.myClassTimeTable(
        GetSet.accessToken,
        widget.selectedDayOrder,
        widget.selectedStandardId.toString(), // fix type casting here
        widget.selectedSection,
      );
      print("myClassTimeTable Response:: ${GetSet.accessToken}");

      LoaderHelper.hideLoader();


      if (response.status == 200) {
        print("myClassTimeTable Response:: ${response.toJson()}");
        setState(() {
          myClassTimetableData = response.data;
        });
      } else if( response.status == 401 ){

        AlertDialogHelper.showCustomAlertDialog(
          context: context,
          content: "Your account has used on another mobile, So we can't able to continue!",
          from: "",
          buttonText: "Logout",
        );

      } else {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text("Invalid username or password")),
        );
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("Login failed: $e")),
      );
    } finally {
      setState(() => isLoading = false);
    }
  }



  @override
  void initState() {
    super.initState();

    WidgetsBinding.instance.addPostFrameCallback((_) {
      myClassTimeTable();
    });
  }



  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text("My Class Timetable "),
      ),
      body: Padding(
        padding: const EdgeInsets.all(12.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [

            const SizedBox(height: 6),
            Expanded(
              child: ListView.builder(
                itemCount: myClassTimetableData.length,
                itemBuilder: (context, index) {
                  return Container(
                    margin: const EdgeInsets.symmetric(vertical: 8),
                    padding: const EdgeInsets.all(12),
                    decoration: BoxDecoration(
                      color: Colors.white,
                      borderRadius: BorderRadius.circular(12),
                      boxShadow: const [
                        BoxShadow(
                          color: Colors.black12,
                          blurRadius: 4,
                          offset: Offset(0, 2),
                        ),
                      ],
                    ),
                    child: Row(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        // Period Circle
                        Container(
                          width: 40,
                          height: 40,
                          decoration: BoxDecoration(
                            color: getColor(index),
                            shape: BoxShape.circle,
                          ),
                          child: Center(
                            child: Text(
                              myClassTimetableData[index].period.toString()?? "",
                              style: const TextStyle(
                                color: Colors.white,
                                fontWeight: FontWeight.bold,
                              ),
                            ),
                          ),
                        ),
                        const SizedBox(width: 10),
                        // Subject and section
                        Expanded(
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children:  [
                              Text(myClassTimetableData[index].subject,
                                  style: TextStyle(
                                      fontSize: 16,
                                      fontWeight: FontWeight.bold)),
                              SizedBox(height: 4),
                              Row(
                                children: [
                                  Text(myClassTimetableData[index].teachername),
                                ],
                              ),
                            ],
                          ),
                        ),
                        // Time Column
                        Row(
                          crossAxisAlignment: CrossAxisAlignment.end,
                          children: [
                            Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text("From", style: TextStyle(color: Colors.black54)),
                                Text(myClassTimetableData[index].from, style: TextStyle(fontWeight: FontWeight.bold)),
                              ],
                            ),
                            SizedBox(width: 16), // spacing between From and To
                            Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text("To", style: TextStyle(color: Colors.black54)),
                                Text(myClassTimetableData[index].to, style: TextStyle(fontWeight: FontWeight.bold)),
                              ],
                            ),
                          ],
                        )
                        ,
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


