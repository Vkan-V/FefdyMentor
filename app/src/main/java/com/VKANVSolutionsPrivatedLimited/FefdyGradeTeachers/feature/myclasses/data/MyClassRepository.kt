package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.data.dto.MyClassResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.data.mapper.toDayMyClasses
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.domain.model.DayMyClass
import com.google.gson.Gson
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MyClassRepository @Inject constructor(
    private val api: MyClassApi,
    private val apiCaller: ApiCaller,
    private val preferences: PreferencesManager,
    private val gson: Gson,
) {

    /** Standard/section header text, read from the profile stored on Home. */
    suspend fun getClassInfo(): PreferencesManager.ClassInfo = preferences.classInfo()

    suspend fun getMyClassTimetable(): NetworkResult<List<DayMyClass>> {
        if (MockConfig.ENABLED) return mockMyClasses()

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) {
            return NetworkResult.Unauthorized
        }

        val info = preferences.classInfo()
        val result = apiCaller.commonApiCall {
            api.getMyClassTimetable(token, userId, info.standardId, info.section)
        }
        return when (result) {
            is NetworkResult.Success ->
                NetworkResult.Success(result.data.data.toDayMyClasses())
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<List<DayMyClass>>)
        }
    }

    private suspend fun mockMyClasses(): NetworkResult<List<DayMyClass>> {
        delay(MockConfig.SIMULATED_DELAY_MS)
        val dto = gson.fromJson(MockJson.MY_CLASSES, MyClassResponseDto::class.java)
        return NetworkResult.Success(dto.data.toDayMyClasses())
    }
}
