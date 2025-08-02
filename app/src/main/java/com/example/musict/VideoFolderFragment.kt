package com.example.musict

import android.content.ContentUris
import android.content.Intent
import android.database.Cursor
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.transition.Fade
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File


class VideoFolderFragment : Fragment() {
    private lateinit var recyclerView: RecyclerView
    private var cursor: Cursor?=null
    private val videosFolderRows = arrayListOf<VideoFolderInfo>()
    private  var helperCursor:Cursor?=null
    var id22:Int?=null



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        requireActivity().window.exitTransition= Fade()
        requireActivity().window.enterTransition = Fade()

        val  view = inflater.inflate(R.layout.fragment_video_folder, container, false)
        recyclerView = view.findViewById(R.id.revforfolder)
        getAllFolders()

        return view
    }

    fun positionr(pos:Int){
        id22 = pos
        val musicFolderPaths2 = mutableSetOf<String>()

        cursor!!.moveToPosition(id22!!)
        helperCursor = cursor!!
        helperCursor!!.let {
            val filePath = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
            val folderPath = filePath.substring(0,filePath.lastIndexOf("/"))
            if (musicFolderPaths2.add(folderPath)){

                val i = Intent(requireContext(),VideoInsideReader::class.java)
                i.putExtra("v",folderPath)
                startActivity(i)



            }
        }




    }



    private fun getAllFolders(){

        GlobalScope.launch(Dispatchers.IO) {
            val musicFolderPaths = mutableSetOf<String>()

            val projection = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DATA
            )
            val selection = "${MediaStore.Video.Media.RESOLUTION} !=0"
            cursor = requireActivity().contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,selection,null,null
            )
            cursor!!.let {
                videosFolderRows.clear()
                if (it.moveToFirst()){
                    do {
                        val nr = VideoFolderInfo()
                        val filePath = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                        nr.postion = it.position
                        val folderPath = filePath.substring(0,filePath.lastIndexOf("/"))
                        if (musicFolderPaths.add(folderPath)){
                            val folderName = folderPath.substring(folderPath.lastIndexOf("/")+1)
                            val actualFolder =  filePath.substring(0,filePath.lastIndexOf("/"))

                            nr.folderPath = folderName
                            nr.actualUrl = actualFolder


                            videosFolderRows.add(nr)


                        }




                    }while (it.moveToNext())






                }
            }


            withContext(Dispatchers.Main){

                recyclerView.adapter = VideoFoldersAdapter(requireContext(),videosFolderRows,this@VideoFolderFragment)



            }

        }


    }



}