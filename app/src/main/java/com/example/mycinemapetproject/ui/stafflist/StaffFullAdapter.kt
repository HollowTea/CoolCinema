package com.example.mycinemapetproject.ui.stafflist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.StaffMember
import com.example.mycinemapetproject.databinding.ItemStaffFullBinding
import com.example.mycinemapetproject.utils.orNullIfBlank

class StaffFullAdapter(
    private val showCharacter: Boolean,
    private val onStaffClick: (StaffMember) -> Unit
) : ListAdapter<StaffMember, StaffFullAdapter.VH>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemStaffFullBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position))
    }

    inner class VH(private val binding: ItemStaffFullBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val fallbackName: String =
            binding.root.context.getString(R.string.staff_without_name)

        init {
            binding.root.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    onStaffClick(getItem(pos))
                }
            }
        }

        fun bind(member: StaffMember) {
            binding.staffName.text = member.nameRu.orNullIfBlank()
                ?: member.nameEn.orNullIfBlank()
                        ?: fallbackName

            val role = if (showCharacter) {
                member.description.orNullIfBlank()
                    ?: member.professionText.orNullIfBlank()
            } else {
                member.professionText.orNullIfBlank()
                    ?: member.description.orNullIfBlank()
            }

            binding.staffRole.isVisible = role != null
            binding.staffRole.text = role ?: ""

            Glide.with(binding.root.context)
                .load(member.posterUrl)
                .placeholder(R.drawable.ic_poster_placeholder)
                .error(R.drawable.ic_poster_placeholder)
                .into(binding.staffPhoto)
        }
    }

    private object DiffCallback : DiffUtil.ItemCallback<StaffMember>() {
        override fun areItemsTheSame(oldItem: StaffMember, newItem: StaffMember): Boolean =
            oldItem.staffId == newItem.staffId

        override fun areContentsTheSame(oldItem: StaffMember, newItem: StaffMember): Boolean =
            oldItem == newItem
    }
}