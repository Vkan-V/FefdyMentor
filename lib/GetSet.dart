class GetSet {
  // Private static variables
  static String _userId = '';
  static String _std = '';
  static String _accessToken = '';
  static String _name = '';
  static String _sec = '';
  static String _username = '';
  static String _password = '';
  static String _schoolName = '';
  static String _majorStandard = '';

  static bool _isChatGpt = false;
  static bool _isToggleButtonEnabled = false;
  static bool _accountStatus = false;

  // Getters and Setters
  static String get userId => _userId;
  static set userId(String value) => _userId = value;

  static String get std => _std;
  static set std(String value) => _std = value;

  static String get accessToken => _accessToken;
  static set accessToken(String value) => _accessToken = value;

  static String get name => _name;
  static set name(String value) => _name = value;

  static String get sec => _sec;
  static set sec(String value) => _sec = value;

  static String get username => _username;
  static set username(String value) => _username = value;

  static String get password => _password;
  static set password(String value) => _password = value;

  static String get schoolName => _schoolName;
  static set schoolName(String value) => _schoolName = value;

  static String get majorStandard => _majorStandard;
  static set majorStandard(String value) => _majorStandard = value;

  static bool get isChatGpt => _isChatGpt;
  static set isChatGpt(bool value) => _isChatGpt = value;

  static bool get isToggleButtonEnabled => _isToggleButtonEnabled;
  static set isToggleButtonEnabled(bool value) => _isToggleButtonEnabled = value;

  static bool get accountStatus => _accountStatus;
  static set accountStatus(bool value) => _accountStatus = value;
}
