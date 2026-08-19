package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model

/** Dropdown domain models. Book types are nested under subjects, subjects under standards. */
data class HwStandard(
    val id: Int,
    val name: String,
    val subjects: List<HwSubject>,
)

data class HwSubject(
    val id: Int,
    val name: String,
    val bookTypes: List<HwBookType>,
)

data class HwBookType(
    val id: Int,
    val name: String,
)

data class HwChapter(
    val id: Int,
    val name: String,
)
