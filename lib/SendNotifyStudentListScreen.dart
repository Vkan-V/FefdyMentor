import 'package:flutter/material.dart';


class SendNotifyStudentListscreen extends StatefulWidget {


  @override
  State<SendNotifyStudentListscreen> createState() => _SendnotifystudentlistscreenState();
}

class _SendnotifystudentlistscreenState extends State<SendNotifyStudentListscreen> {

  final List<String> students = [
    'Akash',
    'Balan',
    'Catherine',
    'Dharani',
    'Elango',
    'Fathima',
    'Rithik',
    'Rithik',
    'Rithik',
    'Rithik',
    'Rithik',
    'Rithik',
    'Rithik',
    'Rithik',
    'Rithik',
    'Rithik',
    'Rithik',
  ];

  List<bool> isPresentList = [ ];

  @override
  void initState() {
    super.initState();
    isPresentList = List.generate(students.length, (index) => false);
  }
  @override
  Widget build(BuildContext context) {

    Color borderColor = Color(0xFFB46B3D); // Light brown
    Color dotColor = Color(0xFFB46B3D);
    return Scaffold(
      appBar: AppBar(title: Text("Students List")
      ),

        body: Stack(
          children: [
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  /// Top Section
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [

                        ],
                      ),
                      Row(
                        children: [
                          Text("Select All", style: TextStyle(fontSize: 16)),
                          SizedBox(width: 8),
                          Checkbox(
                            value: !isPresentList.contains(false),
                            onChanged: (value) {
                              setState(() {
                                isPresentList =
                                    List.generate(students.length, (_) => value!);
                              });
                            },
                            shape: RoundedRectangleBorder(
                              borderRadius: BorderRadius.circular(4),
                            ),
                            side: BorderSide(color: Colors.grey),
                          ),
                        ],
                      )
                    ],
                  ),

                  SizedBox(height: 16),

                  /// Student list
                  Expanded(
                    child: ListView.builder(
                      padding: EdgeInsets.only(bottom: 70), // give space for button
                      itemCount: students.length,
                      itemBuilder: (context, index) {
                        return Container(
                          margin: EdgeInsets.only(bottom: 12),
                          padding: EdgeInsets.symmetric(horizontal: 16, vertical: 12),
                          decoration: BoxDecoration(
                            color: Colors.white,
                            borderRadius: BorderRadius.circular(12),
                            border: Border.all(color: borderColor),
                            boxShadow: [
                              BoxShadow(
                                color: Colors.black12,
                                blurRadius: 3,
                                offset: Offset(0, 2),
                              ),
                            ],
                          ),
                          child: Row(
                            mainAxisAlignment: MainAxisAlignment.spaceBetween,
                            children: [
                              Text(students[index],
                                  style: TextStyle(fontSize: 16)),
                              GestureDetector(
                                onTap: () {
                                  setState(() {
                                    isPresentList[index] = !isPresentList[index];
                                  });
                                },
                                child: Container(
                                  width: 24,
                                  height: 24,
                                  padding: EdgeInsets.all(4),
                                  decoration: BoxDecoration(
                                    shape: BoxShape.circle,
                                    border: Border.all(color: borderColor, width: 2),
                                  ),
                                  child: isPresentList[index]
                                      ? Container(
                                    decoration: BoxDecoration(
                                      shape: BoxShape.circle,
                                      color: dotColor,
                                    ),
                                  )
                                      : SizedBox.shrink(),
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

            /// Submit Button Overlaid at Bottom
            Positioned(
              bottom: 10,
              left: 16,
              right: 16,

              child: ElevatedButton(
                onPressed: () {
                  // Handle your submit logic
                },

                style: ElevatedButton.styleFrom(
                  padding: EdgeInsets.symmetric(vertical: 14),
                  backgroundColor: Colors.deepPurpleAccent,
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
                child: Text(
                  "Submit",
                  style: TextStyle(fontSize: 16, color: Colors.white),
                ),
              ),
            ),


          ],
        )
    );

  }
}
