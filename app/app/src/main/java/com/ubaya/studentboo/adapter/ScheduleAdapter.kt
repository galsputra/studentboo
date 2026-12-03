package com.ubaya.studentboo.adapter

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.ubaya.studentboo.R
import com.ubaya.studentboo.databinding.ItemScheduleBinding
import com.ubaya.studentboo.fragment.ScheduleFragment
import com.ubaya.studentboo.model.ClassSchedule
import com.ubaya.studentboo.util.DateUtil

class ScheduleAdapter(
    val items: ArrayList<ClassSchedule>,
    val fragment: ScheduleFragment?
) : RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder>() {

    class ScheduleViewHolder(val binding: ItemScheduleBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScheduleViewHolder {
        val binding = ItemScheduleBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ScheduleViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: ScheduleViewHolder, position: Int) {
        val jadwal = items[position]
        val context = holder.itemView.context

        holder.binding.txtMatkul.text = jadwal.course_nama
        holder.binding.txtJam.text =
            "${DateUtil.formatJam(jadwal.jam_mulai)}–${DateUtil.formatJam(jadwal.jam_selesai)}"

        val ruang = jadwal.ruang
        if (ruang.isNullOrEmpty()) {
            holder.binding.txtRuang.visibility = View.GONE
        } else {
            holder.binding.txtRuang.visibility = View.VISIBLE
            holder.binding.txtRuang.text = "${context.getString(R.string.label_ruang)}: $ruang"
        }

        val link = jadwal.link
        if (link.isNullOrEmpty()) {
            holder.binding.btnBukaLink.visibility = View.GONE
        } else {
            holder.binding.btnBukaLink.visibility = View.VISIBLE
            holder.binding.btnBukaLink.setOnClickListener {
                val i = Intent(Intent.ACTION_VIEW)
                i.data = Uri.parse(link)
                context.startActivity(Intent.createChooser(i, "Buka link"))
            }
        }

        if (fragment == null) {
            holder.binding.btnHapus.visibility = View.GONE
        } else {
            holder.binding.btnHapus.visibility = View.VISIBLE
            holder.binding.btnHapus.setOnClickListener {
                val builder = AlertDialog.Builder(context)
                builder.setTitle("Hapus Jadwal")
                builder.setMessage("Hapus jadwal ${jadwal.course_nama} ini?")

                builder.setPositiveButton("Hapus") { dialog, _ ->
                    fragment.deleteSchedule(jadwal.id)
                    dialog.dismiss()
                }

                builder.setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }

                builder.create().show()
            }
        }
    }
}