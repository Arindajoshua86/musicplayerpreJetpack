package com.example.musict
import android.annotation.SuppressLint
import android.content.Context

import android.view.LayoutInflater
import android.view.ViewGroup

import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import kotlin.math.log10
import kotlin.math.pow

class VideoRecentAdapter(
    private val context: Context,
    private val items: ArrayList<InMovieList>,
    private val videoRecentPlayedFragment: VideoRecentPlayedFragment

) :RecyclerView.Adapter<VideoHistoryRecentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoHistoryRecentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.video_recenthorilist,parent,false)
        return VideoHistoryRecentViewHolder(view)
    }

    override fun getItemCount(): Int {
        return items.size

    }
    override fun onBindViewHolder(holder: VideoHistoryRecentViewHolder, position: Int) {
        val i = items[position]
        //checkFont(holder.tH,holder.vD,holder.vR,holder.vS)
        holder.tH.text = i.titleX

        holder.vR.text = classify(i.heightX!!.toInt(),i.resolutionX!!.toString())
        holder.vS.text = formatFileSize2(i.sizeX!!)
        holder.lastD.text = formatString(i.lastDurationX!!)
        // clicks
        holder.vI.setOnClickListener {
            videoRecentPlayedFragment.moveToplayerSpecific(i.pathX!!,i.lastDurationX!!)
        }
        holder.tH.setOnClickListener {
            videoRecentPlayedFragment.moveToplayerSpecific(i.pathX!!,i.lastDurationX!!)

        }

        holder.vR.setOnClickListener {
            videoRecentPlayedFragment.moveToplayerSpecific(i.pathX!!,i.lastDurationX!!)

        }
        holder.vS.setOnClickListener {
            videoRecentPlayedFragment.moveToplayerSpecific(i.pathX!!,i.lastDurationX!!)

        }
        holder.lastD.setOnClickListener {
            videoRecentPlayedFragment.moveToplayerSpecific(i.pathX!!,i.lastDurationX!!)

        }
        holder.deleteP.setOnClickListener {
            videoRecentPlayedFragment.deleteMovieInRecent(i.pathX!!)
        }
        holder.deleteText.setOnClickListener {
            videoRecentPlayedFragment.deleteMovieInRecent(i.pathX!!)

        }
        val size = 211 //
        val h = 115
        val displayMetrics = videoRecentPlayedFragment.resources.displayMetrics
        val pixelSize = (size*displayMetrics.density).toInt()
        val hp = (h*displayMetrics.density).toInt()
        Glide.with(context)
            .load(i.imgPath)
            .override(pixelSize,hp)
            .centerCrop()
            .into(holder.vI)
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
    fun formatFileSize2(size:Long):String{
        if (size<=0) return "0 B"

        val units = arrayOf("B","KB","MB","GB","TB")
        val digitGroups =(log10(size.toDouble()) / log10(1024.0)).toInt()

        return String.format("%.1f %s",size/ 1024.0.pow(digitGroups.toDouble()),
            units[digitGroups]
        )
    }
    private fun classify(height:Int,resolution: String):String{
        return when(height){
           in 0..240->"240p"
            in 241..360->"360p"
            in 361..480->"480P"
            in 481..720->"720P"
            in 721..1080->"1080P"
           in 1080..1440->"2k"
            in 1441..2160->"4k"
            in 2161..4320->"8k"
            else ->{
                convertResolution(resolution)
            }

        }

   }

    private fun convertResolution(resolution: String):String{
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
              ""
            }
        }

    }








}