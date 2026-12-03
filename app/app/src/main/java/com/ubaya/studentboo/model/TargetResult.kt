package com.ubaya.studentboo.model

data class TargetResult(
    var valid: Boolean = false,
    var status: String = "",
    var pesan: String = "",
    var targetNisbi: String = "",
    var ambang: Double = 0.0,
    var poin: Double = 0.0,
    var bobotTerisi: Double = 0.0,
    var rataSementara: Double = 0.0,
    var bobotTersisa: Double = 0.0,
    var kebutuhan: Double = 0.0,
    var naMaksimum: Double = 0.0,
    var naAkhir: Double = 0.0,
    var nisbiAkhir: String = "",
    var itemTersisa: ArrayList<RemainingItem> = ArrayList()
)
