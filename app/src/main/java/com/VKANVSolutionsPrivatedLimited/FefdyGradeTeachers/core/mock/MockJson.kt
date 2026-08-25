package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock

/**
 * Dummy API responses used while [MockConfig.ENABLED] is true. Edit these strings to test
 * different data. They are parsed with the real DTOs, so keep the field names in sync with
 * the actual API contract.
 */
object MockJson {

    val LOGIN = """
        {
            "accesstoken": "mock-access-token-12345",
            "userid": 12
        }
    """.trimIndent()

    val LOGOUT = """
        { "message": "loggedout successfully" }
    """.trimIndent()

    val PROFILE = """
        {
            "name": "Kamala",
            "phonenumber": "9789557712",
            "address": "This mail id is created without full details",
            "profileimage": "uploads/schools/Usha-usha_tchr/Teachers/67ed30f87f92c_Pikachu.png",
            "standard_id": 21,
            "standard": "1stStandard",
            "sec": "A",
            "batch": "2026-2027",
            "batch_id": 1
        }
    """.trimIndent()

    val LEAVE_HISTORY = """
        {
            "leavedetails": [
                { "leavetype": "fullday", "status": 0, "fromdate": "24-04-2026", "todate": "25-04-2026", "reason": "Family function out of town, need two days off to travel." },
                { "leavetype": "permission", "status": 1, "fromdate": "10:00 am", "todate": "11:00 am", "reason": "Doctor appointment in the morning." },
                { "leavetype": "halfday", "status": 2, "fromdate": "24-04-2026", "todate": "24-04-2026", "reason": "Personal work at the bank." },
                { "leavetype": "fullday", "status": 0, "fromdate": "02-05-2026", "todate": "04-05-2026", "reason": "Attending a cousin's wedding." },
                { "leavetype": "fullday", "status": 1, "fromdate": "15-05-2026", "todate": "15-05-2026", "reason": "Not feeling well." },
                { "leavetype": "permission", "status": 0, "fromdate": "03:00 pm", "todate": "04:00 pm", "reason": "Parent-teacher meeting at my child's school." },
                { "leavetype": "halfday", "status": 1, "fromdate": "20-05-2026", "todate": "20-05-2026", "reason": "Half day for a family commitment." }
            ]
        }
    """.trimIndent()

    val NOTIFICATION_DROPDOWN = """
        {
            "standard_list": [
                {
                    "standard_name": "1st Standard - A Section",
                    "standard_id": 1,
                    "student_list": [
                        { "student_name": "Anitha", "student_id": 1 },
                        { "student_name": "Bharath", "student_id": 2 },
                        { "student_name": "Dinesh", "student_id": 3 },
                        { "student_name": "Divya", "student_id": 4 },
                        { "student_name": "Jai", "student_id": 5 },
                        { "student_name": "Karthik", "student_id": 6 },
                        { "student_name": "Meena", "student_id": 7 },
                        { "student_name": "Nithya", "student_id": 8 },
                        { "student_name": "Ravi", "student_id": 9 },
                        { "student_name": "Suriya", "student_id": 10 }
                    ]
                },
                {
                    "standard_name": "1st Standard - B Section",
                    "standard_id": 2,
                    "student_list": [
                        { "student_name": "Aravind", "student_id": 11 }
                    ]
                }
            ]
        }
    """.trimIndent()

