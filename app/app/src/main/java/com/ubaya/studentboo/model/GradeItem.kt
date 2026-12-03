package com.ubaya.studentboo.model

import java.io.Serializable

data class GradeItem(
    var id: Int = 0,
    var component_id: Int = 0,
    var judul: String = "",
    var urutan: Int = 1,
    var nilai: Double? = null,
    var deadline: String? = null,
    var materi: String? = null,
    var link: String? = null,
    var selesai: Int = 0
) : Serializable