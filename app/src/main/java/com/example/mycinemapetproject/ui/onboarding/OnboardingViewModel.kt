package com.example.mycinemapetproject.ui.onboarding

import androidx.lifecycle.ViewModel
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.OnboardingSlide
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor() : ViewModel() {

    private val _buttonStartStatus = MutableStateFlow(false)
    val buttonStartStatus: StateFlow<Boolean> = _buttonStartStatus.asStateFlow()

    fun buttonStartChangeStatus() {
        _buttonStartStatus.value = true
    }

    val listOfSlides = listOf(
        OnboardingSlide(R.string.onboarding_first_tittle, R.drawable.img_onboarding_tv),
        OnboardingSlide(R.string.onboarding_second_tittle, R.drawable.img_onboarding_laptop),
        OnboardingSlide(R.string.onboarding_third_tittle, R.drawable.img_onboarding_phone)
    )
}