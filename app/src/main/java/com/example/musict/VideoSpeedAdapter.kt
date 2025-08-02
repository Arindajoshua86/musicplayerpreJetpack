package com.example.musict

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class VideoSpeedAdapter(
    private val items:Array<String>,
    private val videoSpeedFragment: VideoSpeedFragment
)
    :RecyclerView.Adapter<VideoSpeedViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoSpeedViewHolder {
       val view = LayoutInflater.from(parent.context).inflate(R.layout.videospeeditems,parent,false)

        return VideoSpeedViewHolder(view)
    }

    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: VideoSpeedViewHolder, position: Int) {
        val item = items[position]
        holder.speedText.text = item
        holder.speedText.setOnClickListener {
            videoSpeedFragment.callServiceDetermineSpeed(item)
        }
    }
}