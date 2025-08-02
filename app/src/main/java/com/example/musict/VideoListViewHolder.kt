package com.example.musict

import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView

class VideoListViewHolder(item:View):RecyclerView.ViewHolder(item) {

    val img = item.findViewById<ImageView>(R.id.img)!!
    val videoTitle = item.findViewById<TextView>(R.id.videotitle)!!
    val videoResolution = item.findViewById<TextView>(R.id.videoresolution)!!
    val videoSize = item.findViewById<TextView>(R.id.videosize)!!
    val videoDuration = item.findViewById<TextView>(R.id.videoDuration)!!
    val videoMoreOptions = item.findViewById<ImageButton>(R.id.videomoreoptions)!!
    val videoMimetype = item.findViewById<TextView>(R.id.videomimetype)!!



}