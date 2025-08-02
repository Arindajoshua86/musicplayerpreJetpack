package com.example.musict

import android.annotation.SuppressLint
import android.app.ActivityManager



import android.content.BroadcastReceiver
import android.content.ComponentName


import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.database.Cursor


import android.net.Uri

import android.os.Bundle

import android.os.IBinder

import android.provider.MediaStore


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.ImageButton


import android.widget.LinearLayout
import android.widget.TextView

import android.widget.Toast


import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.material.bottomsheet.BottomSheetDialogFragment



@Suppress("DEPRECATION")
open class DialogFragment2(

    private val listFragment: ListFragment,
                          private val positionX:Int, private val idxx:Long,
                          private val path:String,
    private val album:String,
    private val artists:String,



    ) :BottomSheetDialogFragment() {

        private lateinit var play: LinearLayout
    private lateinit var setRingtone: LinearLayout
    private lateinit var share:LinearLayout
    private lateinit var more:LinearLayout
    private lateinit var toConverter:LinearLayout
    private lateinit var play22:TextView
    private lateinit var setRingtone22: TextView
    private lateinit var share22:TextView
    private lateinit var more22:TextView
    private lateinit var toConverter22:TextView
    private lateinit var delete:LinearLayout
    private lateinit var delete22:TextView
    private  var myService: MusicService?=null
    private var cursor: Cursor?=null
    var id:Int?=null
    private lateinit var addToPlaylists: LinearLayout
    private lateinit var addToPlaylists22:TextView
    private lateinit var helperCursor: Cursor
    private lateinit var closeButton:ImageButton

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()



        }

        override fun onServiceDisconnected(name: ComponentName?) {
            myService = null

        }
    }
    private val mediaPlayBackReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.getStringExtra("ACTION")) {

            }

        }
    }

    override fun onStart() {
        super.onStart()

            dialog?.let {
                val bottomSheet = it.findViewById<LinearLayout>(R.id.dialogparent)
                bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*0.60).toInt()
                bottomSheet?.viewTreeObserver?.addOnGlobalLayoutListener(object :ViewTreeObserver.OnGlobalLayoutListener{
                    override fun onGlobalLayout() {
                        bottomSheet.viewTreeObserver?.removeOnGlobalLayoutListener(this)

                    }

                })

            }
    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {


        val view = inflater.inflate(R.layout.fragment_dialog, container, false)


        do2(view)



        return view
    }

    override fun onResume() {
        super.onResume()
        runningChecker22()
        getAudioUri(path)
    }

    fun positionr(pos:Int){

            val f = getAudioUri(path)
            if (f==null){
                Toast.makeText(requireContext(),"file is empty", Toast.LENGTH_SHORT).show()
                listFragment.queryFirst()
                this.dismiss()



            }else{
                id = pos
                cursor!!.moveToPosition(id!!)
                helperCursor = cursor!!
                myService?.playSpecific(helperCursor,"dialog")


            }


    }

    private fun getAudioUri(filePath: String): Uri? {


        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DATA

        )
        val selection = "${MediaStore.Audio.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor:Cursor? =requireActivity().contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,selection,selectionArgs,null
            )
        cursor?.let{
            if (it.moveToFirst()){
                val id = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                return Uri.withAppendedPath(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,id.toString())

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

    private fun runningChecker22(){
        if (runningService(MusicService::class.java)){
            val intent = Intent(requireContext(),MusicService::class.java)
            requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
            LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
                IntentFilter("MEDIA_PLAYER_STATUS")
            )



        }
    }
    private fun runningService(serviceClass:Class<*>):Boolean{
        val manager = requireActivity().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)){
            if (serviceClass.name==service.service.className){
                return true
            }
        }
        return false
    }


   @SuppressLint("SuspiciousIndentation")
   private fun do2(view: View){
       closeButton = view.findViewById(R.id.closemreaudio)
       closeButton.setOnClickListener {
           this.dismiss()
       }

       delete = view.findViewById(R.id.musicdialogdeleteparent)
       delete22 = view.findViewById(R.id.musicdialogdeleteparent22)
       delete.setOnClickListener {
           listFragment.deleteSong(path)
           this.dismiss()

       }
       delete22.setOnClickListener {
           listFragment.deleteSong(path)
           this.dismiss()
       }
       addToPlaylists = view.findViewById(R.id.dialogfavour)
       addToPlaylists22 = view.findViewById(R.id.dialogfavour22)
       addToPlaylists.setOnClickListener {
           val playerMoreFragment = PlaylistMiniFragment()
           playerMoreFragment.show(requireActivity().supportFragmentManager,playerMoreFragment.tag)
           this.dismiss()

       }
       addToPlaylists22.setOnClickListener {
           val playerMoreFragment = PlaylistMiniFragment()
           playerMoreFragment.show(requireActivity().supportFragmentManager,playerMoreFragment.tag)
           this.dismiss()

       }



       more = view.findViewById(R.id.dialogmore)
       more.setOnClickListener {
           val f = getAudioUri(path)
               if (f==null){
                   Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                   listFragment.queryFirst()
                   this.dismiss()

               }else{
                   val dialod = MoreAudioFragment(path)
                   dialod.show(requireActivity().supportFragmentManager,dialod.tag)
                   this.dismiss()


               }



       }
       toConverter = view.findViewById(R.id.dialogconverterapp)
       toConverter.setOnClickListener {
           Toast.makeText(requireContext(),"app under development",Toast.LENGTH_SHORT).show()
           this.dismiss()


       }




       share = view.findViewById(R.id.sharemusic)
       share.setOnClickListener {

               val f = getAudioUri(path)
               if (f==null){
                   Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                   listFragment.queryFirst()
                   this.dismiss()


               }else{
                   shareAudio(path)
                   this.dismiss()



               }



       }



       play = view.findViewById(R.id.dialogplay)
       play.setOnClickListener {

               val f = getAudioUri(path)
               if (f==null){
                   Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                   listFragment.queryFirst()
                   this.dismiss()



               }else{
                   listFragment.positionr(positionX,path)
                   this.dismiss()



               }


       }


       setRingtone = view.findViewById(R.id.ringtone)
       setRingtone.setOnClickListener {


               val f = getAudioUri(path)
               if (f==null){
                   Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                   listFragment.queryFirst()
                   this.dismiss()

               }else{
                   listFragment.checkRingTone(idxx)
                   this.dismiss()




               }


       }



        more22 = view.findViewById(R.id.dialogmore22)
        more22.setOnClickListener {

                val f = getAudioUri(path)
                if (f==null){
                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                    listFragment.queryFirst()


                }else{
                    val dialod = MoreAudioFragment(path)
                    dialod.show(requireActivity().supportFragmentManager,dialod.tag)
                    this.dismiss()

                }
        }
        toConverter22 = view.findViewById(R.id.dialogconverterapp22)
        toConverter22.setOnClickListener {
            Toast.makeText(requireContext(),"app under development",Toast.LENGTH_SHORT)

                .show()


        }




        share22 = view.findViewById(R.id.sharemusic22)
        share22.setOnClickListener {

                val f = getAudioUri(path)
                if (f==null){
                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                    listFragment.queryFirst()


                }else{
                    shareAudio(path)



                }




        }



        play22 = view.findViewById(R.id.dialogplay22)
        play22.setOnClickListener {

                val f = getAudioUri(path)
                if (f==null){
                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                    listFragment.queryFirst()


                }else{
                    listFragment.positionr(positionX,path)
                    this.dismiss()


                }


        }


        setRingtone22 = view.findViewById(R.id.ringtone22)
        setRingtone22.setOnClickListener {

                val f = getAudioUri(path)
                if (f==null){
                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                    listFragment.queryFirst()


                }else{
                    listFragment.checkRingTone(idxx)
                    this.dismiss()



                }



        }




    }





















}