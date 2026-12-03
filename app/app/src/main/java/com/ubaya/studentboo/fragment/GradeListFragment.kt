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
import com.ubaya.studentboo.adapter.GradeItemAdapter
import com.ubaya.studentboo.databinding.FragmentGradeListBinding
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.model.GradeComponent
import com.ubaya.studentboo.model.GradeGroup
import com.ubaya.studentboo.model.GradeItem
import com.ubaya.studentboo.util.ApiConfig
import org.json.JSONObject

private val ARG_COURSE = "course"

class GradeListFragment : Fragment() {
    private lateinit var binding: FragmentGradeListBinding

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
        binding = FragmentGradeListBinding.inflate(inflater, container, false)
        return binding.root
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

    fun updateList() {
        val currentCourse = course ?: return

        val lm = LinearLayoutManager(requireContext())
        with(binding.rvGrade) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = GradeItemAdapter(items, components, groups, currentCourse)
        }

        if (items.isEmpty()) {
            binding.txtKosong.visibility = View.VISIBLE
        } else {
            binding.txtKosong.visibility = View.GONE
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(course: Course) =
            GradeListFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ARG_COURSE, course)
                }
            }
    }
}