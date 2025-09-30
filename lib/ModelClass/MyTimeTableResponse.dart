class MyTimeTableResponse {
  final int status;
  final String? message;
  final List<PeriodData>? data;

  MyTimeTableResponse({
    required this.status,
    this.message,
    this.data,
  });

  factory MyTimeTableResponse.fromJson(Map<String, dynamic> json) {
    return MyTimeTableResponse(
      status: json['status'],
      message: json['message'],
      data: json['data'] != null
          ? List<PeriodData>.from(
        json['data'].map((x) => PeriodData.fromJson(x)),
      )
          : null,
    );
  }

  Map<String, dynamic> toJson() => {
    'status': status,
    if (message != null) 'message': message,
    if (data != null) 'data': data!.map((x) => x.toJson()).toList(),
  };

  @override
  String toString() {
    return 'MyTimeTableResponse(status: $status, message: $message, data: $data)';
  }
}

class PeriodData {
  final int period;
  final String from;
  final String to;
  final List<SubjectEntry> list;

  PeriodData({
    required this.period,
    required this.from,
    required this.to,
    required this.list,
  });

  factory PeriodData.fromJson(Map<String, dynamic> json) {
    return PeriodData(
      period: json['period'],
      from: json['from'],
      to: json['to'],
      list: List<SubjectEntry>.from(
        json['list'].map((x) => SubjectEntry.fromJson(x)),
      ),
    );
  }

  Map<String, dynamic> toJson() => {
    'period': period,
    'from': from,
    'to': to,
    'list': list.map((x) => x.toJson()).toList(),
  };

  @override
  String toString() {
    return 'PeriodData(period: $period, from: $from, to: $to, list: $list)';
  }
}

class SubjectEntry {
  final String standard;
  final String section;
  final String subject;

  SubjectEntry({
    required this.standard,
    required this.section,
    required this.subject,
  });

  factory SubjectEntry.fromJson(Map<String, dynamic> json) {
    return SubjectEntry(
      standard: json['standard'],
      section: json['section'],
      subject: json['subject'],
    );
  }

  Map<String, dynamic> toJson() => {
    'standard': standard,
    'section': section,
    'subject': subject,
  };

  @override
  String toString() {
    return 'SubjectEntry(standard: $standard, section: $section, subject: $subject)';
  }
}
