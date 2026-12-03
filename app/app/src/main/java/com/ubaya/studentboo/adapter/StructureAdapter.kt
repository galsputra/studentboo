package com.ubaya.studentboo.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.ubaya.studentboo.activity.StructureFormActivity
import com.ubaya.studentboo.databinding.ItemComponentBinding
import com.ubaya.studentboo.fragment.StructureFragment
import com.ubaya.studentboo.model.GradeComponent
import com.ubaya.studentboo.model.GradeGroup
import com.ubaya.studentboo.model.GradeItem
import com.ubaya.studentboo.util.GradeCalculator

class StructureAdapter(
    val components: ArrayList<GradeComponent>,
    val groups: ArrayList<GradeGroup>,
    val items: ArrayList<GradeItem>,
    val courseId: Int,
    val fragment: StructureFragment
) : RecyclerView.Adapter<StructureAdapter.StructureViewHolder>() {

    class StructureViewHolder(val binding: ItemComponentBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StructureViewHolder {
        val binding = ItemComponentBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return StructureViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return components.size
    }

    override fun onBindViewHolder(holder: StructureViewHolder, position: Int) {
        val c = components[position]

        var namaKelompok = "?"
        val g = GradeCalculator.findGroup(groups, c.group_id)
        if (g != null) {
            namaKelompok = g.nama
        }

        val jumlahItem = GradeCalculator.countItems(c, items)

        val tipeLabel = when (c.tipe) {
            "tugas" -> "Tugas"
            "quiz" -> "Quiz"
            "ujian" -> "Ujian"
            "project" -> "Project"
            else -> "Lainnya"
        }

        with(holder.binding) {
            txtNamaKomponen.text = c.nama
            txtKelompok.text = "Kelompok: $namaKelompok"
            txtTipe.text = "Tipe: $tipeLabel"
            txtBobot.text = "Bobot dalam kelompok: ${c.bobot}%"
            txtJumlahItem.text = "$jumlahItem item"
        }

        holder.binding.btnEdit.setOnClickListener {
            val intent = Intent(holder.itemView.context, StructureFormActivity::class.java)
            intent.putExtra(StructureFormActivity.EXTRA_COURSE_ID, courseId)
            intent.putExtra(StructureFormActivity.EXTRA_COMPONENT, c)
            holder.itemView.context.startActivity(intent)
        }

        holder.binding.btnDelete.setOnClickListener {
            val builder = AlertDialog.Builder(holder.itemView.context)
            builder.setTitle("Hapus Komponen")
            builder.setMessage(
                "Hapus komponen ${c.nama}? $jumlahItem item dan nilainya akan hilang."
            )

            builder.setPositiveButton("Hapus") { dialog, _ ->
                fragment.deleteComponent(c.id)
                dialog.dismiss()
            }

            builder.setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }

            builder.create().show()
        }
    }
}