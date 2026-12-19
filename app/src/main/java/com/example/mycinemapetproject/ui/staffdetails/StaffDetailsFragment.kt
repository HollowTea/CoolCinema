package com.example.mycinemapetproject.ui.staffdetails

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.FragmentStaffDetailsBinding
import com.example.mycinemapetproject.ui.common.ErrorBottomSheet
import com.example.mycinemapetproject.ui.common.adapters.MoviesAdapter
import com.example.mycinemapetproject.utils.applyBottomNavInsets
import com.example.mycinemapetproject.utils.openDetails
import com.example.mycinemapetproject.utils.openFilmography
import com.example.mycinemapetproject.utils.openMoviesList
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class StaffDetailsFragment : Fragment() {

    private var _binding: FragmentStaffDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: StaffDetailsViewModel by viewModels()

    private val bestMoviesAdapter = MoviesAdapter(
        layoutRes = R.layout.item_movie,
        onMovieClick = { movie -> openDetails(movie) },
        onSeeAllClick = { openStaffMoviesList() }
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStaffDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
        setupClicks()
        observeViewModel()
        applyBottomNavInsets(binding.root, fraction = 0.7f)
    }

    private fun setupRecycler() {
        binding.bestMoviesRecycler.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = bestMoviesAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupClicks() {
        binding.backButton.setOnClickListener { findNavController().navigateUp() }
        binding.allTextButtonContainer.setOnClickListener { openStaffMoviesList() }
        binding.filmographyToListButtonText.setOnClickListener { openFilmography() }
    }

    private fun openFilmography() {
        val state = viewModel.uiState.value
        val name = state.name.ifBlank { getString(R.string.staff_without_name) }
        openFilmography(state.staffId, name)
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { render(it) }
            }
        }
    }

    private fun render(state: StaffDetailsUiState) {
        binding.progressBar.isVisible = state.isLoading

        if (state.isError) {
            Log.e("StaffDetailsFragment", "Error: ${state.errorMessage}")
            if (isAdded) ErrorBottomSheet.show(parentFragmentManager)
            return
        }

        binding.staffName.text = state.name.ifBlank {
            getString(R.string.staff_without_name)
        }
        binding.staffProfession.text = state.profession
        binding.staffProfession.isVisible = state.profession.isNotBlank()

        Glide.with(this)
            .load(state.posterUrl)
            .placeholder(R.drawable.ic_poster_placeholder)
            .error(R.drawable.ic_poster_placeholder)
            .into(binding.staffPoster)

        val hasBest = state.bestMovies.isNotEmpty()
        binding.bestSection.isVisible = hasBest

        val hasMore = state.filmographyCount > state.bestMovies.size

        if (hasBest) {
            bestMoviesAdapter.submitList(state.bestMovies, hasMore = hasMore)
        }

        binding.allTextButtonContainer.isVisible = hasMore

        val count = state.filmographyCount
        binding.filmographySection.isVisible = count > 0
        binding.filmographyCount.isVisible = count > 0
        binding.filmographyCount.text = if (count > 0) {
            resources.getQuantityString(R.plurals.filmography_count, count, count)
        } else ""
        binding.filmographyToListButtonText.isVisible = count > 0
    }

    private fun openStaffMoviesList() {
        val state = viewModel.uiState.value
        val title = state.name.ifBlank { getString(R.string.staff_without_name) }
        openMoviesList(
            categoryType = "STAFF",
            title = title,
            staffId = state.staffId
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}