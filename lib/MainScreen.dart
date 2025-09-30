  import 'package:flutter/material.dart';
  import 'package:flutterprojects/AttendanceSelectionScreen.dart';
  import 'package:flutterprojects/Configs/AdminDataHolder.dart';
  import 'package:flutterprojects/Configs/AppConfig.dart';
  import 'package:flutterprojects/CreateHomeWorkScreen.dart';
  import 'package:flutterprojects/GetSet.dart';
  import 'package:flutterprojects/NotificationScreen.dart';
  import 'package:flutterprojects/LeaveStatusPage.dart';
  import 'package:flutterprojects/ProfileScreen.dart';
  import 'package:flutterprojects/StudentReportsScreen.dart';
  import 'package:flutterprojects/TimeTableDetailScreen.dart';
  import 'package:flutterprojects/TimeTableScreen.dart';
  import 'package:flutterprojects/YourTasksScreen.dart';
  import 'package:flutter_svg/flutter_svg.dart';
  import 'package:shared_preferences/shared_preferences.dart' show SharedPreferences;
  import 'Configs/AlertDialogHelper.dart';
  import 'Configs/Constants.dart';
  import 'network/Repository.dart';



  class MainScreen extends StatefulWidget {
    @override
    State<MainScreen> createState() => _MainScreenState();
  }

  class _MainScreenState extends State<MainScreen> {
    int _currentIndex = 0;
    int? _selectedCardIndex;

    final Repository repository = Repository();
    bool isLoading = false;

    String userName = "";
    String profileImage = "";

    final List<Map<String, dynamic>> _cards = [
      {
        "title1": "Time",
        "title2": "Table",
        "asset": 'assets/mytimetable_home.svg',
        "color": Colors.green.shade200
      },
      {
        "title1": "My",
        "title2": "Classes",
        "asset": 'assets/myclasses_home.svg',
        "color": Colors.blue.shade200
      },
      {
        // My Tasks moved here (3rd position)
        "title1": "My",
        "title2": "Tasks",
        "asset": 'assets/mytask_home.svg',
        "color": Colors.purple.shade200
      },
      {
        "title1": "Student",
        "title2": "Reports",
        "asset": 'assets/studentreport_home.svg',
        "color": Colors.teal.shade200
      },
      {
        "title1": "Leave",
        "title2": "Requests",
        "asset": 'assets/calender_home.svg',
        "color": Colors.red.shade200
      },
    ];


    @override
    void initState() {
      super.initState();
      initialize();
    }

    Future<void> initialize() async {
      await loadAccessToken();   // Wait for accessToken to be loaded
      adminData();               // Now call API
    }

    Future<void> adminData() async {

      setState(() => isLoading = true); // Show loading indicator

      try {

        var response = await repository.adminData(GetSet.accessToken);
        print("adminData Response::1111::::${response.toJson()}");
        print("adminData Response:::Access:: ${GetSet.accessToken}");

        setState(() => isLoading = false); // Hide loading indicator

        if (response.status == 200 ) {
            print("adminData Response::::1111${response.toJson()}");

          setState(() {
            AdminDataHolder().dayOrderList = response.dayorder ?? [];
            AdminDataHolder().classTeacherList = response.classteacher??[];
            AdminDataHolder().otherClassesList = response.otherclasses??[];
            AdminDataHolder().batchDetailsList = (response.batchdetails ?? []).skip(1).toList();
            print("adminData Response::::1777111${ AdminDataHolder().batchDetailsList}");

            userName = response.name!;
            profileImage = response.profile_image!;
            print("adminData Response::::3333${AdminDataHolder().dayOrderList}");
            print("adminData Response::::4444${AdminDataHolder().classTeacherList}");
            print("adminData Response::::5555${AdminDataHolder().otherClassesList}");
          });

        } else if (response.status == 401) {
          // Show appropriate message from API
          AlertDialogHelper.showCustomAlertDialog(
            context: context,
            content: "Your account has used on another mobile, So we can't able to continue!",
            from: "",
            buttonText: "Logout",
          );
        } else {
          // Handle other unknown statuses
           ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(content: Text( Constants.falseMessage)),
          );
        }
      } catch (e) {
        setState(() => isLoading = false);
        ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text("adminData failed: $e")),
        );
      }
    }


    Future<void> loadAccessToken() async {
      final prefs = await SharedPreferences.getInstance();
      GetSet.accessToken = prefs.getString("accesstoken") ?? "";
      print("accesstoken::${GetSet.accessToken}");
    }

    @override
    Widget build(BuildContext context) {
      final bool isTablet = MediaQuery.of(context).size.width > 600 ;

      return Scaffold(
        appBar: AppBar(
          backgroundColor: Colors.white,
          automaticallyImplyLeading: false,
          centerTitle: true,
          leading: Padding(
            padding: EdgeInsets.all(isTablet ? 12 : 8),
              child: GestureDetector(
                onTap: () {
                  Navigator.push(
                    context,
                    MaterialPageRoute(builder: (_) => ProfileScreen()),
                  );
                },
                child: CircleAvatar(
                  radius: 30, // size
                  backgroundImage: NetworkImage(AppConfig.Liveprefixurl + (profileImage ?? '')),
                  onBackgroundImageError: (_, __) {
                    // You can handle error here if needed
                  },
                  backgroundColor: Colors.transparent,
                  child: (profileImage == null || profileImage.isEmpty)
                      ? Image.asset("assets/profile_appbar.png")
                      : null,
                ),
              )

          ),
          actions: [
            Padding(
              padding: EdgeInsets.all(isTablet ? 12 : 8),
              child: GestureDetector(
                onTap: () => Navigator.push(
                    context,
                    MaterialPageRoute(
                        builder: (_) => NotificationScreen())),
                child: SvgPicture.asset("assets/notify_appbar.svg",
                    fit: BoxFit.contain),
              ),
            )
          ],
        ),

        // body switches based on bottom nav selection
        body: _buildBody(_currentIndex, isTablet),


          bottomNavigationBar: SafeArea(  // ✅ FIX START
            minimum: EdgeInsets.symmetric(
              horizontal: isTablet ? 24 : 16,
              vertical: 8,
            ),
            child: Container(
              height: 60,
              decoration: BoxDecoration(
                color: Color(0xFFF5956B),
                borderRadius: BorderRadius.circular(12),
              ),
              child: ClipRRect(
                borderRadius: BorderRadius.only(
                  topLeft: Radius.circular(12),
                  topRight: Radius.circular(12),
                ),
                child: BottomNavigationBar(
                  backgroundColor: Colors.transparent,
                  elevation: 0,
                  selectedItemColor: Colors.white,
                  unselectedItemColor: Colors.white70,
                  currentIndex: _currentIndex,
                  onTap: (i) => setState(() => _currentIndex = i),
                  items: [
                    BottomNavigationBarItem(
                      icon: SvgPicture.asset(
                        "assets/home_navigation.svg",
                        width: 24,
                        height: 24,
                        color: _currentIndex == 0 ? Colors.white : Colors.white70,
                      ),
                      label: 'Home',
                    ),
                    BottomNavigationBarItem(
                      icon: SvgPicture.asset(
                        "assets/attendance_navigation.svg",
                        width: 24,
                        height: 24,
                        color: _currentIndex == 1 ? Colors.white : Colors.white70,
                      ),
                      label: 'Attendance',
                    ),
                    BottomNavigationBarItem(
                      icon: SvgPicture.asset(
                        "assets/homework_bottom.svg",
                        width: 24,
                        height: 24,
                        color: _currentIndex == 2 ? Colors.white : Colors.white70,
                      ),
                      label: 'Home work',
                    ),
                  ],
                ),
              ),
            ),
          ),  // ✅ FIX END


      );


    }

    Widget _buildBody(int index, bool isTablet) {
      switch (index) {
        case 0:
          return _buildHomePage(isTablet);
        case 1:
          return AttendanceSelectionScreen();
        case 2:
          return CreateHomeWorkScreen();
        default:
          return Center(child: Text("Invalid tab"));
      }
    }


    void _onCardTap(int index) {
      setState(() {
        _selectedCardIndex = index;
      });

      switch (index) {
        case 0:
          Navigator.push(context, MaterialPageRoute(builder: (_) => TimeTableDetailScreen(showDropdown: true, listData: [],)));
          break;
        case 1:
          Navigator.push(context, MaterialPageRoute(builder: (_) => TimeTableScreen()));
          break;
        case 2:
          Navigator.push(context, MaterialPageRoute(builder: (_) => YourTaskScreen()));
          break;
        case 3:
          Navigator.push(context, MaterialPageRoute(builder: (_) => StudentReportsScreen()));
          break;
        case 4:
          Navigator.push(context, MaterialPageRoute(builder: (_) => LeaveStatusPage()));
          break;
        case 5:
          Navigator.push(context, MaterialPageRoute(builder: (_) => LeaveStatusPage()));
          break;
      }
    }


    Widget _buildHomePage(bool isTablet) {
      final screenHeight = MediaQuery.of(context).size.height;
      return Padding(
        padding:
        EdgeInsets.symmetric(horizontal: isTablet ? 24 : 16, vertical: 12),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            SizedBox(height: screenHeight * 0.05),
            _buildWelcomeBanner(isTablet),
            SizedBox(height: 16),
            Expanded(
              child: GridView.count(
                crossAxisCount: 3,
                childAspectRatio: 0.8,
                mainAxisSpacing: 12,
                crossAxisSpacing: 12,
                children: [
                  for (int i = 0; i < _cards.length; i++)
                    _buildFeatureCard(
                      _cards[i]["title1"],
                      _cards[i]["title2"],
                      _cards[i]["asset"],
                      _cards[i]["color"],
                      i == _selectedCardIndex,
                          () => _onCardTap(i),
                    ),
                  // Add two empty containers to help center last row when 2 items
                  if (_cards.length % 3 == 2) Container(),
                ],
              ),
            ),



          ],


        ),
      );
    }

    Widget _buildWelcomeBanner(bool isTablet) {
      return Container(
        width: double.infinity,
        padding: EdgeInsets.all(isTablet ? 40 : 20),
        decoration: BoxDecoration(
          color: Color(0xFFF5956B),
          borderRadius: BorderRadius.circular(15),
        ),
        child: Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text("Welcome,",
                    style: TextStyle(
                        color: Colors.white,
                        fontSize: 20,
                        fontWeight: FontWeight.bold)),
                Text(userName,
                    style: TextStyle(
                        color: Colors.white,
                        fontSize: 20,
                        fontWeight: FontWeight.bold)),
                Text("Good Morning!",
                    style: TextStyle(
                        color: Colors.white,
                        fontSize: 20,
                        fontWeight: FontWeight.bold)),
              ],
            ),
          SvgPicture.asset(
              "assets/world.svg",
              width: 100,
              height: 120,
              fit: BoxFit.contain ,
            ),
          ],
        ),
      );
    }

    Widget _buildFeatureCard(
        String title1,
        String title2,
        String assetPath,
        Color color,
        bool isSelected,
        VoidCallback onTap) {
      return GestureDetector(
        onTap: onTap,
        child: Card(
          color: isSelected ? Colors.amber.shade300 : color,
          shape:
          RoundedRectangleBorder(borderRadius: BorderRadius.circular(24)),
          elevation: isSelected ? 12 : 8,
          child: Padding(
            padding: const EdgeInsets.all(8),
            child: Column(
              children: [
                Expanded(
                  child: Card(
                    shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(20)),
                    elevation: 4,
                    child: Center(
                      child: SvgPicture.asset(
                        assetPath,
                        width: 100,
                        height: 100,
                        fit: BoxFit.contain ,
                      ),
                    ),
                  ),
                ),
                SizedBox(height: 8),
                Text(title1,
                    style:
                    TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                Text(title2,
                    style:
                    TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
                SizedBox(height: 8),
              ],
            ),
          ),
        ),
      );
    }
  }