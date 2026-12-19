package com.example.mycinemapetproject.ui.gallery

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.ItemImageGridBinding

class ImageGridAdapter(
    private val onImageClick: (urls: List<String>, startIndex: Int) -> Unit
) : ListAdapter<ImageGridAdapter.GalleryImage, ImageGridAdapter.VH>(DiffCallback) {

    data class GalleryImage(
        val previewUrl: String,
        val fullUrl: String
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemImageGridBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(private val binding: ItemImageGridBinding) :
        RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    val urls = currentList.map { it.fullUrl }
                    onImageClick(urls, pos)
                }
            }
        }

        fun bind(image: GalleryImage) {
            Glide.with(binding.root.context)
                .load(image.previewUrl)
                .placeholder(R.drawable.ic_poster_placeholder)
                .error(R.drawable.ic_poster_placeholder)
                .into(binding.image)
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<GalleryImage>() {
        override fun areItemsTheSame(oldItem: GalleryImage, newItem: GalleryImage): Boolean =
            oldItem.fullUrl == newItem.fullUrl

        override fun areContentsTheSame(oldItem: GalleryImage, newItem: GalleryImage): Boolean =
            oldItem == newItem
    }
}