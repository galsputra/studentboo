package com.ubaya.studentboo.model

data class DeadlineItem(
    var item_id: Int = 0,
    var judul: String = "",
    var tipe: String = "tugas",
    var course_id: Int = 0,
    var course_nama: String = "",
    var deadline: String? = null,
    var materi: String? = null,
    var link: String? = null,
    var selesai: Int = 0,
    var nilai: Double? = null
)
