package com.example.mycinemapetproject.ui.details

import android.app.Dialog
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.data.repository.ProfileRepository
import com.example.mycinemapetproject.databinding.BottomSheetCollectionsBinding
import com.example.mycinemapetproject.ui.common.bindMovie
import com.example.mycinemapetproject.ui.details.adapters.CollectionsAdapter
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CollectionsBottomSheet : BottomSheetDialogFragment() {

    private var _binding: BottomSheetCollectionsBinding? = null
    private val binding get() = _binding!!

    @Inject
    lateinit var profileRepository: ProfileRepository

    private lateinit var adapter: CollectionsAdapter
    private var movie: MovieItem? = null
    private val checkedIds: MutableSet<Long> = mutableSetOf()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return (super.onCreateDialog(savedInstanceState) as BottomSheetDialog).apply {
            window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING)

            setOnShowListener {
                val bottomSheet = findViewById<View>(
                    com.google.android.material.R.id.design_bottom_sheet
                )
                bottomSheet?.let {
                    it.setBackgroundResource(R.drawable.bg_bottom_sheet_rounded)
                    it.clipToOutline = true

                    val behavior = BottomSheetBehavior.from(it)
                    behavior.state = BottomSheetBehavior.STATE_EXPANDED
                    behavior.skipCollapsed = true
                    behavior.isFitToContents = true
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = BottomSheetCollectionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val movieItem = readMovieArg()
        if (movieItem == null) {
            dismiss()
            return
        }
        movie = movieItem

        binding.btnClose.setOnClickListener { dismiss() }

        binding.includeMovie.bindMovie(movieItem)

        binding.includeMovie.root.isClickable = false
        binding.includeMovie.root.isFocusable = false
        binding.includeMovie.root.background = null

        setupAdapter()
        observeCollections()
        setupCreateButton()
    }

    private fun readMovieArg(): MovieItem? {
        val args = arguments ?: return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            args.getParcelable(ARG_MOVIE, MovieItem::class.java)
        } else {
            @Suppress("DEPRECATION")
            args.getParcelable(ARG_MOVIE)
        }
    }

    private fun setupAdapter() {
        adapter = CollectionsAdapter(
            onCheckedChange = { collection, isChecked ->
                val m = movie ?: return@CollectionsAdapter
                viewLifecycleOwner.lifecycleScope.launch {
                    if (isChecked) {
                        profileRepository.addMovieToCollection(m, collection.id)
                        checkedIds.add(collection.id)
                    } else {
                        profileRepository.removeMovieFromCollection(m.kinopoiskId, collection.id)
                        checkedIds.remove(collection.id)
                    }
                }
            },
            onDeleteClick = { collection ->
                viewLifecycleOwner.lifecycleScope.launch {
                    profileRepository.deleteCollection(collection.id)
                }
            }
        )
        binding.recyclerCollections.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerCollections.adapter = adapter
    }

    private fun observeCollections() {
        viewLifecycleOwner.lifecycleScope.launch {
            profileRepository.allCollections.collect { collections ->
                val m = movie ?: return@collect

                val visibleCollections = collections.filter { it.type != "WATCHED" }

                checkedIds.clear()
                for (col in visibleCollections) {
                    if (profileRepository.isMovieInCollection(m.kinopoiskId, col.id).first()) {
                        checkedIds.add(col.id)
                    }
                }
                adapter.submitList(visibleCollections, checkedIds.toSet())
            }
        }
    }

    private fun setupCreateButton() {
        binding.btnCreateCollection.setOnClickListener {
            showCreateCollectionDialog()
        }
    }

    private fun showCreateCollectionDialog() {
        CreateCollectionDialog { name ->
            viewLifecycleOwner.lifecycleScope.launch {
                val newId = profileRepository.createCollection(name)
                movie?.let { profileRepository.addMovieToCollection(it, newId) }
            }
        }.show(childFragmentManager, "CreateCollection")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_MOVIE = "movie"
        const val TAG = "CollectionsBottomSheet"

        fun newInstance(movie: MovieItem): CollectionsBottomSheet {
            return CollectionsBottomSheet().apply {
                arguments = Bundle().apply { putParcelable(ARG_MOVIE, movie) }
            }
        }
    }
}