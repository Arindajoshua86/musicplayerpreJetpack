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

class SongInArtistAdapter(private val context: Context,
                          private val artistReaderActivity: ArtistReaderActivity,
                          val item:ArrayList<SongsInArtist>):RecyclerView.Adapter<SongInArtistViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongInArtistViewHolder {
       val view = LayoutInflater.from(parent.context).inflate(R.layout.songsinartist,parent,false)
        return SongInArtistViewHolder(view)
    }

    override fun getItemCount(): Int {
        return item.size
    }

    override fun onBindViewHolder(holder: SongInArtistViewHolder, position: Int) {
        val i = item[position]

        holder.songId.text = "${i.id2}"
        holder.songName.text = i.title2
        holder.sizeA.text = formatFileSize(i.size2!!)
        holder.durationA.text = formatString(i.duration22!!)

        holder.songId.setOnClickListener {
            artistReaderActivity.passPosition(i.idCount!!,i.filePath2!!)


        }

        holder.songName.setOnClickListener {
            artistReaderActivity.passPosition(i.idCount!!,i.filePath2!!)


        }

        holder.sizeA.setOnClickListener {
            artistReaderActivity.passPosition(i.idCount!!,i.filePath2!!)


        }
        holder.durationA.setOnClickListener {
            artistReaderActivity.passPosition(i.idCount!!,i.filePath2!!)


        }
        holder.more.setOnClickListener {
            artistReaderActivity.moveToMore(i.idCount!!,i.idNeeded!!,i.filePath2!!,i.album22!!,i.artist223!!)
        }



    }

    private fun formatString(s:Long):String{
        val h = s/3600000
        val m = (s%3600000)/60000
        val ss = ((s%3600000)%60000)/1000
        return  String.format("%02d:%02d:%02d",h,m,ss)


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