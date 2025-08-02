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
import android.os.Handler
import android.os.IBinder

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.NumberPicker
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

@Suppress("DEPRECATION")
class EqualizerMore : BottomSheetDialogFragment() {
    private lateinit var hiphop: LinearLayout
    private lateinit var rock: LinearLayout
    private lateinit var dance: LinearLayout
    private lateinit var pop: LinearLayout
    private lateinit var latin: LinearLayout
    private lateinit var metal: LinearLayout
    private lateinit var classic: LinearLayout
    private lateinit var flat: LinearLayout
    private lateinit var normal:LinearLayout
    private  var myService: MusicService?=null
    private val mediaPlayBackReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.getStringExtra("ACTION")) {

                "TITLE" -> {


                    Handler().removeCallbacksAndMessages(null)


                }




            }



        }

    }
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()
            ///  myService?.fullfillCursor(cursor!!)


        }

        override fun onServiceDisconnected(name: ComponentName?) {
            myService = null

        }

    }



    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<LinearLayout>(R.id.equalizermoreparent)
            bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*0.75).toInt()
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

        val view = inflater.inflate(R.layout.fragment_equalizer_more, container, false)
        hiphop = view.findViewById(R.id.equalizerhiphop)
        hiphop.setOnClickListener {

            myService?.setUpPresetAll("Hip Hop")
            this.dismiss()
        }
        rock = view.findViewById(R.id.equalizerrock)
        rock.setOnClickListener {

            myService?.setUpPresetAll("Rock")
            this.dismiss()
        }
        dance = view.findViewById(R.id.equalizerdance)
        dance.setOnClickListener {

            myService?.setUpPresetAll("Dance")
            this.dismiss()
        }
        pop = view.findViewById(R.id.equalizerpop)
        pop.setOnClickListener {
            myService?.setUpPresetAll("Pop")
            this.dismiss()
        }
        latin = view.findViewById(R.id.equalizerlatin)
        latin.setOnClickListener {

            myService?.setUpPresetAll("Jazz")
            this.dismiss()
        }
        metal = view.findViewById(R.id.equalizermetal)
        metal.setOnClickListener {

            myService?.setUpPresetAll("Folk")
            this.dismiss()
        }
        classic = view.findViewById(R.id.equalizerclassic)
        classic.setOnClickListener {

            myService?.setUpPresetAll("Classical")
            this.dismiss()
        }
        flat = view.findViewById(R.id.equalizerflat)
        flat.setOnClickListener {

            myService?.setUpPresetAll("Flat")
            this.dismiss()
        }

        normal = view.findViewById(R.id.equalizernormal)
        normal.setOnClickListener {
            myService?.resetPreset2()
            this.dismiss()
        }

        runningChecker22()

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

            myService?.wakeUp()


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