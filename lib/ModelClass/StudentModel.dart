class StudentResponse {
  final int status;
  final String? message;
  final List<Student> data;

  StudentResponse({
    required this.status,
    this.message,
    required this.data,
  });

  factory StudentResponse.fromJson(Map<String, dynamic> json) {
    return StudentResponse(
      status: json['status'],
      message: json['message'],
      data: (json['data'] as List<dynamic>?)
          ?.map((e) => Student.fromJson(e))
          .toList() ??
          [], // default to empty list if null
    );
  }


  Map<String, dynamic> toJson() {
    return {
      'status': status,
      'message': message,
      'data': data.map((e) => e.toJson()).toList(),
    };
  }

  @override
  String toString() {
    return 'StudentResponse(status: $status, message: $message, data: $data)';
  }

}

class Student {
  final int studentid;
  final String studentname;
  final int attendancestatus;
  final int homeworkstatus;

  Student({
    required this.studentid,
    required this.studentname,
    required this.attendancestatus,
    required this.homeworkstatus,
  });

  factory Student.fromJson(Map<String, dynamic> json) {
    return Student(
      studentid: json['studentid'],
      studentname: json['studentname'],
      attendancestatus: json['attendancestatus'] ?? 0,
      homeworkstatus: json['homeworkstatus'] ?? 0,
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'studentid': studentid,
      'studentname': studentname,
      'attendancestatus': attendancestatus,
      'homeworkstatus': homeworkstatus,
    };
  }

  @override
  String toString() {
    return 'Student(studentid: $studentid, studentname: $studentname, attendancestatus: $attendancestatus, homeworkstatus: $homeworkstatus)';
  }
}

