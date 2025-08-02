package com.example.musict

import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import kotlin.random.Random

class FolderAdapter(val r:Context,private val item:ArrayList<FolderInfo>,
    private val folderFragment: FolderFragment
    ) :RecyclerView.Adapter<FolderViewHolder>(){
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FolderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.folderlist,parent,false)
        return FolderViewHolder(view)


    }

    override fun getItemCount(): Int = item.size

    override fun onBindViewHolder(holder: FolderViewHolder, position: Int) {

        val speed:List<Int> = listOf(
            R.drawable.f2,
            R.drawable.f3


        )
        val randomIndex = speed[Random.nextInt(speed.size)]
        Glide.with(r)
            .load(randomIndex)
            .into(holder.folderImg)



        holder.folderNames.text = "${item[position].folderPath}"
        holder.folderNames.setOnClickListener {
            folderFragment.positionr(item[position].postion!!)

        }
        holder.folderImg.setOnClickListener {
            folderFragment.positionr(item[position].postion!!)

        }

    }


}