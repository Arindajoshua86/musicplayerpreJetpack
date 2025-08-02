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
import android.util.Log

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver

import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.localbroadcastmanager.content.LocalBroadcastManager


import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Suppress("DEPRECATION")
class EqualizerMasterFragment : BottomSheetDialogFragment() {
    private lateinit var virtualizer:SeekBar
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private lateinit var switch: Switch
    private lateinit var equalizeName:TextView
    private lateinit var baseLevel:SeekBar
    private  var myService: MusicService?=null
    private lateinit var simpleView:View

    private val mediaPlayBackReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.getStringExtra("ACTION")) {
                "EQ"->{
                    updateEqualizerOnReboot(simpleView)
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
    private lateinit var seekBar60:SeekBar
    private lateinit var seekBar230:SeekBar
    private lateinit var seekBar910:SeekBar
    private lateinit var seekBar360:SeekBar
    private lateinit var seekBar14:SeekBar
    private lateinit var seekBarsToBeUsed:Array<SeekBar>
    private lateinit var baseNumber:TextView


    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<LinearLayout>(R.id.equalizermasterparent)
            bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*0.71).toInt()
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

        val view = inflater.inflate(R.layout.fragment_equalizer_master, container, false)

        baseNumber = view.findViewById(R.id.basenumber)
       seekBar60 =  view.findViewById(R.id.seek_60)
       seekBar230 =  view.findViewById(R.id.seek_230)
       seekBar910 =  view.findViewById(R.id.seek_910)
       seekBar360 =  view.findViewById(R.id.seek_360)
        seekBar14 = view.findViewById(R.id.seek_14)

        simpleView = view
        baseLevel = view.findViewById(R.id.equalizerbaselevel)
        virtualizer = view.findViewById(R.id.virtualizer)
        equalizeName = view.findViewById(R.id.equalizername)
        equalizeName.setOnClickListener {
            val equalizerMore = EqualizerMore()
            equalizerMore.show(requireActivity().supportFragmentManager,equalizerMore.tag)
        }


        switch = view.findViewById(R.id.equalizerswitch)

        seekBarsToBeUsed = arrayOf(seekBar60,
            seekBar230,seekBar360,
            seekBar910,seekBar910,seekBar14,baseLevel,virtualizer
        )
        switch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked){
                stateChecking(seekBarsToBeUsed)

            }else{
                stateUnChecking(seekBarsToBeUsed)

            }

        }

        firstCheckerMaster()
        runningChecker22(view)
        return view



    }



    private fun runningChecker22(view: View) {
        GlobalScope.launch (Dispatchers.IO){
            if (runningService(MusicService::class.java)){
                val intent = Intent(requireContext(),MusicService::class.java)
                requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )
            }
            withContext(Dispatchers.Main){

                bassMan2(view)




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
    private fun bassMan2(view: View) {
        updateEqualizerOnReboot(view)
        myService?.setBaseMe2(baseLevel,baseNumber)


    }
    override fun onStop() {
        super.onStop()
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(mediaPlayBackReceiver)

    }

    @SuppressLint("SetTextI18n")
    private fun updateEqualizerOnReboot(view: View) {
        GlobalScope.launch (Dispatchers.IO){
            val prefs = requireActivity().getSharedPreferences("equalizers",Context.MODE_PRIVATE)
            val saveEq = prefs.getString("equalizer","Normal")
            withContext(Dispatchers.Main){
                val labels = arrayOf(
                    view.findViewById<TextView>(R.id.txt_60),
                    view.findViewById<TextView>(R.id.txt_230),
                    view.findViewById<TextView>(R.id.txt_910),
                    view.findViewById<TextView>(R.id.txt_360),
                    view.findViewById<TextView>(R.id.txt_14))
                equalizeName.text = "$saveEq"
                myService?.blackManEqualizer(seekBarsToBeUsed,labels)



            }

        }






    }

    private fun stateChecking(seekBars:Array<SeekBar>){
        for (x in seekBars.indices){
            val seekBar = seekBars[x]
            seekBar.alpha = 1.0f
            seekBar.isEnabled = true
        }
        updateEqualizerOnReboot(simpleView)
        checkerStateManager(true)

    }
    private fun stateUnChecking(seekBars2:Array<SeekBar>){
        for (x in seekBars2.indices){
          val seekBar = seekBars2[x]
            seekBar.alpha = 0.1f
            seekBar.isEnabled = false
        }
        myService?.releaseEqualizer()
        checkerStateManager(false)

    }
    private fun checkerStateManager(state:Boolean){
        val editor = requireActivity().getSharedPreferences("checkers",
            Context.MODE_PRIVATE).edit()
        editor.apply {
            putBoolean("checker",state)
            apply()
        }
    }
    private  fun firstCheckerMaster(){
        val prefs = requireActivity().getSharedPreferences("checkers",
            Context.MODE_PRIVATE)
        val state = prefs.getBoolean("checker",false)
        if (state){
            switch.isChecked = true
            stateChecking(seekBarsToBeUsed)

        }else{
            switch.isChecked = false
            stateUnChecking(seekBarsToBeUsed)
        }



    }






}