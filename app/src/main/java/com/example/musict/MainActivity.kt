package com.example.musict



import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge


import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager

import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController

import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView


class MainActivity : AppCompatActivity(){
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =300
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()
        setContentView(R.layout.activity_main)
        setSupportActionBar(findViewById(R.id.maintoolbar))

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_24)
        supportActionBar?.setDisplayShowHomeEnabled(true)


        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host) as NavHostFragment
        val navcontroller = navHost.navController
        appBarConfiguration = AppBarConfiguration(setOf(
            R.id.music,
            R.id.video,
            R.id.allRecorder,
            R.id.downloaderFragment
        ))
        setupActionBarWithNavController(navcontroller,appBarConfiguration)
        findViewById<BottomNavigationView>(R.id.nav_view)?.setupWithNavController(navcontroller)






    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            android.R.id.home->{

                finish()




            }
        }
        return true
    }



    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host)


        return navController.navigateUp(appBarConfiguration)||super.onSupportNavigateUp()
    }





}
