package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.ChapterOverviewResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.ReportChapterListRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.ReportChapterListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.ReportDropdownResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.StudentListRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.StudentListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.dto.SubChapterReportResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.mapper.toChapterOverview
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.mapper.toReportChapters
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.mapper.toReportStandards
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.mapper.toStudentListData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.data.mapper.toSubChapterReports
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ChapterOverview
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ReportChapter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.ReportStandard
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.StudentListData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.chapter.domain.model.SubChapterReport
import com.google.gson.Gson
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChapterReportRepository @Inject constructor(
    private val api: ChapterReportApi,
    private val apiCaller: ApiCaller,
    private val preferences: PreferencesManager,
    private val gson: Gson,
) {

    /** Filter cascade source: standards with their subjects and book types, in one call. */
    suspend fun getDropdown(): NetworkResult<List<ReportStandard>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.REPORT_DROPDOWN, ReportDropdownResponseDto::class.java)
            return NetworkResult.Success(dto.standardList.toReportStandards())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val result = apiCaller.commonApiCall { api.getDropdown(token, userId) }
        return when (result) {
            is NetworkResult.Success ->
                NetworkResult.Success(result.data.standardList.toReportStandards())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<ReportStandard>>)
        }
    }

    /** Chapters for the chosen standard + subject + book type. */
    suspend fun getChapters(
        standardId: Int,
        subjectId: Int,
        bookTypeId: Int,
    ): NetworkResult<List<ReportChapter>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.CHAPTER_LIST, ReportChapterListResponseDto::class.java)
            return NetworkResult.Success(dto.chaptersList.toReportChapters())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val request = ReportChapterListRequestDto(
            accessToken = token,
            standardId = standardId,
            userId = userId,
            subjectId = subjectId,
            bookTypeId = bookTypeId,
        )
        val result = apiCaller.commonApiCall { api.getChapters(request) }
        return when (result) {
            is NetworkResult.Success ->
                NetworkResult.Success(result.data.chaptersList.toReportChapters())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<ReportChapter>>)
        }
    }

    /** Students to choose between on the Student Report screen, plus its header text. */
    suspend fun getStudentList(
        standardId: Int,
        subjectId: Int,
        chapterId: Int,
    ): NetworkResult<StudentListData> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.REPORT_STUDENT_LIST, StudentListResponseDto::class.java)
            return NetworkResult.Success(dto.toStudentListData())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val request = StudentListRequestDto(
            accessToken = token,
            standardId = standardId,
            subjectId = subjectId,
            chapterId = chapterId,
            userId = userId,
        )
        val result = apiCaller.commonApiCall { api.getStudentList(request) }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.toStudentListData())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<StudentListData>)
        }
    }

    /** Per-subchapter progress for one student, scoped to the chapter/book type chosen earlier. */
    suspend fun getSubChapterReport(
        studentId: Int,
        chapterId: Int,
        bookTypeId: Int,
    ): NetworkResult<List<SubChapterReport>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.REPORT_SUBCHAPTER, SubChapterReportResponseDto::class.java)
            return NetworkResult.Success(dto.reports.toSubChapterReports())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val result = apiCaller.commonApiCall {
            api.getSubChapterReport(
                accessToken = token,
                userId = userId,
                studentId = studentId,
                chapterId = chapterId,
                bookTypeId = bookTypeId,
            )
        }
        return when (result) {
            is NetworkResult.Success ->
                NetworkResult.Success(result.data.reports.toSubChapterReports())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<SubChapterReport>>)
        }
    }

    /** Overview summary for the four filters picked on the Chapter Wise Report form. */
    suspend fun getOverview(
        standardId: Int,
        subjectId: Int,
        chapterId: Int,
        bookTypeId: Int,
    ): NetworkResult<ChapterOverview> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.REPORT_OVERVIEW, ChapterOverviewResponseDto::class.java)
            return NetworkResult.Success(dto.toChapterOverview())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized
        // Section isn't part of the filter form — it comes from the profile response,
        // cached in DataStore by ProfileRepository when the Home tab loads.
        val section = preferences.classInfo().section

        val result = apiCaller.commonApiCall {
            api.getOverview(
                accessToken = token,
                userId = userId,
                standardId = standardId,
                subjectId = subjectId,
                chapterId = chapterId,
                bookTypeId = bookTypeId,
                section = section,
            )
        }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.toChapterOverview())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<ChapterOverview>)
        }
    }
}
