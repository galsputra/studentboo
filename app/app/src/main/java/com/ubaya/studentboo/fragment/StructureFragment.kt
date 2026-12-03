package com.ubaya.studentboo.fragment

import android.content.Intent
import android.graphics.Color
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
import com.ubaya.studentboo.activity.StructureFormActivity
import com.ubaya.studentboo.adapter.StructureAdapter
import com.ubaya.studentboo.databinding.FragmentStructureBinding
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.model.GradeComponent
import com.ubaya.studentboo.model.GradeGroup
import com.ubaya.studentboo.model.GradeItem
import com.ubaya.studentboo.util.ApiConfig
import org.json.JSONObject

private val ARG_COURSE = "course"

class StructureFragment : Fragment() {
    private lateinit var binding: FragmentStructureBinding

    private var course: Course? = null

    var groups: ArrayList<GradeGroup> = ArrayList()
    var components: ArrayList<GradeComponent> = ArrayList()
    var items: ArrayList<GradeItem> = ArrayList()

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
        binding = FragmentStructureBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.fabTambah.setOnClickListener {
            val intent = Intent(requireContext(), StructureFormActivity::class.java)
            intent.putExtra(StructureFormActivity.EXTRA_COURSE_ID, course?.id ?: 0)
            startActivity(intent)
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
                params["course_id"] = currentCourse.id.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    fun deleteComponent(componentId: Int) {
        val q = Volley.newRequestQueue(requireContext())
        val url = ApiConfig.BASE_URL + "delete_component.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                if (!isAdded) return@Listener

                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(requireContext(), "Komponen dihapus", Toast.LENGTH_SHORT).show()
                    loadStructure()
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
                params["component_id"] = componentId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    fun updateList() {
        val lm = LinearLayoutManager(requireContext())
        with(binding.rvStructure) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = StructureAdapter(
                components, groups, items, course?.id ?: 0, this@StructureFragment
            )
        }

        if (components.isEmpty()) {
            binding.txtKosong.visibility = View.VISIBLE
        } else {
            binding.txtKosong.visibility = View.GONE
        }

        updateSummary()
    }

    private fun updateSummary() {
        val merah = Color.parseColor("#C62828")
        val hijau = Color.parseColor("#2E7D32")

        if (groups.size == 0) {
            binding.txtRingkasanBobot.text = "Belum ada kelompok nilai"
            binding.txtRingkasanBobot.setTextColor(merah)
            binding.txtBobotKelompok.visibility = View.GONE
            return
        }

        var teks = "Kelompok: "
        var totalKelompok = 0
        for (i in 0 until groups.size) {
            if (i > 0) {
                teks += " + "
            }
            teks += "${groups[i].nama} ${groups[i].bobot}%"
            totalKelompok += groups[i].bobot
        }
        if (totalKelompok == 100) {
            teks += " = 100% ✓"
            binding.txtRingkasanBobot.setTextColor(hijau)
        } else {
            teks += " = $totalKelompok% ✗"
            binding.txtRingkasanBobot.setTextColor(merah)
        }
        binding.txtRingkasanBobot.text = teks

        var teksKelompok = ""
        var semuaLengkap = true
        for (i in 0 until groups.size) {
            val g = groups[i]

            var total = 0
            for (k in components) {
                if (k.group_id == g.id) {
                    total += k.bobot
                }
            }

            if (i > 0) {
                teksKelompok += " · "
            }
            if (total == 100) {
                teksKelompok += "${g.nama}: 100% ✓"
            } else if (total < 100) {
                semuaLengkap = false
                teksKelompok += "${g.nama}: $total% ✗ (kurang ${100 - total}%)"
            } else {
                semuaLengkap = false
                teksKelompok += "${g.nama}: $total% ✗ (lebih ${total - 100}%)"
            }
        }
        binding.txtBobotKelompok.visibility = View.VISIBLE
        binding.txtBobotKelompok.text = teksKelompok
        if (semuaLengkap) {
            binding.txtBobotKelompok.setTextColor(hijau)
        } else {
            binding.txtBobotKelompok.setTextColor(merah)
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(course: Course) =
            StructureFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ARG_COURSE, course)
                }
            }
    }
}
