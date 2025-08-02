package com.example.musict

import android.view.View
import android.widget.ImageButton

import android.widget.TextView

import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.recyclerview.widget.RecyclerView


class ListRecyclerViewHolder(item:View):RecyclerView.ViewHolder(item) {

    val songName = item.findViewById<TextView>(R.id.songName)!!


    val duration = item.findViewById<TextView>(R.id.duration)!!
    val size = item.findViewById<TextView>(R.id.size)!!
    val songId = item.findViewById<TextView>(R.id.song_id)!!
    val g = item.findViewById<CoordinatorLayout>(R.id.modecontainer)!!
    val mimeType = item.findViewById<TextView>(R.id.listmimetype)!!
    val more = item.findViewById<ImageButton>(R.id.more)!!







}