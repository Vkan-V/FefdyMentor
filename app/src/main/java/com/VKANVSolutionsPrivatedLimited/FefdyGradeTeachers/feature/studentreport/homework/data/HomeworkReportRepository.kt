package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.ChapterListRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.ChapterListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.dto.HomeworkDropdownResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.mapper.toHwChapters
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.data.mapper.toHwStandards
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwChapter
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.homework.domain.model.HwStandard
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto.HomeworkDetailsResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto.HomeworkListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto.HomeworkStudentListResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.dto.HomeworkSubmitRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.mapper.toHomeworkReportItems
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.mapper.toHomeworkReviewDetails
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.data.mapper.toHomeworkStudents
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkReportItem
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkReviewDetails
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkStudent
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.homework.domain.model.HomeworkStudentStatus
import com.google.gson.Gson
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeworkReportRepository @Inject constructor(
    private val api: HomeworkReportApi,
    private val apiCaller: ApiCaller,
    private val preferences: PreferencesManager,
    private val gson: Gson,
) {

    /** report/homework/dropdown — same nested shape as Assign Homework's dropdown. */
    suspend fun getDropdown(): NetworkResult<List<HwStandard>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.HOMEWORK_DROPDOWN, HomeworkDropdownResponseDto::class.java)
            return NetworkResult.Success(dto.standardList.toHwStandards())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val result = apiCaller.commonApiCall { api.getDropdown(token, userId) }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.standardList.toHwStandards())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<HwStandard>>)
        }
    }

    /** homework/chapterlist — chapters for the (standard, subject, book type) picked so far. */
    suspend fun getChapters(
        standardId: Int,
        subjectId: Int,
        bookTypeId: Int,
    ): NetworkResult<List<HwChapter>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.HOMEWORK_CHAPTER_LIST, ChapterListResponseDto::class.java)
            return NetworkResult.Success(dto.chaptersList.toHwChapters())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val request = ChapterListRequestDto(
            accessToken = token,
            standardId = standardId,
            userId = userId,
            subjectId = subjectId,
            bookTypeId = bookTypeId,
        )
        val result = apiCaller.commonApiCall { api.getChapters(request) }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.chaptersList.toHwChapters())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<HwChapter>>)
        }
    }

    /** homework/list for the chosen standard/subject/book type/chapter. */
    suspend fun getList(
        standardId: Int,
        subjectId: Int,
        bookTypeId: Int,
        chapterId: Int,
    ): NetworkResult<List<HomeworkReportItem>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.HOMEWORK_LIST, HomeworkListResponseDto::class.java)
            return NetworkResult.Success(dto.homeworkList.toHomeworkReportItems())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized
        val batchId = preferences.classInfo().batchId

        val result = apiCaller.commonApiCall {
            api.getList(
                accessToken = token,
                userId = userId,
                batchId = batchId,
                standardId = standardId,
                subjectId = subjectId,
                bookTypeId = bookTypeId,
                chapterId = chapterId,
            )
        }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.homeworkList.toHomeworkReportItems())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<HomeworkReportItem>>)
        }
    }

    /** homework/studentlist — per-student submission status for one homework. */
    suspend fun getStudentList(homeworkId: Int): NetworkResult<List<HomeworkStudent>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.HOMEWORK_STUDENT_LIST, HomeworkStudentListResponseDto::class.java)
            // Reflect any review done this session so refresh shows the new status.
            val students = dto.studentList.toHomeworkStudents().map { s ->
                mockStatusOverride(s.id)?.let { s.copy(status = it) } ?: s
            }
            return NetworkResult.Success(students)
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val result = apiCaller.commonApiCall { api.getStudentList(token, homeworkId, userId) }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.studentList.toHomeworkStudents())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<HomeworkStudent>>)
        }
    }

    /** homework/details — one student's submission (status, submitted date, uploaded images). */
    suspend fun getStudentDetails(
        homeworkId: Int,
        studentId: Int,
    ): NetworkResult<HomeworkReviewDetails> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.HOMEWORK_DETAILS, HomeworkDetailsResponseDto::class.java)
            val details = dto.toHomeworkReviewDetails()
            val overridden = mockStatusOverride(studentId)?.let { details.copy(status = it) } ?: details
            return NetworkResult.Success(overridden)
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val result = apiCaller.commonApiCall { api.getStudentDetails(token, userId, homeworkId, studentId) }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.toHomeworkReviewDetails())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<HomeworkReviewDetails>)
        }
    }

    /**
     * homework/submitted — mark a student's homework Completed (2) or Rejected/Incomplete (3).
     * Returns the server's success message for the toast.
     */
    suspend fun submitReview(
        homeworkId: Int,
        studentId: Int,
        status: Int,
    ): NetworkResult<String> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            // `status` here is the submit ACTION code (2 = mark completed, 3 = mark
            // rejected/incomplete) — a separate, stable encoding from the studentlist
            // display status, where Rejected has since moved to 4. Map explicitly instead
            // of reusing the raw action int as a display status code (it used to coincide
            // when both were 3, which is no longer true now that display-status 3 = Overdue).
            val resolved = when (status) {
                SUBMIT_ACTION_COMPLETED -> HomeworkStudentStatus.COMPLETED
                SUBMIT_ACTION_REJECTED -> HomeworkStudentStatus.REJECTED
                else -> HomeworkStudentStatus.from(status)
            }
            synchronized(MOCK_STATUS_OVERRIDES) { MOCK_STATUS_OVERRIDES[studentId] = resolved }
            return NetworkResult.Success("Submitted Successfully")
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val request = HomeworkSubmitRequestDto(
            accessToken = token,
            homeworkId = homeworkId,
            studentId = studentId,
            userId = userId,
            homeworkStatus = status,
        )
        val result = apiCaller.commonApiCall { api.submitReview(request) }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.message?.trim().orEmpty())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<String>)
        }
    }

    private fun mockStatusOverride(studentId: Int): HomeworkStudentStatus? =
        synchronized(MOCK_STATUS_OVERRIDES) { MOCK_STATUS_OVERRIDES[studentId] }

    private companion object {
        /** Mock-only: student_id -> reviewed status, so refresh reflects a just-submitted review. */
        val MOCK_STATUS_OVERRIDES = mutableMapOf<Int, HomeworkStudentStatus>()
        const val SUBMIT_ACTION_COMPLETED = 2
        const val SUBMIT_ACTION_REJECTED = 3
    }
}
