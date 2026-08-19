package com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewbinding.ViewBinding
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.base.BaseViewModel
import com.VKANVSolutionsPrivatedLimited.FefdyGradeTeachers.core.connectivity.ConnectivityObserver
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Base for fragments hosted inside a bottom-navigation activity. Owns:
 *
 *  1. ViewBinding lifecycle — [binding] is valid between onCreateView and onDestroyView;
 *     nulled in onDestroyView to avoid leaks and post-destroy crashes.
 *
 *  2. Connectivity -> retry — collects the app-scoped [ConnectivityObserver] with
 *     repeatOnLifecycle(STARTED). On a false->true edge it calls retryPending() on the
 *     ViewModels from [viewModelsForRetry]. Does NOT touch error UI (derived from UiState).
 *
 * Subclasses must be annotated @AndroidEntryPoint for the injected observer to be provided.
 */
abstract class BaseFragment<VB : ViewBinding> : Fragment() {

    @Inject
    lateinit var connectivityObserver: ConnectivityObserver

    private var _binding: VB? = null
    protected val binding: VB
        get() = _binding
            ?: error("Binding accessed outside of view lifecycle (onCreateView..onDestroyView)")

    private var wasOnline: Boolean? = null

    protected abstract fun inflateBinding(
        inflater: LayoutInflater,
        container: ViewGroup?,
    ): VB

    protected open fun viewModelsForRetry(): List<BaseViewModel> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = inflateBinding(inflater, container)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeConnectivity()
    }

    private fun observeConnectivity() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                connectivityObserver.isOnline.collect { online ->
                    val previous = wasOnline
                    wasOnline = online
                    if (previous == false && online) {
                        viewModelsForRetry().forEach { it.retryPending() }
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}
