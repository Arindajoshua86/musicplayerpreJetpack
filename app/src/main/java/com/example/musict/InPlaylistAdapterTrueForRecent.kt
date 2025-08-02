package com.example.musict

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

import kotlin.math.log10
import kotlin.math.pow


class InPlaylistAdapterTrueForRecent(
    private val floatingActionButton:LinearLayout,
    private val name:String,
    private val playListReader: PlayListReader,
    private val context: Context,
    private val items:ArrayList<RecenttRows>
):RecyclerView.Adapter<InPlayListViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InPlayListViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.inplaylistitems,parent,false)
        return InPlayListViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: InPlayListViewHolder, position: Int) {
        val item = items[position]

        holder.img.text = "${item.p2}"
        holder.name.text = item.title222
        holder.name.setOnClickListener {
            playListReader.positionGo(item.postion!!,item.path22!!)
        }
        holder.size.text = formatFileSize(item.size22!!)
        holder.size.setOnClickListener {
            playListReader.positionGo(item.postion!!,item.path22!!)
        }
        holder.duration.text = formatString(item.duration22!!)
        holder.duration.setOnClickListener {
            playListReader.positionGo(item.postion!!,item.path22!!)

        }
        holder.artist.text = item.artist22
        holder.artist.setOnClickListener {
            playListReader.positionGo(item.postion!!,item.path22!!)
        }
        if (name =="Recently played"){
            holder.more.visibility = View.GONE
            floatingActionButton.visibility = View.GONE
        }else{
            holder.more.setOnClickListener {
                playListReader.moveToMore(item.path22!!)
            }

        }




        //
    }


    private fun formatFileSize(size:Long):String{
        if (size<=0) return "0 B"

        val units = arrayOf("B","KB","MB","GB","TB")
        val digitGroups =(log10(size.toDouble()) / log10(1024.0)).toInt()

        return String.format("%.1f %s",size/ 1024.0.pow(digitGroups.toDouble()),
            units[digitGroups]
        )
    }
    fun formatString(s:Long):String{
        val h = s/3600000
        val m = (s%3600000)/60000
        val ss = ((s%3600000)%60000)/1000
        return if (h>0){
            String.format("%02d:%02d:%02d",h,m,ss)

        }else{
            String.format("%02d:%02d",m,ss)
        }



    }





}



