package com.example.musict

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.provider.MediaStore

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AlbumSortFragment(private  val songsInAlbumActivity: SongsInAlbumActivity)
    :BottomSheetDialogFragment() {
    private lateinit var albumSortDate:LinearLayout
    private lateinit var albumSortOldest:LinearLayout
    private lateinit var albumSortAz:LinearLayout
    private lateinit var albumSortZa:LinearLayout
    private lateinit var albumSortSize:LinearLayout
    private lateinit var albumSortLongest:LinearLayout
    private lateinit var albumSortShortest:LinearLayout
    private lateinit var albumSortAlbum:LinearLayout
    private lateinit var albumSortArtist:LinearLayout

    private val sortby = MediaStore.Audio.Media.TITLE
    private  val sortb = "${MediaStore.Audio.Media.TITLE} DESC"
    private val added = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
    private val duration = "${MediaStore.Audio.Media.DURATION} DESC"
    private val oldestSort = "${MediaStore.Audio.Media.DATE_ADDED} ASC"
    private val album = MediaStore.Audio.Media.ALBUM
    private val artist = MediaStore.Audio.Media.ARTIST
    private val shortest = "${MediaStore.Audio.Media.DURATION} ASC"
    private val size = MediaStore.Audio.Media.SIZE

    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<LinearLayout>(R.id.albumsortparent)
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

        val view  = inflater.inflate(R.layout.fragment_album_sort, container, false)
        albumSortDate = view.findViewById(R.id.albumsortDate)
        albumSortOldest = view.findViewById(R.id.albumsortoldest)
        albumSortAz = view.findViewById(R.id.albumsortaz)
        albumSortZa = view.findViewById(R.id.albumsortza)
        albumSortSize = view.findViewById(R.id.albumsortsize)
        albumSortLongest = view.findViewById(R.id.albumsortlongest)
        albumSortShortest = view.findViewById(R.id.albumsortshortest)
        albumSortAlbum = view.findViewById(R.id.albumsortalbum)
        albumSortArtist = view.findViewById(R.id.albumsortartist)
        clickMan()

        return  view
    }
    private fun clickMan(){
        albumSortDate.setOnClickListener {
            saveSortForAlbum("newest")
            songsInAlbumActivity.toBeCalledOutSide(added)
            this.dismiss()
        }
       albumSortOldest.setOnClickListener {
           saveSortForAlbum("oldest")
           songsInAlbumActivity.toBeCalledOutSide(oldestSort)
           this.dismiss()
       }
        albumSortAz.setOnClickListener {
            saveSortForAlbum("az")
            songsInAlbumActivity.toBeCalledOutSide(sortby)
            this.dismiss()
        }
        albumSortZa.setOnClickListener {
            saveSortForAlbum("za")
            songsInAlbumActivity.toBeCalledOutSide(sortb)
            this.dismiss()
        }
        albumSortSize.setOnClickListener {
            saveSortForAlbum("size")
            songsInAlbumActivity.toBeCalledOutSide(size)
            this.dismiss()
        }
        albumSortLongest.setOnClickListener {
            saveSortForAlbum("longest")
            songsInAlbumActivity.toBeCalledOutSide(duration)
            this.dismiss()
        }
        albumSortShortest.setOnClickListener {
            saveSortForAlbum("shortest")
            songsInAlbumActivity.toBeCalledOutSide(shortest)
            this.dismiss()
        }
        albumSortAlbum.setOnClickListener {
            saveSortForAlbum("album")
            songsInAlbumActivity.toBeCalledOutSide(album)
            this.dismiss()
        }
        albumSortArtist.setOnClickListener {
            saveSortForAlbum("artist")
            songsInAlbumActivity.toBeCalledOutSide(artist)
            this.dismiss()
        }
    }

    private fun saveSortForAlbum(sort:String){
        val editor = requireActivity().getSharedPreferences("albumsorts",Context.MODE_PRIVATE).edit()
        editor.putString("albumsort",sort)
        editor.apply()

    }


}