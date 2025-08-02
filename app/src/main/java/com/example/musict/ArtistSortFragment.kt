package com.example.musict
import android.content.Context
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class ArtistSortFragment(private val artistReaderActivity: ArtistReaderActivity) :
    BottomSheetDialogFragment() {
    private lateinit var artistSortDate:LinearLayout
    private lateinit var artistOldest:LinearLayout
    private lateinit var artistSortAz:LinearLayout
    private lateinit var artistSortZa:LinearLayout
    private lateinit var artistSortLongest:LinearLayout
    private lateinit var artistSortShortest:LinearLayout
    private lateinit var artistSortAlbum:LinearLayout
    private lateinit var artistSortArtist:LinearLayout
    private val az = MediaStore.Audio.Media.TITLE
    private  val za = "${MediaStore.Audio.Media.TITLE} DESC"
    private val newest = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
    private val longest = "${MediaStore.Audio.Media.DURATION} DESC"
    private val oldest = "${MediaStore.Video.Media.DATE_ADDED} ASC"
    private val shortest = "${MediaStore.Audio.Media.DURATION} ASC"
    private val album = MediaStore.Audio.Media.ALBUM
    private val artist = MediaStore.Audio.Media.ARTIST

    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<CoordinatorLayout>(R.id.artistsortingparent)
            bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*0.7).toInt()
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
        val view =  inflater.inflate(R.layout.fragment_artist_sort, container, false)
        artistSortDate = view.findViewById(R.id.artistsortDate)
        artistOldest = view.findViewById(R.id.artistoldest)
        artistSortAz = view.findViewById(R.id.artistsortaz)
        artistSortZa = view.findViewById(R.id.artistsortza)
        artistSortLongest = view.findViewById(R.id.artistsortlongest)
        artistSortShortest = view.findViewById(R.id.artistsortshortest)
        artistSortAlbum = view.findViewById(R.id.artistsortalbum)
        artistSortArtist = view.findViewById(R.id.artistsortartist)
        clickMan()
        return view
    }
    private fun clickMan(){
        artistSortDate.setOnClickListener {
            saveSortState("newest")
            parentCaller(newest)

        }
        artistOldest.setOnClickListener {
            saveSortState("oldest")
            parentCaller(oldest)
        }
        artistSortAz.setOnClickListener {
            saveSortState("az")
            parentCaller(az)
        }
        artistSortZa.setOnClickListener {
            saveSortState("za")
            parentCaller(za)
        }
        artistSortLongest.setOnClickListener {
            saveSortState("longest")
            parentCaller(longest)
        }
        artistSortShortest.setOnClickListener {
            saveSortState("shortest")
            parentCaller(shortest)
        }
        artistSortAlbum.setOnClickListener {
            saveSortState("album")
            parentCaller(album)
        }
        artistSortArtist.setOnClickListener {
            saveSortState("artist")
            parentCaller(artist)
        }

    }
    private fun parentCaller(sort:String){
        artistReaderActivity.outCallerMan(sort)
        this@ArtistSortFragment.dismiss()

    }

    private fun saveSortState(name:String){
        val editor = requireActivity().getSharedPreferences("artistsorts",
            Context.MODE_PRIVATE).edit()
        editor.putString("artistsort",name)
        editor.apply()

    }



}