package com.ubaya.studentboo.model

import java.io.Serializable

data class GradeComponent(
    var id: Int = 0,
    var group_id: Int = 0,
    var nama: String = "",
    var tipe: String = "tugas",
    var bobot: Int = 0,
    var jumlah_item: Int = 1
) : Serializable
