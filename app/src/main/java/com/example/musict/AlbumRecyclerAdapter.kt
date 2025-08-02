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


class AlbumRecyclerAdapter(val r:Context,val context: AlbumFragment,
                           private val item:ArrayList<AlbumInfo>):RecyclerView.Adapter<AlbumViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AlbumViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.albumlist,parent,false)
        return AlbumViewHolder(view)

    }

    override fun getItemCount(): Int {
        return item.size

    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: AlbumViewHolder, position: Int) {
        val i = item[position]
        Glide.with(r)
            .load(R.drawable.aa)
            .into(holder.albumId)





        holder.number.text ="${i.number} Songs"

        holder.albumName.text ="${i.album}"

        holder.albumId.setOnClickListener {
            context.passId(i.id!!)

        }
        holder.albumName.setOnClickListener {
            context.passId(i.id!!)

        }
        holder.ap.setOnClickListener {
            context.passId(i.id!!)

        }

    }








}