    /** Mock ignores the requested month and always returns this fixed sample list. */
    val NOTIFICATION_HISTORY = """
        {
            "notification_history": [
                {
                    "standard": "1st std A",
                    "title": "Annual Day rehearsal",
                    "message": "Rehearsal moves to 8:30 AM tomorrow. Please send children in white shoes and PT uniform.",
                    "attachment": "https://picsum.photos/seed/annualday/900/1200.jpg",
                    "notification_id": 1,
                    "sent_at": "9:41 AM",
                    "student_list": [
                        { "student_name": "Vijay", "read_status": 1 },
                        { "student_name": "Diya Menon", "read_status": 1 },
                        { "student_name": "Kavya Pillai", "read_status": 1 },
                        { "student_name": "Riya Thomas", "read_status": 1 },
                        { "student_name": "Ishaan Rao", "read_status": 0 },
                        { "student_name": "Neel Verma", "read_status": 0 }
                    ]
                },
                {
                    "standard": "1st std A",
                    "title": "Homework reminder",
                    "message": "Maths workbook pages 12-14 to be completed and signed by a parent.",
                    "attachment": "",
                    "notification_id": 2,
                    "sent_at": "7:02 AM",
                    "student_list": [
                        { "student_name": "Vijay", "read_status": 1 },
                        { "student_name": "Diya Menon", "read_status": 1 },
                        { "student_name": "Kavya Pillai", "read_status": 1 },
                        { "student_name": "Riya Thomas", "read_status": 1 },
                        { "student_name": "Ishaan Rao", "read_status": 1 },
                        { "student_name": "Neel Verma", "read_status": 1 }
                    ]
                },
                {
                    "standard": "1st std A",
                    "title": "Fee due date extended",
                    "message": "Term 2 fees can now be paid until 30 August without a late charge.",
                    "attachment": "https://www.africau.edu/images/default/sample.pdf",
                    "notification_id": 3,
                    "sent_at": "4:15 PM",
                    "student_list": [
                        { "student_name": "Vijay", "read_status": 1 },
                        { "student_name": "Diya Menon", "read_status": 1 },
                        { "student_name": "Kavya Pillai", "read_status": 0 },
                        { "student_name": "Riya Thomas", "read_status": 0 },
                        { "student_name": "Ishaan Rao", "read_status": 0 },
                        { "student_name": "Neel Verma", "read_status": 0 }
                    ]
                },
                {
                    "standard": "1st std A",
                    "title": "PTM slot booking open",
                    "message": "Parent-teacher meeting slots for Term 2 are now open for booking.",
                    "attachment": "",
                    "notification_id": 4,
                    "sent_at": "10:00 AM",
                    "student_list": [
                        { "student_name": "Vijay", "read_status": 1 },
                        { "student_name": "Diya Menon", "read_status": 0 },
                        { "student_name": "Kavya Pillai", "read_status": 0 },
                        { "student_name": "Riya Thomas", "read_status": 0 },
                        { "student_name": "Ishaan Rao", "read_status": 0 },
                        { "student_name": "Neel Verma", "read_status": 0 }
                    ]
                }
            ]
        }
    """.trimIndent()

    val YOUR_TASKS = """
        {
            "task_list": [
                {
                    "description": "Prepare the demo build for the client review meeting. Include the latest API integration changes and make sure the login flow works with the new access token format.",
                    "assigned_date": "09 Jun 2026",
                    "final_date": "15 Jun 2026",
                    "task_status": 0,
                    "task_id": 1,
                    "remarks": "Waiting on staging credentials from the backend team before I can verify the token flow."
                },
                {
                    "description": "Test the payment gateway sandbox for edge cases.",
                    "assigned_date": "02 Jul 2026",
                    "final_date": "20 Jul 2026",
                    "task_status": 0,
                    "task_id": 2,
                    "remarks": ""
                },
                {
                    "description": "Write unit tests for the notification service and document the retry behaviour for failed pushes.",
                    "assigned_date": "10 Jun 2026",
                    "final_date": "18 Jun 2026",
                    "task_status": 1,
                    "task_id": 3,
                    "remarks": "All 42 tests passing. Retry doc added to the wiki under Notifications."
                },
                {
                    "description": "Migrate the reports module to the new database schema.",
                    "assigned_date": "01 Jun 2026",
                    "final_date": "10 Jun 2026",
                    "task_status": 2,
                    "task_id": 4,
                    "remarks": "Blocked by schema freeze — moved to next sprint after discussion with the lead."
                },
                {
                    "description": "Update the onboarding screens with the revised copy from the content team.",
                    "assigned_date": "05 Jul 2026",
                    "final_date": "25 Jul 2026",
                    "task_status": 0,
                    "task_id": 5,
                    "remarks": ""
                },
                {
                    "description": "Fix the crash on profile image upload for large files.",
                    "assigned_date": "12 Jun 2026",
                    "final_date": "30 Jun 2026",
                    "task_status": 1,
                    "task_id": 6,
                    "remarks": "Verified the fix on a 40MB upload. No OOM after switching to streamed decoding."
                }
            ]
        }
    """.trimIndent()

