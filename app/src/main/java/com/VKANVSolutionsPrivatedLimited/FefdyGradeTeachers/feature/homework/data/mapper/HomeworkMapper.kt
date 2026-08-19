package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.ChapterDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.HwStandardDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwBookType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwChapter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwStandard
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwSubject

/** Maps the nested dropdown response to domain, dropping entries with no id. */
fun List<HwStandardDto>?.toHwStandards(): List<HwStandard> =
    this.orEmpty().mapNotNull { std ->
        val id = std.standardId ?: return@mapNotNull null
        HwStandard(
            id = id,
            name = std.standardName?.trim().orEmpty(),
            subjects = std.subjects.orEmpty().mapNotNull { sub ->
                val subId = sub.subjectId ?: return@mapNotNull null
                HwSubject(
                    id = subId,
                    name = sub.subjectName?.trim().orEmpty(),
                    bookTypes = sub.bookType.orEmpty().mapNotNull { bt ->
                        val btId = bt.bookTypeId ?: return@mapNotNull null
                        HwBookType(id = btId, name = bt.bookTypeName?.trim().orEmpty())
                    },
                )
            },
        )
    }

fun List<ChapterDto>?.toHwChapters(): List<HwChapter> =
    this.orEmpty().mapNotNull { ch ->
        val id = ch.chapterId ?: return@mapNotNull null
        HwChapter(id = id, name = ch.chapterName?.trim().orEmpty())
    }
