package com.example.musict

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class VideoSizeAdapter(
    private val items:Array<String>,
    private val videoSizeFragment: VideoSizeFragment
)
    :RecyclerView.Adapter<VideoSizeViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoSizeViewHolder {
       val view = LayoutInflater.from(parent.context).inflate(R.layout.videosizeitems,parent,false)

        return VideoSizeViewHolder(view)
    }

    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: VideoSizeViewHolder, position: Int) {
        val item = items[position]
        holder.sizeText.text = item
        holder.sizeText.setOnClickListener {
           videoSizeFragment.callServiceDetermineSpeed(item)
        }
    }
}