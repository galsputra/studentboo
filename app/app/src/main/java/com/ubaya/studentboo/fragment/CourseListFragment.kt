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
import com.ubaya.studentboo.adapter.CourseAdapter
import com.ubaya.studentboo.databinding.FragmentCourseListBinding
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.util.ApiConfig
import com.ubaya.studentboo.util.SessionManager
import org.json.JSONObject

class CourseListFragment : Fragment() {
    private lateinit var binding: FragmentCourseListBinding
    private lateinit var session: SessionManager

    var courses: ArrayList<Course> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentCourseListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        session = SessionManager(requireContext())

        binding.fabTambah.setOnClickListener {
            val intent = Intent(requireContext(), CourseFormActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadCourses()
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
                return params
            }
        }
        q.add(stringRequest)
    }

    fun deleteCourse(courseId: Int) {
        val q = Volley.newRequestQueue(requireContext())
        val url = ApiConfig.BASE_URL + "delete_course.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                if (!isAdded) return@Listener

                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(requireContext(), "Matkul dihapus", Toast.LENGTH_SHORT).show()
                    loadCourses()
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
                params["course_id"] = courseId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    fun updateList() {
        val lm = LinearLayoutManager(requireContext())
        with(binding.rvCourse) {
            layoutManager = lm
            setHasFixedSize(true)
            adapter = CourseAdapter(courses, this@CourseListFragment)
        }

        if (courses.isEmpty()) {
            binding.txtKosong.visibility = View.VISIBLE
        } else {
            binding.txtKosong.visibility = View.GONE
        }
    }
}
