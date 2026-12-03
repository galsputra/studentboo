package com.ubaya.studentboo.activity

import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayout
import com.ubaya.studentboo.adapter.DetailPagerAdapter
import com.ubaya.studentboo.databinding.ActivityCourseDetailBinding
import com.ubaya.studentboo.fragment.GradeListFragment
import com.ubaya.studentboo.fragment.StatusFragment
import com.ubaya.studentboo.fragment.StructureFragment
import com.ubaya.studentboo.fragment.TargetFragment
import com.ubaya.studentboo.model.Course

class CourseDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_COURSE = "course"
    }

    private lateinit var binding: ActivityCourseDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCourseDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val course = intent.getSerializableExtra(EXTRA_COURSE) as Course?
        if (course == null) {
            finish()
            return
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = course.nama
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val fragments: ArrayList<Fragment> = ArrayList()
        fragments.add(TargetFragment.newInstance(course))
        fragments.add(GradeListFragment.newInstance(course))
        fragments.add(StatusFragment.newInstance(course))
        fragments.add(StructureFragment.newInstance(course))

        binding.viewPagerTab.adapter = DetailPagerAdapter(this, fragments)
        binding.viewPagerTab.isUserInputEnabled = false

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                binding.viewPagerTab.currentItem = tab!!.position
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
            }
        })
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
        }
        return true
    }
}