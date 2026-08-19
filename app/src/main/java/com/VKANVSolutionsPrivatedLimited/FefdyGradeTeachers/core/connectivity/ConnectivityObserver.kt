package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.connectivity

import kotlinx.coroutines.flow.StateFlow

/**
 * App-scoped connectivity signal. A single instance is shared across the app; activities
 * observe [isOnline] (they do not register their own callbacks). The false->true edge is
 * what BaseActivity uses to trigger a retry of pending requests.
 */
interface ConnectivityObserver {
    val isOnline: StateFlow<Boolean>
}
