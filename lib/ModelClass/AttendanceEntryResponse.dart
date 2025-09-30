class AttendanceEntryResponse {
  final int status;
  final String message;

  AttendanceEntryResponse({
    required this.status,
    required this.message,
  });

  factory AttendanceEntryResponse.fromJson(Map<String, dynamic> json) {
    return AttendanceEntryResponse(
      status: json['status'],
      message: json['message'],
    );
  }

  @override
  String toString() => 'Status: $status, Message: $message';


}
