package com.ubaya.studentboo.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.ubaya.studentboo.activity.CourseDetailActivity
import com.ubaya.studentboo.activity.CourseFormActivity
import com.ubaya.studentboo.databinding.ItemCourseBinding
import com.ubaya.studentboo.fragment.CourseListFragment
import com.ubaya.studentboo.model.Course

class CourseAdapter(
    val courses: ArrayList<Course>,
    val fragment: CourseListFragment
) : RecyclerView.Adapter<CourseAdapter.CourseViewHolder>() {

    class CourseViewHolder(val binding: ItemCourseBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CourseViewHolder {
        val binding = ItemCourseBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CourseViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return courses.size
    }

    override fun onBindViewHolder(holder: CourseViewHolder, position: Int) {
        val c = courses[position]

        with(holder.binding) {
            txtNama.text = c.nama
            txtSks.text = "${c.sks} SKS"
            txtProgres.text = "${c.item_terisi}/${c.total_item} nilai terisi"

            if (c.jumlah_lemah > 0) {
                txtBadgeLemah.visibility = View.VISIBLE
                txtBadgeLemah.text = "${c.jumlah_lemah} Lemah"
            } else {
                txtBadgeLemah.visibility = View.GONE
            }
        }

        holder.binding.cardCourse.setOnClickListener {
            val intent = Intent(holder.itemView.context, CourseDetailActivity::class.java)
            intent.putExtra(CourseDetailActivity.EXTRA_COURSE, c)
            holder.itemView.context.startActivity(intent)
        }

        holder.binding.btnEdit.setOnClickListener {
            val intent = Intent(holder.itemView.context, CourseFormActivity::class.java)
            intent.putExtra(CourseFormActivity.EXTRA_COURSE, c)
            holder.itemView.context.startActivity(intent)
        }

        holder.binding.btnDelete.setOnClickListener {
            val builder = AlertDialog.Builder(holder.itemView.context)
            builder.setTitle("Hapus Matkul")
            builder.setMessage(
                "Hapus matkul ${c.nama}? Semua komponen, nilai, dan jadwal matkul ini ikut terhapus."
            )

            builder.setPositiveButton("Hapus") { dialog, _ ->
                fragment.deleteCourse(c.id)
                dialog.dismiss()
            }

            builder.setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }

            builder.create().show()
        }
    }
}