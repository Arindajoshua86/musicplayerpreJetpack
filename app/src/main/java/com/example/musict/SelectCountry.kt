package com.example.musict

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection

import android.os.Bundle
import android.os.IBinder

import android.widget.TextView

import androidx.appcompat.app.AppCompatActivity
import androidx.localbroadcastmanager.content.LocalBroadcastManager

import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.ads.AdRequest

import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Suppress("DEPRECATION")
class SelectCountry : AppCompatActivity() {


    private lateinit var support:TextView
    private var interstitialAd: InterstitialAd?=null

    private lateinit var recyclerView: RecyclerView
    private  var myService: MusicService?=null
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()
            ///  myService?.fullfillCursor(cursor!!)


        }

        override fun onServiceDisconnected(name: ComponentName?) {
            myService = null

        }

    }
    private val mediaPlayBackReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.getStringExtra("ACTION")) {


            }            }




    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =300
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()

        setContentView(R.layout.activity_select_country)
        setSupportActionBar(findViewById(R.id.selecttoolbar))
        recyclerView = findViewById(R.id.selectrv)

        support = findViewById(R.id.supportme)
        support.setOnClickListener {
            showAds()


        }
        master()




    }
    private fun master(){
        GlobalScope.launch (Dispatchers.Main){
            runningChecker222()
            withContext(Dispatchers.Main){
                MobileAds.initialize(this@SelectCountry) {}
                recyclerView.adapter = SelectAdapter(this@SelectCountry,this@SelectCountry)
                loadInitializer()

            }
        }
    }

    fun goBack(){

        finish()
    }

    private fun loadInitializer() {
        val adRequest = AdRequest.Builder().build()

        InterstitialAd.load(this
            ,"ca-app-pub-7521058011620436/9659069103",adRequest,object : InterstitialAdLoadCallback(){
                override fun onAdFailedToLoad(p0: LoadAdError) {
                    interstitialAd =null
                    reloadAd()

                }

                @SuppressLint("SetTextI18n")
                override fun onAdLoaded(p0: InterstitialAd) {

                    interstitialAd = p0









                }
            })

    }
    fun reloadAd(){
        loadInitializer()
    }
    @SuppressLint("SetTextI18n")
    private fun showAds(){
        interstitialAd?.show(this)

    }
    override fun onDestroy() {
        super.onDestroy()
        interstitialAd = null
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mediaPlayBackReceiver)

    }
    private fun runningChecker222(){
        if (runningService(MusicService::class.java)){
            val intent = Intent(this,MusicService::class.java)
            bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
            LocalBroadcastManager.getInstance(this).registerReceiver(mediaPlayBackReceiver,
                IntentFilter("MEDIA_PLAYER_STATUS")
            )



        }else{
            serviceStart()
        }
    }
    private fun serviceStart(){
        GlobalScope.launch(Dispatchers.IO) {
            val intent =Intent(this@SelectCountry,MusicService::class.java)
            startService(intent)
            bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)

            withContext(Dispatchers.Main){
                runningChecker222()
            }


        }

    }
    private fun runningService(serviceClass:Class<*>):Boolean{
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)){
            if (serviceClass.name==service.service.className){
                return true
            }
        }
        return false
    }



}

