package com.example.musict

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class MusicPitchAdapter(private val musicPitchFragment: MusicPitchFragment) :
    RecyclerView.Adapter<MusicPitchViewHolder>(){
    private val pitches = listOf("1x","0.5x","1.5x","2x","2.5x","3x")
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MusicPitchViewHolder {
      val view = LayoutInflater.from(parent.context).inflate(R.layout.musicpitchitems,parent,false)

        return MusicPitchViewHolder(view)
    }

    override fun onBindViewHolder(holder: MusicPitchViewHolder, position: Int) {
        val item = pitches[position]
        holder.pitchText.text = item
        holder.pitchText.setOnClickListener {
            musicPitchFragment.setPitchToListner(item)

        }
    }
    override fun getItemCount(): Int = pitches.size
}