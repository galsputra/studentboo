package com.ubaya.studentboo.adapter

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.ubaya.studentboo.R
import com.ubaya.studentboo.activity.ItemDetailActivity
import com.ubaya.studentboo.databinding.ItemDeadlineBinding
import com.ubaya.studentboo.model.Course
import com.ubaya.studentboo.model.DeadlineItem
import com.ubaya.studentboo.model.GradeItem
import com.ubaya.studentboo.util.DateUtil
import android.net.Uri

class DeadlineAdapter(
    val items: ArrayList<DeadlineItem>,
    val courses: ArrayList<Course>
) : RecyclerView.Adapter<DeadlineAdapter.DeadlineViewHolder>() {

    class DeadlineViewHolder(val binding: ItemDeadlineBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeadlineViewHolder {
        val binding = ItemDeadlineBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DeadlineViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: DeadlineViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        val selisih = DateUtil.hitungSelisih(item.deadline)

        holder.binding.txtJudul.text = item.judul
        holder.binding.txtMatkul.text = item.course_nama

        val materi = item.materi
        if (materi != null && materi.isNotEmpty()) {
            holder.binding.txtMateri.visibility = View.VISIBLE
            holder.binding.txtMateri.text = "${context.getString(R.string.label_materi)}: $materi"
        } else {
            holder.binding.txtMateri.visibility = View.GONE
        }

        holder.binding.txtCountdown.text = DateUtil.countdownText(selisih)
        holder.binding.txtCountdown.setTextColor(Color.parseColor(DateUtil.countdownColor(selisih)))

        if (selisih < 0) {
            holder.binding.txtTerlambat.visibility = View.VISIBLE
        } else {
            holder.binding.txtTerlambat.visibility = View.GONE
        }

        holder.binding.txtTanggal.text = DateUtil.formatTanggal(item.deadline)

        val link = item.link
        if (link.isNullOrEmpty()) {
            // tidak ada link -> tombol disembunyikan
            holder.binding.btnBukaLink.visibility = View.GONE
        } else {
            holder.binding.btnBukaLink.visibility = View.VISIBLE
            holder.binding.btnBukaLink.setOnClickListener {
                // tidak menyebut aplikasi tujuan; OS yang memilih (browser, dsb.)
                val i = Intent(Intent.ACTION_VIEW)
                i.data = Uri.parse(link)
                // dari dalam adapter: pakai context dari itemView (bukan "this")
                context.startActivity(Intent.createChooser(i, "Buka link"))
            }
        }

        holder.binding.cardDeadline.setOnClickListener {
            var course = Course(item.course_id, item.course_nama)
            for (c in courses) {
                if (c.id == item.course_id) {
                    course = c
                }
            }

            val gradeItem = GradeItem(
                item.item_id, 0, item.judul, 1,
                item.nilai, item.deadline, item.materi, item.link, item.selesai
            )

            val info = "${item.course_nama} • ${namaTipe(item.tipe)}"

            val intent = Intent(context, ItemDetailActivity::class.java)
            intent.putExtra(ItemDetailActivity.EXTRA_ITEM, gradeItem)
            intent.putExtra(ItemDetailActivity.EXTRA_COURSE, course)
            intent.putExtra(ItemDetailActivity.EXTRA_INFO, info)
            context.startActivity(intent)
        }
    }

    private fun namaTipe(tipe: String): String {
        return when (tipe) {
            "tugas" -> "Tugas"
            "quiz" -> "Quiz"
            "ujian" -> "Ujian"
            "project" -> "Project"
            else -> "Lainnya"
        }
    }
}