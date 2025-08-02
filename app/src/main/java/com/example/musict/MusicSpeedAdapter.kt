package com.example.musict

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class MusicSpeedAdapter(private val musicSpeedFragment: MusicSpeedFragment):
    RecyclerView.Adapter<MusicSpeedViewHolder>() {
    private val speed = listOf("1x","0.5x","1.5x","2x","2.5x","3x")

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MusicSpeedViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.musicspeeditems,parent,false)
        return  MusicSpeedViewHolder(view)
    }
    override fun getItemCount(): Int = speed.size

    override fun onBindViewHolder(holder: MusicSpeedViewHolder, position: Int) {
        val item = speed[position]
        holder.textToShow.text = item
        holder.textToShow.setOnClickListener {
            musicSpeedFragment.speedChanger(item)
        }


    }
}