    val MY_CLASSES = """
        {
            "data": [
                {
                    "day": "Monday",
                    "myclasstimetable": [
                        { "subject_name": "Environmental Science", "teacher_name": "Kamala", "from_time": "9:00 AM", "to_time": "9:40 AM" },
                        { "subject_name": "Maths", "teacher_name": "Burke Forbes", "from_time": "9:41 AM", "to_time": "10:20 AM" },
                        { "subject_name": "Maths", "teacher_name": "Burke Forbes", "from_time": "10:40 AM", "to_time": "11:20 AM" },
                        { "subject_name": "English", "teacher_name": "Ashwin", "from_time": "11:21 AM", "to_time": "12:00 PM" },
                        { "subject_name": "English", "teacher_name": "Ashwin", "from_time": "12:41 PM", "to_time": "01:20 PM" }
                    ]
                },
                {
                    "day": "Tuesday",
                    "myclasstimetable": [
                        { "subject_name": "Science", "teacher_name": "Kamala", "from_time": "9:00 AM", "to_time": "9:50 AM" },
                        { "subject_name": "Tamil", "teacher_name": "Sanjay", "from_time": "10:00 AM", "to_time": "10:50 AM" }
                    ]
                },
                {
                    "day": "Wednesday",
                    "myclasstimetable": [
                        { "subject_name": "Social Studies", "teacher_name": "Ashwin", "from_time": "9:00 AM", "to_time": "9:50 AM" }
                    ]
                },
                {
                    "day": "Thursday",
                    "myclasstimetable": [
                        { "subject_name": "Maths", "teacher_name": "Burke Forbes", "from_time": "9:00 AM", "to_time": "9:50 AM" },
                        { "subject_name": "Drawing", "teacher_name": "Kamala", "from_time": "10:00 AM", "to_time": "10:40 AM" }
                    ]
                },
                {
                    "day": "Friday",
                    "myclasstimetable": [
                        { "subject_name": "English", "teacher_name": "Ashwin", "from_time": "9:00 AM", "to_time": "9:50 AM" },
                        { "subject_name": "Physical Education", "teacher_name": "Sanjay", "from_time": "10:00 AM", "to_time": "10:50 AM" }
                    ]
                }
            ]
        }
    """.trimIndent()

    val TIMETABLE = """
        {
            "data": [
                {
                    "day": "Monday",
                    "timetables": [
                        { "subject_name": "Environmental Science", "standard_name": "1st Standard - A, 2nd Standard - A", "from_time": "9:00 AM", "to_time": "9:40 AM" },
                        { "subject_name": "English", "standard_name": "2nd Standard - A", "from_time": "9:50 AM", "to_time": "10:40 AM" },
                        { "subject_name": "Mathematics", "standard_name": "1st Standard - A", "from_time": "11:00 AM", "to_time": "11:50 AM" }
                    ]
                },
                {
                    "day": "Tuesday",
                    "timetables": [
                        { "subject_name": "Science", "standard_name": "1st Standard - A", "from_time": "9:00 AM", "to_time": "9:50 AM" },
                        { "subject_name": "Tamil", "standard_name": "2nd Standard - A", "from_time": "10:00 AM", "to_time": "10:50 AM" }
                    ]
                },
                {
                    "day": "Wednesday",
                    "timetables": [
                        { "subject_name": "Social Studies", "standard_name": "2nd Standard - A", "from_time": "9:00 AM", "to_time": "9:50 AM" }
                    ]
                },
                {
                    "day": "Thursday",
                    "timetables": [
                        { "subject_name": "Mathematics", "standard_name": "1st Standard - A", "from_time": "9:00 AM", "to_time": "9:50 AM" },
                        { "subject_name": "Drawing", "standard_name": "1st Standard - A", "from_time": "10:00 AM", "to_time": "10:40 AM" }
                    ]
                },
                {
                    "day": "Friday",
                    "timetables": [
                        { "subject_name": "English", "standard_name": "2nd Standard - A", "from_time": "9:00 AM", "to_time": "9:50 AM" },
                        { "subject_name": "Physical Education", "standard_name": "1st Standard - A, 2nd Standard - A", "from_time": "10:00 AM", "to_time": "10:50 AM" }
                    ]
                }
            ]
        }
    """.trimIndent()

