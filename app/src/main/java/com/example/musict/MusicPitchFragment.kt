package com.example.musict

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.RecyclerView


class MusicPitchFragment : DialogFragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var close:ImageButton
    interface MusicPitchDeterminant{
        fun setPitch(pitch:String)
    }
    private var listner:MusicPitchDeterminant?=null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is MusicPitchDeterminant){
            listner = context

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

        val view = inflater.inflate(R.layout.fragment_music_pitch, container, false)
        recyclerView = view.findViewById(R.id.musicpitchrv)
        close = view.findViewById(R.id.musicspitchclose)
        close.setOnClickListener {
            this@MusicPitchFragment.dismiss()
        }
        val adapter = MusicPitchAdapter(this@MusicPitchFragment)
        recyclerView.adapter = adapter

        return view
    }
    
    fun setPitchToListner(pitch:String){
        listner?.setPitch(pitch)
        this@MusicPitchFragment.dismiss()

    }


}