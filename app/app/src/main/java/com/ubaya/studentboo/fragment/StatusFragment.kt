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
import com.ubaya.studentboo.R
import com.ubaya.studentboo.adapter.StatusAdapter
import com.ubaya.studentboo.databinding.FragmentStatusBinding
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.model.GradeComponent
import com.ubaya.studentboo.model.GradeGroup
import com.ubaya.studentboo.model.GradeItem
import com.ubaya.studentboo.util.ApiConfig
import com.ubaya.studentboo.util.StatusHelper
import org.json.JSONObject

private val ARG_COURSE = "course"

class StatusFragment : Fragment() {
    private lateinit var binding: FragmentStatusBinding

    private var course: Course? = null

    var groups: ArrayList<GradeGroup> = ArrayList()
    var components: ArrayList<GradeComponent> = ArrayList()
    var items: ArrayList<GradeItem> = ArrayList()

    var itemBernilai: ArrayList<GradeItem> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            course = it.getSerializable(ARG_COURSE) as Course
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentStatusBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.rgStatus.setOnCheckedChangeListener { radioGroup, id ->
            tampilkanDaftar()
        }
    }

    override fun onResume() {
        super.onResume()
        loadStructure()
    }

    private fun loadStructure() {
        val currentCourse = course ?: return

        val q = Volley.newRequestQueue(requireContext())
        val url = ApiConfig.BASE_URL + "get_structure.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                if (!isAdded) return@Listener

                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    groups.clear()
                    components.clear()
                    items.clear()

                    val arrGroups = obj.getJSONArray("groups")
                    for (i in 0 until arrGroups.length()) {
                        val g = arrGroups.getJSONObject(i)
                        groups.add(
                            GradeGroup(
                                g.getInt("id"),
                                g.getString("nama"),
                                g.getInt("bobot")
                            )
                        )
                    }

                    val arrComponents = obj.getJSONArray("components")
                    for (i in 0 until arrComponents.length()) {
                        val k = arrComponents.getJSONObject(i)
                        components.add(
                            GradeComponent(
                                k.getInt("id"),
                                k.getInt("group_id"),
                                k.getString("nama"),
                                k.getString("tipe"),
                                k.getInt("bobot"),
                                k.getInt("jumlah_item")
                            )
                        )
                    }

                    val arrItems = obj.getJSONArray("items")
                    for (i in 0 until arrItems.length()) {
                        val o = arrItems.getJSONObject(i)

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

                        items.add(
                            GradeItem(
                                o.getInt("id"),
                                o.getInt("component_id"),
                                o.getString("judul"),
                                o.getInt("urutan"),
                                nilai,
                                deadline,
                                materi,
                                link,
                                o.getInt("selesai")
                            )
                        )
                    }
                    Log.d("cekisiarray", "groups=${groups.size} components=${components.size} items=${items.size}")

                    hitungStatus()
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
                params["course_id"] = currentCourse.id.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun urutkanNilai(daftar: ArrayList<GradeItem>) {
        for (i in 0 until daftar.size - 1) {
            for (j in 0 until daftar.size - 1 - i) {
                val a = daftar[j].nilai ?: 0.0
                val b = daftar[j + 1].nilai ?: 0.0
                if (a > b) {
                    val temp = daftar[j]
                    daftar[j] = daftar[j + 1]
                    daftar[j + 1] = temp
                }
            }
        }
    }

    private fun hitungStatus() {
        val currentCourse = course ?: return

        itemBernilai.clear()
        for (item in items) {
            if (item.nilai != null) {
                itemBernilai.add(item)
            }
        }

        urutkanNilai(itemBernilai)

        var jumlahAman = 0
        var jumlahKurang = 0
        var jumlahLemah = 0
        for (item in itemBernilai) {
            val nilai = item.nilai ?: 0.0
            val status = StatusHelper.getStatus(nilai, currentCourse.batas_lemah, currentCourse.batas_aman)
            if (status == StatusHelper.AMAN) {
                jumlahAman++
            } else if (status == StatusHelper.KURANG) {
                jumlahKurang++
            } else {
                jumlahLemah++
            }
        }

        binding.txtJumlahAman.text = jumlahAman.toString()
        binding.txtJumlahKurang.text = jumlahKurang.toString()
        binding.txtJumlahLemah.text = jumlahLemah.toString()

        tampilkanDaftar()
    }

    private fun tampilkanDaftar() {
        val currentCourse = course ?: return

        val idFilter = binding.rgStatus.checkedRadioButtonId

        val tampil: ArrayList<GradeItem> = ArrayList()
        for (item in itemBernilai) {
            val nilai = item.nilai ?: 0.0
            val status = StatusHelper.getStatus(nilai, currentCourse.batas_lemah, currentCourse.batas_aman)

            var cocok = true
            if (idFilter == R.id.rdoAman) {
                cocok = (status == StatusHelper.AMAN)
            } else if (idFilter == R.id.rdoKurang) {
                cocok = (status == StatusHelper.KURANG)
            } else if (idFilter == R.id.rdoLemah) {
                cocok = (status == StatusHelper.LEMAH)
            } else if (idFilter == R.id.rdoReview) {
                cocok = (status == StatusHelper.LEMAH || status == StatusHelper.KURANG)
            }

            if (cocok) {
                tampil.add(item)
            }
        }

        val lm = LinearLayoutManager(requireContext())
        with(binding.rvStatus) {
            layoutManager = lm
            adapter = StatusAdapter(tampil, items, components, groups, currentCourse)
        }

        if (itemBernilai.size == 0) {
            binding.txtKosong.text = "Belum ada nilai yang masuk."
            binding.txtKosong.visibility = View.VISIBLE
        } else if (tampil.size == 0) {
            binding.txtKosong.text = "Tidak ada item pada filter ini."
            binding.txtKosong.visibility = View.VISIBLE
        } else {
            binding.txtKosong.visibility = View.GONE
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(course: Course) =
            StatusFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ARG_COURSE, course)
                }
            }
    }
}
