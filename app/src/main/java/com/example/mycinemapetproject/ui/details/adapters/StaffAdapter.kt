package com.example.mycinemapetproject.ui.details.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.data.models.StaffMember
import com.example.mycinemapetproject.databinding.ItemStaffBinding
import com.example.mycinemapetproject.utils.orNullIfBlank

class StaffAdapter(
    private val showProfession: Boolean,
    private val onStaffClick: (StaffMember) -> Unit
) : ListAdapter<StaffMember, StaffAdapter.StaffViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StaffViewHolder {
        val binding = ItemStaffBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return StaffViewHolder(binding)
    }

    override fun onBindViewHolder(holder: StaffViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class StaffViewHolder(
        private val binding: ItemStaffBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        private val fallbackName: String =
            binding.root.context.getString(R.string.staff_without_name)

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onStaffClick(getItem(position))
                }
            }
        }

        fun bind(member: StaffMember) {
            binding.staffName.text = member.nameRu.orNullIfBlank()
                ?: member.nameEn.orNullIfBlank()
                        ?: fallbackName

            val roleRaw = if (showProfession) member.professionText else member.description
            val roleText = roleRaw.orNullIfBlank()
            binding.staffRole.isVisible = roleText != null
            binding.staffRole.text = roleText ?: ""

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