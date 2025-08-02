package com.example.musict

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.log10
import kotlin.math.pow

class RecordeFilesAdapter(
    private val recordedFilesFragment: RecordedFilesFragment,
    private val items:ArrayList<RecordInfo>)
    :RecyclerView.Adapter<RecordedFilesViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecordedFilesViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.recordedfiles_item,parent,false)

        return RecordedFilesViewHolder(view)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: RecordedFilesViewHolder, position: Int) {
        val i = items[position]
        holder.recordedPosition.text = "${i.positionS}"
        holder.recordeName.text = i.titleRr
        holder.recordedDuration.text = formatString(i.durationR!!)
        holder.recordedSize.text = formatFileSize(i.sizeR!!)
        // clicks
        holder.recordedPosition.setOnClickListener {
            recordedFilesFragment.positionToPlayer(i.position!!,i.filePathR!!)
        }
        holder.recordeName.setOnClickListener {
            recordedFilesFragment.positionToPlayer(i.position!!,i.filePathR!!)
        }
        holder.recordedDuration.setOnClickListener {
            recordedFilesFragment.positionToPlayer(i.position!!,i.filePathR!!)
        }
        holder.recordedSize.setOnClickListener {
            recordedFilesFragment.positionToPlayer(i.position!!,i.filePathR!!)
        }
        holder.recordedMore.setOnClickListener {
            recordedFilesFragment.moveToMore(i.position!!,i.idR!!,i.filePathR!!,i.albumR!!,i.artistR!!)
        }
        holder.rP.setOnClickListener {
            recordedFilesFragment.positionToPlayer(i.position!!,i.filePathR!!)
        }


    }

    private fun formatString(s:Long):String{
        val h = s/3600000
        val m = (s%3600000)/60000
        val ss = ((s%3600000)%60000)/1000
        return if (h>0){
            String.format("%02d:%02d:%02d",h,m,ss)

        }else{
            String.format("%02d:%02d",m,ss)
        }



    }

    private fun formatFileSize(size:Long):String{
        if (size<=0) return "0 B"

        val units = arrayOf("B","KB","MB","GB","TB")
        val digitGroups =(log10(size.toDouble()) / log10(1024.0)).toInt()

        return String.format("%.1f %s",size/ 1024.0.pow(digitGroups.toDouble()),
            units[digitGroups]
        )
    }

}