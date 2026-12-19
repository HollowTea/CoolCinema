package com.example.mycinemapetproject.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.FragmentMoviesListBinding
import com.example.mycinemapetproject.ui.common.adapters.MoviesAdapter
import com.example.mycinemapetproject.utils.applyBottomNavInsets
import com.example.mycinemapetproject.utils.openDetails
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CollectionMoviesFragment : Fragment() {

    private var _binding: FragmentMoviesListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CollectionMoviesViewModel by viewModels()

    private val adapter = MoviesAdapter(
        layoutRes = R.layout.item_movie_grid,
        onMovieClick = { movie -> openDetails(movie) },
        onSeeAllClick = null
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMoviesListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.backButton.setOnClickListener { findNavController().navigateUp() }
        binding.titleText.text = arguments?.getString("collectionName")
            ?: getString(R.string.category_movie_list_title)

        binding.progressBar.visibility = View.GONE

        binding.recyclerMovies.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerMovies.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.movies.collect { list ->
                    adapter.submitList(list, hasMore = false)
                }
            }
        }

        applyBottomNavInsets(binding.recyclerMovies, fraction = 0.7f)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}