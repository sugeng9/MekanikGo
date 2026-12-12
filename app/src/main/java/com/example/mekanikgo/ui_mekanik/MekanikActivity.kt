package com.example.mekanikgo.ui_mekanik

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import com.example.mekanikgo.R
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MekanikActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mekanik)

        val navHostFragment =
            supportFragmentManager.findFragmentById(
                R.id.nav_host_mekanik
            ) as NavHostFragment

        val navController = navHostFragment.navController

        val bottomNav =
            findViewById<BottomNavigationView>(
                R.id.bottomNavigationMekanik
            )

        // NAVIGASI BOTTOM MENU
        bottomNav.setOnItemSelectedListener { item ->

            val targetId = item.itemId
            val currentId = navController.currentDestination?.id

            when (targetId) {

                // KEMBALI KE DASHBOARD
                R.id.dashboardMekanikFragment -> {

                    if (currentId == R.id.dashboardMekanikFragment) {
                        true
                    } else {
                        val berhasilKembali =
                            navController.popBackStack(
                                R.id.dashboardMekanikFragment,
                                false
                            )

                        if (!berhasilKembali) {
                            navController.navigate(
                                R.id.dashboardMekanikFragment,
                                null,
                                navOptions {
                                    launchSingleTop = true
                                }
                            )
                        }

                        true
                    }
                }

                // MENU PESANAN, CHAT, NOTIFIKASI, DAN PROFIL
                else -> {

                    if (currentId == targetId) {
                        true
                    } else {
                        navController.navigate(
                            targetId,
                            null,
                            navOptions {
                                popUpTo(
                                    R.id.dashboardMekanikFragment
                                ) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        )

                        true
                    }
                }
            }
        }

        cekNotifikasiBelumDibaca(bottomNav)
        pantauChatBelumDibaca(bottomNav)

        // MENYESUAIKAN MENU AKTIF DAN VISIBILITAS BOTTOM NAV
        navController.addOnDestinationChangedListener {
                _, destination, _ ->

            bottomNav.visibility =
                if (destination.id == R.id.loginMekanikFragment) {
                    View.GONE
                } else {
                    View.VISIBLE
                }

            bottomNav.menu.findItem(destination.id)?.isChecked = true
        }
    }

    private fun cekNotifikasiBelumDibaca(
        bottomNav: BottomNavigationView
    ) {
        val uid = auth.currentUser?.uid ?: return

        db.collection("notifikasi")
            .whereEqualTo("userId", uid)
            .whereEqualTo("dibaca", false)
            .get()
            .addOnSuccessListener { result ->

                if (result.isEmpty) {
                    bottomNav.removeBadge(
                        R.id.notifikasiMekanikFragment
                    )
                } else {
                    val badge =
                        bottomNav.getOrCreateBadge(
                            R.id.notifikasiMekanikFragment
                        )

                    badge.isVisible = true
                    badge.backgroundColor = Color.RED
                    badge.number = result.size()
                }
            }
    }

    private fun pantauChatBelumDibaca(
        bottomNav: BottomNavigationView
    ) {
        val uid = auth.currentUser?.uid ?: return

        db.collectionGroup("messages")
            .whereEqualTo("penerimaId", uid)
            .addSnapshotListener { result, error ->

                val badge =
                    bottomNav.getOrCreateBadge(
                        R.id.chatMekanikFragment
                    )

                if (error != null) {
                    badge.clearNumber()
                    badge.isVisible = false
                    return@addSnapshotListener
                }

                val adaPesanBelumDibaca =
                    result?.documents?.any { document ->
                        document.getBoolean("dibaca") == false
                    } == true

                if (adaPesanBelumDibaca) {
                    badge.isVisible = true
                    badge.backgroundColor = Color.RED
                    badge.clearNumber()
                } else {
                    badge.clearNumber()
                    badge.isVisible = false
                }
            }
    }
}
