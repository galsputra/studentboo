package com.ubaya.studentboo.model

data class GradeGroup(
    var id: Int = 0,
    var nama: String = "",
    var bobot: Int = 0
) {
    override fun toString() = nama
}
