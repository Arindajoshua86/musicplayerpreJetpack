package com.example.musict

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class VideoFoldersViewHolder( item:View):RecyclerView.ViewHolder(item) {
    val img = item.findViewById<ImageView>(R.id.videofoldericon)!!
    val videoFolderNames = item.findViewById<TextView>(R.id.videofolderNames)!!
    val p = item.findViewById<CardView>(R.id.folderparentcard)!!




}