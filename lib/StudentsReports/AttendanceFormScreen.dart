import 'package:flutter/material.dart';
import 'package:flutterprojects/Configs/AdminDataHolder.dart';
import 'package:flutterprojects/ModelClass/AdminDataResponse.dart';
import 'package:flutterprojects/StudentsReports/AttendanceReportScreen.dart';



class AttendanceFormScreen extends StatefulWidget {


  @override
  State<AttendanceFormScreen> createState() => _AttendanceFormScreenState();
}

class _AttendanceFormScreenState extends State<AttendanceFormScreen> {


  String? selectedBatch;
  String? selectedStandard;
  String? selectedSection;
  String? selectedMonth;
  String? selectedYear;
  final TextEditingController titleController = TextEditingController();
  final TextEditingController messageController = TextEditingController();


  List<String> standards = [];
  List<String> sections = [];
  List<String> monthList = ["June" , "July" , "August" , "September" ,"October" ,"November" , "December", "January" ,"February" , "March" ,"April" , "May"  ];
  List<String> yearList = [];

  Map<String, int> monthNumberMap = {
    "January": 1, "February": 2, "March": 3, "April": 4, "May": 5,
    "June": 6, "July": 7, "August": 8, "September": 9,
    "October": 10, "November": 11, "December": 12
  };

  final GlobalKey<NavigatorState> navigatorKey = GlobalKey<NavigatorState>();
  List <BatchDetail> batchList = AdminDataHolder().batchDetailsList;
  List<String> batches = [];
  List<ClassTeacher> classteacherList = AdminDataHolder().classTeacherList;

  @override
  void initState() {
    super.initState();
    print("attendanceForm::::333${batchList}");
    // Extract standard names (unique)

    standards = classteacherList
        .map((ct) => ct.standardname)
        .whereType<String>() // This filters out nulls
        .toSet()
        .toList();


    // You can extract all sections initially or filter later based on selected standard
    sections = classteacherList
        .map((ct) => ct.section)
        .whereType<String>() // This filters out nulls
        .toSet()
        .toList();

    batches = batchList.map((batch) => batch.batch.toString()).toList();

/*
    //for before 4 year list
    int currentYear = DateTime.now().year;
    yearList = List.generate(5, (index) => (currentYear - 4 + index).toString());
*/

    int currentYear = DateTime.now().year;
    yearList = [currentYear.toString()];

    print("Year list::$yearList");
    print("Converted batches:::$batches");
    print("Converted batches:::$classteacherList");

  }


  @override
  Widget build(BuildContext context) {
    return  Scaffold(
      appBar: AppBar(title: Text("Attendance form")),

        body: SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // Standard Dropdown


              const Text('Batch', style: TextStyle( fontWeight: FontWeight.w600 )),
              const SizedBox(height: 6),
              _buildDropdown(
                hint: "Select batch",
                value: selectedBatch,
                items: batches,
                onChanged: (value) {
                  setState(() {
                    selectedBatch = value;
                  });
                },
              ),

              const Text('Standard', style: TextStyle( fontWeight: FontWeight.w600 )),
              const SizedBox(height: 6),
              _buildDropdown(
                hint: "Select standard",
                value: selectedStandard,
                items: standards,
                onChanged: (value) {
                  setState(() {
                    selectedStandard = value;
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
              // Day Dropdown
              const Text('Select month', style: TextStyle(fontWeight: FontWeight.w600)),
              const SizedBox(height: 6),
              _buildDropdown(
                hint: "Select month",
                value: selectedMonth,
                items: monthList,
                onChanged: (value) {
                  setState(() {
                    selectedMonth = value;
                  });
                },
              ),

              const SizedBox(height: 16),

              const Text('Select year', style: TextStyle(fontWeight: FontWeight.w600)),
              const SizedBox(height: 6),
              _buildDropdown(
                hint: "Select year",
                value: selectedYear,
                items: yearList,
                onChanged: (value) {
                  setState(() {
                    selectedYear = value;
                  });
                },
              ),

              const SizedBox(height: 16),

              GestureDetector(

                onTap: () {
                  // Validate batch
                  if (selectedBatch == null || selectedBatch!.isEmpty) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(content: Text('Please select a batch.') ,backgroundColor: Color(0xFFED78F8)),
                    );
                    return;
                  }

                  // Validate standard
                  if (selectedStandard == null || selectedStandard!.isEmpty) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(content: Text('Please select a standard.') ,backgroundColor: Color(0xFFED78F8)),
                    );
                    return;
                  }

                  // Validate section
                  if (selectedSection == null || selectedSection!.isEmpty) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(content: Text('Please select a section.') ,backgroundColor: Color(0xFFED78F8)),
                    );
                    return;
                  }

                  // Validate month
                  if (selectedMonth == null || selectedMonth!.isEmpty) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(content: Text('Please select a month.') ,backgroundColor: Color(0xFFED78F8)),
                    );
                    return;
                  }

                  // Validate year
                  if (selectedYear == null || selectedYear!.isEmpty) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(content: Text('Please select a year.') ,backgroundColor: Color(0xFFED78F8)),
                    );
                    return;
                  }

                  // Get actual values after validation
                  final selectedBatchDetail = batchList.firstWhere(
                        (batch) => batch.batch == selectedBatch,
                    orElse: () => BatchDetail(id: -1, batch: '', isCurrent: ''),
                  );

                  final batchId = selectedBatchDetail.id;

                  final int? monthNumber = monthNumberMap[selectedMonth];

                  final standardId = classteacherList.firstWhere(
                        (ct) => ct.standardname == selectedStandard && ct.section == selectedSection,
                    orElse: () => ClassTeacher(standardid: -1, standardname: '', section: ''),
                  ).standardid;

                  // Final safety check
                  if (batchId == -1 || standardId == -1 || monthNumber == 0) {
                    ScaffoldMessenger.of(context).showSnackBar(
                      SnackBar(content: Text('Invalid data found. Please check all fields.') ,backgroundColor: Color(0xFFED78F8)),
                    );
                    return;
                  }
                  print("Cmonth::::::::$monthNumber");

                  // Proceed to next screen
                  Navigator.push(
                    context,
                    MaterialPageRoute(
                      builder: (_) => AttendanceReportscreen(
                        batchId: batchId.toString(),
                        standardId: standardId.toString(),
                        section: selectedSection!,
                        monthId: monthNumber.toString(),
                        year: selectedYear!,
                      ),
                    ),
                  );
                }
,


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
              )
            ],
          ),
        )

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
