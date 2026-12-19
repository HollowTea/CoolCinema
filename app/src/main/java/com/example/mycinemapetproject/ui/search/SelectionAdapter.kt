package com.example.mycinemapetproject.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mycinemapetproject.databinding.ItemSelectionBinding

class SelectionAdapter(
    private val onPick: (Item) -> Unit
) : ListAdapter<SelectionAdapter.Item, SelectionAdapter.VH>(DiffCallback) {

    data class Item(val id: Int, val name: String)

    private var selectedId: Int? = null

    fun submit(list: List<Item>, selectedId: Int?) {
        val oldSelected = this.selectedId
        this.selectedId = selectedId
        submitList(list)
        if (oldSelected != selectedId) {
            val oldPos = currentList.indexOfFirst { it.id == oldSelected }
            val newPos = currentList.indexOfFirst { it.id == selectedId }
            if (oldPos >= 0) notifyItemChanged(oldPos)
            if (newPos >= 0) notifyItemChanged(newPos)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemSelectionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class VH(private val b: ItemSelectionBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: Item, position: Int) {
            b.itemText.text = item.name
            b.selectedIndicator.isVisible = item.id == selectedId
            b.root.setOnClickListener { onPick(item) }
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<Item>() {
        override fun areItemsTheSame(oldItem: Item, newItem: Item): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Item, newItem: Item): Boolean =
            oldItem == newItem
    }
}