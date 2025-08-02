package com.example.musict
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.ContentUris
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
import android.widget.LinearLayout
import android.widget.Toast
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView

import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Suppress("DEPRECATION")
class PlaylistMiniFragment : BottomSheetDialogFragment() {
    private lateinit var recyclerView: RecyclerView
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


    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<LinearLayout>(R.id.playlistminiparent)
            bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*0.28).toInt()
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

        val view =  inflater.inflate(R.layout.fragment_playlist_mini, container, false)
        recyclerView = view.findViewById(R.id.playlistminirv)
        runningChecker22()


        return  view
    }


    private fun runningChecker22(){
        GlobalScope.launch (Dispatchers.IO){
            if (runningService(MusicService::class.java)){
                val intent = Intent(requireContext(),MusicService::class.java)
                requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )


            }else{
                allToast("major error happened")
                this@PlaylistMiniFragment.dismiss()
            }

            withContext(Dispatchers.Main){
                myService?.showPlaylistResults(recyclerView,this@PlaylistMiniFragment)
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

   fun verifyFast(message: String){
       if (message !="Recently played"){
           allToast("added to $message playlist")
           addToPlaylistMaster(message)

       }else{
           allToast("access denied select another playlist")
       }

    }

    private fun addToPlaylistMaster(playlistName: String){
        if (myService?.uriPlaying==false){
            val s = requireContext().getSharedPreferences("songsplays", Context.MODE_PRIVATE)
            val filePath =   s.getString("songsplay","")
            if (filePath!= ""){
                if (filePath != null) {
                    playerStarter(filePath,requireContext(),playlistName)
                }else{
                    allToast("file error occurred")

                }

            }else{
                allToast("file error occurred")

            }


        }else{
            allToast("operation declined in current playing mode")

        }

    }


    private  fun playerStarter(path: String, context: Context, playlistName: String){
        val uri = uriOriginal(path)
        if (uri!=null){
            GlobalScope.launch (Dispatchers.IO){


                val songId = sendSongId(uri,context)
                val pathTo = bringPath(uri,context)
                val size = size(uri,context)
                val duration = duration(uri,context)
                val artist = artistMan(uri,context)
                val title = titleMan(uri,context)
                val playlistId = playlistName
                val album = album(uri,context)

                withContext(Dispatchers.Main){
                    if ((songId!=null
                                &&pathTo!=null
                                &&size!=null
                                &&duration!=null
                                &&artist!=null
                                &&title!=null) && album!=null
                    ){
                        passId(songId,pathTo,size,duration,artist,title,playlistId,album)

                        this@PlaylistMiniFragment.dismiss()

                    }




                }
            }

        }





    }

    private fun passId(
        songsId: Long,
        path: String,
        size:Long,
        duration:Long,
        artist:String,
        title:String,
        playlistId: String,
        album:String){


        addToPlayList(songsId,path,playlistId,size,duration,artist,title,album)










    }
    private fun addToPlayList(songsId: Long,
                              path: String,
                              playlistId: String,
                              size:Long,
                              duration:Long,
                              artist:String,
                              title:String,
                              album:String){
        val uri = uriOriginal(path)
        if (uri!=null){
            myService?.addToPlayList(songsId,path,playlistId,size,duration,artist,title,album)

        }
    }

    private fun titleMan(uri: Uri, context: Context):String?{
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

    private fun artistMan(uri: Uri, context: Context):String?{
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
    private fun sendSongId(uri: Uri, context: Context):Long?{
        val projection = arrayOf(MediaStore.Audio.Media._ID)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                return text
            }
            it.close()
        }
        return null


    }
    private fun bringPath(uri: Uri, context: Context):String?{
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
    private fun size(uri: Uri, context: Context):Long?{
        val projection = arrayOf(MediaStore.Audio.Media.SIZE)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()) {
                return it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE))
            }
            it.close()
        }
        return null


    }
    private fun duration(uri: Uri, context: Context):Long?{
        val projection = arrayOf(MediaStore.Audio.Media.DURATION)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()) {
                return it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION))
            }
            it.close()
        }
        return null


    }
    private fun album(uri: Uri, context: Context):String?{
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
    private fun uriOriginal(filePath: String): Uri?{

        val projection = arrayOf(
            MediaStore.Audio.Media._ID
        )
        val selection = MediaStore.Audio.Media.DATA+"=?"
        val selectionArgs = arrayOf(filePath)
        val cursor: Cursor? = requireContext().contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection, selection, selectionArgs, null
        )
        cursor?.let {
            if (it.moveToFirst()) {
                val id = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                return ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)

            }
            cursor.close()

        }

        return null
    }
    private fun allToast(message:String){
        Toast.makeText(requireContext(),message, Toast.LENGTH_SHORT).show()


    }

}