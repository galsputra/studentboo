package com.ubaya.studentboo.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ubaya.studentboo.databinding.ItemRemainingBinding
import com.ubaya.studentboo.model.RemainingItem
import com.ubaya.studentboo.util.GradeCalculator

class RemainingAdapter(
    val items: ArrayList<RemainingItem>
) : RecyclerView.Adapter<RemainingAdapter.RemainingViewHolder>() {

    class RemainingViewHolder(val binding: ItemRemainingBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RemainingViewHolder {
        val binding = ItemRemainingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RemainingViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RemainingViewHolder, position: Int) {
        val r = items[position]
        val bobotText = GradeCalculator.formatAngka(r.bobotEfektif * 100, 1) + "%"

        with(holder.binding) {
            txtJudul.text = r.judul
            txtKomponen.text = "${r.namaKelompok} • ${r.namaKomponen}"
            txtBobot.text = "Bobot efektif $bobotText"
            txtNilaiMin.text = GradeCalculator.formatAngka(r.nilaiMinimum, 1)
        }
    }
}
