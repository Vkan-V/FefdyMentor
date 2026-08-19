package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.data.dto.TimetableResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.data.mapper.toDayTimetables
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.timetable.domain.model.DayTimetable
import com.google.gson.Gson
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimetableRepository @Inject constructor(
    private val api: TimetableApi,
    private val apiCaller: ApiCaller,
    private val preferences: PreferencesManager,
    private val gson: Gson,
) {

    suspend fun getMyTimetable(): NetworkResult<List<DayTimetable>> {
        if (MockConfig.ENABLED) return mockTimetable()

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) {
            return NetworkResult.Unauthorized
        }

        val result = apiCaller.commonApiCall { api.getMyTimetable(token, userId) }
        return when (result) {
            is NetworkResult.Success ->
                NetworkResult.Success(result.data.data.toDayTimetables())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<DayTimetable>>)
        }
    }

    private suspend fun mockTimetable(): NetworkResult<List<DayTimetable>> {
        delay(MockConfig.SIMULATED_DELAY_MS)
        val dto = gson.fromJson(MockJson.TIMETABLE, TimetableResponseDto::class.java)
        return NetworkResult.Success(dto.data.toDayTimetables())
    }
}
