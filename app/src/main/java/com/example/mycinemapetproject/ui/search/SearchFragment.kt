package com.example.mycinemapetproject.ui.search

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.FragmentSearchBinding
import com.example.mycinemapetproject.ui.common.ErrorBottomSheet
import com.example.mycinemapetproject.ui.common.adapters.MoviesAdapter
import com.example.mycinemapetproject.utils.applyBottomNavInsets
import com.example.mycinemapetproject.utils.openDetails
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SearchFragment : Fragment() {

    private var _binding: FragmentSearchBinding? = null
    private val binding get() = _binding!!

    private val viewModel: SearchViewModel by activityViewModels()

    private lateinit var adapter: MoviesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSearchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupSearchBar()
        setupRecycler()
        observeViewModel()
        applyBottomNavInsets(binding.recyclerResults, fraction = 0.7f)
    }

    private fun setupSearchBar() {
        val savedQuery = viewModel.uiState.value.query
        if (binding.inputQuery.text.toString() != savedQuery) {
            binding.inputQuery.setText(savedQuery)
            binding.inputQuery.setSelection(savedQuery.length)
        }

        binding.inputQuery.doAfterTextChanged { text ->
            viewModel.onAction(SearchAction.OnQueryChange(text?.toString().orEmpty()))
        }

        binding.iconSettings.setOnClickListener {
            findNavController().navigate(R.id.action_searchFragment_to_searchSettingsFragment)
        }
    }

    private fun setupRecycler() {
        val adapter = MoviesAdapter(
            layoutRes = R.layout.item_movie_search,
            onMovieClick = { movie -> openDetails(movie) },
            onSeeAllClick = null
        )
        this.adapter = adapter

        binding.recyclerResults.apply {
            layoutManager = LinearLayoutManager(requireContext())
            this.adapter = adapter
            setHasFixedSize(true)

            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                    if (dy <= 0) return
                    val lm = rv.layoutManager as LinearLayoutManager
                    val lastVisible = lm.findLastVisibleItemPosition()
                    if (adapter.itemCount > 0 && lastVisible >= adapter.itemCount - 4) {
                        viewModel.onAction(SearchAction.LoadMore)
                    }
                }
            })
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.progressBar.isVisible = state.isLoading
                    binding.emptyText.isVisible = state.isEmpty && !state.isLoading && !state.isError

                    adapter.submitList(state.results, hasMore = false)
                    adapter.setLoadingMore(state.isLoadingMore)

                    if (state.isError) {
                        Log.e("SearchFragment", "Error: ${state.errorMessage}")
                        if (isAdded) ErrorBottomSheet.show(parentFragmentManager)
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}