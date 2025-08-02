package com.example.musict

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.SeekBar
import android.widget.TextView
import androidx.fragment.app.DialogFragment

class MusicVolBaseFragment : DialogFragment() {
    private lateinit var masterClose:ImageButton
    private lateinit var volumeSeekBar:SeekBar
    private lateinit var baseSeekbar:SeekBar
    private lateinit var roundBase:TextView
    private lateinit var miniVolumeLevel:TextView

    interface  VolumeBaseMaster{
        fun setVolumeLevel(seekBar: SeekBar,textView: TextView)
        fun setBaseLevel(seekBar: SeekBar,textView: TextView)
    }
    private var listener:VolumeBaseMaster?=null
    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is VolumeBaseMaster){
            listener = context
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
                Pair((screenWidth*0.8).toInt(),(screenHeight*0.3).toInt())

            }
            else->{
                Pair((screenWidth*0.9).toInt(),(screenHeight*0.3).toInt())
            }

        }
        window?.setLayout(width,height)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view =  inflater.inflate(R.layout.fragment_music_vol_base, container, false)
        masterClose = view.findViewById(R.id.masterbaseclose)
        volumeSeekBar = view.findViewById(R.id.mastervolumeseekBar)
        baseSeekbar = view.findViewById(R.id.masterbaseseekBar)
        roundBase = view.findViewById(R.id.roundbasemini)
        miniVolumeLevel = view.findViewById(R.id.minivolumelevel)
        masterClose.setOnClickListener {
            this@MusicVolBaseFragment.dismiss()
        }
        baseLevelSet(baseSeekbar,roundBase)
        volumeManualSet(volumeSeekBar,miniVolumeLevel)




        return view
    }

    private fun volumeManualSet(seekBar: SeekBar,textView: TextView){
        listener?.setVolumeLevel(seekBar,textView)

    }
    private fun baseLevelSet(seekBar: SeekBar,textView: TextView){
        listener?.setBaseLevel(seekBar,textView)
    }


}