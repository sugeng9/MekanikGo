package com.example.mekanikgo.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.mekanikgo.ui_mekanik.pesanan.TugasAktifFragment
import com.example.mekanikgo.ui_mekanik.pesanan.PesananMasukFragment
import com.example.mekanikgo.ui_mekanik.pesanan.RiwayatMekanikFragment

class OrderPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {

        return when (position) {

            0 -> PesananMasukFragment()

            1 -> TugasAktifFragment()

            2 -> RiwayatMekanikFragment()

            else -> PesananMasukFragment()
        }

    }
}