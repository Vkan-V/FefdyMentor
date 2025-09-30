class TimetableGrouped {
  final String period;
  final String from;
  final String to;
  final String subject;
  final Set<String> standards;

  TimetableGrouped({
    required this.period,
    required this.from,
    required this.to,
    required this.subject,
    required this.standards,
  });
}