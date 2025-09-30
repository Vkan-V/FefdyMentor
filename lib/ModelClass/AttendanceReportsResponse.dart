class AttendanceReportsResponse {
  final int status;
  final int totalDays;
  final String? message;
  final List<LeaveDetail> leaveDetails;

  AttendanceReportsResponse({
    required this.status,
    required this.totalDays,
    required this.message,
    required this.leaveDetails,
  });

  factory AttendanceReportsResponse.fromJson(Map<String, dynamic> json) {
    return AttendanceReportsResponse(
      status: json['status'] ?? 0,
      totalDays: json['totaldays'] ?? 0,
      message: json['message'] ?? "",
      leaveDetails: (json['leavedetails'] as List<dynamic>?)
          ?.map((e) => LeaveDetail.fromJson(e))
          .toList() ??
          [],
    );
  }

  Map<String, dynamic> toJson() => {
    'status': status,
    'totaldays': totalDays,
    'message': message,
    'leavedetails': leaveDetails.map((e) => e.toJson()).toList(),
  };
}

class LeaveDetail {
  final String name;
  final int present;
  final int absent;
  final int late;
  final int fna;
  final int ana;

  LeaveDetail({
    required this.name,
    required this.present,
    required this.absent,
    required this.late,
    required this.fna,
    required this.ana,
  });

  factory LeaveDetail.fromJson(Map<String, dynamic> json) {
    return LeaveDetail(
      name: json['name'] ?? '',
      present: json['present'] ?? 0,
      absent: json['absent'] ?? 0,
      late: json['late'] ?? 0,
      fna: json['Fna'] ?? 0,
      ana: json['Ana'] ?? 0,
    );
  }

  Map<String, dynamic> toJson() => {
    'name': name,
    'present': present,
    'absent': absent,
    'late': late,
    'Fna': fna,
    'Ana': ana,
  };
}
