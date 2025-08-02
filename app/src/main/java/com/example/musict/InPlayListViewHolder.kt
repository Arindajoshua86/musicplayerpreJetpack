package com.example.musict

import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class InPlayListViewHolder(private val item:View):RecyclerView.ViewHolder(item) {
    val img  = item.findViewById<TextView>(R.id.playsong_id)!!
    val name = item.findViewById<TextView>(R.id.playsongName)!!
    val size = item.findViewById<TextView>(R.id.playsize)!!
    val artist = item.findViewById<TextView>(R.id.playsong_artist)!!
    val duration = item.findViewById<TextView>(R.id.playduration)!!
    val more = item.findViewById<ImageButton>(R.id.playlistmore)!!
}