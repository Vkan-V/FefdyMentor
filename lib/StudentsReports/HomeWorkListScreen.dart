import 'package:flutter/material.dart';
import 'package:flutterprojects/Configs/LoaderHelper.dart';
import 'package:flutterprojects/ModelClass/HomeWorkListResponse.dart';
import 'package:flutterprojects/StudentsReports/HomeWorkDetailsScreen.dart';
import '../Configs/Constants.dart';
import '../GetSet.dart';
import '../network/Repository.dart';


class HomeWorkListScreen extends StatefulWidget {


  final String selectedBatchId;
  final String selectedStandardId;
  final String selectedSection;
  final String selectedSubjectId;
  final String selectedBookTypeId;
  final String selectedChapterId;

  const HomeWorkListScreen({
    Key? key,
    required this.selectedBatchId,
    required this.selectedStandardId,
    required this.selectedSection,
    required this.selectedSubjectId,
    required this.selectedBookTypeId,
    required this.selectedChapterId,
  }) : super(key: key);

  @override
  State<HomeWorkListScreen> createState() => _HomeWorkListScreenState();
}

class _HomeWorkListScreenState extends State<HomeWorkListScreen> {

  final Repository repository = Repository();
  List<HomeworkItem> homeworkList = [];
  bool isLoading = true; // initially loading



  Future<void> getHomeWorkList( String standardId, String section , String subjectId , String booktypeId , String chapterId , String batchId) async {
    print("getHomeWorkList Token = ${standardId}");
    print("getHomeWorkList Token = ${section}");
    print("getHomeWorkList Token = ${subjectId}");
    print("getHomeWorkList Token = ${booktypeId}");
    print("getHomeWorkList Token = ${chapterId}");
    print("getHomeWorkList Token = ${batchId}");


    LoaderHelper.showLoader(context);

    try {
      print("getHomeWorkList Token = ${GetSet.accessToken}");

      final response = await repository.getHomeWorkList(GetSet.accessToken , standardId , section, subjectId, booktypeId,chapterId,batchId);

      LoaderHelper.hideLoader();
      if (response.status == 200) {

        setState(() {
          homeworkList = response.data ?? [];
          isLoading = false;
        });

        print("getHomeWorkList response::::200:::::${response}");
        print("getHomeWorkList response::::300:::::${homeworkList}");

      } else if (response.status == 401) {
        isLoading = false;
        // Show appropriate message from API
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(response.message ?? Constants.unauthorizedMessage)),
        );
      } else {
        isLoading = false;
        // Handle other unknown statuses
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(response.message ?? Constants.falseMessage)),
        );
      }
    } catch (e) {
      isLoading = false;
      // Exception (like network or parsing error)
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("getHomeWorkList failed: $e")),
      );
    } finally {

    }
  }


  @override
  void initState() {
    super.initState();

    // Delay execution until the first frame is rendered
    WidgetsBinding.instance.addPostFrameCallback((_) {
      getHomeWorkList(widget.selectedStandardId,widget.selectedSection, widget.selectedSubjectId, widget.selectedBookTypeId,widget.selectedChapterId, widget.selectedBatchId);
    });
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text("Home Work List")),
      body: isLoading
          ? Center() // Show loader until done
          : homeworkList.isEmpty
          ? Center(
        child: Text(
          "No data found",
          style: TextStyle(fontSize: 18, fontWeight: FontWeight.w500),
        ),
      )
          : ListView.builder(
        itemCount: homeworkList.length,
        itemBuilder: (context, index) {
          return GestureDetector(
            onTap: () {
              Navigator.push(
                context,
                MaterialPageRoute(
                  builder: (context) => HomeWorkDetailScreen(
                    selectedStandardId: widget.selectedStandardId,
                    selectedSection: widget.selectedSection,
                    homeWorkId: homeworkList[index].id.toString(),
                  ),
                ),
              );
            },
            child: Card(
              elevation: 10,
              margin: EdgeInsets.all(10),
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
                            homeworkList[index].message,
                            maxLines: 2,
                            overflow: TextOverflow.ellipsis,
                            style: TextStyle(
                                fontWeight: FontWeight.bold,
                                fontSize: 18),
                          ),
                        ),
                        SizedBox(width: 10),
                        Text(
                          homeworkList[index].entrydate,
                          style: TextStyle(
                              color: Colors.red, fontSize: 18),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
            ),
          );
        },
      ),
    );
  }




}
