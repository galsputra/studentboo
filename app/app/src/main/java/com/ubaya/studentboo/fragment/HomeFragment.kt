package com.ubaya.studentboo.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.ubaya.studentboo.activity.CourseFormActivity
import com.ubaya.studentboo.adapter.DeadlineAdapter
import com.ubaya.studentboo.adapter.ScheduleAdapter
import com.ubaya.studentboo.databinding.FragmentHomeBinding
import com.ubaya.studentboo.model.ClassSchedule
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.model.DeadlineItem
import com.ubaya.studentboo.util.ApiConfig
import com.ubaya.studentboo.util.DateUtil
import com.ubaya.studentboo.util.SessionManager
import org.json.JSONObject
import java.util.Calendar

class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private lateinit var session: SessionManager

    var courses: ArrayList<Course> = ArrayList()
    var deadlines: ArrayList<DeadlineItem> = ArrayList()
    var schedules: ArrayList<ClassSchedule> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())

        binding.btnTambahMatkul.setOnClickListener {
            val intent = Intent(requireContext(), CourseFormActivity::class.java)
            startActivity(intent)
        }

        binding.btnShare.setOnClickListener {
            bagikanAgenda()
        }
    }

    override fun onResume() {
        super.onResume()
        tampilkanSapaan()
        loadCourses()
        loadDeadlines()
        loadSchedule()
    }

    private fun tampilkanSapaan() {
        binding.txtSapaan.text = "Halo, ${session.getNama()}!"

        val kalender = Calendar.getInstance()
        val hari = DateUtil.namaHariLengkap(DateUtil.todayIndex())
        val tanggal = kalender.get(Calendar.DAY_OF_MONTH)
        val bulan = DateUtil.NAMA_BULAN[kalender.get(Calendar.MONTH)]
        val tahun = kalender.get(Calendar.YEAR)
        binding.txtTanggal.text = "$hari, $tanggal $bulan $tahun"
    }

    private fun getStringOrNull(o: JSONObject, key: String): String? {
        if (o.isNull(key)) {
            return null
        }
        return o.getString(key)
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

                    if (courses.isEmpty()) {
                        binding.cardAjakan.visibility = View.VISIBLE
                    } else {
                        binding.cardAjakan.visibility = View.GONE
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
        val q = Volley.newRequestQueue(requireContext())
        val url = ApiConfig.BASE_URL + "get_deadlines.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                if (!isAdded) return@Listener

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

                        deadlines.add(
                            DeadlineItem(
                                o.getInt("item_id"),
                                o.getString("judul"),
                                o.getString("tipe"),
                                o.getInt("course_id"),
                                o.getString("course_nama"),
                                getStringOrNull(o, "deadline"),
                                getStringOrNull(o, "materi"),
                                getStringOrNull(o, "link"),
                                o.getInt("selesai"),
                                nilai
                            )
                        )
                    }
                    Log.d("cekisiarray", deadlines.toString())

                    updateDeadlineList()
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
                params["course_id"] = "0"
                params["tipe"] = ""
                params["hide_done"] = "1"
                params["limit"] = "3"
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun updateDeadlineList() {
        val lm = LinearLayoutManager(requireContext())
        with(binding.rvDeadlineHome) {
            layoutManager = lm
            adapter = DeadlineAdapter(deadlines, courses)
        }

        if (deadlines.isEmpty()) {
            binding.txtKosongDeadline.visibility = View.VISIBLE
        } else {
            binding.txtKosongDeadline.visibility = View.GONE
        }
    }

    private fun loadSchedule() {
        val q = Volley.newRequestQueue(requireContext())
        val url = ApiConfig.BASE_URL + "get_schedule.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                if (!isAdded) return@Listener

                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    schedules.clear()

                    val data = obj.getJSONArray("data")
                    for (i in 0 until data.length()) {
                        val o = data.getJSONObject(i)
                        schedules.add(
                            ClassSchedule(
                                o.getInt("id"),
                                o.getInt("course_id"),
                                o.getString("course_nama"),
                                o.getInt("hari"),
                                o.getString("jam_mulai"),
                                o.getString("jam_selesai"),
                                getStringOrNull(o, "ruang"),
                                getStringOrNull(o, "link")
                            )
                        )
                    }
                    Log.d("cekisiarray", schedules.toString())

                    updateScheduleList()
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
                params["hari"] = DateUtil.todayIndex().toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun updateScheduleList() {
        val lm = LinearLayoutManager(requireContext())
        with(binding.rvKelasHome) {
            layoutManager = lm
            adapter = ScheduleAdapter(schedules, null)
        }

        if (schedules.isEmpty()) {
            binding.txtKosongKelas.visibility = View.VISIBLE
        } else {
            binding.txtKosongKelas.visibility = View.GONE
        }
    }

    private fun bagikanAgenda() {
        binding.btnShare.isEnabled = false

        val q = Volley.newRequestQueue(requireContext())
        val url = ApiConfig.BASE_URL + "get_deadlines.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                if (!isAdded) return@Listener
                binding.btnShare.isEnabled = true

                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {

                    val sekarang = System.currentTimeMillis()
                    val batas = sekarang + 7 * DateUtil.SATU_HARI

                    val agenda = ArrayList<DeadlineItem>()
                    val data = obj.getJSONArray("data")
                    for (i in 0 until data.length()) {
                        val o = data.getJSONObject(i)
                        val deadline = o.getString("deadline")
                        val millis = DateUtil.parseDeadlineMillis(deadline)

                        if (millis >= sekarang && millis <= batas) {
                            agenda.add(
                                DeadlineItem(
                                    judul = o.getString("judul"),
                                    course_nama = o.getString("course_nama"),
                                    deadline = deadline
                                )
                            )
                        }
                    }
                    Log.d("cekisiarray", agenda.toString())

                    if (agenda.isEmpty()) {
                        Toast.makeText(
                            requireContext(), "Tidak ada agenda 7 hari ke depan", Toast.LENGTH_SHORT
                        ).show()
                        return@Listener
                    }

                    var teks = "Agenda Student-Boo (7 hari ke depan)\n"
                    for (d in agenda) {
                        teks += "• ${d.judul} – ${d.course_nama} — ${DateUtil.formatTanggal(d.deadline)}\n"
                    }
                    teks += "\nDikirim dari Student-Boo"

                    val sendIntent = Intent()
                    sendIntent.action = Intent.ACTION_SEND
                    sendIntent.putExtra(Intent.EXTRA_TEXT, teks)
                    sendIntent.type = "text/plain"

                    startActivity(Intent.createChooser(sendIntent, "Bagikan agenda lewat"))
                } else {
                    Toast.makeText(
                        requireContext(), obj.getString("message"), Toast.LENGTH_SHORT
                    ).show()
                }
            },
            Response.ErrorListener {
                Log.d("apierror", it.message.toString())
                if (isAdded) {
                    binding.btnShare.isEnabled = true
                    Toast.makeText(
                        requireContext(), "Tidak dapat terhubung ke server", Toast.LENGTH_SHORT
                    ).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = session.getUserId().toString()
                params["course_id"] = "0"
                params["tipe"] = ""
                params["hide_done"] = "1"
                params["limit"] = "0"
                return params
            }
        }
        q.add(stringRequest)
    }
}