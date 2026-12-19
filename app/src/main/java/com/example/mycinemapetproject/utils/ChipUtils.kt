package com.example.mycinemapetproject.utils

import android.content.Context
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import androidx.core.content.ContextCompat
import com.example.mycinemapetproject.R
import com.example.mycinemapetproject.ui.common.createAppChip
import com.example.mycinemapetproject.ui.common.updateAppChipSelection
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

object ChipUtils {

    data class ChipItem(
        val title: String,
        val count: Int,
        val tag: String
    )

    fun buildText(
        context: Context,
        title: String,
        count: Int,
        isChecked: Boolean
    ): CharSequence {
        val suffix = " · $count"
        val full = title + suffix
        val spannable = SpannableString(full)
        val colorRes = if (isChecked) {
            R.color.chip_count_color_checked
        } else {
            R.color.chip_count_color_unchecked
        }
        val color = ContextCompat.getColor(context, colorRes)
        spannable.setSpan(
            ForegroundColorSpan(color),
            title.length,
            full.length,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        return spannable
    }

    fun renderChips(
        context: Context,
        chipGroup: ChipGroup,
        items: List<ChipItem>,
        selectedIndex: Int,
        onSelect: (Int) -> Unit
    ): Boolean {
        val currentSignatures = (0 until chipGroup.childCount)
            .map { (chipGroup.getChildAt(it) as? Chip)?.tag as? String }
        val newSignatures = items.map { it.tag }

        if (currentSignatures == newSignatures) {
            updateSelections(context, chipGroup, items, selectedIndex)
            return false
        }

        chipGroup.removeAllViews()
        items.forEachIndexed { index, item ->
            val isSelected = index == selectedIndex
            val chip = createAppChip(
                context = context,
                content = buildText(context, item.title, item.count, isSelected),
                isSelected = isSelected
            ).apply {
                tag = item.tag
                setOnClickListener { onSelect(index) }
            }
            chipGroup.addView(chip)
        }
        return true
    }

    fun updateSelections(
        context: Context,
        chipGroup: ChipGroup,
        items: List<ChipItem>,
        selectedIndex: Int
    ) {
        for (i in 0 until chipGroup.childCount) {
            val chip = chipGroup.getChildAt(i) as? Chip ?: continue
            val item = items.getOrNull(i) ?: continue
            val isSelected = i == selectedIndex
            chip.text = buildText(context, item.title, item.count, isSelected)
            chip.updateAppChipSelection(isSelected)
        }
    }

    fun renderNumberChips(
        context: Context,
        chipGroup: ChipGroup,
        titles: List<String>,
        selectedIndex: Int,
        horizontalPaddingDp: Float = 12f,
        onSelect: (Int) -> Unit
    ): Boolean {
        val currentSignatures = (0 until chipGroup.childCount)
            .map { (chipGroup.getChildAt(it) as? Chip)?.tag as? String }
        val newSignatures = titles.mapIndexed { i, t -> "$i:$t" }

        if (currentSignatures == newSignatures) {
            for (i in 0 until chipGroup.childCount) {
                val chip = chipGroup.getChildAt(i) as? Chip ?: continue
                val isSelected = i == selectedIndex
                if (chip.isChecked != isSelected) chip.isChecked = isSelected
                chip.updateAppChipSelection(isSelected)
            }
            return false
        }

        chipGroup.removeAllViews()
        titles.forEachIndexed { index, title ->
            val isSelected = index == selectedIndex
            val chip = createAppChip(
                context = context,
                content = title,
                isSelected = isSelected,
                horizontalPaddingDp = horizontalPaddingDp
            ).apply {
                tag = "$index:$title"
                setOnClickListener { onSelect(index) }
            }
            chipGroup.addView(chip)
        }
        return true
    }
}