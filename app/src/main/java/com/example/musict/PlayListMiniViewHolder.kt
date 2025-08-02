package com.example.musict

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PlayListMiniViewHolder(private val itemView:View):RecyclerView.ViewHolder(itemView) {
    val textMan = itemView.findViewById<TextView>(R.id.playlistminitext)!!

}