package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.toUiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.AuthRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.data.ProfileRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.domain.model.Profile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _profileState = MutableLiveData<UiState<Profile>>(UiState.Idle)
    val profileState: LiveData<UiState<Profile>> = _profileState

    /** Logout action state: Loading (disable button) -> Success (navigate) / Error (snackbar). */
    private val _logoutState = MutableLiveData<UiState<Unit>>(UiState.Idle)
    val logoutState: LiveData<UiState<Unit>> = _logoutState

    init {
        loadProfile()
    }

    fun loadProfile() {
        if (_profileState.value is UiState.Success) return
        fetchProfile()
    }

    fun reloadProfile() {
        fetchProfile()
    }

    private fun fetchProfile() {
        launchRequest(_profileState, KEY_PROFILE) { profileRepository.getProfile() }
    }

    fun onProfileErrorHandled() {
        if (_profileState.value is UiState.Error) _profileState.value = UiState.Idle
    }

    fun logout() {
        if (_logoutState.value is UiState.Loading) return
        _logoutState.value = UiState.Loading
        viewModelScope.launch {
            val result = withContext(ioDispatcher) { authRepository.logout() }
            _logoutState.value = result.toUiState(messageResolver)
        }
    }

    fun onLogoutErrorHandled() {
        if (_logoutState.value is UiState.Error) _logoutState.value = UiState.Idle
    }

    private companion object {
        const val KEY_PROFILE = "profile"
    }
}
