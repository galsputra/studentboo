package com.ubaya.studentboo.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.ubaya.studentboo.R
import com.ubaya.studentboo.adapter.DeadlineAdapter
import com.ubaya.studentboo.databinding.FragmentDeadlineBinding
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.model.DeadlineItem
import com.ubaya.studentboo.util.ApiConfig
import com.ubaya.studentboo.util.DateUtil
import com.ubaya.studentboo.util.SessionManager
import org.json.JSONObject

class DeadlineFragment : Fragment() {
    private lateinit var binding: FragmentDeadlineBinding
    private lateinit var session: SessionManager
    private lateinit var matkulAdapter: ArrayAdapter<Course>

    var courses: ArrayList<Course> = ArrayList()

    var deadlines: ArrayList<DeadlineItem> = ArrayList()

    private var spinnerPertama = true

    private var nomorRequest = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentDeadlineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())

        if (courses.isEmpty()) {
            courses.add(Course(id = 0, nama = getString(R.string.filter_semua_matkul)))
        }
        matkulAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, courses)
        matkulAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnMatkul.adapter = matkulAdapter

        spinnerPertama = true
        binding.spnMatkul.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                if (spinnerPertama) {
                    spinnerPertama = false
                } else {
                    loadDeadlines()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        binding.rgTipe.setOnCheckedChangeListener { radioGroup, id ->
            loadDeadlines()
        }

        binding.chkSembunyikan.setOnClickListener {
            loadDeadlines()
        }
    }

    override fun onResume() {
        super.onResume()
        loadCourses()
        loadDeadlines()
    }

    private fun loadCourses() {
        val q = Volley.newRequestQueue(requireContext())
        val url = ApiConfig.BASE_URL + "get_courses.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                if (!isAdded) return@Listener

                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    // ingat matkul yang sedang dipilih supaya pilihan tidak hilang
                    var idTerpilih = 0
                    val posisiLama = binding.spnMatkul.selectedItemPosition
                    if (posisiLama >= 0 && posisiLama < courses.size) {
                        idTerpilih = courses[posisiLama].id
                    }

                    courses.clear()
                    courses.add(Course(id = 0, nama = getString(R.string.filter_semua_matkul)))

                    val data = obj.getJSONArray("data")
                    for (i in 0 until data.length()) {
                        val c = data.getJSONObject(i)
                        val course = Course(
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
                        courses.add(course)
                    }
                    Log.d("cekisiarray", courses.toString())

                    matkulAdapter.notifyDataSetChanged()

                    for (i in 0 until courses.size) {
                        if (courses[i].id == idTerpilih) {
                            binding.spnMatkul.setSelection(i)
                        }
                    }
                } else {
                    Toast.makeText(
                        requireContext(), obj.getString("message"), Toast.LENGTH_SHORT
                    ).show()
                }
            },
            Response.ErrorListener {
                Log.d("apierror", it.message.toString())
                if (isAdded) {
                    Toast.makeText(
                        requireContext(), "Tidak dapat terhubung ke server", Toast.LENGTH_SHORT
                    ).show()
                }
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

    private fun loadDeadlines() {
        var courseId = 0
        val posisi = binding.spnMatkul.selectedItemPosition
        if (posisi >= 0 && posisi < courses.size) {
            courseId = courses[posisi].id
        }

        val tipe = when (binding.rgTipe.checkedRadioButtonId) {
            R.id.rdoTugas -> "tugas"
            R.id.rdoQuiz -> "quiz"
            R.id.rdoUjian -> "ujian"
            else -> ""
        }

        var hideDone = "0"
        if (binding.chkSembunyikan.isChecked) {
            hideDone = "1"
        }

        nomorRequest++
        val nomorIni = nomorRequest

        val q = Volley.newRequestQueue(requireContext())
        val url = ApiConfig.BASE_URL + "get_deadlines.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                if (!isAdded) return@Listener
                if (nomorIni != nomorRequest) return@Listener

                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    deadlines.clear()

                    val data = obj.getJSONArray("data")
                    for (i in 0 until data.length()) {
                        val o = data.getJSONObject(i)
                        var nilai: Double? = null
                        if (!o.isNull("nilai")) {
                            nilai = o.getDouble("nilai")
                        }
                        var deadline: String? = null
                        if (!o.isNull("deadline")) {
                            deadline = o.getString("deadline")
                        }
                        var materi: String? = null
                        if (!o.isNull("materi")) {
                            materi = o.getString("materi")
                        }
                        var link: String? = null
                        if (!o.isNull("link")) {
                            link = o.getString("link")
                        }

                        deadlines.add(
                            DeadlineItem(
                                o.getInt("item_id"),
                                o.getString("judul"),
                                o.getString("tipe"),
                                o.getInt("course_id"),
                                o.getString("course_nama"),
                                deadline,
                                materi,
                                link,
                                o.getInt("selesai"),
                                nilai
                            )
                        )
                    }
                    Log.d("cekisiarray", deadlines.toString())

                    updateList()
                } else {
                    Toast.makeText(
                        requireContext(), obj.getString("message"), Toast.LENGTH_SHORT
                    ).show()
                }
            },
            Response.ErrorListener {
                Log.d("apierror", it.message.toString())
                if (isAdded) {
                    Toast.makeText(
                        requireContext(), "Tidak dapat terhubung ke server", Toast.LENGTH_SHORT
                    ).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = session.getUserId().toString()
                params["course_id"] = courseId.toString()
                params["tipe"] = tipe
                params["hide_done"] = hideDone
                params["limit"] = "0"
                return params
            }
        }
        q.add(stringRequest)
    }

    fun updateList() {
        val lm = LinearLayoutManager(requireContext())
        with(binding.rvDeadline) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = DeadlineAdapter(deadlines, courses)
        }

        if (deadlines.isEmpty()) {
            binding.txtKosong.visibility = View.VISIBLE
        } else {
            binding.txtKosong.visibility = View.GONE
        }
    }
}