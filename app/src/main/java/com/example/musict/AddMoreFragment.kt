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



import android.media.RingtoneManager
import android.net.Uri
import android.os.Build


import android.os.Bundle

import android.os.IBinder
import android.provider.MediaStore

import android.provider.Settings


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver

import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

import androidx.coordinatorlayout.widget.CoordinatorLayout

import androidx.localbroadcastmanager.content.LocalBroadcastManager

import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.snackbar.Snackbar


@Suppress("DEPRECATION")
class AddMoreFragment (
    private val cursor: Cursor,
    private val positionX:Int,
                       private val idxx:Long,
                       private val path:String,
                       private val album:String,
                       private val artists:String): BottomSheetDialogFragment() {

    private  var myService: MusicService?=null

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()
            ///  myService?.fullfillCursor(cursor!!)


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



    private lateinit var play: LinearLayout
    private lateinit var setRingtone: LinearLayout
    private lateinit var share: LinearLayout
    private lateinit var more: LinearLayout
    private lateinit var toConverter: LinearLayout
    private lateinit var play44: TextView
    private lateinit var setRingtone44: TextView
    private lateinit var share44: TextView
    private lateinit var more44:TextView
    private lateinit var toConverter44: TextView
    private lateinit var addToPlaylists: LinearLayout
    private lateinit var addToPlaylists22:TextView
    private lateinit var delete:LinearLayout
    private lateinit var delete22:TextView



    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<CoordinatorLayout>(R.id.addplaylistmini)
            bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*0.58).toInt()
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

        val view =  inflater.inflate(R.layout.fragment_add_to_play_list_mini,
            container, false)
        delete = view.findViewById(R.id.musicdialogdeleteparentmini)
        delete22 = view.findViewById(R.id.musicdialogdeleteparent22mini)
        delete.setOnClickListener {
            if (Build.VERSION.SDK_INT>= Build.VERSION_CODES.Q){
                AlertDialog.Builder(requireContext(),R.style.customAlert)
                    .setTitle("Android privacy policy")
                    .setMessage("for android version 10 and above you must use File manager to delete")
                    .setPositiveButton("continue"){d,_->
                        // needed to be handled
                        d.dismiss()
                        this.dismiss()

                    }


            }else{
                AlertDialog.Builder(requireContext(), R.style.customAlert)
                    .setMessage("This song  will be deleted are you Sure?")
                    .setPositiveButton("Yes") { d, _ ->
                        myService?.deleteMusicNow(path)
                        d.dismiss()
                        this.dismiss()




                    }
                    .setNegativeButton("No") { d, _ ->
                        d.dismiss()
                        this.dismiss()
                    }
                    .show()

            }

        }
        delete22.setOnClickListener {
            if (Build.VERSION.SDK_INT>= Build.VERSION_CODES.Q){
                AlertDialog.Builder(requireContext(),R.style.customAlert)
                    .setTitle("Android privacy policy")
                    .setMessage("for android version 10 and above you must use File manager to delete")
                    .setPositiveButton("continue"){d,_->
                        // needed to be handled
                        d.dismiss()

                    }


            }else{
                AlertDialog.Builder(requireContext(), R.style.customAlert)
                    .setMessage("This song  will be deleted are you Sure?")
                    .setPositiveButton("Yes") { d, _ ->
                        myService?.deleteMusicNow(path)
                        d.dismiss()
                        this.dismiss()




                    }
                    .setNegativeButton("No") { d, _ ->
                        d.dismiss()
                    }
                    .show()

            }

        }
        addToPlaylists = view.findViewById(R.id.dialogfavour44)

        addToPlaylists22 = view.findViewById(R.id.dialogfavour45)
        addToPlaylists.setOnClickListener {
            val playlistMiniFragment = PlaylistMiniFragment()
            playlistMiniFragment.show(requireActivity().supportFragmentManager,playlistMiniFragment.tag)
            this.dismiss()

        }
        addToPlaylists22.setOnClickListener {
            val playlistMiniFragment = PlaylistMiniFragment()
            playlistMiniFragment.show(requireActivity().supportFragmentManager,playlistMiniFragment.tag)
            this.dismiss()


        }



        more = view.findViewById(R.id.minidialogmore)
        more.setOnClickListener {
            val dialod = MoreAudioFragment(path)
            dialod.show(requireActivity().supportFragmentManager,dialod.tag)
            this.dismiss()

        }
        toConverter = view.findViewById(R.id.minidialogconverterapp)
        toConverter.setOnClickListener {
            Toast.makeText(requireContext(),"app under development", Toast.LENGTH_SHORT)

                .show()


        }




        share = view.findViewById(R.id.minisharemusic)
        share.setOnClickListener {
            shareAudio(path)




        }



        play = view.findViewById(R.id.miniplay)
        play.setOnClickListener {

            positionr(positionX)
            this.dismiss()
        }


        setRingtone = view.findViewById(R.id.miniringtone)
        setRingtone.setOnClickListener {
           checkRingTone(idxx)


        }



        doThe(view)





        return view
    }

    override fun onResume() {
        super.onResume()

        runningChecker22()
    }




    fun positionr(pos:Int){

        cursor.moveToPosition(pos)
        myService?.playSpecific(cursor,"normal")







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
            Snackbar.make(play,"Ringtone set successfully",Snackbar.LENGTH_SHORT).show()
        }else{
            Snackbar.make(play,"something went wrong try again?",Snackbar.LENGTH_SHORT).show()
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



    private fun doThe(view: View){



        more44 = view.findViewById(R.id.minidialogmore44)
        more44.setOnClickListener {

                val f = getAudioUri(path)
                if (f==null){
                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()

                }else{
                    val dialod = MoreAudioFragment(path)
                    dialod.show(requireActivity().supportFragmentManager,dialod.tag)
                    this.dismiss()
                }




        }
        toConverter44 = view.findViewById(R.id.minidialogconverterapp44)
        toConverter44.setOnClickListener {
            Toast.makeText(requireContext(),"app under development", Toast.LENGTH_SHORT)

                .show()


        }




        share44 = view.findViewById(R.id.minisharemusic44)
        share44.setOnClickListener {

                val f = getAudioUri(path)
                if (f==null){

                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()

                }else{
                    shareAudio(path)



                }



        }



        play44 = view.findViewById(R.id.miniplay44)
        play44.setOnClickListener {

                val f = getAudioUri(path)
                if (f==null){
                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()


                }else{
                    positionr(positionX)
                    this.dismiss()


                }



        }


        setRingtone44 = view.findViewById(R.id.miniringtone44)
        setRingtone44.setOnClickListener {

                val f = getAudioUri(path)
                if (f==null){
                    Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
                    this.dismiss()



                }else{
                    checkRingTone(idxx)
                    this.dismiss()



                }




        }



    }















}