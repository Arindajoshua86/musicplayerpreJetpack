package com.example.musict

import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ToBePlayedViewHolder(item: View):RecyclerView.ViewHolder(item){
    val imgToBe = item.findViewById<ImageView>(R.id.tobeimg)!!
    val videoTitleToBe = item.findViewById<TextView>(R.id.tobevideotitle)!!
    val videoResolutionToBe = item.findViewById<TextView>(R.id.tobevideoresolution)!!
    val videoSizeToBe = item.findViewById<TextView>(R.id.tovideosize)!!
    val videoMimetypeToBe = item.findViewById<TextView>(R.id.tovideomimetype)!!
    val videoDurationToBe = item.findViewById<TextView>(R.id.tobevideoDuration)!!
    val videoMoreOptionsToBe = item.findViewById<ImageButton>(R.id.tobevideomoreoptions)!!
}