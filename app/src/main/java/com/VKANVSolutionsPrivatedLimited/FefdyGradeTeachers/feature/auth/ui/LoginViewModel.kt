package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.R
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.ErrorMessageResolver
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.UiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.NetworkResult
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.isRetryable
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.network.toUiState
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util.Event
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.di.IoDispatcher
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.data.AuthRepository
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.domain.model.AuthSession
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: AuthRepository,
    resolver: ErrorMessageResolver,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BaseViewModel(resolver, ioDispatcher) {

    private val _formErrors = MutableLiveData<LoginFormErrors>()
    val formErrors: LiveData<LoginFormErrors> = _formErrors

    /** Terminal/loading state for the login request. Success carries the session. */
    private val _loginState = MutableLiveData<UiState<AuthSession>>(UiState.Idle)
    val loginState: LiveData<UiState<AuthSession>> = _loginState

    /** One-shot: server said the account is active on another device (HTTP 401). */
    private val _forceLoginRequired = MutableLiveData<Event<Unit>>()
    val forceLoginRequired: LiveData<Event<Unit>> = _forceLoginRequired

    // Last submitted, validated credentials — needed for force-login and retry replays.
    private var lastUsername: String = ""
    private var lastPassword: String = ""

    /**
     * Validates input and, if valid, performs a normal login (logfornext = 1).
     * Field errors are emitted via [formErrors]; the request state via [loginState].
     */
    fun submit(username: String, password: String) {
        val trimmedUser = username.trim()
        val errors = validate(trimmedUser, password)
        _formErrors.value = errors
        if (errors.hasError) return

        lastUsername = trimmedUser
        lastPassword = password
        doLogin(forceLogin = false)
    }

    /** User confirmed the "log out other device" dialog -> force login (logfornext = 0). */
    fun confirmForceLogin() {
        if (lastUsername.isEmpty()) return
        doLogin(forceLogin = true)
    }

    private fun validate(username: String, password: String): LoginFormErrors {
        val usernameError = when {
            username.isEmpty() -> R.string.error_username_required
            username.length <= MIN_LENGTH -> R.string.error_username_too_short
            else -> null
        }
        val passwordError = when {
            password.isEmpty() -> R.string.error_password_required
            password.length <= MIN_LENGTH -> R.string.error_password_too_short
            else -> null
        }
        return LoginFormErrors(usernameError, passwordError)
    }

    private fun doLogin(forceLogin: Boolean) {
        _loginState.value = UiState.Loading
        viewModelScope.launch {
            val result = withContext(ioDispatcher) {
                repository.login(lastUsername, lastPassword, forceLogin)
            }
            when (result) {
                // 401 during login is a business signal, NOT session-expired logout.
                is NetworkResult.Unauthorized -> {
                    clearPending(KEY_LOGIN)
                    _loginState.value = UiState.Idle
                    _forceLoginRequired.value = Event(Unit)
                }
                else -> {
                    if (result.isRetryable) {
                        // Manual retry + connectivity-restore both replay via retryPending().
                        storePending(KEY_LOGIN) { doLogin(forceLogin) }
                    } else {
                        clearPending(KEY_LOGIN)
                    }
                    _loginState.value = result.toUiState(messageResolver)
                }
            }
        }
    }

    /** Reset after a terminal Error is consumed so it isn't re-delivered to a new observer. */
    fun onErrorHandled() {
        if (_loginState.value is UiState.Error) {
            _loginState.value = UiState.Idle
        }
    }

    private companion object {
        const val MIN_LENGTH = 3 // input must be strictly longer than this
        const val KEY_LOGIN = "auth.login"
    }
}
