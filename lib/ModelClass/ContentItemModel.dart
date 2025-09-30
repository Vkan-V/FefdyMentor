

class ChapterModel {
  final String chapterTitle;
  final List<ContentItem> contents;

  ChapterModel({required this.chapterTitle, required this.contents});
}

class ContentItem {
  final String title;
  final String type; // "video", "book", "test" etc.

  ContentItem({required this.title, required this.type});
}
