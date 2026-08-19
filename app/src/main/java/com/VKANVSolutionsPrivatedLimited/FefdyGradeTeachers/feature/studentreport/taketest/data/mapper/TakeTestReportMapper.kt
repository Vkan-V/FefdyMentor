package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.ReportChapterDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.ReportStandardDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.StudentListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.SubChapterStatusDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.MasteryLevel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.ReportBookType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.ReportChapter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.ReportStandard
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.ReportStudent
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.ReportSubject
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.StudentListData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.SubChapterStatusReport

/**
 * Maps the nested dropdown response to domain. Entries with no id are dropped at every
 * level — an id-less option could never be sent as a filter param, so showing it would
 * only let the user pick something unusable.
 */
fun List<ReportStandardDto>?.toReportStandards(): List<ReportStandard> =
    this.orEmpty().mapNotNull { std ->
        val id = std.standardId ?: return@mapNotNull null
        ReportStandard(
            id = id,
            name = std.standardName?.trim().orEmpty(),
            section = std.section?.trim().orEmpty(),
            subjects = std.subjects.orEmpty().mapNotNull { sub ->
                val subId = sub.subjectId ?: return@mapNotNull null
                ReportSubject(
                    id = subId,
                    preSubjectId = sub.preSubjectId,
                    name = sub.subjectName?.trim().orEmpty(),
                    bookTypes = sub.bookTypes.orEmpty().mapNotNull { bt ->
                        val btId = bt.bookTypeId ?: return@mapNotNull null
                        ReportBookType(id = btId, name = bt.bookTypeName?.trim().orEmpty())
                    },
                )
            },
        )
    }

fun List<ReportChapterDto>?.toReportChapters(): List<ReportChapter> =
    this.orEmpty().mapNotNull { ch ->
        val id = ch.chapterId ?: return@mapNotNull null
        ReportChapter(id = id, name = ch.chapterName?.trim().orEmpty())
    }

/** Students without an id are dropped — the subchapter report can't be fetched for them. */
fun StudentListResponseDto.toStudentListData(): StudentListData = StudentListData(
    className = className?.trim().orEmpty(),
    subjectAndChapter = subjectName?.trim().orEmpty(),
    students = studentList.orEmpty().mapNotNull { dto ->
        val id = dto.studentId ?: return@mapNotNull null
        ReportStudent(id = id, name = dto.studentName?.trim().orEmpty())
    },
)

fun List<SubChapterStatusDto>?.toSubChapterStatusReports(): List<SubChapterStatusReport> =
    this.orEmpty().map { dto ->
        SubChapterStatusReport(
            // The subchapter endpoints elsewhere pad the number with a leading space; trim
            // defensively here too even though this response hasn't been observed doing it.
            number = dto.subchapterNumber?.trim().orEmpty(),
            name = dto.subchapterName?.trim().orEmpty(),
            status = MasteryLevel.from(dto.subChapterStatus),
        )
    }
