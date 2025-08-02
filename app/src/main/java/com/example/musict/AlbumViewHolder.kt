package com.example.musict

import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AlbumViewHolder(item:View):RecyclerView.ViewHolder(item) {

    val albumId = item.findViewById<ImageView>(R.id.albumid)!!
    val albumName = item.findViewById<TextView>(R.id.albumname)!!
    val ap = item.findViewById<LinearLayout>(R.id.alparent)!!
    val number = item.findViewById<TextView>(R.id.number)!!
}