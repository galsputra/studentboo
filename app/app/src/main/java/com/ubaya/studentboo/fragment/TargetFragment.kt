package com.ubaya.studentboo.fragment

import android.graphics.Color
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
import com.ubaya.studentboo.adapter.RemainingAdapter
import com.ubaya.studentboo.databinding.FragmentTargetBinding
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.model.GradeComponent
import com.ubaya.studentboo.model.GradeGroup
import com.ubaya.studentboo.model.GradeItem
import com.ubaya.studentboo.model.TargetResult
import com.ubaya.studentboo.util.ApiConfig
import com.ubaya.studentboo.util.GradeCalculator
import com.ubaya.studentboo.util.StatusHelper
import org.json.JSONObject

private val ARG_COURSE = "course"

class TargetFragment : Fragment() {
    private lateinit var binding: FragmentTargetBinding

    private var course: Course? = null

    var groups: ArrayList<GradeGroup> = ArrayList()
    var components: ArrayList<GradeComponent> = ArrayList()
    var items: ArrayList<GradeItem> = ArrayList()

    private var dataSiap = false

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
        binding = FragmentTargetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val labels = GradeCalculator.NISBI_LABELS
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, labels)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnTarget.adapter = adapter

        val targetAwal = course?.target_nisbi ?: "A"
        for (i in 0 until labels.size) {
            if (labels[i] == targetAwal) {
                binding.spnTarget.setSelection(i)
            }
        }

        binding.spnTarget.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: View?, position: Int, id: Long
            ) {
                if (dataSiap) {
                    hitung()
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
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

                    dataSiap = true
                    hitung()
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

    private fun hitung() {
        val nisbi = GradeCalculator.NISBI_LABELS[binding.spnTarget.selectedItemPosition]
        val hasil = GradeCalculator.calculate(groups, components, items, nisbi)

        Log.d(
            "cektarget",
            "Target $nisbi | status=${hasil.status} | K=${hasil.kebutuhan} | ${hasil.pesan}"
        )
        tampilkan(hasil)
    }

    private fun statusWarna(hasil: TargetResult): String {
        if (hasil.status == GradeCalculator.STATUS_PASTI) {
            return StatusHelper.AMAN
        } else if (hasil.status == GradeCalculator.STATUS_MUSTAHIL) {
            return StatusHelper.LEMAH
        } else if (hasil.status == GradeCalculator.STATUS_SELESAI) {
            if (hasil.naAkhir + 0.000001 >= hasil.ambang) {
                return StatusHelper.AMAN
            } else {
                return StatusHelper.LEMAH
            }
        } else {
            return StatusHelper.KURANG
        }
    }

    private fun tampilkan(hasil: TargetResult) {
        if (!hasil.valid) {
            binding.cardPeringatan.visibility = View.VISIBLE
            binding.txtPeringatan.text = hasil.pesan
            binding.cardRingkasan.visibility = View.GONE
            binding.cardHasil.visibility = View.GONE
            binding.txtJudulSisa.visibility = View.GONE
            binding.rvRemaining.visibility = View.GONE
            return
        }

        binding.cardPeringatan.visibility = View.GONE
        binding.cardRingkasan.visibility = View.VISIBLE
        binding.cardHasil.visibility = View.VISIBLE

        var teksRata = "belum ada nilai"
        if (hasil.bobotTerisi > 0.0) {
            teksRata = GradeCalculator.formatAngka(hasil.rataSementara, 1)
        }
        val teksR = GradeCalculator.formatAngka(hasil.bobotTersisa * 100, 1)

        binding.txtPoin.text = "Poin terkumpul (P): ${GradeCalculator.formatAngka(hasil.poin, 3)}"
        binding.txtRataRata.text = "Rata-rata sementara: $teksRata"
        binding.txtBobotTersisa.text = "Bobot tersisa (R): $teksR%"
        binding.txtAmbang.text =
            "Ambang nisbi ${hasil.targetNisbi}: ${GradeCalculator.formatAngka(hasil.ambang, 1)}"

        binding.txtHasil.text = hasil.pesan
        binding.txtHasil.setTextColor(Color.parseColor(StatusHelper.getColor(statusWarna(hasil))))

        if (hasil.itemTersisa.size == 0) {
            binding.txtJudulSisa.visibility = View.GONE
            binding.rvRemaining.visibility = View.GONE
        } else {
            binding.txtJudulSisa.visibility = View.VISIBLE
            binding.rvRemaining.visibility = View.VISIBLE

            val lm = LinearLayoutManager(requireContext())
            with(binding.rvRemaining) {
                layoutManager = lm
                adapter = RemainingAdapter(hasil.itemTersisa)
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(course: Course) =
            TargetFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ARG_COURSE, course)
                }
            }
    }
}
