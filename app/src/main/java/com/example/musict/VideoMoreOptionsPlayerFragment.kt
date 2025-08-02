package com.example.musict

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.view.Gravity

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment


class VideoMoreOptionsPlayerFragment(
    private val path:String,
    private val uri:Uri,
    private val title:String,
    private val displayName:String

) :DialogFragment(){
    private lateinit var moreOptions:ImageButton
    private lateinit var converterToAudio:ImageButton
    private lateinit var converterToAudioText:TextView
    private lateinit var share:ImageButton
    private lateinit var shareText:TextView
    private lateinit var cast:ImageButton
    private lateinit var castText:TextView

    private lateinit var info:ImageButton
    private lateinit var infoText:TextView


    override fun onStart() {
        super.onStart()
        val window = dialog?.window
        val metrics = requireContext().resources.displayMetrics
        val screenWidth = metrics.widthPixels
        val screenHeight = metrics.heightPixels
        val (width,height) = when{
            resources.configuration.screenLayout and
                    Configuration.SCREENLAYOUT_SIZE_MASK>= Configuration.SCREENLAYOUT_SIZE_LARGE->{
                        Pair((screenWidth*0.65).toInt(),(screenHeight*0.75).toInt())

                    }
            else->{
                Pair((screenWidth*0.85).toInt(),(screenHeight*0.55).toInt())
            }

        }
        window?.setLayout(width,height)





    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view =  inflater.inflate(R.layout.fragment_video_more_options_player, container, false)
        moreOptions = view.findViewById(R.id.moreoptionscancel)
        moreOptions.setOnClickListener {
            this.dismiss()
        }
        converterToAudio = view.findViewById(R.id.optionconverttoaudio)
        converterToAudio.setOnClickListener {
            goToConverter()
        }
        converterToAudioText = view.findViewById(R.id.optionconverttoauditext)
        converterToAudioText.setOnClickListener {
            goToConverter()
        }
        share = view.findViewById(R.id.optionshare)
        share.setOnClickListener {

            shareVideo()
            this.dismiss()
        }
        shareText = view.findViewById(R.id.optionsharetext)
        shareText.setOnClickListener {
            allToastMan("starting  share")
            shareVideo()
            this.dismiss()
        }
        cast = view.findViewById(R.id.optioncast)
        cast.setOnClickListener {
            readyForEqualizer()
        }
        castText = view.findViewById(R.id.optioncasttext)
        castText.setOnClickListener {
            readyForEqualizer()
        }



        info = view.findViewById(R.id.optioninfo)
        info.setOnClickListener {
            goToMoreVideoFragment()
        }
        infoText = view.findViewById(R.id.optioninfotext)
        infoText.setOnClickListener {
            goToMoreVideoFragment()
        }




        return view
    }
    private fun  goToMoreVideoFragment(){
        val more = MorevideossFragment(path)
        more.show(requireActivity().supportFragmentManager,more.tag)
        this.dismiss()
    }
    private fun shareVideo(){
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_STREAM,uri)
            type = "video/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent,"Share to"))
        this.dismiss()

    }
    private fun goToConverter(){
        val i = Intent(requireContext(),ConverterActivity::class.java)
        i.flags =  Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        this@VideoMoreOptionsPlayerFragment.dismiss()
        i.putExtra("t",title)
        i.putExtra("file",path)
        i.putExtra("display",displayName)
        startActivity(i)

    }

    private fun allToastMan(message:String){
        Toast.makeText(requireContext(),message,Toast.LENGTH_SHORT).apply {
            setGravity(Gravity.CENTER,0,0)
            show()
        }
    }

    // equalizer
    private fun readyForEqualizer(){
        allToastMan("equalizer ready")
    }



}