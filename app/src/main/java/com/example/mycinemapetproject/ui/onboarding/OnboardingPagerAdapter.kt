package com.example.mycinemapetproject.ui.onboarding

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.mycinemapetproject.data.models.OnboardingSlide

class OnboardingPagerAdapter(
    fragmentManager: FragmentManager,
    lifecycle: Lifecycle,
    private val slides: List<OnboardingSlide>
) :
    FragmentStateAdapter(fragmentManager, lifecycle) {

    override fun createFragment(position: Int): Fragment {
        return OnboardingSlideFragment.newInstance(position)
    }
    override fun getItemCount(): Int = slides.size

}