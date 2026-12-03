package com.ubaya.studentboo.activity

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.ubaya.studentboo.R
import com.ubaya.studentboo.databinding.ActivityCourseFormBinding
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.util.ApiConfig
import com.ubaya.studentboo.util.SessionManager
import org.json.JSONObject

class CourseFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_COURSE = "course"
    }

    private lateinit var binding: ActivityCourseFormBinding
    private lateinit var session: SessionManager

    private var course: Course? = null
    private val sksItems = arrayOf("1", "2", "3", "4")
    private val nisbiItems = arrayOf("A", "AB", "B", "BC", "C")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        val sksAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, sksItems)
        sksAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnSks.adapter = sksAdapter

        val nisbiAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, nisbiItems)
        nisbiAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnTarget.adapter = nisbiAdapter

        binding.spnSks.setSelection(sksItems.indexOf("3"))
        binding.spnTarget.setSelection(nisbiItems.indexOf("A"))
        binding.edtPertemuan.setText("14")
        binding.edtLemah.setText("55")
        binding.edtAman.setText("75")
        binding.rdoNtsNas.isChecked = true

        val editCourse = intent.getSerializableExtra(EXTRA_COURSE) as Course?
        course = editCourse
        if (editCourse != null) {
            binding.txtJudul.text = getString(R.string.form_judul_ubah)

            binding.edtNama.setText(editCourse.nama)
            binding.edtPertemuan.setText(editCourse.jumlah_pertemuan.toString())
            binding.edtLemah.setText(editCourse.batas_lemah.toString())
            binding.edtAman.setText(editCourse.batas_aman.toString())
            binding.spnSks.setSelection(sksItems.indexOf(editCourse.sks.toString()))
            binding.spnTarget.setSelection(nisbiItems.indexOf(editCourse.target_nisbi))

            binding.labelTemplate.visibility = View.GONE
            binding.rgTemplate.visibility = View.GONE
        }

        binding.btnSimpan.setOnClickListener {
            val nama = binding.edtNama.text.toString().trim()
            val pertemuanText = binding.edtPertemuan.text.toString().trim()
            val lemahText = binding.edtLemah.text.toString().trim()
            val amanText = binding.edtAman.text.toString().trim()

            if (nama.isEmpty() || pertemuanText.isEmpty() || lemahText.isEmpty() || amanText.isEmpty()) {
                Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show()
            } else {
                val pertemuan = pertemuanText.toInt()
                val lemah = lemahText.toInt()
                val aman = amanText.toInt()

                if (pertemuan < 1 || pertemuan > 30) {
                    Toast.makeText(this, "Jumlah pertemuan harus 1 sampai 30", Toast.LENGTH_SHORT).show()
                } else if (lemah <= 0 || lemah >= aman || aman > 100) {
                    Toast.makeText(
                        this, "Batas harus: 0 < Lemah < Aman <= 100", Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val sks = binding.spnSks.selectedItem.toString()
                    val target = binding.spnTarget.selectedItem.toString()
                    val template = if (binding.rgTemplate.checkedRadioButtonId == R.id.rdoNtsNas) 1 else 0

                    saveCourse(nama, sks, pertemuan, target, lemah, aman, template)
                }
            }
        }
    }

    private fun saveCourse(
        nama: String, sks: String, pertemuan: Int,
        target: String, lemah: Int, aman: Int, template: Int
    ) {
        val editCourse = course
        val url = if (editCourse == null) {
            ApiConfig.BASE_URL + "add_course.php"
        } else {
            ApiConfig.BASE_URL + "update_course.php"
        }

        binding.btnSimpan.isEnabled = false

        val q = Volley.newRequestQueue(this)
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    if (editCourse == null) {
                        Toast.makeText(this, "Matkul berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Matkul berhasil diubah", Toast.LENGTH_SHORT).show()
                    }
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
                val params = HashMap<String, String>()
                if (editCourse == null) {
                    params["user_id"] = session.getUserId().toString()
                    params["template"] = template.toString()
                } else {
                    params["course_id"] = editCourse.id.toString()
                }
                params["nama"] = nama
                params["sks"] = sks
                params["jumlah_pertemuan"] = pertemuan.toString()
                params["target_nisbi"] = target
                params["batas_lemah"] = lemah.toString()
                params["batas_aman"] = aman.toString()
                return params
            }
        }
        q.add(stringRequest)
    }
}