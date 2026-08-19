package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.data.dto.AttendanceReportResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.data.mapper.toAttendanceReport
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.studentreport.attendance.domain.model.AttendanceReport
import com.google.gson.Gson
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttendanceReportRepository @Inject constructor(
    private val api: AttendanceReportApi,
    private val apiCaller: ApiCaller,
    private val preferences: PreferencesManager,
    private val gson: Gson,
) {

    /** type=0 — the per-student attendance table for [month]. */
    suspend fun getDetails(month: String): NetworkResult<AttendanceReport> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.ATTENDANCE_REPORT, AttendanceReportResponseDto::class.java)
            return NetworkResult.Success(dto.toAttendanceReport())
        }
        return when (val result = call(month, type = 0)) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.toAttendanceReport())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<AttendanceReport>)
        }
    }

    /** type=1 — the downloadable PDF url for [month] (empty string when none). */
    suspend fun getPdfUrl(month: String): NetworkResult<String> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            return NetworkResult.Success(MOCK_PDF_URL)
        }
        return when (val result = call(month, type = 1)) {
            is NetworkResult.Success -> NetworkResult.Success(result.data.pdfUrl?.trim().orEmpty())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<String>)
        }
    }

    private suspend fun call(month: String, type: Int): NetworkResult<AttendanceReportResponseDto> {
        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized
        val info = preferences.classInfo()

        return apiCaller.commonApiCall {
            api.getReport(
                accessToken = token,
                userId = userId,
                batchId = info.batchId,
                standardId = info.standardId,
                section = info.section,
                month = month,
                type = type,
            )
        }
    }

    private companion object {
        const val MOCK_PDF_URL = "https://www.africau.edu/images/default/sample.pdf"
    }
}
