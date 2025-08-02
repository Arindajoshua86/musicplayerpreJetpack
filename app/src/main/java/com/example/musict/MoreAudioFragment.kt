package com.example.musict

import android.annotation.SuppressLint
import android.content.ContentUris
import android.content.Context
import android.database.Cursor

import android.net.Uri

import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.log10
import kotlin.math.pow


class MoreAudioFragment(private val path2:String) : BottomSheetDialogFragment() {
    private lateinit var title :TextView
    private lateinit var album :TextView
    private lateinit var artist :TextView
    private lateinit var duration :TextView
    private lateinit var size :TextView

    private lateinit var path :TextView
    private lateinit var date :TextView
    private lateinit var close :Button


    private lateinit var mimeType:TextView
    private lateinit var bitRate:TextView
    private lateinit var composer:TextView

    private  var titleA :String?=null
    private  var albumA :String?=null
    private  var artistA  :String?=null
    private  var durationA  :String?=null
    private  var sizeA  :String?=null
    private var pathA  :String?=null
    private  var dateA :String?=null
    private  var closeA  :String?=null
    private var mimeTypeA: String?=null
    private  var bitRateA :String?=null
    private  var composerA :String?=null


    // pres
    private var uriTo:Uri?=null

    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<LinearLayout>(R.id.moreparent)
            bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*1.39).toInt()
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

        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        val view =  inflater.inflate(R.layout.fg, container, false)
        composer = view.findViewById(R.id.composer88)
        mimeType = view.findViewById(R.id.mimetype88)
        bitRate = view.findViewById(R.id.bitrate88)
        title = view.findViewById(R.id.moretitle88)


        album = view.findViewById(R.id.morealbum88)
        artist = view.findViewById(R.id.moreartist88)
        duration = view.findViewById(R.id.moreduration88)
        size = view.findViewById(R.id.moresize88)

        path = view.findViewById(R.id.morepath88)

        date = view.findViewById(R.id.moredate88)
        close = view.findViewById(R.id.moreclose88)
        close.setOnClickListener {

            this.dismiss()
        }
        GlobalScope.launch (Dispatchers.IO){
            xCaller()

            val wholeUri = uriTo
            val context = requireContext()
            if (wholeUri!=null){
            uriTo = uriOriginal(path2,requireContext())
            titleA = titleTo(context,wholeUri)
            pathA =  pathTo(context,wholeUri)
            durationA = formatString(duration(context,wholeUri)!!)
           val dateAdded = dateAddedMs(context,wholeUri)
                dateA = "$dateAdded"

            mimeTypeA = mimeType(context,wholeUri)
            composerA = composerTo(context,wholeUri)
          //  bitRateA = "${bitrateTo(context,wholeUri)}"
            artistA = artistTo(context,wholeUri)
            albumA = albumTo(context,wholeUri)
            sizeA = formatFileSize(getSize(context,wholeUri)!!)
            }


            withContext(Dispatchers.Main){

                txtDuration()




            }
        }





        return view
    }
    private  fun xCaller(){
       uriTo =  uriOriginal(path2,requireContext())
    }

    private fun uriOriginal(filePath: String,context: Context):Uri?{

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DATA

        )
        val selection = "${MediaStore.Audio.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor: Cursor? = context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,selection,selectionArgs,null
        )
        cursor?.let{
            if (it.moveToFirst()){
                val id = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                return ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,id)

            }
            cursor.close()

        }

        return  null
    }
//  duration

    private  fun duration(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Audio.Media.DURATION)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION))
                return text
            }
            it.close()
        }
        return null



    }
    // size
    private  fun getSize(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Audio.Media.SIZE)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE))
                return text
            }
            it.close()
        }
        return null



    }
    // date added
    private  fun dateAddedMs(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Audio.Media.DATE_ADDED)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED))
                return text
            }
            it.close()
        }
        return null



    }
    // mime type
    private  fun mimeType(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Audio.Media.MIME_TYPE)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE))
                return text
            }
            it.close()
        }
        return null



    }
    // composer
    private  fun composerTo(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Audio.Media.COMPOSER)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.COMPOSER))
                return text
            }
            it.close()
        }
        return null



    }

    private  fun artistTo(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Audio.Media.ARTIST)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST))
                return text
            }
            it.close()
        }
        return null



    }
    private  fun albumTo(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Audio.Media.ALBUM)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM))
                return text
            }
            it.close()
        }
        return null



    }
    private  fun pathTo(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Audio.Media.DATA)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA))
                return text
            }
            it.close()
        }
        return null



    }
    private  fun titleTo(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Audio.Media.TITLE)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE))
                return text
            }
            it.close()
        }
        return null



    }





    @SuppressLint("SetTextI18n")
    private fun txtDuration() {

            title.text = titleA
            path.text = pathA
            duration.text = durationA
//            // date logic
            mimeType.text =mimeTypeA
            composer.text = composerA
            bitRate.text = "Unknown"
            artist.text = artistA
            album.text = albumA
            size.text = sizeA


    }

    // ccc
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
    private fun formatFileSize(size:Long):String{
        if (size<=0) return "0 B"

        val units = arrayOf("B","KB","MB","GB","TB")
        val digitGroups =(log10(size.toDouble()) / log10(1024.0)).toInt()

        return String.format("%.1f %s",size/ 1024.0.pow(digitGroups.toDouble()),
            units[digitGroups]
        )
    }








}