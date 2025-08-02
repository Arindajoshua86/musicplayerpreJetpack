package com.example.musict

import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class InFolderViewHolder(item:View):RecyclerView.ViewHolder(item) {
    val songId = item.findViewById<TextView>(R.id.foldersong_id)!!
    val songName = item.findViewById<TextView>(R.id.flodersongName)!!
    val songSize = item.findViewById<TextView>(R.id.foldersize)!!
    val folderDuration = item.findViewById<TextView>(R.id.folderduration)!!
    val moreFolder = item.findViewById<ImageButton>(R.id.folderlistmore)!!


}