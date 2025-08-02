package com.example.musict

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class MusicSpeedViewHolder(itemView:View):RecyclerView.ViewHolder(itemView) {
    val textToShow = itemView.findViewById<TextView>(R.id.musicspeedtext)!!

}