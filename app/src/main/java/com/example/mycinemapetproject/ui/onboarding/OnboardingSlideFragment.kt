package com.example.mycinemapetproject.ui.onboarding

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.mycinemapetproject.databinding.FragmentOnboardingSlideBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OnboardingSlideFragment : Fragment() {

    private val viewModel: OnboardingViewModel by viewModels()
    private var _binding: FragmentOnboardingSlideBinding? = null
    private val binding get() = _binding!!

    private val slideIndex: Int by lazy {
        arguments?.getInt(ARG_SLIDE_INDEX) ?: 0
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnboardingSlideBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val slide = viewModel.listOfSlides[slideIndex]
        binding.mainText.text = getString(slide.title)
        binding.picture.setImageResource(slide.imageRes)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_SLIDE_INDEX = "slide_index"
        fun newInstance(position: Int): OnboardingSlideFragment {
            return OnboardingSlideFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_SLIDE_INDEX, position)
                }
            }
        }
    }
}