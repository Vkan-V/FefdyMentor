class ChapterListResponse {
  final int status;
  final String? message;
  final List<Chapter>? chapters;

  ChapterListResponse({
    required this.status,
    this.message,
    this.chapters,
  });

  factory ChapterListResponse.fromJson(Map<String, dynamic> json) {
    return ChapterListResponse(
      status: json['status'],
      message: json['message'], // This will be null if not present
      chapters: json['chapters'] != null
          ? (json['chapters'] as List)
          .map((chapterJson) => Chapter.fromJson(chapterJson))
          .toList()
          : null,
    );
  }

  Map<String, dynamic> toJson() => {
    'status': status,
    if (message != null) 'message': message,
    if (chapters != null)
      'chapters': chapters!.map((c) => c.toJson()).toList(),
  };

  @override
  String toString() {
    return 'ChapterListResponse(status: $status, message: $message, chapters: $chapters)';
  }
}

class Chapter {
  final int id;
  final String chaptername;

  Chapter({
    required this.id,
    required this.chaptername,
  });

  factory Chapter.fromJson(Map<String, dynamic> json) {
    return Chapter(
      id: json['id'],
      chaptername: json['chaptername'],
    );
  }

  Map<String, dynamic> toJson() => {
    'id': id,
    'chaptername': chaptername,
  };

  @override
  String toString() {
    return 'Chapter(id: $id, chaptername: $chaptername)';
  }


}
