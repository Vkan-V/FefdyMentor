import '../ModelClass/AdminDataResponse.dart';

class AdminDataHolder {
  static final AdminDataHolder _instance = AdminDataHolder._internal();

  factory AdminDataHolder() {
    return _instance;
  }

  AdminDataHolder._internal();

  List<String> dayOrderList = [];
  List<BatchDetail> batchDetailsList = [];
  List<ClassTeacher> classTeacherList = [];
  List<OtherClass> otherClassesList = [];

  void clearAll() {
    dayOrderList.clear();
    batchDetailsList.clear();
    classTeacherList.clear();
    otherClassesList.clear();
    otherClassesList.clear();

  }
}
