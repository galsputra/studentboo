package com.ubaya.studentboo.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ubaya.studentboo.activity.ItemDetailActivity
import com.ubaya.studentboo.databinding.ItemGradeBinding
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.model.GradeComponent
import com.ubaya.studentboo.model.GradeGroup
import com.ubaya.studentboo.model.GradeItem
import com.ubaya.studentboo.util.DateUtil
import com.ubaya.studentboo.util.GradeCalculator
import com.ubaya.studentboo.util.StatusHelper

class GradeItemAdapter(
    val items: ArrayList<GradeItem>,
    val components: ArrayList<GradeComponent>,
    val groups: ArrayList<GradeGroup>,
    val course: Course
) : RecyclerView.Adapter<GradeItemAdapter.GradeViewHolder>() {

    class GradeViewHolder(val binding: ItemGradeBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GradeViewHolder {
        val binding = ItemGradeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GradeViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: GradeViewHolder, position: Int) {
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
                    kelompok, komponen, GradeCalculator.countItems(komponen, items)
                )
            }
        }

        val label = "$namaKelompok • $namaKomponen"
        val bobotText = GradeCalculator.formatAngka(bobotEfektif * 100, 1) + "%"

        with(holder.binding) {
            txtJudul.text = item.judul
            txtLabel.text = label
            txtBobot.text = "Bobot efektif $bobotText"

            txtNilai.text = item.nilai?.let { GradeCalculator.formatAngka(it, 2) } ?: "—"
        }

        val nilai = item.nilai
        if (nilai != null) {
            val status = StatusHelper.getStatus(nilai, course.batas_lemah, course.batas_aman)
            holder.binding.txtBadge.visibility = View.VISIBLE
            holder.binding.txtBadge.text = status
            holder.binding.txtBadge.setBackgroundResource(StatusHelper.getBadgeResource(status))
        } else {
            holder.binding.txtBadge.visibility = View.GONE
        }

        if (item.deadline != null) {
            holder.binding.layoutDeadline.visibility = View.VISIBLE
            holder.binding.txtDeadline.text = DateUtil.formatTampil(item.deadline)
        } else {
            holder.binding.layoutDeadline.visibility = View.GONE
        }

        holder.binding.cardGrade.setOnClickListener {
            val intent = Intent(holder.itemView.context, ItemDetailActivity::class.java)
            intent.putExtra(ItemDetailActivity.EXTRA_ITEM, item)
            intent.putExtra(ItemDetailActivity.EXTRA_COURSE, course)
            intent.putExtra(ItemDetailActivity.EXTRA_INFO, "$label • bobot efektif $bobotText")
            holder.itemView.context.startActivity(intent)
        }
    }
}
