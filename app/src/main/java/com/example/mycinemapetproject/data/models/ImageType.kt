package com.example.mycinemapetproject.data.models

import androidx.annotation.StringRes
import com.example.mycinemapetproject.R

enum class ImageType(val apiValue: String, @StringRes val titleRes: Int) {
    STILL("STILL", R.string.image_type_still),
    SHOOTING("SHOOTING", R.string.image_type_shooting),
    SCREENSHOT("SCREENSHOT", R.string.image_type_screenshot),
    POSTER("POSTER", R.string.image_type_poster),
    WALLPAPER("WALLPAPER", R.string.image_type_wallpaper),
    PROMO("PROMO", R.string.image_type_promo),
    CONCEPT("CONCEPT", R.string.image_type_concept),
    FAN_ART("FAN_ART", R.string.image_type_fan_art),
    COVER("COVER", R.string.image_type_cover)
}