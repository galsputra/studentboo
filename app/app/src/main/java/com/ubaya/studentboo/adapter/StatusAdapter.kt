package com.ubaya.studentboo.adapter

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ubaya.studentboo.activity.ItemDetailActivity
import com.ubaya.studentboo.databinding.ItemStatusBinding
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.model.GradeComponent
import com.ubaya.studentboo.model.GradeGroup
import com.ubaya.studentboo.model.GradeItem
import com.ubaya.studentboo.util.GradeCalculator
import com.ubaya.studentboo.util.StatusHelper

class StatusAdapter(
    val items: ArrayList<GradeItem>,
    val semuaItem: ArrayList<GradeItem>,
    val components: ArrayList<GradeComponent>,
    val groups: ArrayList<GradeGroup>,
    val course: Course
) : RecyclerView.Adapter<StatusAdapter.StatusViewHolder>() {

    class StatusViewHolder(val binding: ItemStatusBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StatusViewHolder {
        val binding = ItemStatusBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return StatusViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: StatusViewHolder, position: Int) {
        val item = items[position]

        var namaKelompok = "?"
        var namaKomponen = "?"
        var bobotEfektif = 0.0

        val komponen = GradeCalculator.findComponent(components, item.component_id)
        if (komponen != null) {
            namaKomponen = komponen.nama
            val kelompok = GradeCalculator.findGroup(groups, komponen.group_id)
            if (kelompok != null) {
                namaKelompok = kelompok.nama
                bobotEfektif = GradeCalculator.effectiveWeight(
                    kelompok, komponen, GradeCalculator.countItems(komponen, semuaItem)
                )
            }
        }

        val label = "$namaKelompok • $namaKomponen"
        val bobotText = GradeCalculator.formatAngka(bobotEfektif * 100, 1) + "%"

        holder.binding.txtJudul.text = item.judul
        holder.binding.txtLabel.text = label

        val materi = item.materi
        if (materi == null || materi == "") {
            holder.binding.txtMateri.text = "Materi belum diisi"
        } else {
            holder.binding.txtMateri.text = "Materi: $materi"
        }

        val nilai = item.nilai
        if (nilai != null) {
            val status = StatusHelper.getStatus(nilai, course.batas_lemah, course.batas_aman)
            holder.binding.txtNilai.text = GradeCalculator.formatAngka(nilai, 2)
            holder.binding.txtNilai.setTextColor(Color.parseColor(StatusHelper.getColor(status)))
            holder.binding.txtBadge.text = status
            holder.binding.txtBadge.setBackgroundResource(StatusHelper.getBadgeResource(status))
        }

        holder.binding.cardStatus.setOnClickListener {
            val intent = Intent(holder.itemView.context, ItemDetailActivity::class.java)
            intent.putExtra(ItemDetailActivity.EXTRA_ITEM, item)
            intent.putExtra(ItemDetailActivity.EXTRA_COURSE, course)
            intent.putExtra(ItemDetailActivity.EXTRA_INFO, "$label • bobot efektif $bobotText")
            holder.itemView.context.startActivity(intent)
        }
    }
}
