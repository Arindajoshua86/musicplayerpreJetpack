package com.example.musict

import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SongsInAlbumViewHolder(item:View):RecyclerView.ViewHolder(item) {
    var img = item.findViewById<ImageView>(R.id.albumidson)!!
    val titles = item.findViewById<TextView>(R.id.titleson)!!
    val sizes = item.findViewById<TextView>(R.id.sizeson)!!
    val durations = item.findViewById<TextView>(R.id.durationson)!!
    val mimeType = item.findViewById<TextView>(R.id.mimeson)!!
    val more = item.findViewById<ImageButton>(R.id.albummore)!!
}