package com.example.musict

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.RecyclerView

class MusicSpeedFragment : DialogFragment() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var close:ImageButton
    // interface
    interface  MusicSpeedDeterminant{
        fun startSetSpeed(speed: String)
    }
    private var listener:MusicSpeedDeterminant?=null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is MusicSpeedDeterminant){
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

        val view =  inflater.inflate(R.layout.fragment_music_speed, container, false)
        recyclerView = view.findViewById(R.id.musicspeedrv)
        close = view.findViewById(R.id.musicspeedclose)
        close.setOnClickListener {
            this.dismiss()
        }

            val adapter = MusicSpeedAdapter(this@MusicSpeedFragment)
            recyclerView.adapter = adapter
        return  view
    }

     fun speedChanger(speed:String){

             someEvent(speed)
     }

    private fun someEvent(speed: String){
        listener?.startSetSpeed(speed)
        this@MusicSpeedFragment.dismiss()

    }





}