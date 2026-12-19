package com.example.mycinemapetproject.ui.common.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.databinding.ItemListEndButtonBinding
import com.example.mycinemapetproject.databinding.ItemMovieBinding
import com.example.mycinemapetproject.databinding.ItemMovieFilmographyBinding
import com.example.mycinemapetproject.databinding.ItemMovieGridBinding
import com.example.mycinemapetproject.databinding.ItemMovieSearchBinding
import com.example.mycinemapetproject.ui.common.bindMovie
import java.util.Locale

class MoviesAdapter(
    private val layoutRes: Int = R.layout.item_movie,
    private val showRating: Boolean = true,
    @StringRes private val endButtonTextRes: Int = R.string.end_button_all_homepage,
    @DrawableRes private val endButtonIconRes: Int = R.drawable.ic_see_all,
    private val onMovieClick: (MovieItem) -> Unit,
    private val onSeeAllClick: (() -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var movies: List<MovieItem> = emptyList()
    private var hasMore: Boolean = false
    private var isLoadingMore: Boolean = false

    fun submitList(newList: List<MovieItem>, hasMore: Boolean) {
        val oldMovies = this.movies
        val oldHasMore = this.hasMore
        if (oldMovies == newList && oldHasMore == hasMore) return

        val oldHasSeeAll = oldHasMore && onSeeAllClick != null
        val newHasSeeAll = hasMore && onSeeAllClick != null

        val diffResult = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = oldMovies.size
            override fun getNewListSize() = newList.size
            override fun areItemsTheSame(oldPos: Int, newPos: Int) =
                oldMovies[oldPos].kinopoiskId == newList[newPos].kinopoiskId
            override fun areContentsTheSame(oldPos: Int, newPos: Int) =
                oldMovies[oldPos] == newList[newPos]
        })

        this.movies = newList
        this.hasMore = hasMore
        diffResult.dispatchUpdatesTo(this)

        when {
            oldHasSeeAll && !newHasSeeAll -> {
                val removePos = if (newList.isEmpty()) 0 else newList.size
                notifyItemRemoved(removePos)
            }
            !oldHasSeeAll && newHasSeeAll && newList.isNotEmpty() -> {
                notifyItemInserted(newList.size)
            }
        }
    }

    fun setLoadingMore(loading: Boolean) {
        if (isLoadingMore == loading) return
        if (loading) {
            val insertPosition = itemCount
            isLoadingMore = true
            notifyItemInserted(insertPosition)
        } else {
            isLoadingMore = false
            val removePosition = itemCount
            notifyItemRemoved(removePosition)
        }
    }

    override fun getItemCount(): Int {
        if (movies.isEmpty()) return 0
        var count = movies.size
        if (hasMore && onSeeAllClick != null) count += 1
        if (isLoadingMore) count += 1
        return count
    }

    override fun getItemViewType(position: Int): Int {
        if (position < movies.size) return VIEW_TYPE_MOVIE
        if (hasMore && onSeeAllClick != null && position == movies.size) {
            return VIEW_TYPE_SEE_ALL
        }
        return VIEW_TYPE_LOADING
    }

    fun isFullWidth(position: Int): Boolean {
        val type = getItemViewType(position)
        return type == VIEW_TYPE_LOADING || type == VIEW_TYPE_SEE_ALL
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            VIEW_TYPE_MOVIE -> when (layoutRes) {
                R.layout.item_movie_grid -> {
                    val binding = ItemMovieGridBinding.inflate(inflater, parent, false)
                    MovieViewHolderGrid(binding)
                }

                R.layout.item_movie_filmography -> {
                    val binding = ItemMovieFilmographyBinding.inflate(inflater, parent, false)
                    MovieViewHolderFilmography(binding)
                }

                R.layout.item_movie_search -> {
                    val binding = ItemMovieSearchBinding.inflate(inflater, parent, false)
                    MovieViewHolderSearch(binding)
                }

                else -> {
                    val binding = ItemMovieBinding.inflate(inflater, parent, false)
                    MovieViewHolderHorizontal(binding)
                }
            }

            VIEW_TYPE_SEE_ALL -> {
                val binding = ItemListEndButtonBinding.inflate(inflater, parent, false)
                SeeAllViewHolder(binding)
            }

            VIEW_TYPE_LOADING -> {
                val view = inflater.inflate(R.layout.item_loading, parent, false)
                LoadingViewHolder(view)
            }

            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is MovieViewHolderHorizontal -> {
                if (position < movies.size) holder.bind(movies[position])
            }

            is MovieViewHolderGrid -> {
                if (position < movies.size) holder.bind(movies[position])
            }

            is MovieViewHolderFilmography -> {
                if (position < movies.size) holder.bind(movies[position])
            }

            is MovieViewHolderSearch -> {
                if (position < movies.size) holder.bind(movies[position])
            }

            is SeeAllViewHolder -> onSeeAllClick?.let { holder.bind(it) }
            is LoadingViewHolder -> { /* ничего - просто спиннер */ }
        }
    }

    inner class MovieViewHolderHorizontal(
        private val binding: ItemMovieBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION && position < movies.size) {
                    onMovieClick(movies[position])
                }
            }
        }

        fun bind(movie: MovieItem) {
            bindMovieContent(
                context = binding.root.context,
                name = binding.movieName,
                genre = binding.movieGenre,
                rating = binding.movieRating,
                poster = binding.moviePoster,
                movie = movie
            )
            binding.watchedOverlay.isVisible = movie.isWatched
        }
    }

    inner class MovieViewHolderSearch(
        private val binding: ItemMovieSearchBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION && pos < movies.size) {
                    onMovieClick(movies[pos])
                }
            }
        }

        fun bind(movie: MovieItem) {
            binding.bindMovie(movie)
        }
    }

    inner class MovieViewHolderGrid(
        private val binding: ItemMovieGridBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION && position < movies.size) {
                    onMovieClick(movies[position])
                }
            }
        }

        fun bind(movie: MovieItem) {
            bindMovieContent(
                context = binding.root.context,
                name = binding.movieName,
                genre = binding.movieGenre,
                rating = binding.movieRating,
                poster = binding.moviePoster,
                movie = movie
            )

            binding.watchedOverlay.isVisible = movie.isWatched
        }
    }

    inner class SeeAllViewHolder(
        private val binding: ItemListEndButtonBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(onClick: () -> Unit) {
            val context = binding.root.context
            binding.seeAllText.text = context.getString(endButtonTextRes)
            binding.icSeeAll.setImageResource(endButtonIconRes)
            binding.root.setOnClickListener { onClick() }
        }
    }

    inner class LoadingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    inner class MovieViewHolderFilmography(
        private val binding: ItemMovieFilmographyBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION && position < movies.size) {
                    onMovieClick(movies[position])
                }
            }
        }

        fun bind(movie: MovieItem) {
            val context = binding.root.context

            binding.movieName.text = movie.nameRu?.takeIf { it.isNotBlank() }
                ?: movie.nameOriginal?.takeIf { it.isNotBlank() }
                        ?: movie.nameEn?.takeIf { it.isNotBlank() }
                        ?: context.getString(R.string.movie_without_title_text)

            val r = movie.ratingKinopoisk
            if (showRating) {
                binding.movieRating.isVisible = true
                binding.movieRating.text = if (r != null && r > 0.0) {
                    String.format(Locale.US, "%.1f", r)
                } else {
                    context.getString(R.string.rating_not_available)
                }
            } else {
                binding.movieRating.isVisible = false
            }

            Glide.with(context)
                .load(movie.posterUrlPreview)
                .placeholder(R.drawable.ic_poster_placeholder)
                .error(R.drawable.ic_poster_placeholder)
                .fallback(R.drawable.ic_poster_placeholder)
                .into(binding.moviePoster)

            binding.watchedOverlay.isVisible = movie.isWatched
        }
    }

    private fun bindMovieContent(
        context: Context,
        name: TextView,
        genre: TextView,
        rating: TextView,
        poster: ImageView,
        movie: MovieItem
    ) {
        name.text = movie.nameRu?.takeIf { it.isNotBlank() }
            ?: movie.nameOriginal?.takeIf { it.isNotBlank() }
                    ?: movie.nameEn?.takeIf { it.isNotBlank() }
                    ?: context.getString(R.string.movie_without_title_text)

        genre.text = movie.genres.firstOrNull()?.genre ?: ""

        val r = movie.ratingKinopoisk
        if (showRating) {
            rating.isVisible = true
            rating.text = if (r != null && r > 0.0) {
                String.format(Locale.US, "%.1f", r)
            } else {
                context.getString(R.string.rating_not_available)
            }
        } else {
            rating.isVisible = false
        }

        Glide.with(context)
            .load(movie.posterUrlPreview)
            .placeholder(R.drawable.ic_poster_placeholder)
            .error(R.drawable.ic_poster_placeholder)
            .fallback(R.drawable.ic_poster_placeholder)
            .into(poster)
    }

    companion object {
        private const val VIEW_TYPE_MOVIE = 0
        private const val VIEW_TYPE_SEE_ALL = 1
        private const val VIEW_TYPE_LOADING = 2
    }
}