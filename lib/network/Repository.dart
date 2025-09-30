import 'dart:io';

import 'package:flutterprojects/ModelClass/AttendanceEntryResponse.dart';
import 'package:flutterprojects/ModelClass/ChapterWiseReportResponse.dart';
import 'package:flutterprojects/ModelClass/MyClassTimeTableResponse.dart';
import 'package:flutterprojects/ModelClass/ProfileResponse.dart';
import 'package:flutterprojects/ModelClass/YourTaskModel.dart';
import '../ModelClass/AdminDataResponse.dart';
import '../ModelClass/AttendanceReportsResponse.dart';
import '../ModelClass/ChapterListResponse.dart';
import '../ModelClass/HomeWorkListResponse.dart';
import '../ModelClass/HomeworkFileResponse.dart';
import '../ModelClass/LeaveResponse.dart';
import '../ModelClass/TaketestResponse.dart';
import '../network/ApiService.dart';
import 'package:dio/dio.dart';
import 'package:flutterprojects/ModelClass/StudentModel.dart';
import 'package:flutterprojects/ModelClass/NotificationModel.dart';
import 'package:flutterprojects/ModelClass/MyTimeTableResponse.dart';

class Repository {
  final ApiService apiService = ApiService();

  Future<Map<String, dynamic>> login(String username, String password, String deviceId,String logfornext) async {
    try {
      Response response = await apiService.loginUser(username, password, deviceId , logfornext);
      return response.data;
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }


  Future<MyTimeTableResponse> owntimeTable(String accesstoken, String day) async {
    try {
      Response response = await apiService.owntimeTable(accesstoken, day);
      print("owntimeTable Repo:: ${response}");
      return MyTimeTableResponse.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }

  Future<MyClassTimeTableResponse> myClassTimeTable(String accesstoken, String day, String standard , String section ) async {
    try {
      Response response = await apiService.myClassTimeTable(accesstoken, day,standard,section);

      // Always parse response into the model, even if status != 200
      return MyClassTimeTableResponse.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }


  Future<YourTaskModel> getTasks(String accesstoken , String type , String taskid , String status , String remarks) async {
    try {
      Response response = await apiService.getTasks(accesstoken, type ,taskid ,status,remarks);

      return YourTaskModel.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error:::$e");
    }
  }

  Future<StudentResponse> studentsList(String accesstoken, String standard, String section, String date ,String homeWorkId) async {
    try {
      Response response = await apiService.studentsList(accesstoken, standard, section, date , homeWorkId);
      print("studentsList Repo:: ${response}");
      return StudentResponse.fromJson(response.data);

    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }

  Future<NotificationModel> getNotifications(String accesstoken) async {
    try {
      Response response = await apiService.getNotifications(accesstoken);
      print("getNotifications Repo::111:::${response}");
      return NotificationModel.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }

  Future<Profileresponse> profile (String accesstoken) async {
    try {
      Response response = await apiService.Profile(accesstoken);
      return Profileresponse.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }

  Future<Response> getStudentAttendanceListRaw(
      String accessToken,
      String standard,
      String section,
      String date
      ) async {
    try {
      Response response = await apiService.getStudentAttendanceList(
        accessToken,
        standard,
        section,
        date,
      );

      return response; // raw response
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }


  Future<AttendanceEntryResponse> attendanceEntry(
      Map<String, dynamic> requestBody
      ) async {
    try {
      Response response = await apiService.attendanceEntry(
        requestBody
      );
      return AttendanceEntryResponse.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }

  Future<Response> sendNotificationToStudents(
      String accessToken,
      String jsonEncodedStudentIds,
      ) async {
    try {
      return await apiService.sendNotificationToStudents(
        accessToken,
        jsonEncodedStudentIds,
      );
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }

  Future<LeaveResponse> getleaveRequest(String accesstoken) async {
    try {
      Response response = await apiService.getLeaveRequest(accesstoken);
      print("getleaveRequest::::repo${response}");

      return LeaveResponse.fromJson(response.data);
    } catch (e) {
      throw Exception("getleaveRequest Repository Error: $e");
    }
  }

  Future<AttendanceReportsResponse> attendanceReports (String accesstoken , String standard , String section , String batch , String month , String year) async {
    try {
      Response response = await apiService.getAttendanceReports(accesstoken,standard , section ,batch , month ,year);

      // Convert response data to StudentResponse model
      return AttendanceReportsResponse.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }


  Future<Map<String, dynamic>> putLeaveRequest (String accesstoken , String leavetype , String fromdate , String todate , String reason) async {
    try {
      Response response = await apiService.putLeaveRequest(accesstoken,leavetype , fromdate ,todate , reason);
      return response.data;
    } catch (e) {
      throw Exception("Repository Error:::$e");
    }
  }

  Future<AdminDataResponse> adminData(String accesstoken) async {
    try {
      Response response = await apiService.adminData(accesstoken);

      // Always parse response into the model, even if status != 200
      return AdminDataResponse.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }


  Future<TakeTestResponse> takeTestReports (String accesstoken , int studentId, int subjectId) async {
    try {
      Response response = await apiService.takeTestReports(accesstoken ,studentId, subjectId);
      print("takeTestReports Response::::repo${response}");

      // Convert response data to StudentResponse model
      return TakeTestResponse.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }

  Future<ChapterListResponse> getChapters (String accesstoken , int standard , int subject , int bookType ) async {
    try {
      Response response = await apiService.getChapters(accesstoken,standard,subject,bookType);

      // Convert response data to StudentResponse model
      return ChapterListResponse.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }



  Future<ChapterWiseReportResponse> chapterWiseReport(String accesstoken, String chapterId, String studentId) async {
    try {
      Response response = await apiService.chapterWiseReport(accesstoken, chapterId, studentId);
      return ChapterWiseReportResponse.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }

  Future<HomeWorkListResponse> getHomeWorkList (String accesstoken , String standardId, String section , String subjectId , String booktypeId , String chapterId , String batchId) async {
    try {
      Response response = await apiService.getHomeWorkList(accesstoken,standardId , section , subjectId,booktypeId, chapterId, batchId);

      return HomeWorkListResponse.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }

  Future<HomeworkFileResponse> getSubmittedFiles(String accesstoken, String homeworkId ,String studentId) async {
    try {
      Response response = await apiService.getSubmittedFiles(accesstoken, homeworkId ,studentId);
      return HomeworkFileResponse.fromJson(response.data);
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }


  Future<Map<String, dynamic>> updateHomeWorkStatus(String accesstoken, String homeworkId ,String studentId, String status) async {
    try {
      Response response = await apiService.updateHomeWorkStatus(accesstoken, homeworkId,studentId,status);
      return response.data;
    } catch (e) {
      throw Exception("updateHomeWorkStatus Error: $e");
    }
  }

  Future<Map<String, dynamic>> logout(String accesstoken) async {
    try {
      Response response = await apiService.logout(accesstoken);
      return response.data;
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }

  Future<Map<String, dynamic>> updateProfile(String accesstoken,File profileimage) async {
    try {
      Response response = await apiService.updateProfile(accesstoken,profileimage);
      print("updateProfile Repo::::${response}");
      return response.data;
    } catch (e) {
      throw Exception("Repository Error: $e");
    }
  }


}
