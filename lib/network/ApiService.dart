import 'dart:io';

import 'package:dio/dio.dart';
import 'ApiClient.dart';

class ApiService {
  final ApiClient apiClient = ApiClient();

  Future<Response> loginUser(String username, String password, String deviceId , String logfornext) async {
    Map<String, dynamic> requestBody = {
      "username": username,
      "password": password,
      "devicetoken": deviceId,
      "logfornext" : logfornext
    };
    return await apiClient.postData("login", requestBody); // Replace "login" with your API path
  }



  Future<Response> owntimeTable(String accesstoken, String day) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken,
      "dayorder" : day
    };
    return await apiClient.postData("owntimetable", requestBody);
  }

  Future<Response> myClassTimeTable(String accesstoken, String day, String standard , String section) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken,
      "dayorder" : day ,
      "standard" : standard ,
      "section" : section ,
    };
    return await apiClient.postData("myclasstimetable", requestBody);
  }

  Future<Response> getTasks(String accesstoken , String type , String taskid , String status , String remarks) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken,
      "type": type,
      "taskid": taskid,
      "status" : status,
      "remarks" : remarks,

    };
    return await apiClient.postData("yourtasks", requestBody);
  }

  Future<Response> studentsList(String accesstoken, String standard, String section, String date, String homeWorkId) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken,
      "standard": standard,
      "section": section,
      "date": date,
      "homeworkid": homeWorkId,
    };
    return await apiClient.postData("studentlist", requestBody);
  }

  Future<Response> getNotifications(String accesstoken) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken
    };
    return await apiClient.postData("notification", requestBody);
  }

  Future<Response> Profile(String accesstoken) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken
    };
    return await apiClient.postData("profile", requestBody);
  }

  Future<Response> getStudentAttendanceList(String accesstoken,String standard, String section , String date ) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken ,
      "standard": standard ,
      "section": section ,
      "date": date ,


    };
    return await apiClient.postData("studentlist", requestBody);
  }

  Future<Response> attendanceEntry(Map<String, dynamic> requestBody) async {
    return await apiClient.postData("attendanceentry", requestBody);
  }

  Future<Response> sendNotificationToStudents(
      String accessToken,
      String jsonEncodedStudentIds, // this is a string
      ) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accessToken,
      "studentIds": jsonEncodedStudentIds // send as string
    };

    return await apiClient.postData("sendnotification", requestBody);
  }



  Future<Response> getLeaveRequest(String accesstoken) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken
    };
    return await apiClient.postData("getleaverequests", requestBody);
  }

  Future<Response> getAttendanceReports(String accesstoken , String standard , String section , String batch , String month , String year) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken,
      "standard": standard,
      "section": section,
      "batch": batch,
      "month": month,
      "year": year,
    };
    return await apiClient.postData("attendancereports", requestBody);
  }

  Future<Response> putLeaveRequest(String accesstoken , String leavetype , String fromdate , String todate , String reason) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken,
      "leavetype": leavetype,
      "fromdate": fromdate,
      "todate": todate,
      "reason": reason,
    };
    return await apiClient.postData("putleaverequests", requestBody);
  }

  Future<Response> adminData(String accesstoken) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken,
    };
    return await apiClient.postData("admindata", requestBody);
  }

  Future<Response> takeTestReports(String accesstoken , int studentId, int subjectId ) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken ,
      "student_id": studentId ,
      "subject_id": subjectId ,

    };
    return await apiClient.postData("taketest_report", requestBody);
  }


  Future<Response> getChapters(String accesstoken , int standard , int subject , int bookType ) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken ,
      "standard": standard ,
      "subject": subject ,
      "booktype": bookType ,
    };
    return await apiClient.postData("chapterlist", requestBody);
  }


  Future<Response> chapterWiseReport(String accesstoken, String chapterid, String studentid) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken,
      "chapterid": chapterid,
      "studentid": studentid,
    };
    return await apiClient.postData("chapterwisereports", requestBody);
  }


  Future<Response> getHomeWorkList(String accesstoken , String standardId, String section , String subjectId , String booktypeId , String chapterId , String batchId) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken,
      "standard": standardId,
      "section": section,
      "subject": subjectId,
      "booktype": booktypeId,
      "chapterid": chapterId,
      "batch": batchId,
    };
    return await apiClient.postData("homeworklist", requestBody);
  }

  Future<Response> getSubmittedFiles(String accesstoken, String homeworkId ,String studentId) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken,
      "homeworkid":  homeworkId,
      "studentid":  studentId,
    };
    return await apiClient.postData("submitlist", requestBody);
  }

  Future<Response> updateHomeWorkStatus(String accesstoken, String homeworkId ,String studentId, String status) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken,
      "homeworkid":  homeworkId,
      "studentid":  studentId,
      "status":  status,
    };
    return await apiClient.postData("statusupdate", requestBody);
  }

  Future<Response> logout(String accesstoken) async {
    Map<String, dynamic> requestBody = {
      "accesstoken": accesstoken,
    };
    return await apiClient.postData("logout", requestBody);
  }




  Future<Response> updateProfile(
      String accesstoken,
      File profileimage,
      ) async {
    FormData formData = FormData.fromMap({
      "accesstoken": accesstoken,
      "profileimage": await MultipartFile.fromFile(
        profileimage.path,
        filename: profileimage.path.split('/').last,
      ),
    });

    return await apiClient.postDataMultipart("editprofile", formData);
  }

/*  Future<Response> updateProfile(
      String accesstoken,
      String name,
      String phonenumber,
      String address,
      File profileimage,
      ) async {
    FormData formData = FormData.fromMap({
      "accesstoken": accesstoken,
      "name": name,
      "phonenumber": phonenumber,
      "address": address,
      "profileimage": await MultipartFile.fromFile(
        profileimage.path,
        filename: profileimage.path.split('/').last,
      ),
    });

    return await apiClient.postDataMultipart("editprofile", formData);
  }*/

//live source

}
