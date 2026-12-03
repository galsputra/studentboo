package com.ubaya.studentboo.util

import com.ubaya.studentboo.R

object StatusHelper {

    const val LEMAH = "Lemah"
    const val KURANG = "Kurang"
    const val AMAN = "Aman"

    fun getStatus(nilai: Double, batasLemah: Int, batasAman: Int): String {
        if (nilai < batasLemah) {
            return LEMAH
        } else if (nilai < batasAman) {
            return KURANG
        } else {
            return AMAN
        }
    }

    fun getColor(status: String): String {
        return when (status) {
            LEMAH -> "#C62828"
            KURANG -> "#EF6C00"
            else -> "#2E7D32"
        }
    }

    fun getBadgeResource(status: String): Int {
        return when (status) {
            LEMAH -> R.drawable.badge_lemah
            KURANG -> R.drawable.badge_kurang
            else -> R.drawable.badge_aman
        }
    }
}
