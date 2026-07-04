package com.example.qbuv4p.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.qbuv4p.ui.BillingFragment
import com.example.qbuv4p.ui.HistoryFragment
import com.example.qbuv4p.ui.HomeFragment
import com.example.qbuv4p.ui.ProfileFragment
import com.example.qbuv4p.ui.SettingsFragment

class MainPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 5

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> HomeFragment()
            1 -> HistoryFragment()
            2 -> SettingsFragment()
            3 -> BillingFragment()
            4 -> ProfileFragment()
            else -> HomeFragment()
        }
    }
}
