package com.example.musict

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MusicFolderSortFragment(
    private val inFolderReaderActivity: InFolderReaderActivity)
    : BottomSheetDialogFragment() {
    private lateinit var folderSortDate:LinearLayout
    private lateinit var folderOldest:LinearLayout
    private lateinit var folderSortAz:LinearLayout
    private lateinit var folderSortZa:LinearLayout
    private lateinit var folderSortLongest:LinearLayout
    private lateinit var folderSortShortest:LinearLayout
    private lateinit var folderSortAlbum:LinearLayout
    private lateinit var folderSortArtist:LinearLayout


    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<CoordinatorLayout>(R.id.foldersortingparent)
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

        val view =  inflater.inflate(R.layout.fragment_music_folder_sort, container, false)
        folderSortDate = view.findViewById(R.id.foldersortDate)
        folderOldest = view.findViewById(R.id.folderoldest)
        folderSortAz = view.findViewById(R.id.foldersortaz)
        folderSortZa = view.findViewById(R.id.foldersortza)
        folderSortLongest = view.findViewById(R.id.foldersortlongest)
        folderSortShortest = view.findViewById(R.id.foldersortshortest)
        folderSortAlbum = view.findViewById(R.id.foldersortalbum)
        folderSortArtist = view.findViewById(R.id.foldersortartist)

        clickMan()
        return  view
    }
    private fun clickMan(){
        folderSortDate.setOnClickListener {
            saveFolderSort("newest")
        }
        folderOldest.setOnClickListener {
            saveFolderSort("oldest")
        }
        folderSortAz.setOnClickListener {
            saveFolderSort("az")

        }
        folderSortZa.setOnClickListener {
            saveFolderSort("za")
        }
        folderSortLongest.setOnClickListener {
            saveFolderSort("longest")
        }
        folderSortShortest.setOnClickListener {
            saveFolderSort("shortest")
        }
        folderSortAlbum.setOnClickListener {
            saveFolderSort("album")
        }
        folderSortArtist.setOnClickListener {
            saveFolderSort("artist")

        }
    }
    private fun saveFolderSort(sortMethod:String){
        GlobalScope.launch (Dispatchers.IO){
            val editor = requireActivity().getSharedPreferences("foldersorts",Context.MODE_PRIVATE).edit()
            editor.putString("foldersort",sortMethod)
            editor.apply()
            withContext(Dispatchers.Main){
                inFolderReaderActivity.folderVercelCaller(sortMethod)
            }
            this@MusicFolderSortFragment.dismiss()
        }




    }


}