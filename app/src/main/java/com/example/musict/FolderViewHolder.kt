package com.example.musict

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FolderViewHolder(item:View):RecyclerView.ViewHolder(item) {
    val folderNames = item.findViewById<TextView>(R.id.folderNames)!!
    val folderImg = item.findViewById<ImageView>(R.id.foldericon)!!
}