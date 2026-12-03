package com.ubaya.studentboo.activity

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.ubaya.studentboo.R
import com.ubaya.studentboo.adapter.MainPagerAdapter
import com.ubaya.studentboo.databinding.ActivityMainBinding
import com.ubaya.studentboo.fragment.CourseListFragment
import com.ubaya.studentboo.fragment.DeadlineFragment
import com.ubaya.studentboo.fragment.HomeFragment
import com.ubaya.studentboo.fragment.ScheduleFragment
import com.ubaya.studentboo.util.SessionManager

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        session = SessionManager(this)

        setSupportActionBar(binding.toolbar)


        val fragments: ArrayList<Fragment> = ArrayList()
        fragments.add(HomeFragment())
        fragments.add(CourseListFragment())
        fragments.add(DeadlineFragment())
        fragments.add(ScheduleFragment())

        binding.viewPager.adapter = MainPagerAdapter(this, fragments)

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.bottomNav.selectedItemId = binding.bottomNav.menu.getItem(position).itemId
            }
        })

        binding.bottomNav.setOnItemSelectedListener {
            binding.viewPager.currentItem = when (it.itemId) {
                R.id.itemHome -> 0
                R.id.itemCourse -> 1
                R.id.itemDeadline -> 2
                R.id.itemSchedule -> 3
                else -> 0
            }
            true
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.itemLogout -> showLogoutDialog()
        }
        return true
    }

    private fun showLogoutDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Logout")
        builder.setMessage("Yakin ingin keluar dari akun ini?")

        builder.setPositiveButton("Keluar") { dialog, _ ->
            session.clear()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }

        builder.create().show()
    }
}