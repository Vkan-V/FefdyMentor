class ChapterWiseReportResponse {
  int? status;
  String? message;
  List<ChapterDetails>? chapters;

  ChapterWiseReportResponse({this.status, this.message, this.chapters});

  factory ChapterWiseReportResponse.fromJson(Map<String, dynamic> json) {
    return ChapterWiseReportResponse(
      status: json['status'],
      message: json['message'],
      chapters: json['chapters'] != null
          ? List<ChapterDetails>.from(json['chapters'].map((x) => ChapterDetails.fromJson(x)))
          : null,
    );
  }

  Map<String, dynamic> toJson() => {
    'status': status,
    'message': message,
    'chapters': chapters?.map((x) => x.toJson()).toList(),
  };

  @override
  String toString() {
    return 'ChapterWiseReportResponse(status: $status, message: $message, chapters: $chapters)';
  }
}


class ChapterDetails {
  String? subchapter;
  List<SubDetail>? subdetails;

  ChapterDetails({this.subchapter, this.subdetails});

  factory ChapterDetails.fromJson(Map<String, dynamic> json) {
    return ChapterDetails(
      subchapter: json['subchapter'],
      subdetails: json['subdetails'] != null
          ? List<SubDetail>.from(json['subdetails'].map((x) => SubDetail.fromJson(x)))
          : [],
    );
  }

  Map<String, dynamic> toJson() => {
    'subchapter': subchapter,
    'subdetails': subdetails?.map((x) => x.toJson()).toList(),
  };

  @override
  String toString() {
    return 'Chapter(subchapter: $subchapter, subdetails: $subdetails)';
  }
}

class SubDetail {
  String? type;
  int? status;

  SubDetail({this.type, this.status});

  factory SubDetail.fromJson(Map<String, dynamic> json) {
    return SubDetail(
      type: json['type'],
      status: json['status'],
    );
  }

  Map<String, dynamic> toJson() => {
    'type': type,
    'status': status,
  };

  @override
  String toString() {
    return 'SubDetail(type: $type, status: $status)';
  }
}
