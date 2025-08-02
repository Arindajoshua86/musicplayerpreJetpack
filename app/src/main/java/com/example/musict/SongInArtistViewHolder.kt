package com.example.musict

import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SongInArtistViewHolder(item:View):RecyclerView.ViewHolder(item) {
    val songId = item.findViewById<TextView>(R.id.song_ida)!!
    val songName = item.findViewById<TextView>(R.id.songNamea)!!
    val sizeA = item.findViewById<TextView>(R.id.sizea)!!

    val durationA = item.findViewById<TextView>(R.id.durationa)!!
    val more = item.findViewById<ImageButton>(R.id.artistlistmore)!!

}