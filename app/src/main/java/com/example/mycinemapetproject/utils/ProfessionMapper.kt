package com.example.mycinemapetproject.utils

import androidx.annotation.StringRes
import com.example.mycinemapetproject.R

object ProfessionMapper {

    @StringRes
    fun toResId(professionKey: String?): Int = when (professionKey) {
        "ACTOR" -> R.string.profession_actor
        "ART_DIRECTOR" -> R.string.profession_art_director
        "CASTING_DIRECTOR" -> R.string.profession_casting_director
        "CEO" -> R.string.profession_ceo
        "COMPOSER" -> R.string.profession_composer
        "COSTUME_DESIGNER" -> R.string.profession_costume_designer
        "DESIGN" -> R.string.profession_design
        "DIRECTOR" -> R.string.profession_director
        "DIRECTOR_OF_PHOTOGRAPHY" -> R.string.profession_director_of_photography
        "EDITOR" -> R.string.profession_editor
        "HAIRDRESSER" -> R.string.profession_hairdresser
        "MAKEUP_ARTIST" -> R.string.profession_makeup_artist
        "MUSIC_EDITOR" -> R.string.profession_music_editor
        "OPERATOR" -> R.string.profession_operator
        "PRODUCER" -> R.string.profession_producer
        "PRODUCTION_DESIGNER" -> R.string.profession_production_designer
        "SCREENWRITER" -> R.string.profession_screenwriter
        "SOUND_DIRECTOR" -> R.string.profession_sound_director
        "TRANSLATOR" -> R.string.profession_translator
        "VOICE_DIRECTOR" -> R.string.profession_voice_director
        "WRITER" -> R.string.profession_writer
        "CAMEO" -> R.string.profession_cameo
        else -> 0
    }
}