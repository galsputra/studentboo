package com.ubaya.studentboo.activity

import android.app.DatePickerDialog
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.DatePicker
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.ubaya.studentboo.databinding.ActivityItemDetailBinding
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.model.GradeItem
import com.ubaya.studentboo.util.ApiConfig
import com.ubaya.studentboo.util.DateUtil
import com.ubaya.studentboo.util.GradeCalculator
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import android.content.Intent
import android.net.Uri

class ItemDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ITEM = "item"
        const val EXTRA_COURSE = "course"
        const val EXTRA_INFO = "info"
    }

    private lateinit var binding: ActivityItemDetailBinding

    private lateinit var item: GradeItem
    private lateinit var course: Course


    private val jamList = ArrayList<String>()
    private val menitList = ArrayList<String>()
    private val pertemuanList = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityItemDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val itemExtra = intent.getSerializableExtra(EXTRA_ITEM) as GradeItem?
        val courseExtra = intent.getSerializableExtra(EXTRA_COURSE) as Course?
        if (itemExtra == null || courseExtra == null) {
            finish()
            return
        }
        item = itemExtra
        course = courseExtra


        buildLists()
        pasangSpinner(binding.spnJam, jamList)
        pasangSpinner(binding.spnMenit, menitList)
        pasangSpinner(binding.spnPertemuan, pertemuanList)
        prefillForm()


        binding.edtTanggal.setOnClickListener { showDatePickerDialog() }

        binding.btnHapusTanggal.setOnClickListener {
            binding.edtTanggal.setText("")
            binding.edtTanggal.tag = null
            binding.spnJam.setSelection(0)
            binding.spnMenit.setSelection(0)
        }


        binding.rdoPertemuan.setOnClickListener { usingPertemuan() }
        binding.rdoNamaMateri.setOnClickListener { usingNamaMateri() }

        binding.btnSimpan.setOnClickListener { saveItem() }
        binding.btnBukaLink.setOnClickListener {
            val link = item.link
            if (!link.isNullOrEmpty()) {
                val i = Intent(Intent.ACTION_VIEW)
                i.data = Uri.parse(link)
                startActivity(Intent.createChooser(i, "Buka link"))
            }
        }
    }

    private fun buildLists() {

        jamList.add("--")
        for (j in 0..23) {
            jamList.add(DateUtil.duaDigit(j))
        }


        for (m in 0..55 step 5) {
            menitList.add(DateUtil.duaDigit(m))
        }


        for (p in 1..course.jumlah_pertemuan) {
            pertemuanList.add("Pertemuan $p")
        }
    }

    private fun pasangSpinner(spinner: Spinner, data: ArrayList<String>) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, data)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun prefillForm() {
        binding.edtJudul.setText(item.judul)
        binding.txtInfoKomponen.text = intent.getStringExtra(EXTRA_INFO) ?: ""


        val nilai = item.nilai
        if (nilai != null) {
            binding.edtNilai.setText(GradeCalculator.formatAngka(nilai, 2))
        }


        val kalender = DateUtil.parseDeadline(item.deadline)
        if (kalender != null) {
            val tampil = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val simpan = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            binding.edtTanggal.setText(tampil.format(kalender.time))
            binding.edtTanggal.tag = simpan.format(kalender.time)

            val jam = DateUtil.duaDigit(kalender.get(Calendar.HOUR_OF_DAY))
            val menit = DateUtil.duaDigit(kalender.get(Calendar.MINUTE))

            if (menitList.indexOf(menit) == -1) {
                var posisi = menitList.size
                for (i in 0 until menitList.size) {
                    if (menitList[i] > menit && posisi == menitList.size) {
                        posisi = i
                    }
                }
                menitList.add(posisi, menit)
                pasangSpinner(binding.spnMenit, menitList)
            }

            binding.spnJam.setSelection(jamList.indexOf(jam))
            binding.spnMenit.setSelection(menitList.indexOf(menit))
        }


        val materi = item.materi
        if (materi != null && materi.isNotEmpty()) {
            val posisi = pertemuanList.indexOf(materi)
            if (posisi != -1) {
                binding.rdoPertemuan.isChecked = true
                usingPertemuan()
                binding.spnPertemuan.setSelection(posisi)
            } else {
                binding.rdoNamaMateri.isChecked = true
                usingNamaMateri()
                binding.edtNamaMateri.setText(materi)
            }
        }

        val link = item.link
        if (link != null && link.isNotEmpty()) {
            binding.edtLink.setText(link)
            binding.btnBukaLink.visibility = View.VISIBLE
        } else {
            binding.btnBukaLink.visibility = View.GONE
        }

        binding.chkSelesai.isChecked = (item.selesai == 1 || nilai != null)
    }

    private fun usingPertemuan() {
        binding.spnPertemuan.visibility = View.VISIBLE
        binding.layoutNamaMateri.visibility = View.GONE
    }

    private fun usingNamaMateri() {
        binding.spnPertemuan.visibility = View.GONE
        binding.layoutNamaMateri.visibility = View.VISIBLE
    }
    private fun showDatePickerDialog() {
        val calendar: Calendar = Calendar.getInstance()

        val tersimpan = binding.edtTanggal.tag
        if (tersimpan != null) {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val tanggalLama = format.parse(tersimpan.toString())
            if (tanggalLama != null) {
                calendar.time = tanggalLama
            }
        }

        val year: Int = calendar.get(Calendar.YEAR)
        val month: Int = calendar.get(Calendar.MONTH)
        val day: Int = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { view: DatePicker?, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(selectedYear, selectedMonth, selectedDay)

                val displayFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                binding.edtTanggal.setText(displayFormat.format(selectedDate.time))

                val storageFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                binding.edtTanggal.tag = storageFormat.format(selectedDate.time)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }

    private fun isLinkValid(link: String): Boolean {
        if (link.contains(" ")) {
            return false
        }
        if (!link.contains(".")) {
            return false
        }
        return true
    }

    private fun saveItem() {
        val judul = binding.edtJudul.text.toString().trim()
        if (judul.isEmpty()) {
            Toast.makeText(this, "Judul wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        val nilaiText = binding.edtNilai.text.toString().trim().replace(',', '.')
        if (nilaiText.isNotEmpty()) {
            var nilaiAngka = -1.0
            try {
                nilaiAngka = nilaiText.toDouble()
            } catch (e: NumberFormatException) {

            }
            if (nilaiAngka < 0.0 || nilaiAngka > 100.0) {
                Toast.makeText(this, "Nilai harus berupa angka 0 sampai 100", Toast.LENGTH_SHORT).show()
                return
            }
        }

        var deadline = ""
        val tanggal = binding.edtTanggal.tag
        if (tanggal != null) {
            val posisiJam = binding.spnJam.selectedItemPosition
            if (posisiJam == 0) {
                Toast.makeText(this, "Pilih jam deadline", Toast.LENGTH_SHORT).show()
                return
            }
            val jam = jamList[posisiJam]
            val menit = menitList[binding.spnMenit.selectedItemPosition]
            deadline = "$tanggal $jam:$menit:00"
        }

        var materi = ""
        if (binding.rdoPertemuan.isChecked) {
            materi = pertemuanList[binding.spnPertemuan.selectedItemPosition]
        } else if (binding.rdoNamaMateri.isChecked) {
            materi = binding.edtNamaMateri.text.toString().trim()
        }

        var link = binding.edtLink.text.toString().trim()
        if (link.isNotEmpty()) {
            if (!link.startsWith("http://") && !link.startsWith("https://")) {
                link = "https://" + link
            }
            if (!isLinkValid(link)) {
                Toast.makeText(this, "Link tidak valid", Toast.LENGTH_SHORT).show()
                return
            }
        }

        if (nilaiText.isNotEmpty()) {
            binding.chkSelesai.isChecked = true
        }
        var selesai = "0"
        if (binding.chkSelesai.isChecked) {
            selesai = "1"
        }

        val params = HashMap<String, String>()
        params["item_id"] = item.id.toString()
        params["judul"] = judul
        params["nilai"] = nilaiText
        params["deadline"] = deadline
        params["materi"] = materi
        params["link"] = link
        params["selesai"] = selesai

        sendSave(params)
    }

    private fun sendSave(params: HashMap<String, String>) {
        binding.btnSimpan.isEnabled = false

        val q = Volley.newRequestQueue(this)
        val url = ApiConfig.BASE_URL + "update_item.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, "Item berhasil disimpan", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    binding.btnSimpan.isEnabled = true
                }
            },
            Response.ErrorListener {
                Log.d("apierror", it.message.toString())
                Toast.makeText(this, "Tidak dapat terhubung ke server", Toast.LENGTH_SHORT).show()
                binding.btnSimpan.isEnabled = true
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                return params
            }
        }
        q.add(stringRequest)
    }
}