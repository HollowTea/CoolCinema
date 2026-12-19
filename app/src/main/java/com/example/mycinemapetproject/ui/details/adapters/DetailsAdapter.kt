package com.example.mycinemapetproject.ui.details.adapters

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.FilmDetails
import com.example.mycinemapetproject.data.models.ImageItem
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.data.models.StaffMember
import com.example.mycinemapetproject.databinding.ItemDetailsDescriptionBinding
import com.example.mycinemapetproject.databinding.ItemDetailsGalleryRowBinding
import com.example.mycinemapetproject.databinding.ItemDetailsHeaderBinding
import com.example.mycinemapetproject.databinding.ItemDetailsSeasonsRowBinding
import com.example.mycinemapetproject.databinding.ItemSectionTitleBinding
import com.example.mycinemapetproject.databinding.ItemDetailsSimilarRowBinding
import com.example.mycinemapetproject.databinding.ItemDetailsStaffRowBinding
import com.example.mycinemapetproject.ui.common.adapters.MoviesAdapter
import com.example.mycinemapetproject.ui.details.DetailsItem
import java.util.Locale

class DetailsAdapter(
    private val onFavoriteClick: () -> Unit,
    private val onWatchLaterClick: () -> Unit,
    private val onWatchedClick: () -> Unit,
    private val onSeasonsClick: () -> Unit = {},
    private val onShareClick: () -> Unit,
    private val onCollectionsClick: () -> Unit,
    private val onDescriptionToggle: (expanded: Boolean) -> Unit,
    private val onStaffClick: (StaffMember) -> Unit,
    private val onSeeAllStaff: (sectionKey: DetailsItem.SectionKey) -> Unit,
    private val onImageClick: (ImageItem) -> Unit,
    private val onSeeAllImages: () -> Unit,
    private val onMovieClick: (MovieItem) -> Unit
) : ListAdapter<DetailsItem, RecyclerView.ViewHolder>(DiffCallback) {

    override fun getItemViewType(position: Int): Int {
        return when (val item = getItem(position)) {
            is DetailsItem.Header -> TYPE_HEADER
            is DetailsItem.Description -> TYPE_DESCRIPTION
            is DetailsItem.SectionTitle -> TYPE_SECTION_TITLE
            is DetailsItem.StaffRow -> if (item.showProfession) TYPE_CREW_ROW else TYPE_ACTORS_ROW
            is DetailsItem.GalleryRow -> TYPE_GALLERY_ROW
            is DetailsItem.SimilarRow -> TYPE_SIMILAR_ROW
            is DetailsItem.SeasonsRow -> TYPE_SEASONS
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> {
                val binding = ItemDetailsHeaderBinding.inflate(inflater, parent, false)
                HeaderViewHolder(binding)
            }

            TYPE_DESCRIPTION -> {
                val binding = ItemDetailsDescriptionBinding.inflate(inflater, parent, false)
                DescriptionViewHolder(binding)
            }

            TYPE_SECTION_TITLE -> {
                val binding = ItemSectionTitleBinding.inflate(inflater, parent, false)
                SectionTitleViewHolder(binding)
            }

            TYPE_ACTORS_ROW -> {
                val binding = ItemDetailsStaffRowBinding.inflate(inflater, parent, false)
                StaffRowViewHolder(
                    binding = binding,
                    showProfession = false,
                    spanCount = 4
                )
            }

            TYPE_CREW_ROW -> {
                val binding = ItemDetailsStaffRowBinding.inflate(inflater, parent, false)
                StaffRowViewHolder(
                    binding = binding,
                    showProfession = true,
                    spanCount = 2
                )
            }

            TYPE_GALLERY_ROW -> {
                val binding = ItemDetailsGalleryRowBinding.inflate(inflater, parent, false)
                GalleryRowViewHolder(binding)
            }

            TYPE_SIMILAR_ROW -> {
                val binding = ItemDetailsSimilarRowBinding.inflate(inflater, parent, false)
                SimilarRowViewHolder(binding)
            }

            TYPE_SEASONS -> {
                val binding = ItemDetailsSeasonsRowBinding.inflate(inflater, parent, false)
                SeasonsRowViewHolder(binding)
            }

            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is DetailsItem.Header -> (holder as HeaderViewHolder).bind(item)
            is DetailsItem.Description -> (holder as DescriptionViewHolder).bind(item)
            is DetailsItem.SectionTitle -> (holder as SectionTitleViewHolder).bind(item)
            is DetailsItem.StaffRow -> (holder as StaffRowViewHolder).bind(item)
            is DetailsItem.GalleryRow -> (holder as GalleryRowViewHolder).bind(item)
            is DetailsItem.SimilarRow -> (holder as SimilarRowViewHolder).bind(item)
            is DetailsItem.SeasonsRow -> (holder as SeasonsRowViewHolder).bind(item)
        }
    }

    inner class HeaderViewHolder(
        private val binding: ItemDetailsHeaderBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private var lastFilm: FilmDetails? = null

        init {
            binding.actionFavorite.setOnClickListener { onFavoriteClick() }
            binding.actionWatchLater.setOnClickListener { onWatchLaterClick() }
            binding.actionWatched.setOnClickListener { onWatchedClick() }
            binding.actionShare.setOnClickListener { onShareClick() }
            binding.actionCollections.setOnClickListener { onCollectionsClick() }
        }

        fun bind(item: DetailsItem.Header) {
            if (lastFilm != item.film) {
                lastFilm = item.film
                bindFilm(item.film)
            }
            bindActions(item.actionPanel)
        }

        private fun bindFilm(film: FilmDetails) {
            val context = binding.root.context

            Glide.with(context)
                .load(film.posterUrl)
                .placeholder(R.drawable.ic_poster_placeholder)
                .error(R.drawable.ic_poster_placeholder)
                .dontAnimate()
                .into(binding.posterOrLogo)

            if (!film.logoUrl.isNullOrBlank()) {
                binding.logoImage.isVisible = true
                Glide.with(context).load(film.logoUrl).into(binding.logoImage)
            } else {
                binding.logoImage.isVisible = false
            }

            binding.titleMain.text = film.nameRu?.takeIf { it.isNotBlank() }
                ?: film.nameOriginal?.takeIf { it.isNotBlank() }
                        ?: film.nameEn?.takeIf { it.isNotBlank() }
                        ?: ""

            val rating = film.ratingKinopoisk
            if (rating != null && rating > 0.0) {
                binding.rating.isVisible = true
                binding.rating.text = String.format(Locale.US, "%.1f", rating)
            } else {
                binding.rating.isVisible = false
            }

            val partsYearGenres = mutableListOf<String>()
            buildYearsText(film)?.let { partsYearGenres.add(it) }
            film.genres
                .map { it.genre }
                .filter { it.isNotBlank() }
                .take(2)
                .forEach { partsYearGenres.add(it) }
            binding.yearGenres.text = partsYearGenres.joinToString(", ")

            val partsCountry = mutableListOf<String>()
            film.countries
                .firstOrNull { it.country.isNotBlank() }
                ?.country
                ?.let { partsCountry.add(it) }

            film.filmLength?.let { partsCountry.add(formatDuration(it)) }
            formatAgeRating(film.ratingAgeLimits)?.let { partsCountry.add(it) }
            binding.countryDurationAge.text = partsCountry.joinToString(", ")
            binding.countryDurationAge.isVisible = partsCountry.isNotEmpty()
        }

        private fun bindActions(panel: DetailsItem.ActionPanel) {
            val context = binding.root.context
            val active = ContextCompat.getColor(context, R.color.main_blue)
            val inactive = ContextCompat.getColor(context, R.color.gray_for_poster_items)

            // Favorite — перекраска
            binding.iconFavorite.imageTintList = ColorStateList.valueOf(
                if (panel.isFavorite) active else inactive
            )

            // WatchLater — перекраска
            binding.iconWatchLater.imageTintList = ColorStateList.valueOf(
                if (panel.isWatchLater) active else inactive
            )

            // Watched — подмена drawable
            binding.iconWatched.setImageResource(
                if (panel.isWatched) R.drawable.ic_watched
                else R.drawable.ic_unwatched
            )
        }

        private fun buildYearsText(film: FilmDetails): String? = when {
            film.startYear != null && film.endYear != null -> "${film.startYear}–${film.endYear}"
            film.startYear != null -> "${film.startYear}–..."
            film.year != null -> film.year.toString()
            else -> null
        }

        private fun formatDuration(minutes: Int): String {
            val h = minutes / 60
            val m = minutes % 60
            return when {
                h > 0 && m > 0 -> "$h ч $m мин"
                h > 0 -> "$h ч"
                else -> "$m мин"
            }
        }

        private fun formatAgeRating(raw: String?): String? {
            if (raw.isNullOrBlank()) return null
            return raw.removePrefix("age").let { "$it+" }
        }
    }

    inner class DescriptionViewHolder(
        private val binding: ItemDetailsDescriptionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private var currentFullText: String = ""
        private var needsTruncation: Boolean = false
        private var isExpanded: Boolean = false

        init {
            binding.root.setOnClickListener {
                if (!needsTruncation) return@setOnClickListener
                isExpanded = !isExpanded
                renderFullText()
                onDescriptionToggle(isExpanded)
            }
        }

        fun bind(item: DetailsItem.Description) {
            binding.textShort.isVisible = !item.shortText.isNullOrBlank()
            binding.textShort.text = item.shortText ?: ""

            currentFullText = item.fullText ?: ""
            needsTruncation = currentFullText.length > 250
            isExpanded = false

            binding.textFull.isVisible = currentFullText.isNotBlank()
            binding.root.isClickable = needsTruncation
            binding.root.isFocusable = needsTruncation

            renderFullText()
        }

        private fun renderFullText() {
            binding.textFull.text = if (needsTruncation && !isExpanded) {
                currentFullText.take(250) + "…"
            } else {
                currentFullText
            }
        }

    }

    inner class SectionTitleViewHolder(
        private val binding: ItemSectionTitleBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.counterContainer.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos == RecyclerView.NO_POSITION) return@setOnClickListener
                val item = getItem(pos) as? DetailsItem.SectionTitle ?: return@setOnClickListener
                when (item.sectionKey) {
                    DetailsItem.SectionKey.ACTORS,
                    DetailsItem.SectionKey.CREW -> onSeeAllStaff(item.sectionKey)

                    DetailsItem.SectionKey.GALLERY -> onSeeAllImages()

                    else -> Unit
                }
            }
        }

        fun bind(item: DetailsItem.SectionTitle) {
            binding.title.text = item.title

            val showTotal = item.total != null && item.total > 0
            binding.counterContainer.isVisible = showTotal
            binding.counterContainer.isClickable = showTotal
            binding.counterContainer.isFocusable = showTotal
            binding.totalText.text = if (showTotal) "${item.total}" else ""
        }
    }

    inner class StaffRowViewHolder(
        private val binding: ItemDetailsStaffRowBinding,
        showProfession: Boolean,
        spanCount: Int
    ) : RecyclerView.ViewHolder(binding.root) {

        private val staffAdapter = StaffAdapter(showProfession = showProfession) { member ->
            onStaffClick(member)
        }

        init {
            binding.staffRecycler.apply {
                layoutManager = GridLayoutManager(
                    binding.root.context,
                    spanCount,
                    GridLayoutManager.HORIZONTAL,
                    false
                )
                isNestedScrollingEnabled = false
                setHasFixedSize(true)
                adapter = staffAdapter
            }
        }

        fun bind(item: DetailsItem.StaffRow) {
            staffAdapter.submitList(item.staff)
        }
    }

    inner class GalleryRowViewHolder(
        private val binding: ItemDetailsGalleryRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val galleryAdapter = GalleryAdapter { image -> onImageClick(image) }

        init {
            binding.galleryRecycler.apply {
                layoutManager = LinearLayoutManager(
                    binding.root.context,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )
                isNestedScrollingEnabled = false
                setHasFixedSize(true)
                adapter = galleryAdapter
            }
        }

        fun bind(item: DetailsItem.GalleryRow) {
            galleryAdapter.submitList(item.images)
        }
    }

    inner class SimilarRowViewHolder(
        private val binding: ItemDetailsSimilarRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val moviesAdapter = MoviesAdapter(
            showRating = false,
            onMovieClick = { movie -> onMovieClick(movie) },
            onSeeAllClick = null
        )

        init {
            binding.similarRecycler.apply {
                layoutManager = LinearLayoutManager(
                    binding.root.context,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )
                isNestedScrollingEnabled = false
                setHasFixedSize(true)
                adapter = moviesAdapter
            }
        }

        fun bind(item: DetailsItem.SimilarRow) {
            moviesAdapter.submitList(item.movies, hasMore = false)
        }
    }

    inner class SeasonsRowViewHolder(
        private val binding: ItemDetailsSeasonsRowBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener { onSeasonsClick() }
        }

        fun bind(item: DetailsItem.SeasonsRow) {
            val context = binding.root.context
            val seasonsText = context.resources.getQuantityString(
                R.plurals.seasons_count, item.seasonsCount, item.seasonsCount
            )
            val episodesText = context.resources.getQuantityString(
                R.plurals.episodes_count, item.episodesCount, item.episodesCount
            )
            binding.seasonsInfo.text = "$seasonsText, $episodesText"
        }
    }

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_DESCRIPTION = 1
        private const val TYPE_SECTION_TITLE = 2
        private const val TYPE_ACTORS_ROW = 3
        private const val TYPE_CREW_ROW = 4
        private const val TYPE_GALLERY_ROW = 5
        private const val TYPE_SIMILAR_ROW = 6
        private const val TYPE_SEASONS = 7
    }
}

