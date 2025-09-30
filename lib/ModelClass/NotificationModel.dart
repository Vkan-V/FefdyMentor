class NotificationModel {
  final int status;
  final String? message;
  final List<NotificationDetails>? notifications;

  NotificationModel({
    required this.status,
    required this.message,
    required this.notifications,
  });

  factory NotificationModel.fromJson(Map<String, dynamic> json) {
    return NotificationModel(
      status: json['status'],
      message: json['message'],
      notifications: json['notifications'] != null
          ? (json['notifications'] as List)
          .map((e) => NotificationDetails.fromJson(e))
          .toList()
          : [], // Safely return an empty list if 'notifications' is missing
    );
  }


  Map<String, dynamic> toJson() {
    return {
      'status': status,
      'message': message,
      'notifications': notifications?.map((e) => e.toJson()).toList(),
    };
  }

  @override
  String toString() {
    return 'NotificationModel(status: $status, message: $message, notifications: $notifications)';
  }
}


class NotificationDetails {
  final String title;
  final String message;
  final String date;

  NotificationDetails({
    required this.title,
    required this.message,
    required this.date,
  });

  factory NotificationDetails.fromJson(Map<String, dynamic> json) {
    return NotificationDetails(
      title: json['title'],
      message: json['message'],
      date: json['date'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'title': title,
      'message': message,
      'date': date,
    };
  }

  @override
  String toString() {
    return 'NotificationDetails(title: $title, message: $message, date: $date)';
  }
}
