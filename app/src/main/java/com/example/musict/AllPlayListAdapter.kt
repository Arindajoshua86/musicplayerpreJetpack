package com.example.musict

import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView

class AllPlayListAdapter(
    private val name:String,
    private val context: Context,
    private val c:AddToPlayListActivity,
    val item:ArrayList<AddToListInfo>)
    :RecyclerView.Adapter<AddPlayListViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AddPlayListViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.addtoplaylists,parent,false)
        return AddPlayListViewHolder(view)

    }

    override fun getItemCount(): Int {
        return item.size

    }

    override fun onBindViewHolder(holder: AddPlayListViewHolder, position: Int) {
        val i = item[position]
        holder.songname.text ="${i.title}"

        holder.songname.setOnClickListener {
            c.passId(i.id!!,i.path!!,i.size!!,i.duration!!,i.artist!!,i.title!!,name,i.album!!)

        }
        holder.parent.setOnClickListener {
            c.passId(i.id!!,i.path!!,i.size!!,i.duration!!,i.artist!!,i.title!!,name,i.album!!)

        }



    }

}