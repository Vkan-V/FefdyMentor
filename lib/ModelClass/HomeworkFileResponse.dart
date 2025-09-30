class HomeworkFileResponse {
  final int status;
  final List<HomeworkFileItem>? data;
  final String? message;

  HomeworkFileResponse({
    required this.status,
    this.data,
    this.message,
  });

  factory HomeworkFileResponse.fromJson(Map<String, dynamic> json) {
    return HomeworkFileResponse(
      status: json['status'],
      data: json['data'] != null
          ? (json['data'] as List)
          .map((e) => HomeworkFileItem.fromJson(e))
          .toList()
          : null,
      message: json['message'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'status': status,
      'data': data?.map((e) => e.toJson()).toList(),
      'message': message,
    };
  }

  @override
  String toString() {
    return 'HomeworkFileResponse(status: $status, data: $data, message: $message)';
  }
}

class HomeworkFileItem {
  final int id;
  final List<String> files;
  final String datetime;

  HomeworkFileItem({
    required this.id,
    required this.files,
    required this.datetime,
  });

  factory HomeworkFileItem.fromJson(Map<String, dynamic> json) {
    return HomeworkFileItem(
      id: json['id'],
      files: List<String>.from(json['files'] ?? []),
      datetime: json['datetime'] ?? '',
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'files': files,
      'datetime': datetime,
    };
  }

  @override
  String toString() {
    return 'HomeworkFileItem(id: $id, files: $files, datetime: $datetime)';
  }
}
