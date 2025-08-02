package com.example.musict

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class PlaylistMiniAdapter(
    private val items:ArrayList<PlayListInfo>,
    private val playlistMiniFragment: PlaylistMiniFragment
):
    RecyclerView.Adapter<PlayListMiniViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PlayListMiniViewHolder {
       val view = LayoutInflater.from(parent.context).inflate(R.layout.playlistminiitems,parent,false)

        return PlayListMiniViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: PlayListMiniViewHolder, position: Int) {
        val item = items[position]
        holder.textMan.text = item.nameTT
        holder.textMan.setOnClickListener {
            playlistMiniFragment.verifyFast(item.nameTT!!)
        }
    }
}