    val HOMEWORK_DROPDOWN = """
        {
            "standard_list": [
                {
                    "standard_name": "1st Standard - A Section",
                    "standard_id": 1,
                    "subjects": [
                        {
                            "subject_name": "Mathematics",
                            "subject_id": 11,
                            "book_type": [
                                { "book_type_name": "Course Book", "book_type_id": 1 },
                                { "book_type_name": "Work Book", "book_type_id": 2 }
                            ]
                        },
                        {
                            "subject_name": "English",
                            "subject_id": 12,
                            "book_type": [
                                { "book_type_name": "Course Book", "book_type_id": 3 },
                                { "book_type_name": "Work Book", "book_type_id": 4 }
                            ]
                        },
                        {
                            "subject_name": "Science",
                            "subject_id": 13,
                            "book_type": [
                                { "book_type_name": "Course Book", "book_type_id": 5 }
                            ]
                        }
                    ]
                },
                {
                    "standard_name": "1st Standard - B Section",
                    "standard_id": 21,
                    "subjects": [
                        {
                            "subject_name": "English",
                            "subject_id": 23,
                            "book_type": [
                                { "book_type_name": "Course Book", "book_type_id": 10 },
                                { "book_type_name": "Work Book", "book_type_id": 20 }
                            ]
                        },
                        {
                            "subject_name": "Social Studies",
                            "subject_id": 24,
                            "book_type": [
                                { "book_type_name": "Course Book", "book_type_id": 30 }
                            ]
                        }
                    ]
                }
            ]
        }
    """.trimIndent()

    /** POST homework/chapterlist — chapters for the (standard, subject, book type) chosen on
     * the Homework Report filter form. Same shape as CHAPTER_LIST, kept separate since it's a
     * genuinely different endpoint the real backend may evolve independently. */
    val HOMEWORK_CHAPTER_LIST = """
        {
            "chaptersList": [
                { "chapter_name": "MY BODY", "chapter_id": 5 },
                { "chapter_name": "AIR", "chapter_id": 6 },
                { "chapter_name": "WATER", "chapter_id": 7 }
            ]
        }
    """.trimIndent()

    /**
     * GET report/dropdown. Copied from a real staging response: note "book_types" (plural,
     * unlike the homework dropdown endpoints' "book_type") and subjects that legitimately have
     * an EMPTY book type list — the dummy data keeps both so the mock path exercises the same
     * edge cases.
     */
    val REPORT_DROPDOWN = """
        {
            "status": 200,
            "standard_list": [
                {
                    "standard_name": "1st standard - A Section",
                    "standard_id": 87,
                    "section": "A",
                    "subjects": [
                        {
                            "subject_id": 86,
                            "pre_subject_id": 86,
                            "subject_name": "English",
                            "book_types": [
                                { "book_type_id": 14, "book_type_name": "Work book" },
                                { "book_type_id": 15, "book_type_name": "Course book" }
                            ]
                        },
                        {
                            "subject_id": 88,
                            "pre_subject_id": 88,
                            "subject_name": "Maths",
                            "book_types": []
                        },
                        {
                            "subject_id": 91,
                            "pre_subject_id": 91,
                            "subject_name": "Environmental Science",
                            "book_types": []
                        }
                    ]
                },
                {
                    "standard_name": "2nd standard - B Section",
                    "standard_id": 88,
                    "section": "B",
                    "subjects": [
                        {
                            "subject_id": 90,
                            "pre_subject_id": 90,
                            "subject_name": "Science",
                            "book_types": [
                                { "book_type_id": 21, "book_type_name": "Course book" }
                            ]
                        }
                    ]
                }
            ]
        }
    """.trimIndent()

