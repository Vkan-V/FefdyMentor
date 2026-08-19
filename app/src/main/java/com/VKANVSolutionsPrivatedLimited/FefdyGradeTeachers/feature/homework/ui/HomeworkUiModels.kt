package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.ui

/** The mandatory fields, used for inline validation (red outline + banner). */
enum class HomeworkField { STANDARD, SUBJECT, BOOK_TYPE, CHAPTER, DATE, MESSAGE }

/**
 * Result of validating the form on Assign.
 *
 * @param invalid every missing field (all get a red outline).
 * @param primary the first missing field, in form order — its message shows in the banner.
 */
data class HomeworkValidation(
    val invalid: Set<HomeworkField>,
    val primary: HomeworkField,
)
