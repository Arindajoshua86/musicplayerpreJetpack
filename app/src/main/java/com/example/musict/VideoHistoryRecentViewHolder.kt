package com.example.musict

import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import de.hdodenhof.circleimageview.CircleImageView

class VideoHistoryRecentViewHolder(item:View):RecyclerView.ViewHolder(item) {
    val tH = item.findViewById<TextView>(R.id.dhorivideotitle)!!
    val vI = item.findViewById<ImageView>(R.id.dhoriimg)!!
    val vR = item.findViewById<TextView>(R.id.dhorivideoresolution)!!
    val vS = item.findViewById<TextView>(R.id.dhorivideosize)!!

    val lastD = item.findViewById<TextView>(R.id.dhorivideoDurationlastmemory)!!
    val deleteP = item.findViewById<LinearLayout>(R.id.deleterecent)!!
    val deleteText = item.findViewById<ImageButton>(R.id.deleterecentText)!!


}