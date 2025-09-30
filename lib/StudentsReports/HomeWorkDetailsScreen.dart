import 'package:flutter/material.dart';
import 'package:flutterprojects/StudentsReports/HomeWorkFilesScreen.dart';
import '../Configs/Constants.dart';
import '../GetSet.dart';
import '../ModelClass/StudentModel.dart';
import '../network/Repository.dart';

class HomeWorkDetailScreen extends StatefulWidget {

  final String selectedStandardId;
  final String selectedSection;
  final String homeWorkId;

  const HomeWorkDetailScreen({
    Key? key,
    required this.selectedStandardId,
    required this.selectedSection,
    required this.homeWorkId,
  }) : super(key: key);

  @override
  State<HomeWorkDetailScreen> createState() => _HomeWorkDetailScreenState();
}

class _HomeWorkDetailScreenState extends State<HomeWorkDetailScreen> {

  final Repository repository = Repository();
  bool isLoading = false;

  List<Student> usersList = [];

  Future<void> getStudentsList(String standard ,String section) async {
    setState(() => isLoading = true); // Show loading indicator

    try {
      print("getStudentsList::Token = ${GetSet.accessToken}, Standard = $standard, Section = $section");
      print("Standard"+ standard);
      print("Section"+ section);
      print("homworkid"+ widget.homeWorkId);

      final response = await repository.studentsList(
        GetSet.accessToken,
        standard,
        section,
        "",
       widget.homeWorkId
      );

      print("getStudentsList::${response.data}");

      if (response.status == 200) {
        print("getStudentsList::111 ${response.data}");
        usersList = response.data??[];



      } else if (response.status == 401) {

        print("getStudentsList::2222 ${response.data}");
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text( Constants.unauthorizedMessage)),
        );
      } else {

        print("getStudentsList::333 ${response.data}");

        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(Constants.falseMessage)),
        );
      }
    } catch (e) {
      // Handle exception (e.g., network error)
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("getStudentsList failed: $e")),
      );
    } finally {
      setState(() => isLoading = false); // Always hide loading indicator
    }
  }


  @override
  void initState() {
    super.initState();
    getStudentsList(widget.selectedStandardId, widget.selectedSection);
  }

  @override
  Widget build(BuildContext context) {
    return  Scaffold(

      appBar: AppBar(title: Text("Home work details"),),
      body: ListView.builder(itemCount : usersList.length, itemBuilder: (context,index)

      {
        return Container(
          margin: EdgeInsets.all(10),
          decoration: BoxDecoration(
            border: Border.all(
              color: usersList[index].homeworkstatus == 1 ? Colors.green : Colors.red,
              width: 1,
            ),
            borderRadius: BorderRadius.circular(10), // Optional: smooth corners
          ),
          child: Card(

            margin: EdgeInsets.zero, // Remove margin inside container
            child: Padding(
              padding: EdgeInsets.all(15),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Expanded(
                        child: Text(
                          usersList[index].studentname ?? "",
                          style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18),
                        ),
                      ),
                      SizedBox(width: 10),
                      GestureDetector(
                        onTap: () {

                          Navigator.push(
                            context,
                            MaterialPageRoute(
                              builder: (context) => HomeWorkFileScreen(
                                studentId: usersList[index].studentid.toString(),
                                homeWorkId: widget.homeWorkId,
                                currentStatus: usersList[index].homeworkstatus.toString(),
                              ),
                            ),
                          ).then((_) {
                            // This block runs when B screen is popped (i.e., user returns)
                            getStudentsList(widget.selectedStandardId, widget.selectedSection);
                          });

                        },
                        child: Text(
                          "View file",
                          style: TextStyle(color: Colors.red, fontSize: 18),
                        ),
                      )
                    ],
                  ),
                ],
              ),
            ),
          ),
        );


      }

      ),

    );
  }
}
