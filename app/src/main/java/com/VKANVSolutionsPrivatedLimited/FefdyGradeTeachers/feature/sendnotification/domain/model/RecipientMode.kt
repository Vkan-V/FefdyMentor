package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model

/**
 * Whether the notification goes to the whole class or a custom subset of students.
 *
 * [apiType] is the wire value for the `type` param of notification/send:
 * 0 = All Students, 1 = Specific Students. Kept on the enum so no magic number is written
 * at the call site.
 *
 * NOTE: this is the *UI* mode. What actually goes on the wire is the EFFECTIVE mode
 * computed by SendNotificationViewModel — ticking every student by hand in [CUSTOM]
 * collapses to [ALL] (type 0, `student_ids` = "[]"). A teacher can only send to one class
 * at a time, so `standard_id` is sent for both types.
 */
enum class RecipientMode(val apiType: Int) {
    ALL(0),
    CUSTOM(1),
}
