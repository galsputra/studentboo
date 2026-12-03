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
import com.ubaya.studentboo.databinding.ActivityStructureFormBinding
import com.ubaya.studentboo.model.GradeComponent
import com.ubaya.studentboo.model.GradeGroup
import com.ubaya.studentboo.util.ApiConfig
import com.ubaya.studentboo.util.GradeCalculator
import org.json.JSONObject

class StructureFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_COURSE_ID = "course_id"
        const val EXTRA_COMPONENT = "component"
    }

    private lateinit var binding: ActivityStructureFormBinding

    private var courseId = 0
    private var component: GradeComponent? = null

    private var groups: ArrayList<GradeGroup> = ArrayList()
    private var components: ArrayList<GradeComponent> = ArrayList()

    private val tipeLabels = arrayOf("Tugas", "Quiz", "Ujian", "Project", "Lainnya")
    private val tipeValues = arrayOf("tugas", "quiz", "ujian", "project", "lainnya")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStructureFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        courseId = intent.getIntExtra(EXTRA_COURSE_ID, 0)
        component = intent.getSerializableExtra(EXTRA_COMPONENT) as GradeComponent?

        val tipeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, tipeLabels)
        tipeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnTipe.adapter = tipeAdapter

        binding.rdoKelompok.setOnClickListener { usingKelompok() }
        binding.rdoKomponen.setOnClickListener { usingKomponen() }

        binding.rdoKelompok.isChecked = true
        usingKelompok()

        binding.btnSimpan.setOnClickListener {
            if (binding.rdoKelompok.isChecked) {
                saveKelompok()
            } else {
                saveKomponen()
            }
        }

        loadStructure()
    }


    private fun usingKelompok() {
        binding.grupKelompok.visibility = View.VISIBLE
        binding.grupKomponen.visibility = View.GONE
    }

    private fun usingKomponen() {
        if (groups.size == 0) {
            Toast.makeText(this, "Tambahkan kelompok dulu", Toast.LENGTH_SHORT).show()
            binding.rdoKelompok.isChecked = true
            usingKelompok()
        } else {
            binding.grupKelompok.visibility = View.GONE
            binding.grupKomponen.visibility = View.VISIBLE
        }
    }


    private fun loadStructure() {
        val q = Volley.newRequestQueue(this)
        val url = ApiConfig.BASE_URL + "get_structure.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    groups.clear()
                    components.clear()

                    val arrGroups = obj.getJSONArray("groups")
                    for (i in 0 until arrGroups.length()) {
                        val g = arrGroups.getJSONObject(i)
                        groups.add(
                            GradeGroup(g.getInt("id"), g.getString("nama"), g.getInt("bobot"))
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

                    onStructureLoaded()
                } else {
                    Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    finish()
                }
            },
            Response.ErrorListener {
                Log.d("apierror", it.message.toString())
                Toast.makeText(this, "Tidak dapat terhubung ke server", Toast.LENGTH_SHORT).show()
                finish()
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

    private fun onStructureLoaded() {
        val groupAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, groups)
        groupAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spnKelompok.adapter = groupAdapter

        val edit = component
        if (edit != null) {
            binding.txtJudul.text = getString(R.string.struktur_form_ubah)

            binding.labelMode.visibility = View.GONE
            binding.rgMode.visibility = View.GONE
            binding.rdoKomponen.isChecked = true
            usingKomponen()

            val g = GradeCalculator.findGroup(groups, edit.group_id)
            if (g != null) {
                binding.spnKelompok.setSelection(groups.indexOf(g))
            }
            binding.spnTipe.setSelection(tipeValues.indexOf(edit.tipe))
            binding.edtNamaKomponen.setText(edit.nama)
            binding.edtBobotKomponen.setText(edit.bobot.toString())
            binding.edtJumlahItem.setText(edit.jumlah_item.toString())

            binding.spnKelompok.isEnabled = false
            binding.edtJumlahItem.isEnabled = false
        }

        binding.layoutForm.visibility = View.VISIBLE
    }


    private fun saveKelompok() {
        val nama = binding.edtNamaKelompok.text.toString().trim()
        val bobotText = binding.edtBobotKelompok.text.toString().trim()

        if (nama.isEmpty() || bobotText.isEmpty()) {
            Toast.makeText(this, "Nama dan bobot kelompok wajib diisi", Toast.LENGTH_SHORT).show()
        } else {
            val bobot = bobotText.toInt()
            if (bobot < 1 || bobot > 100) {
                Toast.makeText(this, "Bobot harus 1 sampai 100", Toast.LENGTH_SHORT).show()
            } else {
                val params = HashMap<String, String>()
                params["course_id"] = courseId.toString()
                params["nama"] = nama
                params["bobot"] = bobot.toString()

                sendSave(
                    ApiConfig.BASE_URL + "add_group.php", params,
                    "Kelompok berhasil ditambahkan"
                )
            }
        }
    }


    private fun saveKomponen() {
        val nama = binding.edtNamaKomponen.text.toString().trim()
        val bobotText = binding.edtBobotKomponen.text.toString().trim()
        val jumlahText = binding.edtJumlahItem.text.toString().trim()

        if (nama.isEmpty() || bobotText.isEmpty() || jumlahText.isEmpty()) {
            Toast.makeText(this, "Semua field komponen wajib diisi", Toast.LENGTH_SHORT).show()
        } else {
            val bobot = bobotText.toInt()
            val jumlah = jumlahText.toInt()

            if (bobot < 1 || bobot > 100) {
                Toast.makeText(this, "Bobot harus 1 sampai 100", Toast.LENGTH_SHORT).show()
            } else if (jumlah < 1 || jumlah > 20) {
                Toast.makeText(this, "Jumlah item harus 1 sampai 20", Toast.LENGTH_SHORT).show()
            } else {
                val group = binding.spnKelompok.selectedItem as GradeGroup
                val edit = component

                var totalLain = 0
                for (k in components) {
                    if (k.group_id == group.id) {
                        if (edit == null || k.id != edit.id) {
                            totalLain += k.bobot
                        }
                    }
                }
                val totalBaru = totalLain + bobot

                if (totalBaru > 100) {
                    Toast.makeText(
                        this,
                        "Total bobot komponen di ${group.nama} jadi $totalBaru% (maksimal 100%)",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    var pesan = "Komponen berhasil disimpan"
                    if (totalBaru < 100) {
                        pesan += " (peringatan: total bobot ${group.nama} baru $totalBaru%)"
                    }

                    val tipe = tipeValues[binding.spnTipe.selectedItemPosition]
                    val params = HashMap<String, String>()
                    val url: String

                    if (edit == null) {
                        url = ApiConfig.BASE_URL + "add_component.php"
                        params["course_id"] = courseId.toString()
                        params["group_id"] = group.id.toString()
                        params["jumlah_item"] = jumlah.toString()
                    } else {
                        url = ApiConfig.BASE_URL + "update_component.php"
                        params["component_id"] = edit.id.toString()
                    }
                    params["nama"] = nama
                    params["tipe"] = tipe
                    params["bobot"] = bobot.toString()

                    sendSave(url, params, pesan)
                }
            }
        }
    }


    private fun sendSave(url: String, params: HashMap<String, String>, pesanSukses: String) {
        binding.btnSimpan.isEnabled = false

        val q = Volley.newRequestQueue(this)
        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener<String> {
                Log.d("apiresult", it)
                val obj = JSONObject(it)
                if (obj.getString("result") == "SUCCESS") {
                    Toast.makeText(this, pesanSukses, Toast.LENGTH_LONG).show()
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