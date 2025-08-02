package com.example.musict

import android.annotation.SuppressLint
import android.content.ContentUris
import android.content.Context
import android.content.res.Configuration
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
import android.widget.Toast
import androidx.fragment.app.DialogFragment

import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.log10
import kotlin.math.pow


class MorevideossFragment(private val path2:String


    ) : DialogFragment() {
    private lateinit var title :TextView
    private lateinit var album :TextView
    private lateinit var artist :TextView
    private lateinit var duration :TextView
    private lateinit var size :TextView

    private lateinit var path :TextView
    private lateinit var date :TextView
    private lateinit var close :Button
    private lateinit var advanceVideoConverter:Button
    private var durationR:Long?=null
    private lateinit var mimeType:TextView
    private lateinit var bitRate:TextView
    private lateinit var composer:TextView

    // pres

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
    private var uriTo:Uri?=null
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
                Pair((screenWidth*0.9).toInt(),(screenHeight*0.84).toInt())
            }

        }
        window?.setLayout(width,height)





    }




    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view =  inflater.inflate(R.layout.fragment_more, container, false)
        composer = view.findViewById(R.id.composer)
        mimeType = view.findViewById(R.id.mimetype)
        bitRate = view.findViewById(R.id.bitrate)
        title = view.findViewById(R.id.moretitle)


        album = view.findViewById(R.id.morealbum)
        artist = view.findViewById(R.id.moreartist)
        duration = view.findViewById(R.id.moreduration)
        size = view.findViewById(R.id.moresize)

        path = view.findViewById(R.id.morepath)

        date = view.findViewById(R.id.moredate)
        close = view.findViewById(R.id.moreclose)
        close.setOnClickListener {

            this.dismiss()
        }
        advanceVideoConverter = view.findViewById(R.id.advancedvideoconverter)
        advanceVideoConverter.setOnClickListener {
            Toast.makeText(requireContext(),"waiting for the link",Toast.LENGTH_SHORT).show()
        }

        GlobalScope.launch (Dispatchers.IO){
            xCaller()

            val wholeUri = uriTo
            val context = requireContext()
            if (wholeUri!=null){

                titleA = titleTo(context,wholeUri)
                pathA =  pathTo(context,wholeUri)
                durationA = formatString(duration(context,wholeUri)!!)
                val dateAdded = dateAddedMs(context,wholeUri)
                dateA = "$dateAdded"

                mimeTypeA = mimeType(context,wholeUri)
              //  composerA = composerTo(context,wholeUri)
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
        uriTo =  uriOriginal2(path2,requireContext())
    }


    private fun uriOriginal2(filePath: String,context: Context):Uri?{

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DATA

        )
        val selection = "${MediaStore.Video.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor: Cursor? = context.contentResolver.query(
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
//  duration

    private  fun duration(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Video.Media.DURATION)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION))
                return text
            }
            it.close()
        }
        return null



    }
    // size
    private  fun getSize(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Video.Media.SIZE)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE))
                return text
            }
            it.close()
        }
        return null



    }
    // date added
    private  fun dateAddedMs(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Video.Media.DATE_ADDED)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED))
                return text
            }
            it.close()
        }
        return null



    }
    // mime type
    private  fun mimeType(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Video.Media.MIME_TYPE)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE))
                return text
            }
            it.close()
        }
        return null



    }
    // composer
    private  fun composerTo(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Video.Media.COMPOSER)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.COMPOSER))
                return text
            }
            it.close()
        }
        return null



    }
    private  fun bitrateTo(context: Context,uri: Uri):Int?{
        val projection = arrayOf(MediaStore.Video.Media.BITRATE)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getInt(it.getColumnIndexOrThrow(MediaStore.Video.Media.BITRATE))
                return text
            }
            it.close()
        }
        return null



    }
    private  fun artistTo(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Video.Media.ARTIST)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.ARTIST))
                return text
            }
            it.close()
        }
        return null



    }
    private  fun albumTo(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Video.Media.ALBUM)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.ALBUM))
                return text
            }
            it.close()
        }
        return null



    }
    private  fun pathTo(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Video.Media.DATA)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                return text
            }
            it.close()
        }
        return null



    }
    private  fun titleTo(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Video.Media.TITLE)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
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
       // composer.text = composerA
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