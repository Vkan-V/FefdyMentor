package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.datastore.PreferencesManager
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.data.MyClassRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.myclasses.domain.model.DayMyClass
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class MyClassViewModel @Inject constructor(
    private val repository: MyClassRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _state = MutableLiveData<UiState<List<DayMyClass>>>(UiState.Idle)
    val state: LiveData<UiState<List<DayMyClass>>> = _state

    /** Standard/section header, read from the profile stored on Home. */
    private val _classInfo = MutableLiveData<PreferencesManager.ClassInfo>()
    val classInfo: LiveData<PreferencesManager.ClassInfo> = _classInfo

    init {
        loadClassInfo()
        load()
    }

    fun load() {
        if (_state.value is UiState.Success) return
        fetch()
    }

    fun reload() {
        fetch()
    }

    private fun loadClassInfo() {
        viewModelScope.launch {
            _classInfo.value = withContext(ioDispatcher) { repository.getClassInfo() }
        }
    }

    private fun fetch() {
        launchRequest(_state, KEY_MY_CLASSES) { repository.getMyClassTimetable() }
    }

    private companion object {
        const val KEY_MY_CLASSES = "my_classes"
    }
}
