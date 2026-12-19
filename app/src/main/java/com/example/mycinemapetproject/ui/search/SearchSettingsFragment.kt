package com.example.mycinemapetproject.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.transition.AutoTransition
import androidx.transition.TransitionManager
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.SearchFilters
import com.example.mycinemapetproject.data.models.SearchOrder
import com.example.mycinemapetproject.data.models.SearchType
import com.example.mycinemapetproject.data.models.WatchedFilter
import com.example.mycinemapetproject.databinding.FragmentSearchSettingsBinding
import com.google.android.material.slider.RangeSlider
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SearchSettingsFragment : Fragment() {

    private var _binding: FragmentSearchSettingsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by activityViewModels()

    private var draft: SearchFilters = SearchFilters()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        draft = viewModel.uiState.value.filters

        setupToolbar()
        setupTypeGroup()
        setupSortGroup()
        setupSlider()
        setupRows()
        setupWatchedFilter()
        renderState()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        consumeNavResults()
        draft = viewModel.uiState.value.filters
        renderState()
    }

    private fun consumeNavResults() {
        val handle = findNavController().currentBackStackEntry?.savedStateHandle ?: return
        var changed = false

        handle.get<Int>("selected_country_id")?.let { id ->
            draft = draft.copy(countryId = if (id == -1) null else id)
            handle.remove<Int>("selected_country_id")
            handle.remove<String>("selected_country_name")
            changed = true
        }

        handle.get<Int>("selected_genre_id")?.let { id ->
            draft = draft.copy(genreId = if (id == -1) null else id)
            handle.remove<Int>("selected_genre_id")
            handle.remove<String>("selected_genre_name")
            changed = true
        }

        handle.get<Int>("selected_year_from")?.let {
            draft = draft.copy(yearFrom = it)
            handle.remove<Int>("selected_year_from")
            changed = true
        }
        handle.get<Int>("selected_year_to")?.let {
            draft = draft.copy(yearTo = it)
            handle.remove<Int>("selected_year_to")
            changed = true
        }

        if (changed) applyDraft()
    }

    private fun applyDraft() {
        viewModel.onAction(SearchAction.OnFiltersApply(draft))
    }

    private fun setupToolbar() {
        binding.backButton.setOnClickListener { findNavController().navigateUp() }
    }

    private fun setupTypeGroup() {
        binding.typeAll.setOnClickListener {
            draft = draft.copy(type = SearchType.ALL); updateToggleType(); applyDraft()
        }
        binding.typeFilm.setOnClickListener {
            draft = draft.copy(type = SearchType.FILM); updateToggleType(); applyDraft()
        }
        binding.typeSeries.setOnClickListener {
            draft = draft.copy(type = SearchType.SERIES); updateToggleType(); applyDraft()
        }
    }

    private fun setupSortGroup() {
        binding.orderDate.setOnClickListener {
            draft = draft.copy(order = SearchOrder.DATE); updateToggleOrder(); applyDraft()
        }
        binding.orderPopularity.setOnClickListener {
            draft = draft.copy(order = SearchOrder.POPULARITY); updateToggleOrder(); applyDraft()
        }
        binding.orderRating.setOnClickListener {
            draft = draft.copy(order = SearchOrder.RATING); updateToggleOrder(); applyDraft()
        }
    }

    private fun setupSlider() {
        binding.ratingSlider.setCustomThumbDrawable(R.drawable.slider_thumb)

        binding.ratingSlider.values = listOf(
            draft.ratingFrom.toFloat(),
            draft.ratingTo.toFloat()
        )
        binding.ratingSlider.addOnChangeListener { slider, _, _ ->
            val values = slider.values
            binding.valueRating.text = if (values.first().toInt() == 1 && values.last().toInt() == 10) {
                getString(R.string.search_rating_any)
            } else {
                getString(R.string.search_rating_range, values.first().toInt(), values.last().toInt())
            }
        }
        binding.ratingSlider.addOnSliderTouchListener(
            object : RangeSlider.OnSliderTouchListener {
                override fun onStartTrackingTouch(slider: RangeSlider) = Unit
                override fun onStopTrackingTouch(slider: RangeSlider) {
                    val values = slider.values
                    draft = draft.copy(
                        ratingFrom = values.first().toInt(),
                        ratingTo = values.last().toInt()
                    )
                    applyDraft()
                }
            }
        )
    }

    private fun setupRows() {
        binding.rowCountry.setOnClickListener {
            findNavController().navigate(R.id.action_searchSettingsFragment_to_countrySelectionFragment)
        }
        binding.rowGenre.setOnClickListener {
            findNavController().navigate(R.id.action_searchSettingsFragment_to_genreSelectionFragment)
        }
        binding.rowYear.setOnClickListener {
            findNavController().navigate(R.id.action_searchSettingsFragment_to_yearSelectionFragment)
        }
    }

    private fun setupWatchedFilter() {
        updateWatchedFilterUI()

        binding.btnWatchedFilter.setOnClickListener {
            val newFilter = if (draft.watchedFilter == WatchedFilter.WATCHED) {
                WatchedFilter.UNWATCHED
            } else {
                WatchedFilter.WATCHED
            }
            draft = draft.copy(watchedFilter = newFilter)

            // Анимация
            val transition = AutoTransition().setDuration(300)
            TransitionManager.beginDelayedTransition(binding.root as ViewGroup, transition)
            updateWatchedFilterUI()

            applyDraft()
        }
    }

    private fun updateWatchedFilterUI() {
        val isWatched = draft.watchedFilter == WatchedFilter.WATCHED
        if (isWatched) {
            binding.textWatchedFilter.text = getString(R.string.search_filter_watched)
            binding.textWatchedFilter.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.main_blue)
            )
            binding.iconWatched.setImageResource(R.drawable.ic_watched)
            binding.iconWatched.setColorFilter(
                ContextCompat.getColor(requireContext(), R.color.main_blue)
            )
        } else {
            binding.textWatchedFilter.text = getString(R.string.search_filter_unwatched)
            binding.textWatchedFilter.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.main_black)
            )
            binding.iconWatched.setImageResource(R.drawable.ic_unwatched)
            binding.iconWatched.setColorFilter(
                ContextCompat.getColor(requireContext(), R.color.main_black)
            )
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect {
                    updateCountryText()
                    updateGenreText()
                    updateWatchedFilterUI()
                }
            }
        }
    }

    private fun renderState() {
        updateToggleType()
        updateToggleOrder()
        updateCountryText()
        updateGenreText()
        updateYearText()
        updateRatingText()
        updateWatchedFilterUI()
    }

    private fun updateToggleType() {
        updateToggleByPosition(
            listOf(binding.typeAll, binding.typeFilm, binding.typeSeries),
            when (draft.type) {
                SearchType.ALL -> binding.typeAll
                SearchType.FILM -> binding.typeFilm
                SearchType.SERIES -> binding.typeSeries
            }
        )
    }

    private fun updateToggleOrder() {
        updateToggleByPosition(
            listOf(binding.orderDate, binding.orderPopularity, binding.orderRating),
            when (draft.order) {
                SearchOrder.DATE -> binding.orderDate
                SearchOrder.POPULARITY -> binding.orderPopularity
                SearchOrder.RATING -> binding.orderRating
            }
        )
    }

    private fun updateCountryText() {
        val name = draft.countryId?.let { id ->
            viewModel.uiState.value.availableCountries.firstOrNull { it.id == id }?.country
        } ?: getString(R.string.search_any_country)
        binding.valueCountry.text = name
    }

    private fun updateGenreText() {
        val name = draft.genreId?.let { id ->
            viewModel.uiState.value.availableGenres.firstOrNull { it.id == id }?.genre
        } ?: getString(R.string.search_any_genre)
        binding.valueGenre.text = name
    }

    private fun updateYearText() {
        binding.valueYear.text = when {
            draft.yearFrom == draft.yearTo ->
                getString(R.string.search_year_single, draft.yearFrom)
            else ->
                getString(R.string.search_year_range, draft.yearFrom, draft.yearTo)
        }
    }

    private fun updateRatingText() {
        binding.valueRating.text = if (draft.ratingFrom == 1 && draft.ratingTo == 10) {
            getString(R.string.search_rating_any)
        } else {
            getString(R.string.search_rating_range, draft.ratingFrom, draft.ratingTo)
        }
    }

    private fun updateToggleByPosition(views: List<TextView>, selected: TextView) {
        views.forEachIndexed { index, view ->
            val isSelected = view == selected
            if (isSelected) {
                val bgRes = when (index) {
                    0 -> R.drawable.bg_toggle_selected_left
                    views.lastIndex -> R.drawable.bg_toggle_selected_right
                    else -> R.drawable.bg_toggle_selected_middle
                }
                view.setBackgroundResource(bgRes)
                view.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))
            } else {
                view.background = null
                view.setTextColor(ContextCompat.getColor(requireContext(), R.color.main_black))
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}