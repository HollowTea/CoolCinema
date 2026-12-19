package com.example.mycinemapetproject.ui.movielist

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
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.FragmentMoviesListBinding
import com.example.mycinemapetproject.ui.common.ErrorBottomSheet
import com.example.mycinemapetproject.ui.common.adapters.MoviesAdapter
import com.example.mycinemapetproject.utils.applyBottomNavInsets
import com.example.mycinemapetproject.utils.openDetails
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MoviesListFragment : Fragment() {

    private var _binding: FragmentMoviesListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MoviesListViewModel by viewModels()

    private val moviesAdapter = MoviesAdapter(
        layoutRes = R.layout.item_movie_grid,
        onMovieClick = { movie -> openDetails(movie) },
        onSeeAllClick = null
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoviesListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupRecyclerView()
        applyBottomNavInsets(binding.recyclerMovies, fraction = 0.7f)
        observeViewModel()
    }

    private fun setupToolbar() {
        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }
        binding.titleText.text = arguments?.getString("title")
            ?: getString(R.string.category_movie_list_title)
    }

    private fun setupRecyclerView() {
        val layoutManager = GridLayoutManager(requireContext(), 2).apply {
            spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return if (moviesAdapter.isFullWidth(position)) 2 else 1
                }
            }
        }

        binding.recyclerMovies.apply {
            this.layoutManager = layoutManager
            adapter = moviesAdapter
            setHasFixedSize(true)

            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val lastVisible = layoutManager.findLastVisibleItemPosition()
                    if (moviesAdapter.itemCount > 0 && lastVisible >= moviesAdapter.itemCount - 4) {
                        viewModel.loadNextPage()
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
                    moviesAdapter.setLoadingMore(state.isLoadingMore)
                    moviesAdapter.submitList(state.movies, hasMore = false)

                    if (state.isError) {
                        Log.e("MoviesListFragment", "Error: ${state.errorMessage}")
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