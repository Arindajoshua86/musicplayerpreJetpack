package com.example.musict


import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat


import androidx.recyclerview.widget.RecyclerView
import kotlin.math.log10
import kotlin.math.pow

class ListRecyclerViewAdapter(val context: ListFragment,
                              private val itemList:ArrayList<AudioInfo>)
    :RecyclerView.Adapter<ListRecyclerViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListRecyclerViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item,parent,false)
        return ListRecyclerViewHolder(view)

    }

    override fun getItemCount(): Int {
       return itemList.size

    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ListRecyclerViewHolder, position: Int) {
        val item = itemList[position]
        holder.songName.text = item.title
        holder.duration.text = formatString(item.duration!!)
        holder.duration.text = formatString(item.duration!!)
        holder.size.text = formatFileSize(item.size!!)
        holder.songId.text = "${item.id22}"
        holder.mimeType.text = getAudioExtensionFromMimeType(item.listMimeType!!)
        holder.mimeType.setOnClickListener {
            context.showDialog(item.id!!,item.ooo!!,item.filePath!!,item.album!!,item.artist!!)

        }
        holder.more.setOnClickListener {

            context.showDialog(item.id!!,item.ooo!!,item.filePath!!,item.album!!,item.artist!!)
        }
        holder.songName.setOnClickListener {
         context.positionr(item.id!!,item.filePath!!)

        }
        holder.duration.setOnClickListener {
            context.positionr(item.id!!,item.filePath!!)

        }
        holder.songId.setOnClickListener {
            context.positionr(item.id!!,item.filePath!!)
 
        }
        holder.size.setOnClickListener {
            context.positionr(item.id!!,item.filePath!!)

        }
        holder.g.setOnClickListener {
            context.positionr(item.id!!,item.filePath!!)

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
    private fun getAudioExtensionFromMimeType(mimeType: String): String? {
        return when (mimeType.lowercase()) {
            "audio/mpeg" -> "mp3"
            "audio/mp4", "audio/m4a" -> "m4a"
            "audio/wav" -> "wav"
            "audio/amr" -> "amr"
            "audio/ogg", "application/ogg" -> "ogg"
            "audio/x-aiff", "audio/aiff" -> "aiff"
            else -> null
        }
    }

}