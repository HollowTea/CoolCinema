package com.example.mycinemapetproject.ui.profile

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.ItemProfileCollectionBinding

class ProfileCollectionsAdapter(
    private val onClick: (ProfileViewModel.CollectionWithCount) -> Unit,
    private val onDeleteClick: (ProfileViewModel.CollectionWithCount) -> Unit
) : ListAdapter<ProfileViewModel.CollectionWithCount, ProfileCollectionsAdapter.VH>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemProfileCollectionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(private val binding: ItemProfileCollectionBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ProfileViewModel.CollectionWithCount) {
            val collection = item.collection
            binding.title.text = collection.name

            // Иконка в зависимости от типа коллекции
            val iconRes = when (collection.type) {
                "FAVORITES" -> R.drawable.ic_favorite
                "WATCH_LATER" -> R.drawable.ic_watch_later
                "WATCHED" -> R.drawable.ic_watched
                else -> R.drawable.ic_user_collection
            }
            binding.icon.setImageResource(iconRes)

            // Кнопка удаления только для пользовательских
            binding.btnDelete.isVisible = !collection.isDefault
            binding.btnDelete.setOnClickListener { onDeleteClick(item) }

            binding.root.setOnClickListener { onClick(item) }

            binding.count.isVisible = true
            binding.count.text = item.count.toString()
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<ProfileViewModel.CollectionWithCount>() {
        override fun areItemsTheSame(
            oldItem: ProfileViewModel.CollectionWithCount,
            newItem: ProfileViewModel.CollectionWithCount
        ) = oldItem.collection.id == newItem.collection.id

        override fun areContentsTheSame(
            oldItem: ProfileViewModel.CollectionWithCount,
            newItem: ProfileViewModel.CollectionWithCount
        ) = oldItem == newItem
    }
}