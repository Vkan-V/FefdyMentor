package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.ReportChapterListRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.ReportChapterListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.ReportDropdownResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.StudentListRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.StudentListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.dto.SubChapterStatusResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.mapper.toReportChapters
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.mapper.toReportStandards
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.mapper.toStudentListData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.data.mapper.toSubChapterStatusReports
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.ReportChapter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.ReportStandard
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.StudentListData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.taketest.domain.model.SubChapterStatusReport
import com.google.gson.Gson
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TakeTestReportRepository @Inject constructor(
    private val api: TakeTestReportApi,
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

    /** Students to choose between on the Take Test Report screen, plus its header text. */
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

    /** Per-subchapter test mastery for one student, scoped to the chapter/book type chosen earlier. */
    suspend fun getSubChapterStatus(
        studentId: Int,
        chapterId: Int,
        bookTypeId: Int,
    ): NetworkResult<List<SubChapterStatusReport>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.REPORT_TEST_SUBCHAPTER, SubChapterStatusResponseDto::class.java)
            return NetworkResult.Success(dto.subChapterList.toSubChapterStatusReports())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val result = apiCaller.commonApiCall {
            api.getSubChapterStatus(
                accessToken = token,
                userId = userId,
                studentId = studentId,
                chapterId = chapterId,
                bookTypeId = bookTypeId,
            )
        }
        return when (result) {
            is NetworkResult.Success ->
                NetworkResult.Success(result.data.subChapterList.toSubChapterStatusReports())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<SubChapterStatusReport>>)
        }
    }
}
