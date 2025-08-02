package com.example.musict

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class VideoSizeViewHolder(item:View):RecyclerView.ViewHolder(item) {
    val sizeText = item.findViewById<TextView>(R.id.videosizetext)!!

}