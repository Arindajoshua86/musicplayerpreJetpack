package com.example.musict

import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class VideoFolderReaderViewHolder(item:View):RecyclerView.ViewHolder(item) {
    val img = item.findViewById<ImageView>(R.id.videoinfolderimg)!!
    val duration222 = item.findViewById<TextView>(R.id.videoinfoldervideoDuration)!!
    val title22 = item.findViewById<TextView>(R.id.videoinfoldervideotitle)!!
    val resolution = item.findViewById<TextView>(R.id.videoinfoldervideoresolution)!!
    val size22 = item.findViewById<TextView>(R.id.videoinfoldervideosize)!!
    val card = item.findViewById<LinearLayout>(R.id.linearparentfolder)!!
    val mimeType = item.findViewById<TextView>(R.id.ideoinfoldervideomimetype)!!
    val more = item.findViewById<ImageButton>(R.id.videoinfoldervideomoreoptions)!!


}