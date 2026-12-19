package com.example.mycinemapetproject.ui.details
import android.content.Intent
import android.os.Bundle
import android.util.Log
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
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.toMovieItem
import com.example.mycinemapetproject.data.repository.ProfileRepository
import com.example.mycinemapetproject.databinding.FragmentDetailsBinding
import com.example.mycinemapetproject.ui.common.ErrorBottomSheet
import com.example.mycinemapetproject.ui.details.adapters.DetailsAdapter
import com.example.mycinemapetproject.utils.*
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class DetailsFragment : Fragment() {

    private var _binding: FragmentDetailsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailsViewModel by viewModels()

    @Inject
    lateinit var profileRepository: ProfileRepository

    private lateinit var detailsAdapter: DetailsAdapter

    private var favoriteId: Long = -1L
    private var watchLaterId: Long = -1L
    private var watchedId: Long = -1L
    private var iconStateJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupAdapter()
        setupRecyclerView()
        setupToolbar()
        applyBottomNavInsets(binding.recyclerDetails, fraction = 0.7f)
        observeCollections()
        observeViewModel()
    }

    private fun setupAdapter() {
        detailsAdapter = DetailsAdapter(
            onFavoriteClick = { toggleCollection(favoriteId) },
            onWatchLaterClick = { toggleCollection(watchLaterId) },
            onWatchedClick = { toggleCollection(watchedId) },
            onShareClick = { shareDetails() },
            onCollectionsClick = { openCollectionsBottomSheet() },
            onDescriptionToggle = { },
            onStaffClick = { member -> openStaff(member.staffId) },
            onSeeAllStaff = { key ->
                when (key) {
                    DetailsItem.SectionKey.ACTORS -> openAllActors()
                    DetailsItem.SectionKey.CREW -> openAllCrew()
                    else -> { }
                }
            },
            onImageClick = { image ->
                val state = viewModel.uiState.value
                val url = image.url ?: return@DetailsAdapter
                openImageViewerAt(state.images, url, GALLERY_LIMIT)
            },
            onSeeAllImages = { openAllGallery() },
            onSeasonsClick = {
                val film = viewModel.uiState.value.film ?: return@DetailsAdapter
                val title = film.nameRu.orNullIfBlank()
                    ?: film.nameOriginal.orNullIfBlank()
                    ?: film.nameEn.orNullIfBlank()
                    ?: ""
                openSeasons(film.kinopoiskId, title)
            },
            onMovieClick = { movie -> openDetails(movie) }
        )
    }

    private fun observeCollections() {
        viewLifecycleOwner.lifecycleScope.launch {
            profileRepository.allCollections.collect { collections ->
                favoriteId = collections.firstOrNull { it.type == "FAVORITES" }?.id ?: -1L
                watchLaterId = collections.firstOrNull { it.type == "WATCH_LATER" }?.id ?: -1L
                watchedId = collections.firstOrNull { it.type == "WATCHED" }?.id ?: -1L
                trySubscribeToIconStates()
            }
        }
    }

    private fun trySubscribeToIconStates() {
        val filmId = viewModel.uiState.value.film?.kinopoiskId ?: return
        if (favoriteId == -1L || watchLaterId == -1L || watchedId == -1L) return

        if (iconStateJob?.isActive == true) return

        iconStateJob = viewLifecycleOwner.lifecycleScope.launch {
            launch {
                profileRepository.isMovieInCollection(filmId, favoriteId)
                    .collect { isFav -> viewModel.updateActionPanel(isFavorite = isFav) }
            }
            launch {
                profileRepository.isMovieInCollection(filmId, watchLaterId)
                    .collect { isLater -> viewModel.updateActionPanel(isWatchLater = isLater) }
            }
            launch {
                profileRepository.isMovieInCollection(filmId, watchedId)
                    .collect { isWatched -> viewModel.updateActionPanel(isWatched = isWatched) }
            }
        }
    }

    private fun toggleCollection(collectionId: Long) {
        val film = viewModel.uiState.value.film ?: return
        if (collectionId == -1L) return
        val movieItem = film.toMovieItem()

        viewLifecycleOwner.lifecycleScope.launch {
            profileRepository.toggleMovieInCollection(movieItem, collectionId)
        }
    }

    private fun openCollectionsBottomSheet() {
        val film = viewModel.uiState.value.film ?: return
        CollectionsBottomSheet.newInstance(film.toMovieItem())
            .show(childFragmentManager, CollectionsBottomSheet.TAG)
    }

    private fun setupRecyclerView() {
        binding.recyclerDetails.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = detailsAdapter
            setHasFixedSize(false)
            (itemAnimator as? DefaultItemAnimator)?.supportsChangeAnimations = false
        }
    }

    private fun setupToolbar() {
        binding.backButton.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.progressBar.isVisible = state.isLoading
                    detailsAdapter.submitList(buildItems(state))

                    if (state.film != null) {
                        trySubscribeToIconStates()
                    }

                    if (state.isError) {
                        Log.e("DetailsFragment", "Error: ${state.errorMessage}")
                        if (isAdded) ErrorBottomSheet.show(parentFragmentManager)
                    }
                }
            }
        }
    }

    private fun buildItems(state: DetailsUiState): List<DetailsItem> {
        val items = mutableListOf<DetailsItem>()

        state.film?.let { film ->
            items.add(
                DetailsItem.Header(
                    film = film,
                    actionPanel = DetailsItem.ActionPanel(
                        isFavorite = state.isFavorite,
                        isWatchLater = state.isWatchLater,
                        isWatched = state.isWatched
                    )
                )
            )

            val short = film.shortDescription?.takeIf { it.isNotBlank() }
            val full = film.description?.takeIf { it.isNotBlank() }
            if (short != null || full != null) {
                items.add(DetailsItem.Description(short, full))
            }

            val seasons = state.seasonsCount
            val episodes = state.episodesCount
            if (seasons != null && seasons > 0) {
                items.add(
                    DetailsItem.SeasonsRow(
                        seasonsCount = seasons,
                        episodesCount = episodes ?: 0
                    )
                )
            }

            if (state.actors.isNotEmpty()) {
                val titleRes = if (isSeries(film)) R.string.section_actors_series else R.string.section_actors
                items.add(
                    DetailsItem.SectionTitle(
                        title = getString(titleRes),
                        total = state.actorsTotal.takeIf { it > ACTORS_GRID_LIMIT },
                        sectionKey = DetailsItem.SectionKey.ACTORS
                    )
                )
                items.add(
                    DetailsItem.StaffRow(
                        staff = state.actors.take(ACTORS_GRID_LIMIT),
                        showProfession = false
                    )
                )
            }

            if (state.crew.isNotEmpty()) {
                val titleRes = if (isSeries(film)) R.string.section_crew_series else R.string.section_crew
                items.add(
                    DetailsItem.SectionTitle(
                        title = getString(titleRes),
                        total = state.crewTotal.takeIf { it > CREW_GRID_LIMIT },
                        sectionKey = DetailsItem.SectionKey.CREW
                    )
                )
                items.add(
                    DetailsItem.StaffRow(
                        staff = state.crew.take(CREW_GRID_LIMIT),
                        showProfession = true
                    )
                )
            }

            if (state.images.isNotEmpty()) {
                items.add(
                    DetailsItem.SectionTitle(
                        title = getString(R.string.section_gallery),
                        total = state.imagesTotal.takeIf { it > GALLERY_LIMIT },
                        sectionKey = DetailsItem.SectionKey.GALLERY
                    )
                )
                items.add(
                    DetailsItem.GalleryRow(images = state.images.take(GALLERY_LIMIT))
                )
            }

            if (state.similar.isNotEmpty()) {
                items.add(
                    DetailsItem.SectionTitle(
                        title = getString(R.string.section_similar),
                        total = null,
                        sectionKey = DetailsItem.SectionKey.SIMILAR
                    )
                )
                items.add(DetailsItem.SimilarRow(movies = state.similar))
            }
        }
        return items
    }

    private fun isSeries(film: com.example.mycinemapetproject.data.models.FilmDetails): Boolean {
        return film.type in setOf("TV_SERIES", "MINI_SERIES", "TV_SHOW")
    }

    private fun shareDetails() {
        val url = viewModel.getShareUrl() ?: return
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, url)
        }
        startActivity(Intent.createChooser(intent, null))
    }

    private fun openAllGallery() {
        val film = viewModel.uiState.value.film ?: return
        openGallery(film.kinopoiskId)
    }

    private fun openAllActors() {
        val film = viewModel.uiState.value.film ?: return
        val title = film.nameRu.orNullIfBlank() ?: film.nameOriginal.orNullIfBlank() ?: film.nameEn.orNullIfBlank() ?: ""
        val isSeries = isSeries(film)
        openStaffList(film.kinopoiskId, title, type = "ACTORS", isSeries = isSeries)
    }

    private fun openAllCrew() {
        val film = viewModel.uiState.value.film ?: return
        val title = film.nameRu.orNullIfBlank() ?: film.nameOriginal.orNullIfBlank() ?: film.nameEn.orNullIfBlank() ?: ""
        val isSeries = isSeries(film)
        openStaffList(film.kinopoiskId, title, type = "CREW", isSeries = isSeries)
    }

    private fun openStaff(staffId: Int) {
        openStaffDetails(staffId)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        iconStateJob?.cancel()
        _binding = null
    }

    companion object {
        private const val ACTORS_GRID_LIMIT = 20
        private const val CREW_GRID_LIMIT = 6
        private const val GALLERY_LIMIT = 20
    }
}