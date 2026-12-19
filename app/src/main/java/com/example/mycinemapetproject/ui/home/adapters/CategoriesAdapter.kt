package com.example.mycinemapetproject.ui.home.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mycinemapetproject.data.models.Category
import com.example.mycinemapetproject.data.models.MovieItem
import com.example.mycinemapetproject.databinding.ItemCategoryBinding
import com.example.mycinemapetproject.ui.common.adapters.MoviesAdapter
import com.example.mycinemapetproject.utils.CategoryTitleFormatter

class CategoriesAdapter(
    private val titleFormatter: CategoryTitleFormatter,
    private val onMovieClick: (MovieItem) -> Unit,
    private val onSeeAllClick: (Category) -> Unit
) : ListAdapter<Category, CategoriesAdapter.CategoryViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CategoryViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CategoryViewHolder(
        private val binding: ItemCategoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val moviesAdapter = MoviesAdapter(
            onMovieClick = { movie -> onMovieClick(movie) },
            onSeeAllClick = { handleSeeAllClick() }
        )

        init {
            binding.horizontalRecyclerview.apply {
                layoutManager = LinearLayoutManager(
                    binding.root.context,
                    LinearLayoutManager.HORIZONTAL,
                    false
                )
                adapter = moviesAdapter
            }

            binding.textButtonAll.setOnClickListener { handleSeeAllClick() }
        }

        fun bind(category: Category) {
            binding.title.text = getCategoryTitle(category, binding.root.context)
            binding.textButtonAll.isVisible = category.hasMore
            moviesAdapter.submitList(category.movies, category.hasMore)
        }

        private fun handleSeeAllClick() {
            val position = bindingAdapterPosition
            if (position != RecyclerView.NO_POSITION) {
                onSeeAllClick(getItem(position))
            }
        }
    }

    private fun getCategoryTitle(category: Category, context: Context): String {
        return when (category) {
            is Category.Fixed -> titleFormatter.formatFixedCategories(category.type)
            is Category.Dynamic -> titleFormatter.formatDynamicCategories(
                category.genre,
                category.country
            )
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Category>() {
        override fun areItemsTheSame(oldItem: Category, newItem: Category): Boolean {
            return when {
                oldItem is Category.Fixed && newItem is Category.Fixed ->
                    oldItem.type == newItem.type
                oldItem is Category.Dynamic && newItem is Category.Dynamic ->
                    oldItem.genreId == newItem.genreId &&
                            oldItem.countryId == newItem.countryId
                else -> false
            }
        }

        override fun areContentsTheSame(oldItem: Category, newItem: Category): Boolean =
            oldItem == newItem
    }
}