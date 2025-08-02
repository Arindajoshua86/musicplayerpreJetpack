package com.example.musict

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.IBinder
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager

import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit


@Suppress("DEPRECATION")
class Music : Fragment() {
    private  var myService: MusicService?=null
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()



        }

        override fun onServiceDisconnected(name: ComponentName?) {
            myService = null

        }

    }
    private val mediaPlayBackReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when(intent?.getStringExtra("ACTION")) {


            }

        }

    }
    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_music2, container, false)
        if (ContextCompat.checkSelfPermission(requireContext(),android.Manifest.permission.READ_EXTERNAL_STORAGE)!= PackageManager.PERMISSION_GRANTED){
          requireActivity().finish()
        }else{


            cc(view)

        }




        return view
    }

    override fun onResume() {
        super.onResume()
        runningCheckerAfter()
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun cc(view: View){


        val viewPager = view.findViewById<androidx.viewpager2.widget.ViewPager2>(R.id.viewpager)
        val tabLayout = view.findViewById<TabLayout>(R.id.tablayout)
        viewPager.adapter = ViewPagerAdapter(requireActivity())
        TabLayoutMediator(tabLayout,viewPager){tab,position->

            tab.text = when(position){
                0->"Songs"
                1->"Albums"
                2->"Playlists"
                3->"Artist"
                4->"Folders"


                else->null
            }


        }.attach()

    }

    private fun checkFirst(){
        val excecuters = Executors.newSingleThreadScheduledExecutor()
        excecuters.schedule({
            val prefs = requireActivity().getSharedPreferences("playlists", Context.MODE_PRIVATE)
            val b = prefs.getInt("playlist",0)
            when(b){
                2->{

                }
                else->{
                    createPlayList()
                }
            }
              excecuters.shutdown()

        },0,TimeUnit.SECONDS)




    }

    private fun createPlayList() {
    myService?.createPlaylist("Favourites")
    createRecentPlayList()

    }
    // recent
    private fun createRecentPlayList() {
        myService?.waitSecondRecent("Recently played")
        val prefs = requireActivity().getSharedPreferences("playlists", Context.MODE_PRIVATE).edit()
         prefs.putInt("playlist",2)
        prefs.apply()

    }

    private fun runningCheckerAfter(){
        GlobalScope.launch (Dispatchers.IO){
            if (runningService(MusicService::class.java)){

                val intent = Intent(requireContext(),MusicService::class.java)
                requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )


            }

            withContext(Dispatchers.Main){
                checkFirst()
            }
        }





    }

    private fun runningService(serviceClass:Class<*>):Boolean{
        val manager = requireActivity().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)){
            if (serviceClass.name==service.service.className){
                return true
            }
        }
        return false
    }








}