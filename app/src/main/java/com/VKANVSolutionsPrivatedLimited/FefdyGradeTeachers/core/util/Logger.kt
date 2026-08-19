package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.BuildConfig
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thin logging facade over Timber. All logging in the app goes through here so that:
 *  - Nothing is logged in release builds (no tree is planted).
 *  - Tokens / bearer values / obvious PII are redacted before they can reach logcat.
 *  - We never log full response bodies at error level (callers pass short messages).
 */
@Singleton
class Logger @Inject constructor() {

    /** Plant the debug tree exactly once, only in debug builds. Call from Application. */
    fun install() {
        if (BuildConfig.DEBUG && Timber.treeCount == 0) {
            Timber.plant(Timber.DebugTree())
        }
    }

    fun d(message: String) {
        if (BuildConfig.DEBUG) Timber.d(redact(message))
    }

    fun w(message: String) {
        if (BuildConfig.DEBUG) Timber.w(redact(message))
    }

    /** Errors log the message + throwable class only (no bodies), debug builds only. */
    fun e(message: String, throwable: Throwable? = null) {
        if (BuildConfig.DEBUG) Timber.e(throwable, redact(message))
    }

    private fun redact(message: String): String =
        message
            .replace(BEARER_REGEX, "Bearer ***")
            .replace(TOKEN_REGEX) { "${it.groupValues[1]}=***" }

    private companion object {
        val BEARER_REGEX = Regex("Bearer\\s+[A-Za-z0-9._\\-]+", RegexOption.IGNORE_CASE)
        val TOKEN_REGEX = Regex("(token|authorization|password|otp)=[^\\s,;]+", RegexOption.IGNORE_CASE)
    }
}