private object DiffCallback : DiffUtil.ItemCallback<DetailsItem>() {
    override fun areItemsTheSame(oldItem: DetailsItem, newItem: DetailsItem): Boolean {
        return when (oldItem) {
            is DetailsItem.Header if newItem is DetailsItem.Header ->
                oldItem.film.kinopoiskId == newItem.film.kinopoiskId

            is DetailsItem.Description if newItem is DetailsItem.Description -> true
            is DetailsItem.SectionTitle if newItem is DetailsItem.SectionTitle ->
                oldItem.sectionKey == newItem.sectionKey

            is DetailsItem.StaffRow if newItem is DetailsItem.StaffRow ->
                oldItem.showProfession == newItem.showProfession

            is DetailsItem.GalleryRow if newItem is DetailsItem.GalleryRow -> true
            is DetailsItem.SimilarRow if newItem is DetailsItem.SimilarRow -> true
            is DetailsItem.SeasonsRow if newItem is DetailsItem.SeasonsRow ->
                oldItem.seasonsCount == newItem.seasonsCount &&
                        oldItem.episodesCount == newItem.episodesCount

            else -> false
        }
    }

    override fun areContentsTheSame(oldItem: DetailsItem, newItem: DetailsItem): Boolean {
        return oldItem == newItem
    }
}