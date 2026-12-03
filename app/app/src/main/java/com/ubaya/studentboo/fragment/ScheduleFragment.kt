package com.ubaya.studentboo.fragment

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
import com.google.android.material.tabs.TabLayout
import com.ubaya.studentboo.R
import com.ubaya.studentboo.adapter.ScheduleAdapter
import com.ubaya.studentboo.databinding.FragmentScheduleBinding
import com.ubaya.studentboo.model.ClassSchedule
import com.ubaya.studentboo.util.ApiConfig
import com.ubaya.studentboo.util.DateUtil
import com.ubaya.studentboo.util.SessionManager
import org.json.JSONObject
import android.content.Intent
import com.ubaya.studentboo.activity.ScheduleFormActivity

class ScheduleFragment : Fragment() {
    private lateinit var binding: FragmentScheduleBinding
    private lateinit var session: SessionManager

    var schedules: ArrayList<ClassSchedule> = ArrayList()

    private var hariTerpilih = 1

    private var nomorRequest = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())

        hariTerpilih = 1

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                hariTerpilih = tab!!.position + 1
                loadSchedule(hariTerpilih)
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })

        binding.fabTambah.setOnClickListener {
            val intent = Intent(requireContext(), ScheduleFormActivity::class.java)
            intent.putExtra(ScheduleFormActivity.EXTRA_HARI, hariTerpilih)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()

        val hariIni = DateUtil.namaHariLengkap(DateUtil.todayIndex())
        binding.txtHariIni.text = "${getString(R.string.label_hari_ini)}: $hariIni"

        loadSchedule(hariTerpilih)
    }

    private fun loadSchedule(hari: Int) {
        nomorRequest++
        val nomorIni = nomorRequest

        val q = Volley.newRequestQueue(requireContext())
        val url = ApiConfig.BASE_URL + "get_schedule.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                if (!isAdded) return@Listener
                if (nomorIni != nomorRequest) return@Listener

                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    schedules.clear()

                    val data = obj.getJSONArray("data")
                    for (i in 0 until data.length()) {
                        val o = data.getJSONObject(i)

                        var ruang: String? = null
                        if (!o.isNull("ruang")) {
                            ruang = o.getString("ruang")
                        }
                        var link: String? = null
                        if (!o.isNull("link")) {
                            link = o.getString("link")
                        }

                        schedules.add(
                            ClassSchedule(
                                o.getInt("id"),
                                o.getInt("course_id"),
                                o.getString("course_nama"),
                                o.getInt("hari"),
                                o.getString("jam_mulai"),
                                o.getString("jam_selesai"),
                                ruang,
                                link
                            )
                        )
                    }
                    Log.d("cekisiarray", schedules.toString())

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
                params["hari"] = hari.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    fun deleteSchedule(scheduleId: Int) {
        val q = Volley.newRequestQueue(requireContext())
        val url = ApiConfig.BASE_URL + "delete_schedule.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                if (!isAdded) return@Listener

                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(requireContext(), "Jadwal dihapus", Toast.LENGTH_SHORT).show()
                    loadSchedule(hariTerpilih)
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
                params["schedule_id"] = scheduleId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    fun updateList() {
        val lm = LinearLayoutManager(requireContext())
        with(binding.rvSchedule) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = ScheduleAdapter(schedules, this@ScheduleFragment)
        }

        if (schedules.isEmpty()) {
            binding.txtKosong.visibility = View.VISIBLE
        } else {
            binding.txtKosong.visibility = View.GONE
        }
    }
}