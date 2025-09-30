import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:flutterprojects/Configs/Constants.dart';
import 'package:flutterprojects/GetSet.dart';
import 'package:flutterprojects/network/Repository.dart';
import 'Configs/AdminDataHolder.dart';
import 'Configs/AlertDialogHelper.dart';
import 'Configs/LoaderHelper.dart';
import 'ModelClass/MergedTimetableItem.dart';
import 'ModelClass/MyClassTimeTableResponse.dart';
import 'ModelClass/MyTimeTableResponse.dart';
import 'ModelClass/TimetableGrouped.dart';

class TimeTableDetailScreen extends StatefulWidget {
  final bool showDropdown;
  final List<Map<String, String>> listData;


  const TimeTableDetailScreen({
    Key? key,
    required this.showDropdown ,
    required this.listData ,
  }) : super(key: key);

  @override
  _TimeTableDetailScreenState createState() => _TimeTableDetailScreenState();
}


class _TimeTableDetailScreenState extends State<TimeTableDetailScreen> {
  String? selectedDayOrder;
  final Repository repository = Repository();
  bool isLoading = false;
  List<MergedTimetableItem> mergedList= [];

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

   List<PeriodData> timetableData = [];

  bool isClassTimeTable = false;


  Future<void> myTimeTable( String dayOrder ) async {

    LoaderHelper.showLoader(context);

    try {
      print("myTimeTable Response:::access:: ${GetSet.accessToken}");

      var response = await repository.owntimeTable(GetSet.accessToken , dayOrder);
      print("myTimeTable Response::111$response");
      LoaderHelper.hideLoader();

      if (response.status == 200 ) {
        print("myTimeTable Response:: ${response.toJson()}");

        setState(() {
          timetableData = response.data!;
          isClassTimeTable = false;
          mergedList = convertTimetable(timetableData);
        });

        print(jsonEncode(timetableData.map((e) => e.toJson()).toList()));


      }  else if( response.status == 401){

        AlertDialogHelper.showCustomAlertDialog(
          context: context,
          content: "Your account has used on another mobile, So we can't able to continue!",
          from: "",
          buttonText: "Logout",
        );

      }

      else {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(Constants.falseMessage)),
        );
      }
    } catch (e) {
      setState(() => isLoading = false);
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("myTimeTable failed: $e")),
      );
    }
  }


  @override
  void initState() {
    super.initState();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text("Time Table Details"),
      ),
      body: Padding(
        padding: const EdgeInsets.all(12.0),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [


            Visibility(
              visible: widget.showDropdown,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const Text('Day order', style: TextStyle(fontWeight: FontWeight.w600)),
                  const SizedBox(height: 6),
                  _buildDropdown(
                    hint: "Select Day",
                    value: selectedDayOrder,
                    items: AdminDataHolder().dayOrderList,
                    onChanged: (value) {
                      setState(() {
                        selectedDayOrder = value;
                        print("myTimeTable Response::2222$selectedDayOrder");
                        myTimeTable(selectedDayOrder!);

                      });
                    },
                  ),
                ],
              ),
            ),

            const SizedBox(height: 6),
            Expanded(
              child: ListView.builder(
                itemCount: mergedList.length,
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
                              mergedList[index].period.toString(),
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
                            children: [
                              Text(
                                mergedList[index].subject,
                                style: TextStyle(fontSize: 16, fontWeight: FontWeight.bold),
                              ),
                              SizedBox(height: 4),
                              Text(
                                mergedList[index].standardSections.join(", "),
                                style: TextStyle(color: Colors.black54),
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
                                Text(mergedList[index].from, style: TextStyle(fontWeight: FontWeight.bold)),
                              ],
                            ),
                            SizedBox(width: 16),
                            Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text("To", style: TextStyle(color: Colors.black54)),
                                Text(mergedList[index].to, style: TextStyle(fontWeight: FontWeight.bold)),
                              ],
                            ),
                          ],
                        )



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

  List<MergedTimetableItem> convertTimetable(List<PeriodData> periods) {
    List<MergedTimetableItem> result = [];

    for (var periodData in periods) {
      Map<String, List<String>> subjectMap = {}; // subject -> list of standard-section

      for ( var item in periodData.list ) {

        String key = item.subject;
        String value = "${item.standard} - ${item.section}";

        if (!subjectMap.containsKey(key)) {
          subjectMap[key] = [];
        }
        subjectMap[key]!.add(value);
      }

      // Convert the subject map into MergedTimetableItem objects
      subjectMap.forEach((subject, stdSecList) {
        result.add(
          MergedTimetableItem(
            period: periodData.period,
            subject: subject,
            standardSections: stdSecList,
            from: periodData.from,
            to: periodData.to,
          ),
        );
      });
    }

    return result;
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
