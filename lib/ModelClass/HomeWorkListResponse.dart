class HomeWorkListResponse {
  final int status;
  final String? message;
  final List<HomeworkItem>? data;

  HomeWorkListResponse({
    required this.status,
    this.message,
    this.data,
  });

  factory HomeWorkListResponse.fromJson(Map<String, dynamic> json) {
    return HomeWorkListResponse(
      status: json['status'] ?? 0,
      message: json['message'],
      data: json['data'] != null
          ? List<HomeworkItem>.from(
          json['data'].map((x) => HomeworkItem.fromJson(x)))
          : null,
    );
  }

  @override
  String toString() {
    return 'HomeworkResponseModel(status: $status, message: $message, data: ${data?.map((e) => e.toString()).toList()})';
  }

}


class HomeworkItem {
  final int id;
  final String uploadfile;
  final String message;
  final String submissiondata;
  final String isMandatory;
  final String entrydate;

  HomeworkItem({
    required this.id,
    required this.uploadfile,
    required this.message,
    required this.submissiondata,
    required this.isMandatory,
    required this.entrydate,
  });

  factory HomeworkItem.fromJson(Map<String, dynamic> json) {
    return HomeworkItem(
      id: json['id'] ?? 0,
      uploadfile: json['uploadfile'] ?? '',
      message: json['message'] ?? '',
      submissiondata: json['submissiondata'] ?? '',
      isMandatory: json['is_mandatory'] ?? '',
      entrydate: json['entrydate'] ?? '',
    );
  }

  @override
  String toString() {
    return 'HomeworkItem(id: $id, uploadfile: $uploadfile, message: $message, '
        'submissiondata: $submissiondata, isMandatory: $isMandatory, entrydate: $entrydate)';
  }
}

