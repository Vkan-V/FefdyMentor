import 'package:dio/dio.dart';

class ApiClient {

  final Dio dio = Dio(
    BaseOptions(
      baseUrl: "https://admin.fefdygo.com/teacher/v1/", // Base API URL
      connectTimeout: const Duration(seconds: 10), // Timeout settings
      receiveTimeout: const Duration(seconds: 10),
    ),
  );

  Future<Response> postData(String endpoint, Map<String, dynamic> data) async {
    try {
      Response response = await dio.post(endpoint, data: data);
      return response;
    } catch (e) {
      throw Exception("API Error: $e");
    }
  }

  Future<Response> postDataMultipart(String url, FormData formData) async {
    return await dio.post(
      url,
      data: formData,
      options: Options(
        contentType: 'multipart/form-data',
      ),
    );
  }


}
