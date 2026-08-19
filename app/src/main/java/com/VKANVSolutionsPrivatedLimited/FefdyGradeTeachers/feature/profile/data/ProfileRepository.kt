package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.data

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockConfig
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock.MockJson
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.ApiCaller
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.data.dto.ProfileResponseDto
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.data.mapper.toProfile
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.domain.model.Profile
import com.google.gson.Gson
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val api: ProfileApi,
    private val apiCaller: ApiCaller,
    private val preferences: PreferencesManager,
    private val gson: Gson,
) {

    /**
     * Loads the profile using the stored accesstoken + userid as query params. If either is
     * missing, treats it as an invalid session ([NetworkResult.Unauthorized]) so the UI can
     * route back to login rather than firing a doomed request.
     */
    suspend fun getProfile(): NetworkResult<Profile> {
        if (MockConfig.ENABLED) return mockProfile()

        val token = preferences.authToken()
        val userId = preferences.userId()
        if (token.isNullOrBlank() || userId == null) {
            return NetworkResult.Unauthorized
        }

        val result = apiCaller.commonApiCall { api.getProfile(token, userId) }
        return when (result) {
            is NetworkResult.Success -> {
                val profile = result.data.toProfile()
                persistClassInfo(profile)
                NetworkResult.Success(profile)
            }
            else -> @Suppress("UNCHECKED_CAST") (result as NetworkResult<Profile>)
        }
    }

    private suspend fun mockProfile(): NetworkResult<Profile> {
        delay(MockConfig.SIMULATED_DELAY_MS)
        val dto = gson.fromJson(MockJson.PROFILE, ProfileResponseDto::class.java)
        val profile = dto.toProfile()
        persistClassInfo(profile)
        return NetworkResult.Success(profile)
    }

    /** Store class context so My Classes can display it and send it as params. */
    private suspend fun persistClassInfo(profile: Profile) {
        preferences.saveClassInfo(
            standardId = profile.standardId,
            standardName = profile.standard,
            section = profile.section,
            batchId = profile.batchId,
            batchName = profile.batch,
        )
    }
}
