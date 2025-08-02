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
import kotlin.math.log10
import kotlin.math.pow

class VideoHistoryAdapter(
   private val video: Video,
    private val context: Context,
    private val items: ArrayList<InMovieList>

) :RecyclerView.Adapter<VideoHistoryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VideoHistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.video_horilist,parent,false)
        return VideoHistoryViewHolder(view)

    }

    override fun getItemCount(): Int {
        return items.size

    }
    override fun onBindViewHolder(holder: VideoHistoryViewHolder, position: Int) {
        val i = items[position]


        holder.vD.text = formatString(i.durationX!!)

        holder.lastD.text = formatString(i.lastDurationX!!)
        holder.videoHoriTitle.apply {
            text = "${i.titleX}"
            setOnClickListener {

            }
        }
        // clicks
        holder.vI.setOnClickListener {
         video.moveToplayerSpecific(i.pathX!!,i.lastDurationX!!)
        }
        holder.videoHoriTitle.setOnClickListener {
            video.moveToplayerSpecific(i.pathX!!,i.lastDurationX!!)

        }
        holder.vD.setOnClickListener {
            video.moveToplayerSpecific(i.pathX!!,i.lastDurationX!!)

        }
        holder.lastD.setOnClickListener {
            video.moveToplayerSpecific(i.pathX!!,i.lastDurationX!!)
        }

        val size = 178 //
        val h = 85
        val displayMetrics = video.resources.displayMetrics
        val pixelSize = (size*displayMetrics.density).toInt()
        val hp = (h*displayMetrics.density).toInt()

        Glide.with(context ).load(i.imgPath!!)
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











}