class LeaveResponse {
  final int? status;
  final String? message;
  final List<LeaveData>? leavedetails;

  LeaveResponse({required this.status,required this.message, required this.leavedetails});

  factory LeaveResponse.fromJson(Map<String, dynamic> json) {
    return LeaveResponse(
      status: json['status'],
      message: json['message'],
      leavedetails: json['leavedetails'] != null
          ? (json['leavedetails'] as List)
          .map((e) => LeaveData.fromJson(e))
          .toList()
          : [], // Return empty list instead of null
    );
  }

}

class LeaveData {
  final String leavetype;
  final String status;
  final String fromdate;
  final String todate;

  LeaveData({
    required this.leavetype,
    required this.status,
    required this.fromdate,
    required this.todate,
  });

  factory LeaveData.fromJson(Map<String, dynamic> json) {
    return LeaveData(
      leavetype: json['leavetype'],
      status: json['status'],
      fromdate: json['fromdate'],
      todate: json['todate'],
    );
  }
}
