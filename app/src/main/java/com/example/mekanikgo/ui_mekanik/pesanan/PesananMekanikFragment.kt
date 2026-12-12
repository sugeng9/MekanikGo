package com.example.mekanikgo.ui_mekanik.pesanan

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.mekanikgo.R
import com.example.mekanikgo.adapter.OrderPagerAdapter
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class PesananMekanikFragment : Fragment(R.layout.fragment_pesanan_mekanik) {

    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tabLayout = view.findViewById(R.id.tabLayoutOrder)
        viewPager = view.findViewById(R.id.viewPagerOrder)

        viewPager.adapter = OrderPagerAdapter(this)

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->

            when (position) {
                0 -> tab.text = "Pesanan Masuk"
                1 -> tab.text = "Tugas Aktif"
                2 -> tab.text = "Riwayat"
            }

        }.attach()

        val tabTujuan = arguments?.getString("tab")

        when (tabTujuan) {

            "masuk" -> {
                viewPager.setCurrentItem(0, false)
            }

            "riwayat" -> {
                viewPager.setCurrentItem(2, false)
            }

        }
    }
}