package com.example.musict

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.res.Configuration
import android.os.Bundle
import android.os.IBinder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.fragment.app.DialogFragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView

@Suppress("DEPRECATION")
class VideoSpeedFragment(private val items:Array<String>) : DialogFragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var videoSpeedCancel:ImageButton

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


            }

        }
    }


    override fun onStart() {
        super.onStart()
        val window = dialog?.window
        val metrics = requireContext().resources.displayMetrics
        val screenWidth = metrics.widthPixels
        val screenHeight = metrics.heightPixels
        val (width,height) = when{
            resources.configuration.screenLayout and
                    Configuration.SCREENLAYOUT_SIZE_MASK>= Configuration.SCREENLAYOUT_SIZE_LARGE->{
                Pair((screenWidth*0.6).toInt(),(screenHeight*0.7).toInt())

            }
            else->{
                Pair((screenWidth*0.5).toInt(),(screenHeight*0.5).toInt())
            }

        }
        window?.setLayout(width,height)





    }



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_video_speed, container, false)

        recyclerView = view.findViewById(R.id.speedrv)
        videoSpeedCancel = view.findViewById(R.id.videospeedcancel)

        val adapter = VideoSpeedAdapter(items,this)
        recyclerView.adapter = adapter
        videoSpeedCancel.setOnClickListener {
            this.dismiss()
        }




        return view
    }


    override fun onResume() {
        super.onResume()
        runningChecker22()
    }
    private fun runningChecker22(){
        if (runningService(MusicService::class.java)){
            val intent = Intent(requireContext(),MusicService::class.java)
            requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
            LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
                IntentFilter("MEDIA_PLAYER_STATUS")
            )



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


    fun callServiceDetermineSpeed(speed:String){
        myService?.determineVideoPlaybackSpeed(speed)
        this.dismiss()
    }





}