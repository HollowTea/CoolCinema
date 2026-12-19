package com.example.mycinemapetproject.ui.router

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.preferences.PreferencesManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class RouterFragment : Fragment() {

    @Inject
    lateinit var preferencesManager: PreferencesManager

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return View(requireContext())
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            val isFirstLaunch = preferencesManager.isFirstLaunchFlow.first()
            val destination = if (isFirstLaunch) {
                R.id.action_routerFragment_to_onboardingFragment
            } else {
                R.id.action_routerFragment_to_homepageFragment
            }
            findNavController().navigate(destination)
        }
    }
}