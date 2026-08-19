package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base

/**
 * Contract for turning a semantic (ErrorType, code) into a user-facing message.
 * Implemented once by ErrorStateHelper (core/ui), which owns string resources.
 *
 * Kept in core/base so the NetworkResult -> UiState mapper and BaseViewModel can
 * depend on the abstraction without core/base depending on core/ui.
 */
interface ErrorMessageResolver {
    fun message(type: ErrorType, code: Int?): String
}
