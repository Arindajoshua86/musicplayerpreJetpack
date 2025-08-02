package com.example.musict

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import kotlin.math.log10
import kotlin.math.pow
import kotlin.random.Random

class SongInAlbumAdapter(
    private val context: Context,
    private val songsInAlbumActivity: SongsInAlbumActivity,
    private val  items:ArrayList<InAlbumInfo>):RecyclerView.Adapter<SongsInAlbumViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongsInAlbumViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.albumson,parent,false)
        return SongsInAlbumViewHolder(view)

    }

    override fun getItemCount(): Int {
       return items.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: SongsInAlbumViewHolder, position: Int) {
        val item = items[position]
        Glide.with(context)
            .load(R.drawable.baseline_album_24)
            .into(holder.img)
         holder.titles.text  = item.title2

        holder.sizes.text = formatFileSize(item.size2!!)
        holder.durations.text = formatString(item.duration22!!)
        holder.mimeType.text = getAudioExtensionFromMimeType(item.mimeTypeSon!!)
        holder.mimeType.setOnClickListener {
            songsInAlbumActivity.positionr(item.id2!!)

        }
        holder.img.setOnClickListener {
            songsInAlbumActivity.positionr(item.id2!!)
        }
        holder.more.setOnClickListener {
         songsInAlbumActivity.moveToMore(item.id2!!,
             item.oooo!!, item.filePath2!!, item.album22!!, item.artist22!!
         )
        }
        holder.titles.setOnClickListener {
            songsInAlbumActivity.positionr(item.id2!!)
        }

        holder.sizes.setOnClickListener {
            songsInAlbumActivity.positionr(item.id2!!)
        }
        holder.durations.setOnClickListener {
            songsInAlbumActivity.positionr(item.id2!!)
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