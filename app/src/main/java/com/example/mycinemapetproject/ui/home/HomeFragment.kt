package com.example.mycinemapetproject.ui.home

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.Category
import com.example.mycinemapetproject.data.models.FixedCategoryType
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.databinding.FragmentHomeBinding
import com.example.mycinemapetproject.ui.common.ErrorBottomSheet
import com.example.mycinemapetproject.ui.home.adapters.CategoriesAdapter
import com.example.mycinemapetproject.utils.CategoryTitleFormatter
import com.example.mycinemapetproject.utils.applyBottomNavInsets
import com.example.mycinemapetproject.utils.openDetails
import com.example.mycinemapetproject.utils.openMoviesList
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private val viewModel: HomeViewModel by viewModels()
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var titleFormatter: CategoryTitleFormatter

    private val categoriesAdapter by lazy {
        CategoriesAdapter(
            titleFormatter = titleFormatter,
            onMovieClick = { movie -> navigateToMovieDetails(movie) },
            onSeeAllClick = { category -> navigateToCategory(category) }
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        applyBottomNavInsets(binding.recyclerCategories, fraction = 0.7f)
        observeViewModel()
    }

    private fun setupRecyclerView() {
        binding.recyclerCategories.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = categoriesAdapter
            setHasFixedSize(true)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is HomeUiState.Loading -> showLoading()
                        is HomeUiState.Success -> {
                            hideLoading()
                            categoriesAdapter.submitList(state.categories)
                        }
                        is HomeUiState.Error -> {
                            hideLoading()
                            showError(state.message)
                        }
                    }
                }
            }
        }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.recyclerCategories.visibility = View.GONE
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
        binding.recyclerCategories.visibility = View.VISIBLE
    }

    private fun showError(message: String?) {
        Log.e("HomeFragment", "Error: $message")
        if (isAdded) ErrorBottomSheet.show(parentFragmentManager)
    }

    private fun navigateToMovieDetails(movie: MovieItem) {
        openDetails(movie)
    }

    private fun navigateToCategory(category: Category) {
        val title = titleFormatter.format(category)
        when (category) {
            is Category.Fixed -> openMoviesList(
                categoryType = category.type.name,
                title = getCategoryTitleForNav(category)
            )
            is Category.Dynamic -> openMoviesList(
                categoryType = "DYNAMIC",
                title = title,
                genreId = category.genreId,
                countryId = category.countryId
            )
        }
    }

    private fun getCategoryTitleForNav(category: Category.Fixed): String {
        return when (category.type) {
            FixedCategoryType.PREMIERES -> getString(R.string.premieres_title_homepage)
            FixedCategoryType.TOP_250 -> getString(R.string.top_250_title_homepage)
            FixedCategoryType.POPULAR_SERIES -> getString(R.string.popular_series_title_homepage)
            FixedCategoryType.POPULAR_FILMS -> getString(R.string.popular_films_title_homepage)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}