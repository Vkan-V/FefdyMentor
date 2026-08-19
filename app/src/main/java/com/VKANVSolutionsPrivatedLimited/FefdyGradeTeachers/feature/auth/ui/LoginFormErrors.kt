package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.feature.auth.ui

import androidx.annotation.StringRes

/**
 * Per-field validation errors as string resource ids (null = no error). Kept separate
 * from the network UiState so field validation and request state don't collide.
 */
data class LoginFormErrors(
    @param:StringRes val usernameError: Int? = null,
    @param:StringRes val passwordError: Int? = null,
) {
    val hasError: Boolean get() = usernameError != null || passwordError != null
}
