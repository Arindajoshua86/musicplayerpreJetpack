package com.example.musict

import android.view.View
import android.widget.LinearLayout

import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView


class AddPlayListViewHolder(item:View):RecyclerView.ViewHolder(item) {
    val songname = item.findViewById<TextView>(R.id.songnnameplaylist)!!
    val parent = item.findViewById<LinearLayout>(R.id.songnnameplaylistParent)!!


}