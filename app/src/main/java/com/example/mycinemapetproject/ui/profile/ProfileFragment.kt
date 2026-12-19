package com.example.mycinemapetproject.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.FragmentProfileBinding
import com.example.mycinemapetproject.ui.common.ErrorBottomSheet
import com.example.mycinemapetproject.ui.common.adapters.MoviesAdapter
import com.example.mycinemapetproject.ui.details.CreateCollectionDialog
import com.example.mycinemapetproject.utils.applyBottomNavInsets
import com.example.mycinemapetproject.utils.openDetails
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()

    private val watchedAdapter = MoviesAdapter(
        layoutRes = R.layout.item_movie,
        endButtonTextRes = R.string.end_button_clear_watched,
        endButtonIconRes = R.drawable.ic_clear_history,
        onMovieClick = { movie -> openDetails(movie) },
        onSeeAllClick = { viewModel.clearWatched() }
    )

    private val historyAdapter = MoviesAdapter(
        layoutRes = R.layout.item_movie,
        endButtonTextRes = R.string.end_button_clear_history,
        endButtonIconRes = R.drawable.ic_clear_history,
        onMovieClick = { movie -> openDetails(movie) },
        onSeeAllClick = { viewModel.clearHistory() }
    )

    private lateinit var collectionsAdapter: ProfileCollectionsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupHeaders()
        setupRecyclerViews()
        setupClicks()
        observeViewModel()
        applyBottomNavInsets(binding.root, fraction = 0.7f)
    }

    private fun setupHeaders() {
        binding.headerWatched.title.text = getString(R.string.profile_watched_title)
        binding.headerWatched.counterContainer.setOnClickListener {
            openWatchedFullList()
        }

        binding.headerHistory.title.text = getString(R.string.profile_history_title)
        binding.headerHistory.counterContainer.setOnClickListener {
            openHistoryFullList()
        }
    }

    private fun openWatchedFullList() {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching { viewModel.collections.first() }
                .onSuccess { collections ->
                    val watchedCollection = collections.firstOrNull { it.type == "WATCHED" }
                    if (watchedCollection != null) {
                        val args = Bundle().apply {
                            putLong("collectionId", watchedCollection.id)
                            putString("collectionName", getString(R.string.profile_watched_title))
                            putBoolean("isHistory", false)
                            putBoolean("hideWatchedOverlay", true)
                        }
                        findNavController().navigate(
                            R.id.action_profileFragment_to_collectionMoviesFragment,
                            args
                        )
                    }
                }
                .onFailure {
                    if (isAdded) ErrorBottomSheet.show(parentFragmentManager)
                }
        }
    }

    private fun openHistoryFullList() {
        val args = Bundle().apply {
            putLong("collectionId", 0L)
            putString("collectionName", getString(R.string.profile_history_title))
            putBoolean("isHistory", true)
        }
        findNavController().navigate(
            R.id.action_profileFragment_to_collectionMoviesFragment,
            args
        )
    }

    private fun setupRecyclerViews() {
        binding.recyclerWatched.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = watchedAdapter
        }

        binding.recyclerHistory.apply {
            layoutManager = LinearLayoutManager(
                requireContext(),
                LinearLayoutManager.HORIZONTAL,
                false
            )
            adapter = historyAdapter
        }

        collectionsAdapter = ProfileCollectionsAdapter(
            onClick = { item ->
                val collection = item.collection
                val args = Bundle().apply {
                    putLong("collectionId", collection.id)
                    putString("collectionName", collection.name)
                    putBoolean("isHistory", false)
                }
                findNavController().navigate(
                    R.id.action_profileFragment_to_collectionMoviesFragment,
                    args
                )
            },
            onDeleteClick = { item ->
                viewModel.deleteCollection(item.collection.id)
            }
        )
        binding.recyclerCollections.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = collectionsAdapter
        }
    }

    private fun setupClicks() {
        binding.btnCreateCollectionMain.setOnClickListener {
            showCreateCollectionDialog()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.watchedMovies.collect { movies ->
                        val displayed = movies.take(SECTION_MAX_ITEMS)
                        watchedAdapter.submitList(displayed, hasMore = movies.isNotEmpty())

                        val hasData = movies.isNotEmpty()
                        binding.headerWatched.counterContainer.isVisible = hasData
                        binding.headerWatched.totalText.text = movies.size.toString()
                        binding.recyclerWatched.isVisible = hasData
                    }
                }

                launch {
                    viewModel.history.collect { movies ->
                        val displayed = movies.take(SECTION_MAX_ITEMS)
                        historyAdapter.submitList(displayed, hasMore = movies.isNotEmpty())

                        val hasData = movies.isNotEmpty()
                        binding.headerHistory.counterContainer.isVisible = hasData
                        binding.headerHistory.totalText.text = movies.size.toString()
                        binding.recyclerHistory.isVisible = hasData
                    }
                }

                launch {
                    viewModel.collectionsWithCounts.collect { collections ->
                        val visible = collections.filter { it.collection.type != "WATCHED" }
                        collectionsAdapter.submitList(visible)
                    }
                }

                launch {
                    viewModel.events.collect { event ->
                        when (event) {
                            ProfileEvent.ShowError -> {
                                if (isAdded) ErrorBottomSheet.show(parentFragmentManager)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun showCreateCollectionDialog() {
        CreateCollectionDialog { name ->
            viewModel.createCollection(name)
        }.show(childFragmentManager, "CreateCollection")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val SECTION_MAX_ITEMS = 15
    }
}