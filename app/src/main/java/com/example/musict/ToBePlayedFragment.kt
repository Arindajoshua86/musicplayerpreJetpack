package com.example.musict

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.database.Cursor
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class ToBePlayedFragment(
    private val toBeInfo:ArrayList<ToBeInfo>,
    private val cursor: Cursor,
    private val loadMode:String
) : DialogFragment() {
    private lateinit var tobePlayed:ImageButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var helperCursor: Cursor


    // interface
    interface  VideoPlayerLauncher{
        fun startPlayingAnotherVideo(position: Int)
    }
    private var listener:VideoPlayerLauncher?=null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is VideoPlayerLauncher){
            listener = context

        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null

    }


    override fun onStart() {
        super.onStart()
        val window = dialog?.window
        val metrics = requireContext().resources.displayMetrics
        val screenWidth = metrics.widthPixels
        val screenHeight = metrics.heightPixels
        val (width,height) = when{
            resources.configuration.screenLayout and
                    Configuration.SCREENLAYOUT_SIZE_MASK>= Configuration.SCREENLAYOUT_SIZE_LARGE->{
                Pair((screenWidth*0.7).toInt(),(screenHeight*0.6).toInt())

            }
            else->{
                Pair((screenWidth*0.9).toInt(),(screenHeight*0.88).toInt())
            }

        }
        window?.setLayout(width,height)





    }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view =  inflater.inflate(R.layout.fragment_to_be_played, container, false)
        tobePlayed = view.findViewById(R.id.tobeplayedcancel)
        tobePlayed.setOnClickListener {
            this.dismiss()
        }
        recyclerView = view.findViewById(R.id.toberv)
        val adapter = ToBeListAdapter(this@ToBePlayedFragment,
            requireContext(),toBeInfo)
        recyclerView.adapter = adapter


        return  view
    }
    private fun getAudioUri(filePath: String): Uri? {
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DATA

        )
        val selection = "${MediaStore.Video.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor: Cursor? =requireActivity().contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,selection,selectionArgs,null
        )
        cursor?.let{
            if (it.moveToFirst()){
                val id = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                return ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,id)

            }
            cursor.close()

        }

        return  null
    }

    fun gotoConverter(title:String,filePathString: String,displayName:String){
        val i = Intent(requireContext(),ConverterActivity::class.java)
        i.flags =  Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        this@ToBePlayedFragment.dismiss()
        i.putExtra("t",title)
        i.putExtra("file",filePathString)
        i.putExtra("display",displayName)
        startActivity(i)

    }
    ///  interface talking
     private fun someEvent(position: Int){
         listener?.startPlayingAnotherVideo(position)
        this@ToBePlayedFragment.dismiss()
    }

    fun moveGo(position:Int){
        someEvent(position)

    }





}