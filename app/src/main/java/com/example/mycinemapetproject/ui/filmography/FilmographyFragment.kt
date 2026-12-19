package com.example.mycinemapetproject.ui.filmography

import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.FragmentFilmographyBinding
import com.example.mycinemapetproject.ui.common.ErrorBottomSheet
import com.example.mycinemapetproject.ui.common.adapters.MoviesAdapter
import com.example.mycinemapetproject.ui.common.createAppChip
import com.example.mycinemapetproject.ui.common.updateAppChipSelection
import com.example.mycinemapetproject.utils.applyBottomNavInsets
import com.example.mycinemapetproject.utils.openDetails
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FilmographyFragment : Fragment() {

    private var _binding: FragmentFilmographyBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FilmographyViewModel by viewModels()

    private val moviesAdapter = MoviesAdapter(
        layoutRes = R.layout.item_movie_filmography,
        onMovieClick = { movie -> openDetails(movie) },
        onSeeAllClick = null
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFilmographyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupRecycler()
        observeViewModel()
        applyBottomNavInsets(binding.recyclerMovies, fraction = 0.7f)
    }

    private fun setupToolbar() {
        binding.backButton.setOnClickListener { findNavController().navigateUp() }
        binding.staffNameText.text = arguments?.getString("staffName").orEmpty()
    }

    private fun setupRecycler() {
        binding.recyclerMovies.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = moviesAdapter
            setHasFixedSize(true)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { render(it) }
            }
        }
    }

    private fun render(state: FilmographyUiState) {
        binding.progressBar.isVisible = state.isLoading

        if (state.isError) {
            Log.e("FilmographyFragment", "Error: ${state.errorMessage}")
            if (isAdded) ErrorBottomSheet.show(parentFragmentManager)
            return
        }

        binding.staffNameText.text = state.staffName.ifBlank {
            arguments?.getString("staffName").orEmpty()
        }

        val hasProfessions = state.professions.isNotEmpty()
        binding.chipScroll.isVisible = hasProfessions
        binding.recyclerMovies.isVisible = hasProfessions
        binding.emptyText.isVisible = !hasProfessions && !state.isLoading

        if (!hasProfessions) return

        renderChips(state)
        moviesAdapter.submitList(state.selectedFilms, hasMore = false)
    }

    private fun renderChips(state: FilmographyUiState) {
        val currentSignatures = (0 until binding.chipGroup.childCount)
            .map { (binding.chipGroup.getChildAt(it) as? Chip)?.tag as? String }
        val newSignatures = state.professions.map { "${it.professionKey}:${it.films.size}" }

        if (currentSignatures == newSignatures) {
            val chip = binding.chipGroup.getChildAt(state.selectedIndex) as? Chip
            if (chip != null && !chip.isChecked) chip.isChecked = true
            updateChipTextColors(state)
            return
        }

        binding.chipGroup.removeAllViews()
        state.professions.forEachIndexed { index, group ->
            val isSelected = index == state.selectedIndex
            val title = group.getTitle(requireContext())

            val chip = createAppChip(
                context = requireContext(),
                content = buildChipText(title, group.films.size, isSelected),
                isSelected = isSelected
            ).apply {
                tag = "${group.professionKey}:${group.films.size}"
                setOnClickListener {
                    viewModel.onAction(FilmographyAction.SelectProfession(index))
                    binding.recyclerMovies.scrollToPosition(0)
                    updateChipTextColors(viewModel.uiState.value)
                }
            }
            binding.chipGroup.addView(chip)
        }
    }

    private fun updateChipTextColors(state: FilmographyUiState) {
        for (i in 0 until binding.chipGroup.childCount) {
            val chip = binding.chipGroup.getChildAt(i) as? Chip ?: continue
            val group = state.professions.getOrNull(i) ?: continue
            val isSelected = i == state.selectedIndex

            chip.text = buildChipText(
                group.getTitle(requireContext()),
                group.films.size,
                isSelected
            )
            chip.updateAppChipSelection(isSelected)
        }
    }

    private fun buildChipText(
        professionTitle: String,
        count: Int,
        isChecked: Boolean
    ): CharSequence {
        val countSuffix = " · $count"
        val full = professionTitle + countSuffix
        val spannable = SpannableString(full)

        val countColorRes = if (isChecked) {
            R.color.chip_count_color_checked
        } else {
            R.color.chip_count_color_unchecked
        }
        val countColor = ContextCompat.getColor(requireContext(), countColorRes)

        spannable.setSpan(
            ForegroundColorSpan(countColor),
            professionTitle.length,
            full.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        return spannable
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}