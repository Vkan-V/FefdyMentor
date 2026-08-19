package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.home.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.data.ProfileRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.profile.domain.model.Profile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ProfileRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _profileState = MutableLiveData<UiState<Profile>>(UiState.Idle)
    val profileState: LiveData<UiState<Profile>> = _profileState

    init {
        loadProfile()
    }

    /**
     * Loads the profile once. Retained across rotation because the ViewModel survives, so
     * we don't refetch on config change. Retryable failures are replayed via retryPending().
     */
    fun loadProfile() {
        // Initial-load guard: don't refetch if we already have data.
        if (_profileState.value is UiState.Success) return
        launchRequest(_profileState, KEY_PROFILE) { repository.getProfile() }
    }

    /** Reset a consumed Error to Idle so it isn't re-shown to a re-attached observer. */
    fun onErrorHandled() {
        if (_profileState.value is UiState.Error) {
            _profileState.value = UiState.Idle
        }
    }

    private companion object {
        const val KEY_PROFILE = "profile"
    }
}
