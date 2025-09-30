class MyClassTimeTableResponse {
  final int status;
  final String? message;
  final List<MyClassPeriodData> data;

  MyClassTimeTableResponse({
    required this.status,
    this.message,
    required this.data,
  });

  factory MyClassTimeTableResponse.fromJson(Map<String, dynamic> json) {
    return MyClassTimeTableResponse(
      status: json['status'],
      message: json['message'],
      data: json['data'] != null
          ? List<MyClassPeriodData>.from(
        json['data'].map((x) => MyClassPeriodData.fromJson(x)),
      )
          : <MyClassPeriodData>[], // fallback to empty list if null
    );
  }

  Map<String, dynamic> toJson() {
    final map = {
      'status': status,
      'data': data.map((x) => x.toJson()).toList(),
    };
    if (message != null) {
      map['message'] = message!;
    }
    return map;
  }

  @override
  String toString() {
    return 'MyClassTimeTableResponse(status: $status, message: $message, data: $data)';
  }
}

class MyClassPeriodData {
  final int period;
  final String from;
  final String to;
  final String subject;
  final String teachername;

  MyClassPeriodData({
    required this.period,
    required this.from,
    required this.to,
    required this.subject,
    required this.teachername,
  });

  factory MyClassPeriodData.fromJson(Map<String, dynamic> json) {
    return MyClassPeriodData(
      period: json['period'],
      from: json['from'],
      to: json['to'],
      subject: json['subject'],
      teachername: json['teachername'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'period': period,
      'from': from,
      'to': to,
      'subject': subject,
      'teachername': teachername,
    };
  }

  @override
  String toString() {
    return 'MyClassPeriodData(period: $period, from: $from, to: $to, subject: $subject, teachername: $teachername)';
  }
}
