package com.example.musict

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView

class VideoPitchAdapter(
    private val items:Array<String>,
    private val videoPitchFragment: VideoPitchFragment
)
    :RecyclerView.Adapter<VideoPitchViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoPitchViewHolder {
       val view = LayoutInflater.from(parent.context).inflate(R.layout.videopitchitems,parent,false)

        return VideoPitchViewHolder(view)
    }

    override fun getItemCount(): Int = items.size
    override fun onBindViewHolder(holder: VideoPitchViewHolder, position: Int) {
        val item = items[position]
        holder.speedText.text = item
        holder.speedText.setOnClickListener {
           videoPitchFragment.callServiceDetermineSpeed(item)
        }
    }
}