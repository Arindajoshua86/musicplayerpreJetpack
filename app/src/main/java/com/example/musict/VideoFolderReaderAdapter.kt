package com.example.musict

import android.content.Context


import android.view.LayoutInflater
import android.view.ViewGroup

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

import kotlin.math.log10
import kotlin.math.pow

class VideoFolderReaderAdapter(private val item:ArrayList<VideoInsideReaderInfo>,
    private val context: Context,
    private val videoInsideReader: VideoInsideReader
    )
    :RecyclerView.Adapter<VideoFolderReaderViewHolder>() {
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoFolderReaderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.videofolderreadlist,parent,false)

        return VideoFolderReaderViewHolder(view)
    }

    override fun getItemCount(): Int  = item.size

    override fun onBindViewHolder(holder: VideoFolderReaderViewHolder, position: Int) {

        val i = item[position]
        val h = 120
        val size = 198
        val displayMetrics = videoInsideReader.resources.displayMetrics
        val pixelSize = (size*displayMetrics.density).toInt()
        val hp = (h*displayMetrics.density).toInt()
        holder.title22.text = "${i.title222}"
        holder.resolution.text = convertResolution(i.resolution!!,i.filePath222!!)
        holder.size22.text = formatFileSize(i.size222!!)
        holder.duration222.text = formatString(i.duration222!!)
        holder.mimeType.text = i.mimeType?.let { getVideoExtensionFromMimeType(it) }
        Glide.with(context)

            .load(i.idtfilepath)
            .override(pixelSize,hp)
            .centerCrop()

            .into(holder.img)


        holder.img.setOnClickListener {
            videoInsideReader.moveToPlayer(i.id222!!,i.filePath222!!)

        }
        holder.title22.setOnClickListener {
            videoInsideReader.moveToPlayer(i.id222!!,i.filePath222!!)

        }
        holder.resolution.setOnClickListener {
            videoInsideReader.moveToPlayer(i.id222!!,i.filePath222!!)
        }
        holder.size22.setOnClickListener {
            videoInsideReader.moveToPlayer(i.id222!!,i.filePath222!!)
        }
        holder.duration222.setOnClickListener {
            videoInsideReader.moveToPlayer(i.id222!!,i.filePath222!!)
        }
       holder.card.setOnClickListener {
            videoInsideReader.moveToPlayer(i.id222!!,i.filePath222!!)
        }
        holder.more.setOnClickListener {
            videoInsideReader.moveToMoreOptions(i.filePath222!!,i.id222!!,i.idDelete!!)
        }
        holder.mimeType.setOnClickListener {
            videoInsideReader.moveToMoreOptions(i.filePath222!!,i.id222!!,i.idDelete!!)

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
    private fun convertResolution(resolution:String,filePath: String):String{
        return when {
            resolution.contains("7680x4320")->"8k"
            resolution.contains("3840x2160") -> "4k "
            resolution.contains("2048x1080")->"2k"
            resolution.contains("1920x1080") -> "1080P"
            resolution.contains("1280x720") -> "720P"
            resolution.contains("640x480") -> "480P"
            resolution.contains("480x360") -> "360P"
            resolution.contains("320x240") -> "240P"
            else -> {
                getResolution(filePath)
            }
        }


    }


    private fun getResolution(filePath:String):String{
        val uri = videoInsideReader.getVideoUri(filePath)
        val height =videoInsideReader.getHeight(context,uri!!)


        return classify(height!!)

    }
    private fun classify(height:Int):String{
        return when(height){
            in 0..240->"240p"
            in 241..360->"360p"
            in 361..480->"480P"
            in 481..720->"720P"
            in 721..1080->"1080P"
            in 1080..1440->"2k"
            in 1441..2160->"4k"
            in 2161..4320->"8k"
            else ->"..."

        }

    }

    private fun getVideoExtensionFromMimeType(mimeType: String): String? {
        return when (mimeType.lowercase()) {
            "video/mp4" -> "mp4"
            "video/x-matroska" -> "mkv"
            "video/webm" -> "webm"
            "video/avi"-> "avi"
            "video/quicktime"-> "mov"
            "video/3gpp"->"3gp"
            else -> null
        }
    }




}