package com.example.musict

import android.annotation.SuppressLint

import android.content.Context


import android.view.LayoutInflater
import android.view.ViewGroup


import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide


import kotlin.math.log10
import kotlin.math.pow

class VideoListAdapter(
    private val videosFragment: VideosFragment,
    val context: Context,
    private val item: ArrayList<VideoInfo>
):RecyclerView.Adapter<VideoListViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoListViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.video_list_item,parent,false)
        return VideoListViewHolder(view)

    }

    override fun getItemCount(): Int {
        return item.size

    }

    override fun onBindViewHolder(holder: VideoListViewHolder, position: Int) {

        val i = item[position]
        val size = 210
        val h = 140
        val displayMetrics = videosFragment.resources.displayMetrics
        val pixelSize = (size*displayMetrics.density).toInt()
        val hp = (h*displayMetrics.density).toInt()
        Glide.with(context).load(i.idtfilepath!!)
            .override(pixelSize,hp)
            .centerCrop()
            .into(holder.img)
        holder.videoTitle.text = i.title
        holder.videoDuration.text = formatString(i.duration!!)
        holder.videoSize.text = formatFileSize(i.size!!)
        holder.videoResolution.text = i.heightv?.let { classify(it) }
        holder.videoMimetype.text = i.mimeType?.let { getVideoExtensionFromMimeType(it) }
        // clicks is
        holder.videoMimetype.setOnClickListener {
            videosFragment.moveToPlayer(i.id!!,i.filePath!!)

        }
        holder.img.setOnClickListener {
            videosFragment.moveToPlayer(i.id!!,i.filePath!!)
        }
        holder.videoTitle.setOnClickListener {
            videosFragment.moveToPlayer(i.id!!,i.filePath!!)
        }
        holder.videoDuration.setOnClickListener {
            videosFragment.moveToPlayer(i.id!!,i.filePath!!)
        }
        holder.videoSize.setOnClickListener {
            videosFragment.moveToPlayer(i.id!!,i.filePath!!)
        }
        holder.videoResolution.setOnClickListener {
            videosFragment.moveToPlayer(i.id!!,i.filePath!!)
        }
        holder.videoMoreOptions.setOnClickListener {
            videosFragment.showDialog(i.id!!,i.idDelete!!,i.filePath!!)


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

    @SuppressLint("SuspiciousIndentation")
    fun formatFileSize(size:Long):String{
        if (size<=0) return "0 B"

        val units = arrayOf("B","KB","MB","GB","TB")
        val digitGroups =(log10(size.toDouble()) / log10(1024.0)).toInt()

        return String.format("%.1f %s",size/ 1024.0.pow(digitGroups.toDouble()),
            units[digitGroups]
        )
    }
    private fun classify(height: Int):String{
        return when(height){
            in 0..240->"240p"
            in 241..360->"360p"
            in 361..480->"480P"
            in 481..720->"720P"
            in 721..1080->"1080P"
            in 1080..1440->"2k"
            in 1441..2160->"4k"
            in 2161..4320->"8k"
            else ->"k"

        }

    }
    /// get types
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