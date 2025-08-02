package com.example.musict


import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.ContentUris


import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore



import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver

import android.widget.LinearLayout
import android.widget.Toast


import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File


class VideoMoreFragment(
    private val path:String,
    private val cursor: Cursor,
    private val videosFragment: VideosFragment
    ): BottomSheetDialogFragment() {

    private lateinit var play:LinearLayout
    private lateinit var sharevd1:LinearLayout
    private lateinit var deletevd1:LinearLayout
    private lateinit var more:LinearLayout
    private lateinit var converter:LinearLayout
    private lateinit var rename:LinearLayout



    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<LinearLayout>(R.id.videoparent)
            bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*0.55).toInt()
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


        val view =  inflater.inflate(R.layout.fragment_video_more, container, false)
        rename = view.findViewById(R.id.videodialogrename)
        rename.setOnClickListener {
            Toast.makeText(requireContext(),"renaming",Toast.LENGTH_SHORT).show()
            this@VideoMoreFragment.dismiss()

        }

        play = view.findViewById(R.id.videodialogplay)
        play.setOnClickListener {
            val s = getAudioUri(path)
            if (s==null){
                Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                this.dismiss()
            }else{
                videosFragment.stopForMe()
                moveGo()

                this.dismiss()

            }







        }


        // move to more

        converter = view.findViewById(R.id.videodialogconverter)
        converter.setOnClickListener {
            GlobalScope.launch (Dispatchers.IO){
                val f = getAudioUri(path)


                withContext(Dispatchers.Main){

                    if (f==null){
                        Toast.makeText(requireContext(),"file empty",Toast.LENGTH_SHORT).show()
                    }else{
                        cursor.let {
                            val filecolumn = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))

                            val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                            val displayName = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME))
                            val i = Intent(requireContext(),ConverterActivity::class.java)
                            i.flags =  Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                            this@VideoMoreFragment.dismiss()
                            i.putExtra("t",title)
                            i.putExtra("file",filecolumn)
                            i.putExtra("display",displayName)
                            startActivity(i)


                        }
                        this@VideoMoreFragment.dismiss()

                    }

                }
            }
        }
        more = view.findViewById(R.id.videodialogmore)
        more.setOnClickListener {
            val f = getAudioUri(path)
            if (f==null){
                Toast.makeText(requireContext(),"file empty",Toast.LENGTH_SHORT).show()
                this.dismiss()
            }else{
                moveToMorer("","")
                this.dismiss()


            }




        }



        deletevd1 = view.findViewById(R.id.videodialogdeleteimg)
        deletevd1.setOnClickListener {
            val u = getAudioUri(path)
            if (u==null){
                Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                this.dismiss()

            }else{
                if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){
                    AlertDialog.Builder(requireContext(),R.style.customAlert)
                        .setTitle("Android privacy policy")
                        .setMessage("for android version 10 and above you must use File manager to delete")
                        .setPositiveButton("continue"){d,_->


                            d.dismiss()

                        }


                }else{
                    videosFragment.deleteVideo(path)
                    this.dismiss()
                }


            }


        }
        sharevd1 = view.findViewById(R.id.videodialogsharemusic)
        sharevd1.setOnClickListener {
            val u = getAudioUri(path)
            if (u==null){
                Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                this.dismiss()

            }else{
                cursor.let {
                    val filecolumn = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                    shareAudio(filecolumn)



                }




            }



        }

        return  view
    }
    private fun moveToMorer(album: String, artist: String){

        cursor.let {
            val filecolumn = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))

            val m = MorevideossFragment(filecolumn)
            m.show(requireActivity().supportFragmentManager,m.tag)



        }



    }




    @SuppressLint("ObsoleteSdkInt")
    private fun getAudioUri(filePath: String): Uri? {
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DATA

        )
        val selection = "${MediaStore.Video.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor:Cursor? =requireActivity().contentResolver.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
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
    private fun shareAudio(filePath:String){
        val fileUrl = getAudioUri(filePath)
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND

            putExtra(Intent.EXTRA_STREAM,fileUrl)
            type = "video/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)



        }
        Toast.makeText(requireContext(),"starting share",Toast.LENGTH_SHORT).show()
        startActivity(Intent.createChooser(shareIntent,"Share to"))
        this.dismiss()

    }

    private fun moveGo(){
        val cp = cursor.position
        cursor.let {
            val filecolumn = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
            val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
            val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
            val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
            val uri = getAudioUri(filecolumn)

            val intent = Intent(requireContext(), VideoPlayer::class.java)
            intent.flags =  Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            intent.putExtra("t", title)
            intent.putExtra("nn", cp)
            intent.putExtra("idv", idt2)
            intent.putExtra("datap", pp)
            intent.putExtra("load",videosFragment.loadwayR)
            intent.putExtra("us","us1")
            intent.setDataAndType(uri, "video/")
            startActivity(intent)
        }

    }












}