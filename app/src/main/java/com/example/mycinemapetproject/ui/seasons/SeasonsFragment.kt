package com.example.mycinemapetproject.ui.seasons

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
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.FragmentSeasonsBinding
import com.example.mycinemapetproject.ui.common.ErrorBottomSheet
import com.example.mycinemapetproject.utils.ChipUtils
import com.example.mycinemapetproject.utils.applyBottomNavInsets
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SeasonsFragment : Fragment() {

    private var _binding: FragmentSeasonsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SeasonsViewModel by viewModels()

    private val episodeAdapter = EpisodeAdapter()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSeasonsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupRecycler()
        observeViewModel()
        applyBottomNavInsets(binding.recyclerEpisodes, fraction = 0.7f)
    }

    private fun setupToolbar() {
        binding.backButton.setOnClickListener { findNavController().navigateUp() }
    }

    private fun setupRecycler() {
        binding.recyclerEpisodes.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = episodeAdapter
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

    private fun render(state: SeasonsUiState) {
        if (state.errorMessage != null) {
            Log.e("Seasons", "Error: ${state.errorMessage}")
        }

        binding.progressBar.isVisible = state.isLoading
        binding.titleText.text = state.seriesTitle

        val hasSeasons = state.seasons.isNotEmpty()
        val showEmpty = state.isEmpty && !state.isLoading
        val showError = state.isError && !state.isLoading

        binding.seasonLabel.isVisible = hasSeasons
        binding.chipScroll.isVisible = hasSeasons
        binding.seasonsInfoText.isVisible = hasSeasons
        binding.recyclerEpisodes.isVisible = hasSeasons
        binding.emptyText.isVisible = showEmpty
        binding.errorText.isVisible = false

        if (showError && isAdded) {
            ErrorBottomSheet.show(parentFragmentManager)
        }

        if (!hasSeasons) return

        renderChips(state)
        renderSeasonInfo(state)
        episodeAdapter.submitList(state.selectedEpisodes)
    }

    private fun renderChips(state: SeasonsUiState) {
        val titles = state.seasons.map { it.number.toString() }

        ChipUtils.renderNumberChips(
            context = requireContext(),
            chipGroup = binding.chipGroup,
            titles = titles,
            selectedIndex = state.selectedIndex,
            horizontalPaddingDp = 20f,
            onSelect = { index ->
                viewModel.onAction(SeasonsAction.SelectSeason(index))
                binding.recyclerEpisodes.scrollToPosition(0)
            }
        )
    }

    private fun renderSeasonInfo(state: SeasonsUiState) {
        val season = state.selectedSeason ?: return
        val count = season.episodes.size

        val seasonText = getString(R.string.season_number_format, season.number)

        val episodesText = resources.getQuantityString(
            R.plurals.episodes_count, count, count
        )

        binding.seasonsInfoText.text = "$seasonText, $episodesText"
    }
}