package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.util

import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.BuildConfig

/**
 * Resolves a server media path (image or file) to a full, loadable URL.
 *
 * The API returns relative paths for uploaded media; they only load once prefixed with
 * [BuildConfig.IMAGE_BASE_URL]. Already-absolute URLs are left untouched, and a blank/null
 * path returns "" so callers can treat "no media" as an empty string.
 */
fun resolveMediaUrl(path: String?): String {
    val trimmed = path?.trim().orEmpty()
    if (trimmed.isEmpty()) return ""
    if (trimmed.startsWith("http://", ignoreCase = true) ||
        trimmed.startsWith("https://", ignoreCase = true)
    ) {
        return trimmed
    }
    val prefix = BuildConfig.IMAGE_BASE_URL.trimEnd('/')
    val suffix = trimmed.trimStart('/')
    return "$prefix/$suffix"
}

/** True when the path points to a PDF (by extension, ignoring any query string). */
fun isPdfPath(path: String?): Boolean {
    val clean = path?.substringBefore('?')?.trim()?.lowercase().orEmpty()
    return clean.endsWith(".pdf")
}