    /** POST report/studentlist — students of a chapter, for the Student Report picker. */
    val REPORT_STUDENT_LIST = """
        {
            "class_name": "1st standard - A sec",
            "subject_name": "English - Importance of Air",
            "student_list": [
                { "student_name": "Aravind", "student_id": 12 },
                { "student_name": "Suriya", "student_id": 11 },
                { "student_name": "Akash", "student_id": 15 }
            ]
        }
    """.trimIndent()

    /** GET report/subChapter — one student's progress per subchapter (0 = incomplete). */
    val REPORT_SUBCHAPTER = """
        {
            "reports": [
                {
                    "subchapter_number": " 2.1",
                    "subchapter_name": "My Body",
                    "storyVideos_status": 1,
                    "flipBook_status": 1,
                    "takeTest_status": 0
                },
                {
                    "subchapter_number": " 2.2",
                    "subchapter_name": "Air",
                    "storyVideos_status": 0,
                    "flipBook_status": 1,
                    "takeTest_status": 0
                },
                {
                    "subchapter_number": " 2.3",
                    "subchapter_name": "Water",
                    "storyVideos_status": 1,
                    "flipBook_status": 1,
                    "takeTest_status": 1
                }
            ]
        }
    """.trimIndent()

    /**
     * GET testReport/subChapter — one student's test mastery per subchapter.
     * subChapter_status: 0 = Beginner, 1 = Intermediate, 2 = Master.
     */
    val REPORT_TEST_SUBCHAPTER = """
        {
            "subChapter_list": [
                { "subchapter_number": "2.1", "subchapter_name": "Importance of Air", "subChapter_status": 0 },
                { "subchapter_number": "2.2", "subchapter_name": "Where Air Is Found", "subChapter_status": 1 },
                { "subchapter_number": "2.3", "subchapter_name": "Uses of Air", "subChapter_status": 2 },
                { "subchapter_number": "2.4", "subchapter_name": "Air Pollution", "subChapter_status": 1 }
            ]
        }
    """.trimIndent()

    /** GET report/overviewed — Chapter Wise Overview summary. */
    val REPORT_OVERVIEW = """
        {
            "standard_name": "1st Standard - A Section",
            "subject_name": "English - Importance of Air",
            "total_students": 32,
            "total_subchapters": 8,
            "test_attempted": "24/32 Students",
            "test_attempted_percentage": 75,
            "class_average": 80,
            "flipbook_attempted": "30/32 Students",
            "flipbook_attempted_percentage": 94,
            "video_attempted": "30/32 Students",
            "video_attempted_percentage": 94
        }
    """.trimIndent()

    val CHAPTER_LIST = """
        {
            "chaptersList": [
                { "chapter_name": "My Body", "chapter_id": 1 },
                { "chapter_name": "Water", "chapter_id": 2 },
                { "chapter_name": "Air", "chapter_id": 3 },
                { "chapter_name": "Plants Around Us", "chapter_id": 4 },
                { "chapter_name": "Food We Eat", "chapter_id": 5 }
            ]
        }
    """.trimIndent()

    val HOMEWORK_LIST = """
        {
            "homework_list": [
                {
                    "standard": "1st Standard - A Sec",
                    "subject_name": "English",
                    "book_type": "Course Book",
                    "from_date": "09 June 2026",
                    "to_date": "10 June 2026",
                    "description": "Complete the given worksheet",
                    "chapter_name": "My Body",
                    "file_url": "https://www.africau.edu/images/default/sample.pdf",
                    "homework_id": 1
                },
                {
                    "standard": "1st Standard - A Sec",
                    "subject_name": "English",
                    "book_type": "Course Book",
                    "from_date": "11 June 2026",
                    "to_date": "13 June 2026",
                    "description": "Refer to the attached image and copy the diagram",
                    "chapter_name": "My Body",
                    "file_url": "https://picsum.photos/seed/homework/700/900.jpg",
                    "homework_id": 2
                },
                {
                    "standard": "1st Standard - A Sec",
                    "subject_name": "English",
                    "book_type": "Course Book",
                    "from_date": "14 June 2026",
                    "to_date": "16 June 2026",
                    "description": "Read chapter 2 and answer the questions at the end",
                    "chapter_name": "My Body",
                    "file_url": "",
                    "homework_id": 3
                }
            ]
        }
    """.trimIndent()

