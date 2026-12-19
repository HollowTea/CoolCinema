package com.example.mycinemapetproject.ui.gallery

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
import com.example.mycinemapetproject.databinding.FragmentGalleryBinding
import com.example.mycinemapetproject.ui.common.ErrorBottomSheet
import com.example.mycinemapetproject.ui.common.GridSpacingItemDecoration
import com.example.mycinemapetproject.utils.ChipUtils
import com.example.mycinemapetproject.utils.applyBottomNavInsets
import com.example.mycinemapetproject.utils.openImageViewer
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class GalleryFragment : Fragment() {

    private var _binding: FragmentGalleryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: GalleryViewModel by viewModels()

    private val gridAdapter = ImageGridAdapter { urls, startIndex ->
        openImageViewer(urls, startIndex)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGalleryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupToolbar()
        setupGrid()
        observeViewModel()
        applyBottomNavInsets(binding.recyclerImages, fraction = 0.7f)
    }

    private fun setupToolbar() {
        binding.backButton.setOnClickListener { findNavController().navigateUp() }
    }

    private fun setupGrid() {
        val layoutManager = GridLayoutManager(requireContext(), 2).apply {
            spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
                override fun getSpanSize(position: Int): Int {
                    return if (position % 3 == 0) 2 else 1
                }
            }
        }

        val spacingPx = resources.getDimensionPixelSize(R.dimen.spacing_grid_images)

        binding.recyclerImages.apply {
            this.layoutManager = layoutManager
            adapter = gridAdapter
            setHasFixedSize(true)

            if (itemDecorationCount == 0) {
                addItemDecoration(GridSpacingItemDecoration(spacingPx))
            }

            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(rv, dx, dy)
                    val lastVisible = layoutManager.findLastVisibleItemPosition()
                    if (gridAdapter.itemCount > 0 && lastVisible >= gridAdapter.itemCount - 4) {
                        viewModel.onAction(GalleryAction.LoadMore)
                    }
                }
            })
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { render(it) }
            }
        }
    }

    private fun render(state: GalleryUiState) {
        if (state.errorMessage != null) {
            Log.e("Gallery", "Error: ${state.errorMessage}")
        }

        binding.progressBar.isVisible = state.isLoading

        val hasGroups = state.groups.isNotEmpty()
        val showEmpty = state.isEmpty && !state.isLoading
        val showError = state.isError && !state.isLoading

        binding.chipScroll.isVisible = hasGroups
        binding.recyclerImages.isVisible = hasGroups
        binding.emptyText.isVisible = showEmpty
        binding.errorText.isVisible = false

        if (showError && isAdded) {
            ErrorBottomSheet.show(parentFragmentManager)
        }

        if (!hasGroups) return

        renderChips(state)
        submitImages(state)
    }

    private fun renderChips(state: GalleryUiState) {
        val items = state.groups.map { group ->
            ChipUtils.ChipItem(
                title = getString(group.type.titleRes),
                count = group.total,
                tag = "${group.type.name}:${group.total}"
            )
        }

        ChipUtils.renderChips(
            context = requireContext(),
            chipGroup = binding.chipGroup,
            items = items,
            selectedIndex = state.selectedIndex,
            onSelect = { index ->
                viewModel.onAction(GalleryAction.SelectType(index))
                binding.recyclerImages.scrollToPosition(0)
            }
        )
    }

    private fun submitImages(state: GalleryUiState) {
        val images = state.selectedImages.mapNotNull { img ->
            img.url?.let { fullUrl ->
                ImageGridAdapter.GalleryImage(
                    previewUrl = img.previewUrl ?: fullUrl,
                    fullUrl = fullUrl
                )
            }
        }
        gridAdapter.submitList(images)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}