package com.example.musict

import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class RecordedFilesViewHolder(item:View):RecyclerView.ViewHolder(item) {
    val recordeName = item.findViewById<TextView>(R.id.recordedName)!!
    val recordedDuration = item.findViewById<TextView>(R.id.recordedduration)!!
    val recordedSize = item.findViewById<TextView>(R.id.recordedsize)!!
    val recordedMore = item.findViewById<ImageButton>(R.id.recordedmore)!!
    val recordedPosition = item.findViewById<TextView>(R.id.recordedposition)!!
    val rP = item.findViewById<CardView>(R.id.recordingparent222)!!
}