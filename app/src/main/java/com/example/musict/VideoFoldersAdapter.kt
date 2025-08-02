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
import kotlin.random.Random

class VideoFoldersAdapter(
    private val context: Context,
    private val item:ArrayList<VideoFolderInfo>,
    private val videoFolderFragment: VideoFolderFragment
    ):RecyclerView.Adapter<VideoFoldersViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoFoldersViewHolder {
        val view  = LayoutInflater.from(parent.context).inflate(R.layout.videofolderlist,parent,false)
        return VideoFoldersViewHolder(view)

    }

    override fun getItemCount(): Int  = item.size

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: VideoFoldersViewHolder, position: Int) {
        val speed:List<Int> = listOf(
            R.drawable.f2,
            R.drawable.f3

        )
        val randomIndex = speed[Random.nextInt(speed.size)]
        Glide.with(context)
            .load(randomIndex)
            .into(holder.img)

        holder.videoFolderNames.text = "${item[position].folderPath}"
        holder.videoFolderNames.setOnClickListener {
            videoFolderFragment.positionr(item[position].postion!!)
        }
        holder.img.setOnClickListener {
            videoFolderFragment.positionr(item[position].postion!!)

        }
        holder.p.setOnClickListener {
            videoFolderFragment.positionr(item[position].postion!!)

        }

    }



}