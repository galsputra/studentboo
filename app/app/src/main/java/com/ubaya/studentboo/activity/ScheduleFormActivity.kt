package com.ubaya.studentboo.activity

import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.ubaya.studentboo.databinding.ActivityScheduleFormBinding
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.util.ApiConfig
import com.ubaya.studentboo.util.DateUtil
import com.ubaya.studentboo.util.SessionManager
import org.json.JSONObject

class ScheduleFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_HARI = "hari"
    }

    private lateinit var binding: ActivityScheduleFormBinding
    private lateinit var session: SessionManager
    private lateinit var matkulAdapter: ArrayAdapter<Course>

    private val courses = ArrayList<Course>()

    private val hariList = arrayOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")

    private val jamList = ArrayList<String>()
    private val menitList = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScheduleFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        matkulAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, courses)
        matkulAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnMatkul.adapter = matkulAdapter

        val hariAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, hariList)
        hariAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnHari.adapter = hariAdapter

        var hariAwal = intent.getIntExtra(EXTRA_HARI, DateUtil.todayIndex())
        if (hariAwal < 1 || hariAwal > 7) {
            hariAwal = DateUtil.todayIndex()
        }
        binding.spnHari.setSelection(hariAwal - 1)

        buildLists()
        pasangSpinner(binding.spnJamMulai, jamList)
        pasangSpinner(binding.spnMenitMulai, menitList)
        pasangSpinner(binding.spnJamSelesai, jamList)
        pasangSpinner(binding.spnMenitSelesai, menitList)

        binding.spnJamMulai.setSelection(jamList.indexOf("08"))
        binding.spnMenitMulai.setSelection(menitList.indexOf("00"))
        binding.spnJamSelesai.setSelection(jamList.indexOf("09"))
        binding.spnMenitSelesai.setSelection(menitList.indexOf("00"))

        loadCourses()

        binding.btnSimpan.setOnClickListener {
            simpanJadwal()
        }
    }

    private fun buildLists() {
        for (j in 0..23) {
            jamList.add(DateUtil.duaDigit(j))
        }
        for (m in 0..55 step 5) {
            menitList.add(DateUtil.duaDigit(m))
        }
    }

    private fun pasangSpinner(spinner: Spinner, data: ArrayList<String>) {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, data)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = adapter
    }

    private fun loadCourses() {
        val q = Volley.newRequestQueue(this)
        val url = ApiConfig.BASE_URL + "get_courses.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    courses.clear()

                    val data = obj.getJSONArray("data")
                    for (i in 0 until data.length()) {
                        val c = data.getJSONObject(i)
                        courses.add(
                            Course(
                                c.getInt("id"),
                                c.getString("nama"),
                                c.getInt("sks"),
                                c.getInt("jumlah_pertemuan"),
                                c.getString("target_nisbi"),
                                c.getInt("batas_lemah"),
                                c.getInt("batas_aman"),
                                c.getInt("total_item"),
                                c.getInt("item_terisi"),
                                c.getInt("jumlah_lemah")
                            )
                        )
                    }
                    Log.d("cekisiarray", courses.toString())

                    matkulAdapter.notifyDataSetChanged()

                    if (courses.isEmpty()) {
                        Toast.makeText(
                            this, "Belum ada mata kuliah. Tambahkan matkul dulu.", Toast.LENGTH_LONG
                        ).show()
                    }
                } else {
                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                }
            },
            Response.ErrorListener {
                Log.d("apierror", it.message.toString())
                Toast.makeText(this, "Tidak dapat terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = session.getUserId().toString()
                return params
            }
        }
        q.add(stringRequest)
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

    private fun simpanJadwal() {
        if (courses.isEmpty()) {
            Toast.makeText(this, "Matkul wajib dipilih. Tambahkan matkul dulu.", Toast.LENGTH_SHORT).show()
            return
        }
        val course = courses[binding.spnMatkul.selectedItemPosition]

        val hari = binding.spnHari.selectedItemPosition + 1

        val jamMulai = jamList[binding.spnJamMulai.selectedItemPosition]
        val menitMulai = menitList[binding.spnMenitMulai.selectedItemPosition]
        val jamSelesai = jamList[binding.spnJamSelesai.selectedItemPosition]
        val menitSelesai = menitList[binding.spnMenitSelesai.selectedItemPosition]

        val totalMulai = jamMulai.toInt() * 60 + menitMulai.toInt()
        val totalSelesai = jamSelesai.toInt() * 60 + menitSelesai.toInt()
        if (totalSelesai <= totalMulai) {
            Toast.makeText(this, "Jam selesai harus lebih besar dari jam mulai", Toast.LENGTH_SHORT).show()
            return
        }

        val ruang = binding.edtRuang.text.toString().trim()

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

        val jamMulaiText = "$jamMulai:$menitMulai:00"
        val jamSelesaiText = "$jamSelesai:$menitSelesai:00"

        val params = HashMap<String, String>()
        params["user_id"] = session.getUserId().toString()
        params["course_id"] = course.id.toString()
        params["hari"] = hari.toString()
        params["jam_mulai"] = jamMulaiText
        params["jam_selesai"] = jamSelesaiText
        params["ruang"] = ruang
        params["link"] = link

        cekBentrok(params)
    }

    private fun cekBentrok(params: HashMap<String, String>) {
        binding.btnSimpan.isEnabled = false

        val mulaiBaru = params["jam_mulai"].toString()
        val selesaiBaru = params["jam_selesai"].toString()
        val hariBaru = params["hari"].toString()

        val q = Volley.newRequestQueue(this)
        val url = ApiConfig.BASE_URL + "get_schedule.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    var namaBentrok = ""

                    val data = obj.getJSONArray("data")
                    for (i in 0 until data.length()) {
                        val o = data.getJSONObject(i)
                        val mulaiLama = o.getString("jam_mulai")
                        val selesaiLama = o.getString("jam_selesai")

                        if (mulaiBaru < selesaiLama && selesaiBaru > mulaiLama) {
                            namaBentrok = o.getString("course_nama")
                        }
                    }

                    if (namaBentrok != "") {
                        Toast.makeText(
                            this, "Jadwal bentrok dengan $namaBentrok", Toast.LENGTH_LONG
                        ).show()
                        binding.btnSimpan.isEnabled = true
                    } else {
                        kirimJadwal(params)
                    }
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
                val p = HashMap<String, String>()
                p["user_id"] = session.getUserId().toString()
                p["hari"] = hariBaru
                return p
            }
        }
        q.add(stringRequest)
    }

    private fun kirimJadwal(params: HashMap<String, String>) {
        val q = Volley.newRequestQueue(this)
        val url = ApiConfig.BASE_URL + "add_schedule.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, "Jadwal berhasil ditambahkan", Toast.LENGTH_SHORT).show()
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