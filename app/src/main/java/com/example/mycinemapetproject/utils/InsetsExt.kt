package com.example.mycinemapetproject.utils

import android.util.Log
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.doOnLayout
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.mycinemapetproject.R
import com.google.android.material.bottomnavigation.BottomNavigationView

fun Fragment.applyBottomNavInsets(
    view: View,
    extraPadding: Int = 16,
    fraction: Float = 1.0f
) {
    val bottomNav =
        requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav)

    ViewCompat.setOnApplyWindowInsetsListener(view) { v, insets ->
        val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        val navHeight = bottomNav?.height ?: 0
        val extra = (extraPadding * resources.displayMetrics.density).toInt()
        val menuReserve = ((navHeight + systemBars.bottom) * fraction).toInt()
        val total = menuReserve + extra
        v.updatePadding(bottom = total)
        insets
    }
    bottomNav?.doOnLayout {
        view.requestApplyInsets()
    }
}