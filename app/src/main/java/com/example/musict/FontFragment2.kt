package com.example.musict

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.graphics.Color
import android.os.Bundle
import android.os.IBinder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.log10
import kotlin.math.pow

@Suppress("DEPRECATION")
class FontFragment2(
    private val listFragment: ListFragment
) : BottomSheetDialogFragment() {

    private lateinit var microPhoneRecording:LinearLayout

    private lateinit var microPhoneRecordingText:TextView
    private lateinit var stopRecording:ImageButton
    private lateinit var closeFont:ImageButton
    private  var myService: MusicService?=null
    private var already:Boolean = false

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
                "FSIZE"->{
                    val maxDuration = intent.getLongExtra("FSIZE",0L)
                    microPhoneRecordingText.text = "recordingSize:${formatFileSizeCame(maxDuration)}"





                }
                "SAVED"->{
                    microPhoneRecordingText.text = "Record"
                    stopRecording.visibility = View.GONE


                }




            }

        }
    }



    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<LinearLayout>(R.id.bb)
            bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*0.35).toInt()
            bottomSheet?.viewTreeObserver?.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener{
                override fun onGlobalLayout() {
                    bottomSheet.viewTreeObserver?.removeOnGlobalLayoutListener(this)

                }

            })

        }
    }



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view =  inflater.inflate(R.layout.fragment_font2, container, false)

        closeFont = view.findViewById(R.id.closefont)
        closeFont.setOnClickListener {
            this.dismiss()
        }

        microPhoneRecording = view.findViewById(R.id.microphonerecording)
       microPhoneRecording.setOnClickListener {
           myService?.startRecording()
           listFragment.recordingBg()
           stopRecording.visibility = View.VISIBLE
           this.dismiss()
        }


        microPhoneRecordingText = view.findViewById(R.id.microphonerecordingtext)
        microPhoneRecordingText.setOnClickListener {
            if (myService?.isRecording==true){
                listFragment.recordingBgNot()
                this.dismiss()

            }else{
                myService?.startRecording()
                listFragment.recordingBg()
                this.dismiss()

            }

        }
        stopRecording = view.findViewById(R.id.liveplayerrecordingtext)
        stopRecording.setOnClickListener {
            myService?.stopRecording()
            this.dismiss()

        }

        runningChecker22()


        return view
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
                    stopRecording.visibility = View.VISIBLE
                }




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
    override fun onResume() {
        super.onResume()
        runningCheckerAftert()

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

