package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.connectivity

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn

/**
 * ConnectivityManager-backed observer exposed as a single app-scoped StateFlow.
 *
 * Implementation notes:
 *  - Tracks the SET of currently-validated networks, so losing Wi-Fi while cellular is
 *    still up correctly stays "online".
 *  - Uses the app CoroutineScope + stateIn(WhileSubscribed) so the callback is registered
 *    only while something collects, and unregistered automatically via awaitClose — there
 *    is no per-screen register/unregister and no `active` boolean to get stuck.
 *  - Seeded with the real current state so the first emission is accurate.
 */
class NetworkConnectivityObserver(
    context: Context,
    appScope: CoroutineScope,
) : ConnectivityObserver {

    private val connectivityManager =
        context.applicationContext.getSystemService(ConnectivityManager::class.java)

    override val isOnline: StateFlow<Boolean> =
        callbackFlow {
            val validated = mutableSetOf<Network>()

            fun emitState() {
                trySend(validated.isNotEmpty())
            }

            val callback = object : ConnectivityManager.NetworkCallback() {
                override fun onCapabilitiesChanged(
                    network: Network,
                    capabilities: NetworkCapabilities,
                ) {
                    val hasInternet = capabilities.hasCapability(
                        NetworkCapabilities.NET_CAPABILITY_INTERNET,
                    ) && capabilities.hasCapability(
                        NetworkCapabilities.NET_CAPABILITY_VALIDATED,
                    )
                    if (hasInternet) validated.add(network) else validated.remove(network)
                    emitState()
                }

                override fun onLost(network: Network) {
                    validated.remove(network)
                    emitState()
                }

                override fun onUnavailable() {
                    emitState()
                }
            }

            // Seed with current state before the callback fires.
            trySend(currentlyOnline())

            if (connectivityManager != null) {
                connectivityManager.registerDefaultNetworkCallback(callback)
            } else {
                // No ConnectivityManager (should not happen) — assume offline, stay safe.
                trySend(false)
            }

            awaitClose {
                runCatching { connectivityManager?.unregisterNetworkCallback(callback) }
            }
        }
            .distinctUntilChanged()
            .stateIn(
                scope = appScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = currentlyOnline(),
            )

    private fun currentlyOnline(): Boolean {
        val cm = connectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }
}
