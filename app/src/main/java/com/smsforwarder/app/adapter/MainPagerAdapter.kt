package com.smsforwarder.app.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.smsforwarder.app.fragment.FiltersFragment
import com.smsforwarder.app.fragment.LogsFragment
import com.smsforwarder.app.fragment.SettingsFragment
import com.smsforwarder.app.fragment.TargetNumbersFragment

class MainPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 4

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> TargetNumbersFragment()
            1 -> FiltersFragment()
            2 -> LogsFragment()
            3 -> SettingsFragment()
            else -> throw IllegalArgumentException("Invalid position: $position")
        }
    }
}