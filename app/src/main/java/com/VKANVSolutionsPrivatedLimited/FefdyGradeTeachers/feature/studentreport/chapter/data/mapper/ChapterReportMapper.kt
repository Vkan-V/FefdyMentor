package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.mapper

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.ChapterOverviewResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.ReportChapterDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.ReportStandardDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.StudentListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.SubChapterReportDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ActivityStatus
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ChapterOverview
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ProgressMetric
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ReportBookType
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ReportChapter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ReportStandard
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ReportStudent
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ReportSubject
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.StudentListData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.SubChapterReport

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

/**
 * Maps the overview summary. Missing numbers fall back to 0 and percentages are clamped to
 * 0..100 — a bar can only ever be drawn within its track, so an out-of-range figure from the
 * server must not silently overflow it.
 */
fun ChapterOverviewResponseDto.toChapterOverview(): ChapterOverview = ChapterOverview(
    standardName = standardName?.trim().orEmpty(),
    subjectAndChapter = subjectName?.trim().orEmpty(),
    totalStudents = totalStudents ?: 0,
    totalSubchapters = totalSubchapters ?: 0,
    testAttempted = metric(testAttempted, testAttemptedPercentage),
    classAverage = (classAverage ?: 0).coerceIn(0, 100),
    flipbookViewed = metric(flipbookAttempted, flipbookAttemptedPercentage),
    videoWatched = metric(videoAttempted, videoAttemptedPercentage),
)

private fun metric(text: String?, percentage: Int?): ProgressMetric = ProgressMetric(
    text = text?.trim().orEmpty(),
    percentage = (percentage ?: 0).coerceIn(0, 100),
)

/** Students without an id are dropped — the subchapter report can't be fetched for them. */
fun StudentListResponseDto.toStudentListData(): StudentListData = StudentListData(
    className = className?.trim().orEmpty(),
    subjectAndChapter = subjectName?.trim().orEmpty(),
    students = studentList.orEmpty().mapNotNull { dto ->
        val id = dto.studentId ?: return@mapNotNull null
        ReportStudent(id = id, name = dto.studentName?.trim().orEmpty())
    },
)

fun List<SubChapterReportDto>?.toSubChapterReports(): List<SubChapterReport> =
    this.orEmpty().map { dto ->
        SubChapterReport(
            // The API pads the number with a leading space (" 2.1"), hence the trim.
            number = dto.subchapterNumber?.trim().orEmpty(),
            name = dto.subchapterName?.trim().orEmpty(),
            flipbook = ActivityStatus.from(dto.flipBookStatus),
            storyVideos = ActivityStatus.from(dto.storyVideosStatus),
            takeTest = ActivityStatus.from(dto.takeTestStatus),
        )
    }
