class MergedTimetableItem {
  final int period;
  final String subject;
  final List<String> standardSections;
  final String from;
  final String to;

  MergedTimetableItem({
    required this.period,
    required this.subject,
    required this.standardSections,
    required this.from,
    required this.to,
  });
}
