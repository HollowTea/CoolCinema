package com.example.mycinemapetproject.ui.search

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.databinding.ItemYearBinding

class YearAdapter(
    private val onPick: (Int) -> Unit,
    private val isSelectable: (Int) -> Boolean = { true }
) : RecyclerView.Adapter<YearAdapter.VH>() {

    private var years: List<Int> = emptyList()
    private var selected: Int? = null

    fun submit(list: List<Int>, selected: Int?) {
        this.years = list
        this.selected = selected
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemYearBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(years[position])
    override fun getItemCount() = years.size

    inner class VH(private val b: ItemYearBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(year: Int) {
            val enabled = isSelectable(year)
            b.yearText.text = year.toString()
            b.yearText.isEnabled = enabled
            b.yearText.alpha = if (enabled) 1f else 0.3f
            val isSelected = year == selected
            b.yearText.setTextColor(
                ContextCompat.getColor(
                    b.root.context,
                    if (isSelected) R.color.white else R.color.main_black
                )
            )
            b.yearText.background = if (isSelected) {
                ContextCompat.getDrawable(b.root.context, R.drawable.bg_toggle_selected)
            } else {
                null
            }
            b.root.setOnClickListener { if (enabled) onPick(year) }
        }
    }
}