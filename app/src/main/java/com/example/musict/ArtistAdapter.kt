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

class ArtistAdapter(
    private val context: Context,
    private val artistFragment: ArtistFragment,
    private val items:ArrayList<ArtistInfo>):RecyclerView.Adapter<ArtistViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ArtistViewHolder {
       val view = LayoutInflater.from(parent.context).inflate(R.layout.artist,parent,false)

        return ArtistViewHolder(view)
    }

    override fun getItemCount(): Int {
       return items.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ArtistViewHolder, position: Int) {
        val item = items[position]
        Glide.with(context)
            .load(R.drawable.albumm)
            .into(holder.artistId)


        holder.artistName.text = "${item.artista}"
        holder.numberOfSongs.text = "${item.numberoftracks} Songs"

        holder.artistId.setOnClickListener {
            artistFragment.passPosition(item.id!!,item.artista!!)
        }
        holder.artistName.setOnClickListener {
            artistFragment.passPosition(item.id!!,item.artista!!)
        }
        holder.numberOfSongs.setOnClickListener {
            artistFragment.passPosition(item.id!!,item.artista!!)
        }
    }



}