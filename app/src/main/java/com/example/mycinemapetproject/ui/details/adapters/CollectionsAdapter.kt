package com.example.mycinemapetproject.ui.details.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.mycinemapetproject.data.local.db.entity.CollectionEntity
import com.example.mycinemapetproject.databinding.ItemCollectionCheckBinding

class CollectionsAdapter(
    private val onCheckedChange: (CollectionEntity, Boolean) -> Unit,
    private val onDeleteClick: (CollectionEntity) -> Unit
) : RecyclerView.Adapter<CollectionsAdapter.VH>() {

    private var collections: List<CollectionEntity> = emptyList()
    private var checkedIds: Set<Long> = emptySet()

    fun submitList(newList: List<CollectionEntity>, checked: Set<Long>) {
        collections = newList
        checkedIds = checked
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemCollectionCheckBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(collections[position])

    override fun getItemCount() = collections.size

    inner class VH(private val b: ItemCollectionCheckBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(item: CollectionEntity) {
            b.textName.text = item.name
            b.checkbox.isChecked = checkedIds.contains(item.id)

            b.checkbox.setOnClickListener {
                onCheckedChange(item, b.checkbox.isChecked)
            }
            b.root.setOnClickListener {
                b.checkbox.isChecked = !b.checkbox.isChecked
                onCheckedChange(item, b.checkbox.isChecked)
            }

            b.btnDelete.visibility = if (item.isDefault) android.view.View.GONE else android.view.View.VISIBLE
            b.btnDelete.setOnClickListener { onDeleteClick(item) }
        }
    }
}