package com.example.musict

import android.annotation.SuppressLint
import android.app.AlertDialog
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
import java.io.File


class VideoInsiderMoreFragment(
    private val path:String,
    private val cursor: Cursor,
    private val idDelete:Long,
   private  var videoInsideReader: VideoInsideReader
) : BottomSheetDialogFragment(){

private lateinit var play: LinearLayout
private lateinit var sharevd1: LinearLayout
private lateinit var deletevd1: LinearLayout
private lateinit var more: LinearLayout
private lateinit var converter: LinearLayout
private lateinit var rename:LinearLayout



    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<LinearLayout>(R.id.vmvideoparent)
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
        // Inflate the layout for this fragment
        val view =  inflater.inflate(R.layout.fragment_video_insider_more, container, false)
        rename = view.findViewById(R.id.folderdialogrename)
        rename.setOnClickListener {
            Toast.makeText(requireContext(),"renaming",Toast.LENGTH_SHORT).show()
            this.dismiss()

        }
        play = view.findViewById(R.id.vmvideodialogplay)
        play.setOnClickListener {
            val f = getAudioUri(path)
            if (f==null){
                Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                this.dismiss()
            }else{
                videoInsideReader.doItForMe2()
                val cp = cursor.position
                cursor.let {
                    val filecolumn = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                    val uri = getAudioUri(filecolumn)
                    val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                    val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                    val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))

                    val intent = Intent(requireContext(), VideoPlayer::class.java)
                    intent.putExtra("t", title)
                    intent.putExtra("nn", cp)
                    intent.putExtra("idv", idt2)
                    intent.putExtra("datap", pp)
                    intent.putExtra("fnn",videoInsideReader.titleR)
                    intent.putExtra("fload",videoInsideReader.folderLoad)
                    intent.putExtra("us","us3")
                    intent.setDataAndType(uri, "video/")
                    startActivity(intent)


                }

                this.dismiss()
            }

        }


        converter = view.findViewById(R.id.vmvideodialogconverter)
        converter.setOnClickListener {
            val f = getAudioUri(path)
            if (f==null){
                Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                this.dismiss()
            }else{
                cursor.let {
                    val filecolumn = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))

                    val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                    val displayName = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME))
                    val i = Intent(requireContext(),ConverterActivity::class.java)
                    this.dismiss()
                    i.putExtra("t",title)
                    i.putExtra("file",filecolumn)
                    i.putExtra("display",displayName)
                    startActivity(i)
//

                }
                this.dismiss()

            }



        }
        more = view.findViewById(R.id.vmvideodialogmore)
        more.setOnClickListener {
            val f = getAudioUri(path)
            if (f==null){
                Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                this.dismiss()
            }else{
                moveToMorer("","")
                this.dismiss()

            }





        }



        deletevd1 = view.findViewById(R.id.vmvideodialogdeleteimg)
        deletevd1.setOnClickListener {
            val f = getAudioUri(path)
            if (f==null){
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
                        .setNegativeButton("cancel") { d, _ ->

                            d.dismiss()


                        }
                        .show()

                }else{
                    videoInsideReader.deleteForMe(path)
                    this.dismiss()


                }


            }


        }
        sharevd1 = view.findViewById(R.id.vmvideodialogsharemusic)
        sharevd1.setOnClickListener {
            val f = getAudioUri(path)
            if (f==null){
                Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                this.dismiss()
            }else{
                cursor.let {
                    val filecolumn = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                    shareAudio(filecolumn)



                }
                this.dismiss()


            }

        }

        return view
    }


    private fun moveToMorer(album: String, artist: String){
        val f = getAudioUri(path)
        if (f==null){
            Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
            this.dismiss()
        }else{
            cursor.let {
                val filecolumn = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))

                val m = MorevideossFragment(filecolumn)
                m.show(requireActivity().supportFragmentManager,m.tag)



            }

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
                return Uri.withAppendedPath(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,id.toString())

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
            type = "audio/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)



        }
        Toast.makeText(requireContext(),"starting share",Toast.LENGTH_SHORT).show()
        startActivity(Intent.createChooser(shareIntent,"Share to"))

    }


}