package com.example.musict

import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PlayListViewHolder(private val itemView:View):RecyclerView.ViewHolder(itemView) {

    val playListName = itemView.findViewById<TextView>(R.id.playlistname)!!
    val delete = itemView.findViewById<ImageView>(R.id.plalistmore)!!
    val playMain = itemView.findViewById<ImageView>(R.id.playlistmainfirst)!!

    val cR = itemView.findViewById<TextView>(R.id.playlistcreated)!!


}