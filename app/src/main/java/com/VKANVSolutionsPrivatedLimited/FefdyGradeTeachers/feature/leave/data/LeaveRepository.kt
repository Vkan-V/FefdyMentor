package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data.dto.LeaveHistoryResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data.dto.LeaveRequestDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.data.mapper.toLeaveItems
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.leave.domain.model.LeaveItem
import com.google.gson.Gson
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LeaveRepository @Inject constructor(
    private val api: LeaveApi,
    private val apiCaller: ApiCaller,
    private val preferences: PreferencesManager,
    private val gson: Gson,
) {

    suspend fun getHistory(): NetworkResult<List<LeaveItem>> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            val dto = gson.fromJson(MockJson.LEAVE_HISTORY, LeaveHistoryResponseDto::class.java)
            return NetworkResult.Success(dto.leaveDetails.toLeaveItems())
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val result = apiCaller.commonApiCall { api.getRequests(token, userId) }
        return when (result) {
            is NetworkResult.Success ->
                NetworkResult.Success(result.data.leaveDetails.toLeaveItems())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<LeaveItem>>)
        }
    }

    /** Submits a new leave request. Dates are already formatted (e.g. "15 July 2026"). */
    suspend fun sendRequest(
        leaveType: String,
        fromDate: String,
        toDate: String,
        reason: String,
    ): NetworkResult<Unit> {
        if (MockConfig.ENABLED) {
            delay(MockConfig.SIMULATED_DELAY_MS)
            return NetworkResult.Success(Unit)
        }

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) return NetworkResult.Unauthorized

        val request = LeaveRequestDto(
            accessToken = token,
            userId = userId,
            leaveType = leaveType,
            fromDate = fromDate,
            toDate = toDate,
            reason = reason,
        )
        val result = apiCaller.commonApiCall { api.sendRequest(request) }
        return when (result) {
            is NetworkResult.Success -> NetworkResult.Success(Unit)
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<Unit>)
        }
    }
}
