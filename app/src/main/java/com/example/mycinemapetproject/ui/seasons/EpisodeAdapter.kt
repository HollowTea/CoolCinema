package com.example.mycinemapetproject.ui.seasons

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.Episode
import com.example.mycinemapetproject.databinding.ItemEpisodeBinding
import com.example.mycinemapetproject.utils.DateFormatter
import com.example.mycinemapetproject.utils.orNullIfBlank

class EpisodeAdapter :
    ListAdapter<Episode, EpisodeAdapter.VH>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemEpisodeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(private val binding: ItemEpisodeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(episode: Episode) {
            val context = binding.root.context

            val numberPrefix = context.getString(
                R.string.episode_number_prefix,
                episode.episodeNumber
            )
            val name = episode.nameRu.orNullIfBlank()
                ?: episode.nameEn.orNullIfBlank()

            binding.episodeTitle.text = if (name != null) {
                "$numberPrefix. $name"
            } else {
                numberPrefix
            }

            val date = DateFormatter.formatReleaseDate(episode.releaseDate)
            binding.episodeDate.isVisible = date != null
            binding.episodeDate.text = date ?: ""
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Episode>() {
        override fun areItemsTheSame(oldItem: Episode, newItem: Episode): Boolean =
            oldItem.seasonNumber == newItem.seasonNumber &&
                    oldItem.episodeNumber == newItem.episodeNumber

        override fun areContentsTheSame(oldItem: Episode, newItem: Episode): Boolean =
            oldItem == newItem
    }
}