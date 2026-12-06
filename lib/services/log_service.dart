import 'package:flutter/foundation.dart';

/// Single app-wide in-memory log. Everything the app does (detect, probe,
/// unlock attempts) is appended here with a timestamp.
class LogEntry {
  final DateTime time;
  final String tag;
  final String message;

  LogEntry(this.time, this.tag, this.message);

  @override
  String toString() {
    final t =
        '${time.hour.toString().padLeft(2, '0')}:${time.minute.toString().padLeft(2, '0')}:${time.second.toString().padLeft(2, '0')}';
    return '[$t] [$tag] $message';
  }
}

class LogService {
  LogService._();
  static final LogService instance = LogService._();

  final ValueNotifier<List<LogEntry>> entries = ValueNotifier(const []);

  void log(String tag, String message) {
    final next = List<LogEntry>.from(entries.value)
      ..add(LogEntry(DateTime.now(), tag, message));
    entries.value = next;
  }

  void clear() => entries.value = const [];

  String exportText() => entries.value.map((e) => e.toString()).join('\n');
}
