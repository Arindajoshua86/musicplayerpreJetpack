package com.example.musict

import android.os.Bundle

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import com.google.android.material.bottomsheet.BottomSheetDialogFragment


class FolderSortFragment(
    private val videoInsideReader: VideoInsideReader
) : BottomSheetDialogFragment() {
    private lateinit var folderVideoNewest:LinearLayout
    private lateinit var folderVideoOldest:LinearLayout
    private lateinit var folderVideoAZ:LinearLayout
    private lateinit var folderVideoZA:LinearLayout
    private lateinit var folderVideoLongest:LinearLayout
    private lateinit var folderVideoShortest:LinearLayout
    private lateinit var folderVideoAlbum:LinearLayout
    private lateinit var folderVideoArtist:LinearLayout



    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<LinearLayout>(R.id.foldersortparent)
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
        val view = inflater.inflate(R.layout.fragment_folder_sort, container, false)
        folderVideoNewest = view.findViewById(R.id.foldervideonewest)
        folderVideoOldest = view.findViewById(R.id.foldervideooldest)
        folderVideoAZ = view.findViewById(R.id.foldervideoaz)
        folderVideoZA = view.findViewById(R.id.foldervideoza)
        folderVideoLongest = view.findViewById(R.id.foldervideolongest)
        folderVideoShortest = view.findViewById(R.id.foldervideoshortest)
        folderVideoAlbum = view.findViewById(R.id.foldervideoalbum)
        folderVideoArtist = view.findViewById(R.id.foldervideoartist)
        // clicks
        folderVideoNewest.setOnClickListener {
            videoInsideReader.helperCaller("newest")
            this.dismiss()
        }
        folderVideoOldest.setOnClickListener {
            videoInsideReader.helperCaller("oldest")
            this.dismiss()
        }
        folderVideoAZ.setOnClickListener {
            videoInsideReader.helperCaller("az")
            this.dismiss()
        }
        folderVideoZA.setOnClickListener {
            videoInsideReader.helperCaller("za")
            this.dismiss()
        }
        folderVideoLongest.setOnClickListener {
            videoInsideReader.helperCaller("longest")
            this.dismiss()
        }
        folderVideoShortest.setOnClickListener {
            videoInsideReader.helperCaller("shortest")
            this.dismiss()
        }
        folderVideoAlbum.setOnClickListener {
            videoInsideReader.helperCaller("album")
            this.dismiss()
        }
        folderVideoArtist.setOnClickListener {
            videoInsideReader.helperCaller("artist")
            this.dismiss()
        }
        return  view
    }

}