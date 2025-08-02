package com.example.musict

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


class VideoHistoryViewHolder(item:View):RecyclerView.ViewHolder(item) {

    val vI = item.findViewById<ImageView>(R.id.horiimg)!!


    val vD = item.findViewById<TextView>(R.id.horivideoDuration)!!
    val lastD = item.findViewById<TextView>(R.id.horivideoDurationlastmemory)!!
    val videoHoriTitle = item.findViewById<TextView>(R.id.horividdeotitle)!!


}