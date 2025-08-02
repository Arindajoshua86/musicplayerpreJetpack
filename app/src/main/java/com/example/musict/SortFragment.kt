package com.example.musict

import android.os.Bundle
import android.provider.MediaStore

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import com.google.android.material.bottomsheet.BottomSheetDialogFragment


class SortFragment(private val listFragment: ListFragment) : BottomSheetDialogFragment() {
    private lateinit var sortDate:LinearLayout
    private lateinit var sortaz2:LinearLayout
    private lateinit var sortza:LinearLayout
    private lateinit var sortSize:LinearLayout
    private lateinit var sortDuration:LinearLayout
    private lateinit var sortAlbum:LinearLayout
    private lateinit var sortArtist:LinearLayout
    private lateinit var oldest:LinearLayout
    private lateinit var sortShortest:LinearLayout

    private val sortby = MediaStore.Audio.Media.TITLE
    private  val sortb = "${MediaStore.Audio.Media.TITLE} DESC"
    private val added = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
    private val duration = "${MediaStore.Audio.Media.DURATION} DESC"
    private val oldestSort = "${MediaStore.Audio.Media.DATE_ADDED} ASC"
    private val album = MediaStore.Audio.Media.ALBUM
    private val artist = MediaStore.Audio.Media.ARTIST
    private val shortest = "${MediaStore.Audio.Media.DURATION} ASC"

    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<LinearLayout>(R.id.sortingparent)
            bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*0.59).toInt()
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

      val view =  inflater.inflate(R.layout.fragment_sort, container, false)
        sortShortest = view.findViewById(R.id.sortshortest)
        sortShortest.setOnClickListener {
            listFragment.saveState("Shortest")
            listFragment.loadSongs(shortest)
            listFragment.retrieve()
            this.dismiss()

        }
        oldest = view.findViewById(R.id.sortoldest)
        oldest.setOnClickListener {
            listFragment.saveState("Oldest")
            listFragment.loadSongs(oldestSort)
            listFragment.retrieve()
            this.dismiss()
        }

        sortArtist = view.findViewById(R.id.sortartist)
        sortArtist.setOnClickListener {
            listFragment.saveState("Artist")
            listFragment.loadSongs(artist)
            listFragment.retrieve()
            this.dismiss()
        }
        sortAlbum = view.findViewById(R.id.sortalbum)
        sortAlbum.setOnClickListener {
            listFragment.saveState("Album")
            listFragment.loadSongs(album)
            listFragment.retrieve()
            this.dismiss()

        }
        sortDate = view.findViewById(R.id.sortDate)
        sortDate.setOnClickListener {
            listFragment.saveState("Newest")
            listFragment.loadSongs(added)
            listFragment.retrieve()
            this.dismiss()

        }
        sortaz2 = view.findViewById(R.id.sortaz)
        sortaz2.setOnClickListener {
            listFragment.saveState("A-Z")
            listFragment.loadSongs(sortby)
            listFragment.retrieve()
            this.dismiss()

        }
        sortza = view.findViewById(R.id.sortza)
        sortza.setOnClickListener {
            listFragment.saveState("Z-A")
            listFragment.loadSongs(sortb)
            listFragment.retrieve()
            this.dismiss()

        }
        sortSize = view.findViewById(R.id.sortsize)
        sortSize.setOnClickListener {
            listFragment.saveState("Size")
            listFragment.loadSongs(MediaStore.Audio.Media.SIZE)
            listFragment.retrieve()
            this.dismiss()

        }
        sortDuration = view.findViewById(R.id.sortduration)
        sortDuration.setOnClickListener {
            listFragment.saveState("Duration")
            listFragment.loadSongs(duration)
            listFragment.retrieve()
            this.dismiss()

        }



        return view
    }

}