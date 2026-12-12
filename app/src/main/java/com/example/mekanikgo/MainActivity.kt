package com.example.mekanikgo

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private lateinit var dotChatPelanggan: View
    private lateinit var bottomNavigationContainer: View
    private lateinit var navController: NavController

    private val db =
        FirebaseFirestore.getInstance()

    private val auth =
        FirebaseAuth.getInstance()

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_main
        )

        val navHostFragment =
            supportFragmentManager.findFragmentById(
                R.id.nav_host_fragment
            ) as NavHostFragment

        navController =
            navHostFragment.navController

        bottomNav =
            findViewById(
                R.id.bottomNavigation
            )

        dotChatPelanggan =
            findViewById(
                R.id.dotChatPelanggan
            )

        bottomNavigationContainer =
            findViewById(R.id.bottomNavigationContainer)

        bottomNav.setupWithNavController(
            navController
        )

        pantauNotifikasiBelumDibaca()

        pantauChatBelumDibaca()

        navController.addOnDestinationChangedListener {
                _, destination, _ ->

            if (
                destination.id ==
                R.id.loginFragment ||
                destination.id ==
                R.id.registerFragment
            ) {

                bottomNavigationContainer.visibility =
                    View.GONE

                dotChatPelanggan.visibility =
                    View.GONE

            } else {

                bottomNavigationContainer.visibility =
                    View.VISIBLE

                if (
                    destination.id ==
                    R.id.chatPelangganFragment
                ) {

                    dotChatPelanggan.visibility =
                        View.GONE

                }
            }
        }
    }

    // =========================================================
    // NOTIFIKASI
    // =========================================================

    private fun pantauNotifikasiBelumDibaca() {

        val uid =
            auth.currentUser?.uid ?: return

        db.collection("notifikasi")
            .whereEqualTo(
                "userId",
                uid
            )
            .whereEqualTo(
                "dibaca",
                false
            )
            .addSnapshotListener { result, error ->

                val badge =
                    bottomNav.getOrCreateBadge(
                        R.id.notifikasiFragment
                    )

                if (error != null) {

                    badge.clearNumber()
                    badge.isVisible =
                        false

                    return@addSnapshotListener
                }

                val jumlah =
                    result?.size() ?: 0

                if (jumlah == 0) {

                    badge.clearNumber()
                    badge.isVisible =
                        false

                } else {

                    badge.isVisible =
                        true

                    badge.backgroundColor =
                        Color.RED

                    badge.number =
                        if (jumlah > 99) {
                            99
                        } else {
                            jumlah
                        }
                }
            }
    }

    // =========================================================
    // CHAT BELUM DIBACA
    // =========================================================

    private fun pantauChatBelumDibaca() {

        val uid =
            auth.currentUser?.uid ?: return

        db.collectionGroup("messages")
            .whereEqualTo(
                "penerimaId",
                uid
            )
            .addSnapshotListener { result, error ->

                if (error != null) {

                    dotChatPelanggan.visibility =
                        View.GONE

                    return@addSnapshotListener
                }

                val adaPesanBelumDibaca =
                    result?.documents?.any { document ->

                        document.getBoolean(
                            "dibaca"
                        ) == false

                    } == true

                if (adaPesanBelumDibaca) {

                    dotChatPelanggan.visibility =
                        View.VISIBLE

                } else {

                    dotChatPelanggan.visibility =
                        View.GONE
                }
            }
    }
}