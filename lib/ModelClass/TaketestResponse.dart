class TakeTestResponse {
  final int status;
  final List<ParentTestReport> parentTestReport;

  TakeTestResponse({
    required this.status,
    required this.parentTestReport,
  });

  factory TakeTestResponse.fromJson(Map<String, dynamic> json) {
    return TakeTestResponse(
      status: json['status'] ?? 0,
      parentTestReport: (json['parent_testreport'] != null && json['parent_testreport'] is List)
          ? (json['parent_testreport'] as List)
          .map((e) => ParentTestReport.fromJson(e))
          .toList()
          : [],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'status': status,
      'parent_testreport': parentTestReport.map((e) => e.toJson()).toList(),
    };
  }
}

class ParentTestReport {
  final String chaptername;
  final List<Subchapter> subchapters;

  ParentTestReport({
    required this.chaptername,
    required this.subchapters,
  });

  factory ParentTestReport.fromJson(Map<String, dynamic> json) {
    return ParentTestReport(
      chaptername: json['chaptername'] ?? '',
      subchapters: (json['subchapters'] != null && json['subchapters'] is List)
          ? (json['subchapters'] as List)
          .map((e) => Subchapter.fromJson(e))
          .toList()
          : [],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'chaptername': chaptername,
      'subchapters': subchapters.map((e) => e.toJson()).toList(),
    };
  }
}

class Subchapter {
  final String maxMarksObtained;
  final String subchapterName;
  final int percentage;
  final int numAttempts;
  final int subChapId;

  Subchapter({
    required this.maxMarksObtained,
    required this.subchapterName,
    required this.percentage,
    required this.numAttempts,
    required this.subChapId,
  });

  factory Subchapter.fromJson(Map<String, dynamic> json) {
    return Subchapter(
      maxMarksObtained: json['maxmarksobtained'] ?? '',
      subchapterName: json['subchaptername'] ?? '',
      percentage: json['percentage'] ?? 0,
      numAttempts: json['num_attempts'] ?? 0,
      subChapId: json['sub_chap_id'] ?? 0,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'maxmarksobtained': maxMarksObtained,
      'subchaptername': subchapterName,
      'percentage': percentage,
      'num_attempts': numAttempts,
      'sub_chap_id': subChapId,
    };
  }
}
