package com.example.musict

import android.view.View
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class VideoPitchViewHolder(item:View):RecyclerView.ViewHolder(item) {
    val speedText = item.findViewById<TextView>(R.id.videopitchtext)!!

}