package com.example.musict

import android.view.View
import android.widget.ImageView
import android.widget.TextView

import androidx.recyclerview.widget.RecyclerView

class ArtistViewHolder(item:View):RecyclerView.ViewHolder(item) {
    val artistId = item.findViewById<ImageView>(R.id.aristid)!!
    val artistName = item.findViewById<TextView>(R.id.aristname)!!
    val numberOfSongs = item.findViewById<TextView>(R.id.numberofsongs)!!
   // val card = item.findViewById<CardView>(R.id.card)!!
}