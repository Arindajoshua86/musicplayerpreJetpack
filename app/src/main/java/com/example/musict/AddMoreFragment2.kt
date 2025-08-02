package com.example.musict

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.AlertDialog

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.database.Cursor
import android.graphics.Typeface


import android.media.RingtoneManager
import android.net.Uri
import android.os.Build

import android.os.Bundle

import android.os.IBinder

import android.provider.MediaStore
import android.provider.Settings
import android.util.Log


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver

import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

import androidx.coordinatorlayout.widget.CoordinatorLayout

import androidx.core.content.res.ResourcesCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager

import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext



@Suppress("DEPRECATION")
class AddMoreFragment2(
    private val path: String,
    private val playlistName:String
): BottomSheetDialogFragment() {

    private  var myService: MusicService?=null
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


    private lateinit var setRingtone: LinearLayout
    private lateinit var share: LinearLayout
    private lateinit var delete: LinearLayout
    private lateinit var more: LinearLayout
    private lateinit var toConverter: LinearLayout

    private lateinit var setRingtone77: TextView
    private lateinit var share77: TextView
    private lateinit var delete77: TextView
    private lateinit var more77: TextView
    private lateinit var toConverter77:TextView


    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<CoordinatorLayout>(R.id.addplaylistmini2)
            bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*0.38).toInt()
            bottomSheet?.viewTreeObserver?.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener{
                override fun onGlobalLayout() {
                    bottomSheet.viewTreeObserver?.removeOnGlobalLayoutListener(this)

                }

            })

        }

    }
    @SuppressLint("SuspiciousIndentation")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view =  inflater.inflate(R.layout.fragment_add_to_play_list_mini2, container, false)


        more = view.findViewById(R.id.minidialogmore2)
        more.setOnClickListener {
            val f  = getAudioUri(path)
                if (f==null){
                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()

                }else{
                    val dialod = MoreAudioFragment(path)
                    dialod.show(requireActivity().supportFragmentManager,dialod.tag)
                    this.dismiss()

                }





        }
        toConverter = view.findViewById(R.id.minidialogconverterapp2)
        toConverter.setOnClickListener {
            Toast.makeText(requireContext(),"app under development", Toast.LENGTH_SHORT).show()
            this@AddMoreFragment2.dismiss()


        }
        delete = view.findViewById(R.id.minideleteimg2)
        delete.setOnClickListener {
            GlobalScope.launch (Dispatchers.IO){
                val toSend = getAudioUri(path)

                withContext(Dispatchers.Main){
                    if (toSend != null) {
                        myService?.deleteSong(playlistName, toSend)
                        this@AddMoreFragment2.dismiss()
                    }


                }
            }


        }
        share = view.findViewById(R.id.minisharemusic2)
        share.setOnClickListener {
            val f = getAudioUri(path)
                if (f==null){
                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                    this.dismiss()


                }else{
                    shareAudio(path)



                }

        }
        setRingtone = view.findViewById(R.id.miniringtone2)
        setRingtone.setOnClickListener {
            val f = getAudioUri(path)
            if (f==null){
                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                this.dismiss()


                }else{
                    GlobalScope.launch (Dispatchers.IO){
                        val idTo = getAudioId(path)

                        withContext(Dispatchers.Main){
                            if (idTo!=null){
                                checkRingTone(idTo)
                                this@AddMoreFragment2.dismiss()

                            }

                        }
                    }




                }
        }

        g(view)
        return view
    }

    private fun getAudioId(path: String): Long? {
        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(MediaStore.Audio.Media._ID)
        val selection = "${MediaStore.Audio.Media.DATA}=?"
        val args = arrayOf(path)
        val cursor = requireContext().contentResolver.query(uri, projection, selection, args, null)
        cursor!!.let {
            if (it.moveToFirst()) {
                return it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))

            }
        }
        cursor.close()

        return null
    }
    @SuppressLint("SuspiciousIndentation")
    private fun g(view: View){


        more77 = view.findViewById(R.id.minidialogmore266)
        more77.setOnClickListener {
            val f = getAudioUri(path)
                if (f==null){
                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()

                }else{
                    val dialod = MoreAudioFragment(path)
                    dialod.show(requireActivity().supportFragmentManager,dialod.tag)
                    this.dismiss()

                }



        }
        toConverter77 = view.findViewById(R.id.minidialogconverterapp266)
        toConverter77.setOnClickListener {
            Toast.makeText(requireContext(),"app under development", Toast.LENGTH_SHORT)

                .show()


        }
        delete77 = view.findViewById(R.id.minideleteimg266)
        delete77.setOnClickListener {
            GlobalScope.launch (Dispatchers.IO){
                val toSend = getAudioUri(path)

                withContext(Dispatchers.Main){
                    if (toSend != null) {
                        myService?.deleteSong(playlistName, toSend)
                        this@AddMoreFragment2.dismiss()
                    }


                }
            }



        }
        share77 = view.findViewById(R.id.minisharemusic266)
        share77.setOnClickListener {
            val f = getAudioUri(path)
                if (f==null){
                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()


                }else{
                    shareAudio(path)



                }


        }
        setRingtone77 = view.findViewById(R.id.miniringtone266)
        setRingtone77.setOnClickListener {

            val f = getAudioUri(path)
            if (f==null){
                Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()


            }else{
                GlobalScope.launch (Dispatchers.IO){
                    val idTo = getAudioId(path)

                    withContext(Dispatchers.Main){
                        if (idTo!=null){
                            checkRingTone(idTo)
                            this@AddMoreFragment2.dismiss()

                        }

                    }
                }




            }

        }


    }

    override fun onResume() {
        super.onResume()

        runningChecker22()
    }


    private fun checkRingTone(audioId:Long){
        val audioUrl = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,audioId)
        if (!Settings.System.canWrite(requireContext())){
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
            intent.data = Uri.parse("package:${requireActivity().packageName}")
            startActivityForResult(intent,44)


            Toast.makeText(requireContext(),"Requiring permission please repeat the process  for ringtone setup",Toast.LENGTH_LONG).show()

        }else{
            setUpRingTone(audioUrl)
        }


    }

    private fun setUpRingTone(audioId: Uri){
        if (Settings.System.canWrite(requireContext())){
            RingtoneManager.setActualDefaultRingtoneUri(requireContext(),
                RingtoneManager.TYPE_RINGTONE,audioId)
            Snackbar.make(delete,"Ringtone set successfully",Snackbar.LENGTH_SHORT).show()
        }else{
            Snackbar.make(delete,"something went wrong try again?",Snackbar.LENGTH_SHORT).show()
        }

    }
    @SuppressLint("ObsoleteSdkInt")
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
            // setDataAndType(Uri.fromFile(fileUrl), "video/")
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

            myService?.wakeUp()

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











}