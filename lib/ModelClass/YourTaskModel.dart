class YourTaskModel {
  final int status;
  final String? message;
  final List<TaskDetails> tasks;

  YourTaskModel({
    required this.status,
    this.message,
    required this.tasks,
  });

  factory YourTaskModel.fromJson(Map<String, dynamic> json) {
    return YourTaskModel(
      status: json['status'],
      message: json['message'],
      tasks: (json['tasks'] as List?)?.map((task) => TaskDetails.fromJson(task)).toList() ?? [],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'status': status,
      'message': message,
      'tasks': tasks.map((task) => task.toJson()).toList(),
    };
  }

  @override
  String toString() {
    return 'YourTaskModel(status: $status, message: $message, tasks: $tasks)';
  }
}


class TaskDetails {
  final String taskname;
  final String taskstatus;
  final int taskid;
  final String remarks;

  TaskDetails({
    required this.taskname,
    required this.taskstatus,
    required this.taskid,
    required this.remarks,
  });

  factory TaskDetails.fromJson(Map<String, dynamic> json) {
    return TaskDetails(
      taskname: json['taskname'],
      taskstatus: json['taskstatus'],
      taskid: json['taskid'],
      remarks: json['remarks'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'taskname': taskname,
      'taskstatus': taskstatus,
      'taskid': taskid,
      'remarks': remarks,
    };
  }

  @override
  String toString() {
    return 'TaskDetails(taskname: $taskname, taskstatus: $taskstatus, taskid: $taskid, remarks: $remarks)';
  }
}
