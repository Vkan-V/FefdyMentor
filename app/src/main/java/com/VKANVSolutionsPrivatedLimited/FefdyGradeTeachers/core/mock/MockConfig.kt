package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.mock

/**
 * Central switch for dummy-data mode while the backend APIs are being built.
 *
 * ┌──────────────────────────────────────────────────────────────────────────┐
 * │  TO GO LIVE: set [ENABLED] = false. Every repository then hits the real    │
 * │  network instead of returning dummy JSON. Nothing else needs to change.    │
 * └──────────────────────────────────────────────────────────────────────────┘
 *
 * The dummy responses live in [MockJson] and are parsed through the SAME DTOs and
 * mappers as the real API, so the UI/data path is identical — only the source differs.
 */
object MockConfig {
    /** Master toggle. true = dummy JSON, false = real API calls. */
    const val ENABLED = false

    /** Fake network latency so Loading states are still exercised in dummy mode. */
    const val SIMULATED_DELAY_MS = 500L
}