    /**
     * POST homework/studentlist. homework_status: 0=Pending, 1=Submitted, 2=Completed,
     * 3=Overdue, 4=Rejected. Anitha (3) and Karthik (4) exercise the two newest statuses.
     */
    val HOMEWORK_STUDENT_LIST = """
        {
            "student_list": [
                { "student_name": "Suriya", "student_id": 1, "homework_status": 1 },
                { "student_name": "Bala", "student_id": 2, "homework_status": 0 },
                { "student_name": "Krishnan", "student_id": 3, "homework_status": 2 },
                { "student_name": "Anitha", "student_id": 4, "homework_status": 3 },
                { "student_name": "Bharath", "student_id": 5, "homework_status": 1 },
                { "student_name": "Divya", "student_id": 6, "homework_status": 0 },
                { "student_name": "Karthik", "student_id": 7, "homework_status": 4 }
            ]
        }
    """.trimIndent()

    val HOMEWORK_DETAILS = """
        {
            "homework_status": 1,
            "description": "Complete the given worksheet and upload a photo of your answers.",
            "submitted_on": "11 Jun 2026",
            "uploaded_files": [
                "https://picsum.photos/seed/hwfile1/800/1000.jpg",
                "https://picsum.photos/seed/hwfile2/800/700.jpg"
            ]
        }
    """.trimIndent()

    val ATTENDANCE_REPORT = """
        {
            "total_workingdays": 24,
            "pdf_url": "https://pdfobject.com/pdf/sample.pdf",
            "attendance_list": [
                { "name": "Akash", "present_count": 24, "absent_count": 1, "leave_count": 1, "fn_count": 0, "an_count": 0 },
                { "name": "Balan", "present_count": 24, "absent_count": 1, "leave_count": 1, "fn_count": 0, "an_count": 0 },
                { "name": "Catherine", "present_count": 24, "absent_count": 1, "leave_count": 1, "fn_count": 0, "an_count": 0 },
                { "name": "Dharani", "present_count": 24, "absent_count": 1, "leave_count": 1, "fn_count": 0, "an_count": 0 },
                { "name": "Elango", "present_count": 22, "absent_count": 2, "leave_count": 0, "fn_count": 1, "an_count": 1 },
                { "name": "Fathima", "present_count": 24, "absent_count": 0, "leave_count": 0, "fn_count": 0, "an_count": 0 },
                { "name": "Gomal Rithik", "present_count": 23, "absent_count": 1, "leave_count": 0, "fn_count": 1, "an_count": 0 },
                { "name": "Hari", "present_count": 24, "absent_count": 1, "leave_count": 1, "fn_count": 0, "an_count": 0 }
            ]
        }
    """.trimIndent()

    val NOTIFICATIONS = """
        {
            "notifications": [
                { "title": "Task by principal", "message": "demoooooo", "date": "2026-06-10 10:18 AM" },
                { "title": "Task by principal", "message": "demo", "date": "2026-06-09 06:34 AM" },
                { "title": "Syllabus August month", "message": "Bring this month syllabus schedule for your classes", "date": "2025-08-01 07:05 AM" },
                { "title": "Task by principal", "message": "Test Task", "date": "2025-06-14 05:14 AM" },
                { "title": "Syllabus Plan", "message": "Bring syllabus progress for June month", "date": "2025-06-11 06:53 AM" },
                { "title": "Task by principal", "message": "Prepare winter costume for dance competition.", "date": "2025-07-24 07:02 PM" },
                { "title": "Task by principal", "message": "Allocation work to complete by March 26", "date": "2025-03-24 03:56 PM" }
            ]
        }
    """.trimIndent()
}
