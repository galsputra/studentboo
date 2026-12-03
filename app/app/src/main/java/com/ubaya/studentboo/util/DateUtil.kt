package com.ubaya.studentboo.util

import android.util.Log
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
object DateUtil {

    const val FORMAT_SERVER = "yyyy-MM-dd HH:mm:ss"

    const val SATU_MENIT = 60000L
    const val SATU_JAM = 3600000L
    const val SATU_HARI = 86400000L

    const val WARNA_TERLAMBAT = "#8E0000"
    const val WARNA_MERAH = "#C62828"
    const val WARNA_ORANYE = "#EF6C00"
    const val WARNA_HIJAU = "#2E7D32"

    val NAMA_HARI_LENGKAP = arrayOf(
        "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
    )
    val NAMA_HARI = arrayOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
    val NAMA_BULAN = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    fun parseDeadline(deadline: String?): Calendar? {
        if (deadline == null || deadline.isEmpty()) {
            return null
        }
        try {
            val format = SimpleDateFormat(FORMAT_SERVER, Locale.getDefault())
            val date = format.parse(deadline)
            if (date != null) {
                val calendar = Calendar.getInstance()
                calendar.time = date
                return calendar
            }
        } catch (e: ParseException) {
        }
        return null
    }

    fun formatTampil(deadline: String?): String {
        val calendar = parseDeadline(deadline)
        if (calendar == null) {
            return ""
        }
        val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return format.format(calendar.time)
    }

    fun duaDigit(angka: Int): String {
        if (angka < 10) {
            return "0$angka"
        } else {
            return "$angka"
        }
    }

    fun parseDeadlineMillis(deadline: String?): Long {
        val calendar = parseDeadline(deadline)
        if (calendar == null) {
            return 0L
        }
        return calendar.timeInMillis
    }

    fun hitungSelisih(deadline: String?): Long {
        return parseDeadlineMillis(deadline) - System.currentTimeMillis()
    }

    fun countdownText(selisih: Long): String {
        var sisa = selisih
        if (sisa < 0) {
            sisa = -sisa
        }

        val hari = sisa / SATU_HARI
        val sisaJam = (sisa % SATU_HARI) / SATU_JAM
        val sisaMenit = (sisa % SATU_JAM) / SATU_MENIT

        var waktu = ""
        if (hari > 0) {
            waktu = "$hari hari $sisaJam jam"
        } else if (sisaJam > 0) {
            waktu = "$sisaJam jam $sisaMenit menit"
        } else if (sisaMenit > 0) {
            waktu = "$sisaMenit menit"
        } else {
            waktu = "kurang dari 1 menit"
        }

        if (selisih < 0) {
            return "Terlambat $waktu"
        } else {
            return "$waktu lagi"
        }
    }

    fun countdownColor(selisih: Long): String {
        if (selisih < 0) {
            return WARNA_TERLAMBAT
        } else if (selisih < SATU_HARI) {
            return WARNA_MERAH
        } else if (selisih <= 3 * SATU_HARI) {
            return WARNA_ORANYE
        } else {
            return WARNA_HIJAU
        }
    }

    fun formatTanggal(deadline: String?): String {
        val kalender = parseDeadline(deadline)
        if (kalender == null) {
            return ""
        }

        val hari = NAMA_HARI[kalender.get(Calendar.DAY_OF_WEEK) - 1]
        val tanggal = kalender.get(Calendar.DAY_OF_MONTH)
        val bulan = NAMA_BULAN[kalender.get(Calendar.MONTH)]
        val tahun = kalender.get(Calendar.YEAR)
        val jam = duaDigit(kalender.get(Calendar.HOUR_OF_DAY))
        val menit = duaDigit(kalender.get(Calendar.MINUTE))

        return "$hari, $tanggal $bulan $tahun • $jam.$menit"
    }

    fun todayIndex(): Int {
        val kalender = Calendar.getInstance()
        val hari = kalender.get(Calendar.DAY_OF_WEEK)
        if (hari == 1) {
            return 7
        } else {
            return hari - 1
        }
    }

    fun namaHariLengkap(hari: Int): String {
        if (hari < 1 || hari > 7) {
            return ""
        }
        return NAMA_HARI_LENGKAP[hari - 1]
    }

    fun formatJam(jam: String?): String {
        if (jam == null || jam.isEmpty()) {
            return ""
        }
        try {
            val formatServer = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val date = formatServer.parse(jam)
            if (date != null) {
                val formatTampil = SimpleDateFormat("HH.mm", Locale.getDefault())
                return formatTampil.format(date)
            }
        } catch (e: ParseException) {
        }
        return ""
    }

    fun ujiDateUtil() {
        val nama = arrayOf("lewat", "< 1 jam", "5 jam", "2 hari", "6 hari")
        val sampel = arrayOf(
            -(SATU_HARI + 3 * SATU_JAM),
            45 * SATU_MENIT,
            5 * SATU_JAM + 30 * SATU_MENIT,
            2 * SATU_HARI + 5 * SATU_JAM,
            6 * SATU_HARI + 2 * SATU_JAM
        )

        for (i in 0 until sampel.size) {
            Log.d(
                "ujidate",
                "${nama[i]} -> ${countdownText(sampel[i])} | ${countdownColor(sampel[i])}"
            )
        }

        Log.d("ujidate", "millis      = ${parseDeadlineMillis("2026-12-05 23:59:00")}")
        Log.d("ujidate", "formatTgl   = ${formatTanggal("2026-12-05 23:59:00")}")
        Log.d("ujidate", "selisih     = ${hitungSelisih("2026-12-05 23:59:00")}")
        Log.d("ujidate", "todayIndex  = ${todayIndex()}")
        Log.d("ujidate", "formatJam   = ${formatJam("11:25:00")}")
        Log.d("ujidate", "namaHari 4  = ${namaHariLengkap(4)}")
    }
}