package com.example.musict


import android.annotation.SuppressLint
import android.content.Context

import android.view.LayoutInflater
import android.view.ViewGroup

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class PlayListAdapter(
    private val context: Context,
    private val item: ArrayList<PlayListInfo>,
    private val musicService: MusicService
):RecyclerView.Adapter<PlayListViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlayListViewHolder {
       val view = LayoutInflater.from(parent.context).inflate(R.layout.playlistitem,parent,false)
        return  PlayListViewHolder(view)
    }

    override fun getItemCount(): Int = item.size

    @SuppressLint("SuspiciousIndentation", "SetTextI18n")
    override fun onBindViewHolder(holder: PlayListViewHolder, position: Int) {
        val x = item[position]
        Glide.with(context)
                .load(R.drawable.baseline_album_24)
                .into(holder.playMain)
        holder.playListName.text = x.nameTT
            holder.cR.text = "createdOn: ${changeTimeStamp(x.createdAt!!)}"


            holder.playListName.setOnClickListener {
              musicService.prepareReader(x.idTT!!,x.nameTT!!)

            }
            holder.delete.setOnClickListener {
               musicService.deletePlaylistStart(x.nameTT)
            }
            holder.playMain.setOnClickListener {

            }





    }


    private fun changeTimeStamp(date: Long): String {
        return java.text.SimpleDateFormat("dd-MM-yyyy", java.util.Locale.getDefault())
            .format(java.util.Date(date)) ?: "Unknown Date"
    }





}