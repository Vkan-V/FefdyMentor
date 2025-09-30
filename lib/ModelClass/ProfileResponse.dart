class Profileresponse {
  final int status;
  final String? name;
  final int? phonenumber;
  final String? profileimage;
  final String? address;
  final String? message;

  Profileresponse({
    required this.status,
    this.name,
    this.phonenumber,
    this.profileimage,
    this.address,
    this.message,
  });

  factory Profileresponse.fromJson(Map<String, dynamic> json) {
    return Profileresponse(
      status: json['status'],
      name: json['name'],
      phonenumber: json['phonenumber'] is int
          ? json['phonenumber']
          : int.tryParse(json['phonenumber']?.toString() ?? ''),
      profileimage: json['profileimage'],
      address: json['address'],
      message: json['message'],
    );
  }

  Map<String, dynamic> toJson() {
    return {
      'status': status,
      'name': name,
      'phonenumber': phonenumber,
      'profileimage': profileimage,
      'address': address,
      'message': message,
    };
  }
}
