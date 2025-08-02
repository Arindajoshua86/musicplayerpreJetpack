package com.example.musict

import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.log10
import kotlin.math.pow

class InFolderAdapter(private val contextReal: Context,
                      private val itemList:ArrayList<InFolderInfo>,
    private val context:InFolderReaderActivity
    )
    :RecyclerView.Adapter<InFolderViewHolder>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InFolderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.listinfolder,parent,false)
        return  InFolderViewHolder(view)

    }

    override fun getItemCount(): Int = itemList.size

    override fun onBindViewHolder(holder: InFolderViewHolder, position: Int) {
        val item = itemList[position]

        holder.songName.text = item.title
        holder.folderDuration.text = formatString(item.duration!!)
        holder.songSize.text = formatFileSize(item.size!!)
        holder.songId.text = "${item.id22}"

        holder.songName.setOnClickListener {
            context.positionr(item.id!!,item.filePath!!)

        }

        holder.folderDuration.setOnClickListener {
            context.positionr(item.id!!,item.filePath!!)

        }

        holder.songId.setOnClickListener {
            context.positionr(item.id!!,item.filePath!!)

        }

        holder.songSize.setOnClickListener {
            context.positionr(item.id!!,item.filePath!!)

        }
        holder.moreFolder.setOnClickListener {
            context.moveToMore(item.id!!,item.ooo!!,item.filePath!!,item.album!!,item.artist!!)


        }




    }

    private fun formatString(s:Long):String{
        val h = s/3600000
        val m = (s%3600000)/60000
        val ss = ((s%3600000)%60000)/1000
        return if (h>0){
            String.format("%02d:%02d:%02d",h,m,ss)

        }else{
            String.format("%02d:%02d",m,ss)
        }



    }

    private fun formatFileSize(size:Long):String{
        if (size<=0) return "0 B"

        val units = arrayOf("B","KB","MB","GB","TB")
        val digitGroups =(log10(size.toDouble()) / log10(1024.0)).toInt()

        return String.format("%.1f %s",size/ 1024.0.pow(digitGroups.toDouble()),
            units[digitGroups]
        )
    }


}