package com.example.musict

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView

import androidx.core.content.getSystemService
import androidx.localbroadcastmanager.content.LocalBroadcastManager

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.log10
import kotlin.math.pow


@Suppress("DEPRECATION")
class RecordFragment : Fragment() {
    private  var myService: MusicService?=null
    private var rotateAnimator: ObjectAnimator?=null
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
        @SuppressLint("SetTextI18n")
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.getStringExtra("ACTION")) {
                "RECORDING"->{
                    recordingState.visibility = View.VISIBLE
                    recordingSize.visibility = View.VISIBLE
                    recordingTitle.visibility = View.VISIBLE
                    recordingPre.visibility = View.VISIBLE
                    recordingCard.visibility = View.VISIBLE
                    recordingParent.visibility = View.VISIBLE

                    recordingStarter.visibility = View.GONE
                    recordingStopper.visibility = View.VISIBLE

                    recordingState.apply {
                        text = "recording..."
                        setTextColor(Color.YELLOW)

                    }
                    rotate2(recordingStopper)

                }
                "STOPRECORDING"->{
                    recordingState.apply {
                        text = "stop mode."
                        setTextColor(Color.CYAN)

                    }
                    recordingStopper.visibility = View.GONE
                    recordingStarter.visibility = View.VISIBLE



                }
                "SAVING"->{
                    recordingState.apply {
                        text = "saving..."
                        setTextColor(Color.MAGENTA)

                    }

                }
                "SAVED"->{
                    recordingState.apply {
                        text = " saved  "
                        setTextColor(Color.MAGENTA)

                    }
                    stopRotate2(recordingStopper)

                }
                "FSIZE"->{
                    val maxDuration = intent.getLongExtra("FSIZE",0L)
                    recordingSize.text = formatFileSizeCame(maxDuration)




                }
                "FTITLE"->{
                    val title = intent.getStringExtra("FTITLE")
                    recordingTitle.text = title

                }


            }

        }
    }
    private lateinit var recordingTitle:TextView
    private lateinit var recordingState:TextView
    private lateinit var recordingSize:TextView
    private lateinit var recordingStarter:ImageButton
    private lateinit var recordingStopper:ImageButton
    private lateinit var recordingPre:TextView
    private lateinit var recordingParent:RelativeLayout
    private lateinit var recordingCard:CardView




    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view =  inflater.inflate(R.layout.fragment_record, container, false)

        recordingTitle = view.findViewById(R.id.recordingtitle)
        recordingState = view.findViewById(R.id.recordingstate)
        recordingSize = view.findViewById(R.id.recordingsize)
        recordingStarter = view.findViewById(R.id.recordingstart)
        recordingStopper = view.findViewById(R.id.recordingstopper)
        recordingPre = view.findViewById(R.id.pretitle)
        recordingParent = view.findViewById(R.id.stateparent)
        recordingCard = view.findViewById(R.id.recordcard)
        if (verifyFast()){
            recordingState.visibility = View.GONE
            recordingSize.visibility = View.GONE
            recordingTitle.visibility = View.GONE
            recordingPre.visibility = View.GONE
            recordingCard.visibility = View.GONE
            recordingParent.visibility = View.GONE


            // clicks
            recordingStarter.setOnClickListener {
                myService?.startRecording()
                vibrate()
                recordingStarter.visibility = View.GONE
                recordingStopper.visibility = View.VISIBLE
            }
            recordingStopper.setOnClickListener {
                myService?.stopRecording()
                vibrate()
                recordingStopper.visibility = View.GONE
                recordingStarter.visibility = View.VISIBLE
            }


            runningChecker22()

        }else{

            recordingStopper.visibility = View.GONE
            recordingSize.visibility = View.GONE
            recordingStarter.visibility = View.GONE
            recordingState.visibility = View.GONE
            recordingTitle.text = "no microphone detected on this device"
        }





        return view
    }

    // vibrate
    private fun vibrate(){
        val vibrator = requireActivity().getSystemService<Vibrator>()
        if (Build.VERSION.SDK_INT>= Build.VERSION_CODES.S){
            val vibratorManager = requireActivity().getSystemService<VibratorManager>()
            vibratorManager?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(40,
                    VibrationEffect.DEFAULT_AMPLITUDE
                ))
        }else{
            vibrator?.vibrate(40)
        }

    }


    @SuppressLint("SuspiciousIndentation")
    private fun runningChecker22(){

        val intent = Intent(requireContext(),MusicService::class.java)
        requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
            IntentFilter("MEDIA_PLAYER_STATUS")
        )
    }
    private fun runningCheckerAftert(){
        GlobalScope.launch (Dispatchers.IO){
            if (runningService(MusicService::class.java)){

                val intent = Intent(requireContext(),MusicService::class.java)
                requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )
            }

            withContext(Dispatchers.Main){
             if (myService?.isRecording==true){
                 myService?.showIfRecording()
             }




            }

        }

    }
    @SuppressLint("SuspiciousIndentation")
    private fun formatFileSizeCame(size:Long):String{
        if (size<=0) return "0 B"

        val units = arrayOf("B","KB","MB","GB","TB")
        val digitGroups =(log10(size.toDouble()) / log10(1024.0)).toInt()

        return String.format("%.1f %s",size/ 1024.0.pow(digitGroups.toDouble()),
            units[digitGroups]
        )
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
    override fun onResume() {
        super.onResume()
        runningCheckerAftert()

    }

    override fun onStop() {
        super.onStop()
        stopRotate2(recordingStopper)
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mediaPlayBackReceiver)
    }

    // has microphone
    private fun verifyFast():Boolean{
        return requireActivity().packageManager.hasSystemFeature(PackageManager.FEATURE_MICROPHONE)
    }

    // rotate
    @SuppressLint("SuspiciousIndentation")
   private fun  stopRotate2(x: ImageView){
        rotateAnimator?.cancel()
            x.rotation = 0f
            rotateAnimator = null



    }


 private  fun rotate2(x: ImageView) {

                rotateAnimator = ObjectAnimator.ofFloat(x,"rotation",0f,360f).apply {
                    repeatCount = ObjectAnimator.INFINITE
                    repeatMode = ObjectAnimator.RESTART
                    this.duration = 4000L
                    interpolator = LinearInterpolator()
                }
                rotateAnimator?.start()



    }


}