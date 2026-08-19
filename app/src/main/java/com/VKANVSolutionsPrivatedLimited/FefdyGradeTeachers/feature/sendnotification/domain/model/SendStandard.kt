package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.sendnotification.domain.model

/** A class/standard with its students, for the Send Notification recipients picker. */
data class SendStandard(
    val id: Int,
    val name: String,
    val students: List<Student>,
)

data class Student(
    val id: Int,
    val name: String,
)
