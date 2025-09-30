class AdminDataResponse {

  final int? status;
  final String? name;
  final String? profile_image;
  final List<String>? dayorder;
  final List<BatchDetail>? batchdetails;
  final List<ClassTeacher>? classteacher;
  final List<OtherClass>? otherclasses;

  AdminDataResponse({
    this.status,
    this.name,
    this.profile_image,
    this.dayorder,
    this.batchdetails,
    this.classteacher,
    this.otherclasses,
  });

  factory AdminDataResponse.fromJson(Map<String, dynamic> json) {
    return AdminDataResponse(
      status: json['status'],
      name: json['name'],
      profile_image: json['profile_image'],
      dayorder: (json['dayorder'] as List?)?.cast<String>(),
      batchdetails: (json['batchdetails'] as List?)
          ?.map((e) => BatchDetail.fromJson(e))
          .toList(),
      classteacher: (json['classteacher'] as List?)
          ?.map((e) => ClassTeacher.fromJson(e))
          .toList(),
      otherclasses: (json['otherclasses'] as List?)
          ?.map((e) => OtherClass.fromJson(e))
          .toList(),
    );
  }

  Map<String, dynamic> toJson() => {
    'status': status,
    'name': name,
    'profile_image': profile_image,
    'dayorder': dayorder,
    'batchdetails': batchdetails?.map((e) => e.toJson()).toList(),
    'classteacher': classteacher?.map((e) => e.toJson()).toList(),
    'otherclasses': otherclasses?.map((e) => e.toJson()).toList(),
  };
}

class BatchDetail {
  final int? id;
  final String? batch;
  final String? isCurrent;

  BatchDetail({this.id, this.batch, this.isCurrent});

  factory BatchDetail.fromJson(Map<String, dynamic> json) {
    return BatchDetail(
      id: json['id'],
      batch: json['batch'],
      isCurrent: json['is_current'],
    );
  }

  Map<String, dynamic> toJson() => {
    'id': id,
    'batch': batch,
    'is_current': isCurrent,
  };

  @override
  String toString() {
    return 'BatchDetail(id: $id, batch: $batch, is_current: $isCurrent)';
  }
}

class ClassTeacher {
  final int? standardid;
  final String? standardname;
  final String? section;

  ClassTeacher({this.standardid, this.standardname, this.section});

  factory ClassTeacher.fromJson(Map<String, dynamic> json) {
    return ClassTeacher(
      standardid: json['standardid'],
      standardname: json['standardname'],
      section: json['section'],
    );
  }

  Map<String, dynamic> toJson() => {
    'standardid': standardid,
    'standardname': standardname,
    'section': section,
  };

  @override
  String toString() {
    return 'ClassTeacher(standardid: $standardid, standardname: $standardname, section: $section)';
  }
}

class OtherClass {
  final int? id;
  final int? standardid;
  final String? standardname;
  final String? section;
  final int? subjectid;
  final int? test_report_sub;
  final String? subjectname;
  final List<BookType>? bookType;

  OtherClass({
    this.id,
    this.standardid,
    this.standardname,
    this.section,
    this.subjectid,
    this.test_report_sub,
    this.subjectname,
    this.bookType,
  });

  factory OtherClass.fromJson(Map<String, dynamic> json) {
    return OtherClass(
      id: json['id'],
      standardid: json['standardid'],
      standardname: json['standardname'],
      section: json['section'],
      subjectid: json['subjectid'],
      test_report_sub: json['test_report_sub'],
      subjectname: json['subjectname'],
      bookType: (json['book_type'] as List?)
          ?.map((e) => BookType.fromJson(e))
          .toList(),
    );
  }

  Map<String, dynamic> toJson() => {
    'id': id,
    'standardid': standardid,
    'standardname': standardname,
    'section': section,
    'subjectid': subjectid,
    'test_report_sub': test_report_sub,
    'subjectname': subjectname,
    'book_type': bookType?.map((e) => e.toJson()).toList(),
  };

  @override
  String toString() {
    return 'OtherClass(id: $id, standardid: $standardid, standardname: $standardname, section: $section, subjectid: $subjectid,  test_report_sub: $test_report_sub, subjectname: $subjectname, bookType: $bookType)';
  }
}

class BookType {
  final int? id;
  final String? booktype;

  BookType({this.id, this.booktype});

  factory BookType.fromJson(Map<String, dynamic> json) {
    return BookType(
      id: json['id'],
      booktype: json['booktype'],
    );
  }

  Map<String, dynamic> toJson() => {
    'id': id,
    'booktype': booktype,
  };

  @override
  String toString() {
    return 'BookType(id: $id, booktype: $booktype)';
  }
}
