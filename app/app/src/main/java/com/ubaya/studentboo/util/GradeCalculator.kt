package com.ubaya.studentboo.util

import com.ubaya.studentboo.model.GradeComponent
import com.ubaya.studentboo.model.GradeGroup
import com.ubaya.studentboo.model.GradeItem
import com.ubaya.studentboo.model.RemainingItem
import com.ubaya.studentboo.model.TargetResult

object GradeCalculator {

    const val STATUS_KOSONG = "kosong"
    const val STATUS_TIDAK_VALID = "tidak_valid"
    const val STATUS_PASTI = "pasti"
    const val STATUS_BUTUH = "butuh"
    const val STATUS_MUSTAHIL = "mustahil"
    const val STATUS_SELESAI = "selesai"

    val NISBI_LABELS = arrayOf("A", "AB", "B", "BC", "C")
    val NISBI_BATAS = arrayOf(80.0, 75.0, 70.0, 65.0, 55.0)

    fun findGroup(groups: ArrayList<GradeGroup>, groupId: Int): GradeGroup? {
        for (g in groups) {
            if (g.id == groupId) {
                return g
            }
        }
        return null
    }

    fun countItems(component: GradeComponent, items: ArrayList<GradeItem>): Int {
        var count = 0
        for (item in items) {
            if (item.component_id == component.id) {
                count++
            }
        }
        return count
    }

    fun validateStructure(
        groups: ArrayList<GradeGroup>,
        components: ArrayList<GradeComponent>,
        items: ArrayList<GradeItem>
    ): String? {

        if (groups.size == 0) {
            return "Struktur nilai belum lengkap: belum ada kelompok nilai. Atur komponen di tab Komponen."
        }

        var totalKelompok = 0
        for (g in groups) {
            totalKelompok += g.bobot
        }
        if (totalKelompok != 100) {
            return "Struktur nilai belum lengkap: total bobot kelompok baru $totalKelompok% (harus 100%)."
        }

        for (g in groups) {
            var jumlahKomponen = 0
            var totalKomponen = 0
            for (c in components) {
                if (c.group_id == g.id) {
                    jumlahKomponen++
                    totalKomponen += c.bobot
                }
            }
            if (jumlahKomponen == 0) {
                return "Struktur nilai belum lengkap: kelompok ${g.nama} belum punya komponen."
            }
            if (totalKomponen != 100) {
                return "Struktur nilai belum lengkap: total bobot komponen di kelompok ${g.nama} baru $totalKomponen% (harus 100%)."
            }
        }

        for (c in components) {
            if (countItems(c, items) == 0) {
                val g = findGroup(groups, c.group_id)
                var namaKelompok = "?"
                if (g != null) {
                    namaKelompok = g.nama
                }
                return "Struktur nilai belum lengkap: komponen ${c.nama} ($namaKelompok) belum punya item."
            }
        }

        return null
    }


    fun effectiveWeight(group: GradeGroup, component: GradeComponent, itemCountInComponent: Int): Double =
        (group.bobot * component.bobot) / (10000.0 * itemCountInComponent)



    fun findComponent(components: ArrayList<GradeComponent>, componentId: Int): GradeComponent? {
        for (c in components) {
            if (c.id == componentId) {
                return c
            }
        }
        return null
    }


    fun getAmbang(nisbi: String): Double {
        for (i in 0 until NISBI_LABELS.size) {
            if (NISBI_LABELS[i] == nisbi) {
                return NISBI_BATAS[i]
            }
        }
        return NISBI_BATAS[0]
    }

    fun getNisbi(na: Double): String {
        for (i in 0 until NISBI_LABELS.size) {
            if (na + 0.000001 >= NISBI_BATAS[i]) {
                return NISBI_LABELS[i]
            }
        }
        return "D"
    }

    fun ceilSatuDesimal(x: Double): Double {
        val kali = x * 10 - 0.000001
        var bulat = kali.toInt()
        if (bulat < kali) {
            bulat++
        }
        return bulat / 10.0
    }

    fun formatAngka(x: Double, desimal: Int): String {
        var faktor = 1
        for (i in 1..desimal) {
            faktor = faktor * 10
        }
        val bulat = (x * faktor + 0.5).toInt()
        val depan = bulat / faktor
        val belakang = bulat % faktor

        if (belakang == 0) {
            return depan.toString()
        }

        var teksBelakang = belakang.toString()
        while (teksBelakang.length < desimal) {
            teksBelakang = "0" + teksBelakang
        }
        return "$depan,$teksBelakang"
    }

