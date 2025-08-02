package com.example.musict

import android.annotation.SuppressLint

import android.content.Context


import android.view.LayoutInflater
import android.view.ViewGroup


import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide


import kotlin.math.log10
import kotlin.math.pow

class ToBeListAdapter(
    private val toBePlayedFragment: ToBePlayedFragment,
    private val context: Context,
    private val item: ArrayList<ToBeInfo>
):RecyclerView.Adapter<ToBePlayedViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int):ToBePlayedViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.tobevideolistitems,parent,false)
        return ToBePlayedViewHolder(view)

    }

    override fun getItemCount(): Int {
        return item.size

    }

    override fun onBindViewHolder(holder:ToBePlayedViewHolder, position: Int) {

        val i = item[position]

        val size = 198 //
        val h = 120
        val displayMetrics = toBePlayedFragment.resources.displayMetrics
        val pixelSize = (size*displayMetrics.density).toInt()
        val hp = (h*displayMetrics.density).toInt()

        Glide.with(context).load(i.imageForVideo!!)
            .override(pixelSize,hp)
            .centerCrop()
            .into(holder.imgToBe)

        holder.videoTitleToBe.text = i.titleForVideo
        holder.videoDurationToBe.text = formatString(i.durationForVideo!!)
        holder.videoSizeToBe.text = formatFileSize(i.sizeForVideo!!)
        holder.videoResolutionToBe.text = classify(i.heightForVideo!!,i.resolutionForVideo!!)
        holder.videoMimetypeToBe.text = getAudioExtensionFromMimeType(i.mimeTypeForVideo!!)


        holder.imgToBe.setOnClickListener {
            toBePlayedFragment.moveGo(i.positionForVideo!!)

        }
        holder.videoTitleToBe.setOnClickListener {
            toBePlayedFragment.moveGo(i.positionForVideo!!)

        }
        holder.videoDurationToBe.setOnClickListener {
            toBePlayedFragment.moveGo(i.positionForVideo!!)

        }
        holder.videoSizeToBe.setOnClickListener {
            toBePlayedFragment.moveGo(i.positionForVideo!!)

        }
        holder.videoResolutionToBe.setOnClickListener {
            toBePlayedFragment.moveGo(i.positionForVideo!!)
        }
        //needs to be edited
        holder.videoMoreOptionsToBe.setOnClickListener {
            toBePlayedFragment.gotoConverter(
                i.titleForVideo!!,
                i.filePathForVideo!!,
                i.displayNameForVideo!!
            )

        }





    }
   private fun getAudioExtensionFromMimeType(mimeType: String): String? {
        return when (mimeType.lowercase()) {
            "video/x-matroska" -> "mkv"
            "video/mp4"-> "mp4"
            "video/webm" -> "webm"
            "video/x-msvideo" -> "avi"
            "video/quicktime"->"mov"
            "video/3gpp"-> "3gp"
            else -> null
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