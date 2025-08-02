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
import android.os.Build
import android.os.Bundle
import android.os.Environment

import android.os.IBinder
import android.provider.MediaStore

import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Suppress("DEPRECATION")
class RecordedFilesFragment : Fragment() {
    private lateinit var noRecordedFiles:LinearLayout
    private lateinit var loadingFiles:LinearLayout
    private lateinit var recordedRv:RecyclerView
    private val recordRows = arrayListOf<RecordInfo>()
    private  var recordsCursor:Cursor?=null
    private  var myService: MusicService?=null
    var id:Int?=null
    private lateinit var helperCursor: Cursor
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
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view =  inflater.inflate(R.layout.fragment_recorded_files, container, false)
        noRecordedFiles = view.findViewById(R.id.norecordedfiles)
        recordedRv = view.findViewById(R.id.recordedrv)
        loadingFiles = view.findViewById(R.id.loadingfiles)
        runningChecker22()

        return view
    }

    override fun onResume() {
        super.onResume()
     runningCheckerAftert()
    }


    private  fun foTheFetching(context: Context){

        GlobalScope.launch (Dispatchers.IO){
            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.ARTIST
            )
            // android 10
            val added = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
            val musicRelativePath = "${Environment.DIRECTORY_MUSIC}/"
            val selection = "${MediaStore.Audio.Media.RELATIVE_PATH} LIKE ?"
            val selectionArgs = arrayOf("%$musicRelativePath%")
            // android 9 and below
            val belowRelativePath = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)?.absolutePath
            val selectionBelow = "${MediaStore.Audio.Media.DATA} LIKE ?"
            val selectionArgsBelow = arrayOf("%$belowRelativePath%")
            if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){
                recordsCursor =context.contentResolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    projection,selection,selectionArgs,added
                )

            }else{
                recordsCursor =context.contentResolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    projection,selectionBelow,selectionArgsBelow,added
                )

            }



            recordsCursor!!.let {
                if (it.moveToFirst()){
                    recordRows.clear()
                    do {
                        val pathRR = it.getString(it.getColumnIndexOrThrow( MediaStore.Audio.Media.DATA))
                        val idRR = it.getLong(it.getColumnIndexOrThrow( MediaStore.Audio.Media._ID))
                        val titleRR = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE))
                        val durationRR = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION))
                        val artistRR = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST))
                        val albumRR = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM))
                        val sizeRR = it.getLong(it.getColumnIndexOrThrow( MediaStore.Audio.Media.SIZE))
                        val positionRR = it.position
                        val positionSRR = it.position+1
                        /// add to our class
                        val newRecord = RecordInfo().apply {
                            filePathR = pathRR
                            idR = idRR
                            titleRr = titleRR
                            durationR = durationRR
                            artistR = artistRR
                            albumR = albumRR
                            sizeR = sizeRR
                            position = positionRR
                            positionS = positionSRR

                        }
                        recordRows.add(newRecord)
                    }while (it.moveToNext())

                }
            }




            withContext(Dispatchers.Main){
                loadingFiles.visibility = View.GONE
                if (recordRows.isEmpty()){
                    noRecordedFiles.visibility = View.VISIBLE
                    recordedRv.visibility = View.GONE


                }else{
                    noRecordedFiles.visibility = View.GONE
                    recordedRv.visibility = View.VISIBLE
                    val adapter = RecordeFilesAdapter(this@RecordedFilesFragment,recordRows)
                    recordedRv.adapter = adapter



                }



            }
        }

    }
    /// goto player
    @SuppressLint("SuspiciousIndentation")
    fun positionToPlayer(pos:Int,path: String){

        GlobalScope.launch (Dispatchers.IO){

            withContext(Dispatchers.Main){

                val f = getAudioUri(path)
                if (f==null){
                    Toast.makeText(requireContext(),"file is empty", Toast.LENGTH_SHORT).show()
                    foTheFetching(requireContext())
                }else{
                    id = pos
                    recordsCursor!!.moveToPosition(id!!)
                    helperCursor = recordsCursor!!
                    helperCursor.let {


                        val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE))
                       val  artist = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST))
                        playInService(f,title,artist)



                    }





                }



            }
        }








    }

    private fun playInService(uri: Uri, n:String, m:String){
        myService?.playMusicFromUri(uri,n,m)
    }

    fun moveToMore(positionX:Int,idxx:Long,path:String,album:String,artist:String){

        val f = getAudioUri(path)
        if (f==null){
            Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
            foTheFetching(requireContext())


        }else{
            val a = AddMoreFragment(recordsCursor!!,positionX,idxx,path,album,artist)
            a.show(requireActivity().supportFragmentManager,a.tag)



        }



    }



    private fun getAudioUri(filePath: String): Uri? {
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DATA

        )
        val selection = "${MediaStore.Audio.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor: Cursor? =requireActivity().contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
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

    override fun onStop() {
        super.onStop()
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mediaPlayBackReceiver)
    }


    @SuppressLint("SuspiciousIndentation")
    private fun runningChecker22(){

        val intent = Intent(requireContext(),MusicService::class.java)
        requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
            IntentFilter("MEDIA_PLAYER_STATUS")
        )
    }
    private fun runningCheckerAftert(){
        GlobalScope.launch (Dispatchers.IO){
            if (runningService(MusicService::class.java)){

                val intent = Intent(requireContext(),MusicService::class.java)
                requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )
            }

            withContext(Dispatchers.Main){
                foTheFetching(requireContext())

            }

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