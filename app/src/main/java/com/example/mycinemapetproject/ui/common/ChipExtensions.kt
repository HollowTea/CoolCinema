package com.example.mycinemapetproject.ui.common

import android.content.Context
import android.util.TypedValue
import android.view.ContextThemeWrapper
import androidx.core.content.ContextCompat
import com.example.mycinemapetproject.R
import com.google.android.material.chip.Chip

fun createAppChip(
    context: Context,
    content: CharSequence,
    isSelected: Boolean,
    horizontalPaddingDp: Float = 12f
): Chip {
    val themedContext = ContextThemeWrapper(context, R.style.ThemeOverlay_CoolCinema_Chip)
    val density = context.resources.displayMetrics.density

    return Chip(themedContext).apply {
        text = content
        isCheckable = true
        isChecked = isSelected

        setTextAppearance(R.style.TextAppearance_CoolCinema_Chip)
        setTextColor(
            ContextCompat.getColor(
                context,
                if (isSelected) R.color.white else R.color.main_black
            )
        )

        chipBackgroundColor = ContextCompat.getColorStateList(
            context, R.color.chip_bg_color
        )
        chipStrokeColor = ContextCompat.getColorStateList(
            context, R.color.chip_stroke_color
        )
        chipStrokeWidth = density * 1f

        shapeAppearanceModel = shapeAppearanceModel
            .toBuilder()
            .setAllCornerSizes(density * 24f)
            .build()

        chipMinHeight = density * 44f
        chipStartPadding = density * horizontalPaddingDp
        chipEndPadding = density * horizontalPaddingDp

        isCheckedIconVisible = false
        isChipIconVisible = false
    }
}

fun Chip.updateAppChipSelection(isSelected: Boolean) {
    setTextColor(
        ContextCompat.getColor(
            context,
            if (isSelected) R.color.white else R.color.main_black
        )
    )
}