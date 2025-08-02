package com.example.musict

import android.os.Bundle

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class VideoSortFragment(private val videosFragment: VideosFragment) : BottomSheetDialogFragment() {


    private lateinit var sortDate: LinearLayout
    private lateinit var sortaz2: LinearLayout


    private lateinit var sortDuration: LinearLayout
    private lateinit var sortAlbum: LinearLayout
    private lateinit var sortArtist: LinearLayout
    private lateinit var oldest:LinearLayout
    private lateinit var za:LinearLayout
    private lateinit var shortest:LinearLayout




    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<LinearLayout>(R.id.videosortingparent)
            bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*0.8).toInt()
            bottomSheet?.viewTreeObserver?.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener{
                override fun onGlobalLayout() {
                    bottomSheet.viewTreeObserver?.removeOnGlobalLayoutListener(this)

                }

            })

        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view =  inflater.inflate(R.layout.fragment_video_sort, container, false)
        shortest = view.findViewById(R.id.videosortshortest)
        shortest.setOnClickListener {
            videosFragment.saveIt("shortest")
            videosFragment.queryAndCheck()
            this.dismiss()

        }
        za = view.findViewById(R.id.videosortza)
        za.setOnClickListener {
            videosFragment.saveIt("za")
            videosFragment.queryAndCheck()
            this.dismiss()

        }
        oldest = view.findViewById(R.id.oldest)
        oldest.setOnClickListener {
            videosFragment.saveIt("oldest")
            videosFragment.queryAndCheck()
            this.dismiss()

        }
        sortArtist = view.findViewById(R.id.videosortartist)
        sortArtist.setOnClickListener {
            videosFragment.saveIt("va")
            videosFragment.queryAndCheck()

            this.dismiss()
        }
        sortAlbum = view.findViewById(R.id.videosortalbum)
        sortAlbum.setOnClickListener {
            videosFragment.saveIt("vab")
            videosFragment.queryAndCheck()

            this.dismiss()

        }
        sortDate = view.findViewById(R.id.videosortDate)
        sortDate.setOnClickListener {
            videosFragment.saveIt("vd")
            videosFragment.queryAndCheck()

            this.dismiss()

        }
        sortaz2 = view.findViewById(R.id.videosortaz)
        sortaz2.setOnClickListener {
            videosFragment.saveIt("az")
            videosFragment.queryAndCheck()

            this.dismiss()

        }





        sortDuration = view.findViewById(R.id.videosortduration)
        sortDuration.setOnClickListener {
            videosFragment.saveIt("du")
            videosFragment.queryAndCheck()

            this.dismiss()

        }




        return view
    }


}