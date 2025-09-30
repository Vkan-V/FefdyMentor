import 'package:flutter/material.dart';
import 'package:flutterprojects/GetSet.dart';
import 'package:flutterprojects/ModelClass/ChapterWiseReportResponse.dart';
import '../../Configs/AlertDialogHelper.dart';
import '../../Configs/Constants.dart';
import '../../Configs/LoaderHelper.dart';
import '../../network/Repository.dart';

class ChapterWiseDetailScreen extends StatefulWidget {
  final String chapterId;
  final String studentId;

  const ChapterWiseDetailScreen({
    Key? key,
    required this.chapterId,
    required this.studentId,
  }) : super(key: key);

  @override
  State<ChapterWiseDetailScreen> createState() => _ChapterWiseDetailScreenState();
}

class _ChapterWiseDetailScreenState extends State<ChapterWiseDetailScreen> {
  late Future<List<ChapterDetails>> _futureChapters;
  final Repository repository = Repository();
  bool isLoading = false;

  @override
  void initState() {
    super.initState();

    _futureChapters = chapterWiseReport(widget.chapterId, widget.studentId);

    print("Helloo ${widget.chapterId}");
    print("Helloo11::${widget.studentId}");
    print("Helloo:access:::: ${GetSet.accessToken}");
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: Text("Chapter Wise Details")),
      body: Column(
        children: [
          SizedBox(height: 10),

          // Legend Row
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16.0),
            child: Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                _buildLegendCircle(Colors.red, "In-complete"),
                SizedBox(width: 20),
                _buildLegendCircle(Colors.green, "Completed"),
              ],
            ),
          ),

          SizedBox(height: 10),

          // Data Section
          Expanded(
            child: FutureBuilder<List<ChapterDetails>>(
              future: _futureChapters,
              builder: (context, snapshot) {
                if (snapshot.connectionState == ConnectionState.waiting) {
                  return Center(child: CircularProgressIndicator());
                }

                if (!snapshot.hasData || snapshot.data!.isEmpty) {
                  return Center(child: Text("No data found"));
                }

                final chapters = snapshot.data!;

                return ListView.builder(
                  padding: EdgeInsets.all(12),
                  itemCount: chapters.length,
                  itemBuilder: (context, index) {
                    final chapter = chapters[index];

                    return Container(
                      margin: EdgeInsets.only(bottom: 10),
                      decoration: BoxDecoration(
                        color: Color(0xFFFFA37C),
                        borderRadius: BorderRadius.circular(10),
                      ),
                      child: ExpansionTile(
                        tilePadding: EdgeInsets.symmetric(horizontal: 16),
                        childrenPadding: EdgeInsets.symmetric(horizontal: 16, vertical: 8),
                        iconColor: Colors.white,
                        collapsedIconColor: Colors.white,
                        title: Text(
                          chapter.subchapter ?? "No Title",
                          style: TextStyle(color: Colors.white, fontWeight: FontWeight.bold),
                        ),
                        children: chapter.subdetails?.map((item) {
                          return Column(
                            children: [
                              ListTile(
                                leading: Icon(
                                  Icons.circle,
                                  color: getStatusColor(item.status),
                                  size: 18,
                                ),
                                title: Text(item.type ?? "Unknown"),
                              ),
                              Divider(height: 1),
                            ],
                          );
                        }).toList() ?? [],
                      ),
                    );
                  },
                );
              },
            ),
          ),
        ],
      ),
    );
  }

// Legend Item
  Widget _buildLegendCircle(Color color, String label) {
    return Row(
      children: [
        Icon(Icons.circle, color: color, size: 16),
        SizedBox(width: 4),
        Text(label, style: TextStyle(fontSize: 14)),
      ],
    );
  }

  Future<List<ChapterDetails>> chapterWiseReport(String chapterId, String studentId) async {
    try {
      final response = await repository.chapterWiseReport(
        GetSet.accessToken, chapterId, studentId);

      if (response.status == 200) {
        print("chapterWiseReport::${response.chapters}");
        return response.chapters ?? [];

      } else if (response.status == 401) {

        AlertDialogHelper.showCustomAlertDialog(
          context: context,
          content: "Your account has used on another mobile, So we can't able to continue!",
          from: "",
          buttonText: "Logout",
        );

      } else {
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(response.message?? Constants.falseMessage)),
        );
      }
    } catch (e) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text("chapterWiseReport failed: $e")),
      );
    }

    return [];
  }


  Color getStatusColor(int? status) {
    switch (status) {
      case 0:
        return Colors.red; // Not completed
      case 1:
        return Colors.green; // Completed
      default:
        return Colors.grey; // Unknown
    }
  }
}
