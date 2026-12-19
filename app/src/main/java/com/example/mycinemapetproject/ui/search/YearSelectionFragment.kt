package com.example.mycinemapetproject.ui.search

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.SearchFilters
import com.example.mycinemapetproject.databinding.FragmentYearSelectionBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class YearSelectionFragment : Fragment() {

    private var _binding: FragmentYearSelectionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SearchViewModel by activityViewModels()

    private var yearFrom = SearchFilters.MIN_YEAR
    private var yearTo = SearchFilters.MAX_YEAR
    private var windowFromStart = SearchFilters.MIN_YEAR
    private var windowToStart = SearchFilters.MIN_YEAR

    private val windowSize = 12
    private lateinit var adapterFrom: YearAdapter
    private lateinit var adapterTo: YearAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentYearSelectionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val current = viewModel.uiState.value.filters
        yearFrom = current.yearFrom
        yearTo = current.yearTo

        binding.backButton.setOnClickListener { findNavController().navigateUp() }

        adapterFrom = YearAdapter(
            onPick = { year ->
                yearFrom = year
                renderFrom()
                renderTo()
            },
            isSelectable = { year -> year <= yearTo }
        )

        adapterTo = YearAdapter(
            onPick = { year ->
                yearTo = year
                renderTo()
                renderFrom()
            },
            isSelectable = { year -> year >= yearFrom }
        )

        binding.yearFromGrid.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.yearFromGrid.adapter = adapterFrom
        binding.yearToGrid.layoutManager = GridLayoutManager(requireContext(), 3)
        binding.yearToGrid.adapter = adapterTo

        binding.rangeFromPrev.setOnClickListener {
            windowFromStart = (windowFromStart - windowSize).coerceAtLeast(SearchFilters.MIN_YEAR)
            renderFrom()
        }
        binding.rangeFromNext.setOnClickListener {
            windowFromStart = (windowFromStart + windowSize)
                .coerceAtMost(SearchFilters.MAX_YEAR - windowSize + 1)
            renderFrom()
        }
        binding.rangeToPrev.setOnClickListener {
            windowToStart = (windowToStart - windowSize).coerceAtLeast(SearchFilters.MIN_YEAR)
            renderTo()
        }
        binding.rangeToNext.setOnClickListener {
            windowToStart = (windowToStart + windowSize)
                .coerceAtMost(SearchFilters.MAX_YEAR - windowSize + 1)
            renderTo()
        }

        binding.buttonSelectYear.setOnClickListener {
            findNavController().previousBackStackEntry?.savedStateHandle?.apply {
                set("selected_year_from", yearFrom)
                set("selected_year_to", yearTo)
            }
            findNavController().navigateUp()
        }

        renderFrom()
        renderTo()
    }

    private fun renderFrom() {
        binding.rangeFromText.text = getString(
            R.string.search_year_window,
            windowFromStart,
            windowFromStart + windowSize - 1
        )
        adapterFrom.submit(buildYears(windowFromStart), yearFrom)
    }

    private fun renderTo() {
        binding.rangeToText.text = getString(
            R.string.search_year_window,
            windowToStart,
            windowToStart + windowSize - 1
        )
        adapterTo.submit(buildYears(windowToStart), yearTo)
    }

    private fun buildYears(start: Int): List<Int> =
        (start until start + windowSize).filter { it <= SearchFilters.MAX_YEAR }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}