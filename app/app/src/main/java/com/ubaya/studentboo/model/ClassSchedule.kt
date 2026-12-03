package com.ubaya.studentboo.model

data class ClassSchedule(
    var id: Int = 0,
    var course_id: Int = 0,
    var course_nama: String = "",
    var hari: Int = 1,
    var jam_mulai: String = "00:00:00",
    var jam_selesai: String = "00:00:00",
    var ruang: String? = null,
    var link: String? = null
)