    private fun buatDaftarNama(daftar: ArrayList<RemainingItem>): String {
        var teks = ""
        for (i in 0 until daftar.size) {
            if (i > 0) {
                if (i == daftar.size - 1) {
                    if (daftar.size == 2) {
                        teks += " dan "
                    } else {
                        teks += ", dan "
                    }
                } else {
                    teks += ", "
                }
            }
            teks += daftar[i].judul
        }
        return teks
    }

    fun calculate(
        groups: ArrayList<GradeGroup>,
        components: ArrayList<GradeComponent>,
        items: ArrayList<GradeItem>,
        nisbiTarget: String
    ): TargetResult {

        val hasil = TargetResult()
        val ambang = getAmbang(nisbiTarget)
        hasil.targetNisbi = nisbiTarget
        hasil.ambang = ambang

        if (groups.size == 0 || components.size == 0 || items.size == 0) {
            hasil.status = STATUS_KOSONG
            hasil.pesan = "Atur komponen di tab Komponen."
            return hasil
        }

        val pesanStruktur = validateStructure(groups, components, items)
        if (pesanStruktur != null) {
            hasil.status = STATUS_TIDAK_VALID
            hasil.pesan = pesanStruktur
            return hasil
        }
        hasil.valid = true

        var poin = 0.0
        var bobotTerisi = 0.0
        var bobotTersisa = 0.0
        for (item in items) {
            val komponen = findComponent(components, item.component_id)
            if (komponen != null) {
                val kelompok = findGroup(groups, komponen.group_id)
                if (kelompok != null) {
                    val w = effectiveWeight(kelompok, komponen, countItems(komponen, items))

                    val nilai = item.nilai
                    if (nilai != null) {
                        poin += w * nilai
                        bobotTerisi += w
                    } else {
                        bobotTersisa += w
                        hasil.itemTersisa.add(
                            RemainingItem(item.judul, komponen.nama, kelompok.nama, w, 0.0)
                        )
                    }
                }
            }
        }

        hasil.poin = poin
        hasil.bobotTerisi = bobotTerisi
        hasil.bobotTersisa = bobotTersisa
        if (bobotTerisi > 0.0) {
            hasil.rataSementara = poin / bobotTerisi
        }

        if (hasil.itemTersisa.size == 0) {
            hasil.status = STATUS_SELESAI
            hasil.naAkhir = poin
            hasil.naMaksimum = poin
            hasil.nisbiAkhir = getNisbi(poin)
            hasil.pesan = "Semua nilai sudah masuk. Nilai akhir kamu ${formatAngka(poin, 2)} (nisbi ${hasil.nisbiAkhir})."
            return hasil
        }

        hasil.naMaksimum = poin + bobotTersisa * 100
        val k = (ambang - poin) / bobotTersisa
        val daftarNama = buatDaftarNama(hasil.itemTersisa)

        if (k <= 0.0001) {
            hasil.status = STATUS_PASTI
            hasil.kebutuhan = 0.0
            hasil.pesan = "Target nisbi $nisbiTarget sudah pasti tercapai, berapa pun nilai di $daftarNama."
        } else {
            val kBulat = ceilSatuDesimal(k)
            if (kBulat <= 100.0) {
                hasil.status = STATUS_BUTUH
                hasil.kebutuhan = kBulat
                hasil.pesan = "Untuk nisbi $nisbiTarget, kamu butuh rata-rata minimal ${formatAngka(kBulat, 1)} di $daftarNama."
            } else {
                hasil.status = STATUS_MUSTAHIL
                hasil.kebutuhan = kBulat
                hasil.pesan = "Target nisbi $nisbiTarget tidak mungkin tercapai. Nilai akhir maksimum yang masih bisa diraih: ${formatAngka(hasil.naMaksimum, 2)}."
            }
        }

        var nilaiMin = hasil.kebutuhan
        if (nilaiMin < 0.0) {
            nilaiMin = 0.0
        }
        if (nilaiMin > 100.0) {
            nilaiMin = 100.0
        }
        for (r in hasil.itemTersisa) {
            r.nilaiMinimum = nilaiMin
        }

        return hasil
    }
}