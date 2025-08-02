package com.example.musict

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MusicPitchViewHolder(itemView:View):RecyclerView.ViewHolder(itemView) {
    val pitchText =  itemView.findViewById<TextView>(R.id.musicpitchtext)!!
}