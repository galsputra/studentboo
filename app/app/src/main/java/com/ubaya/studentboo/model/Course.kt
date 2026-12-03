package com.ubaya.studentboo.model
import java.io.Serializable

data class Course(
    var id: Int = 0,
    var nama: String = "",
    var sks: Int = 3,
    var jumlah_pertemuan: Int = 14,
    var target_nisbi: String = "A",
    var batas_lemah: Int = 55,
    var batas_aman: Int = 75,
    var total_item: Int = 0,
    var item_terisi: Int = 0,
    var jumlah_lemah: Int = 0
) : Serializable {
    override fun toString() = nama
}
