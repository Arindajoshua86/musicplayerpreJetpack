package com.example.musict
import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.ContentUris

import android.content.Context
import android.content.Intent
import android.content.IntentFilter

import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.ConnectivityManager
import android.net.Uri

import android.os.Bundle

import android.os.IBinder
import android.provider.MediaStore
import android.transition.Fade

import android.view.View
import android.widget.TextView
import android.widget.Toast


import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Suppress("DEPRECATION")
class AddToPlayListActivity : AppCompatActivity() {
    private var cursor: Cursor?=null
    private lateinit var recyclerView: RecyclerView
    private val audioRows = arrayListOf<AddToListInfo>()
    private lateinit var numberAdded:TextView
    private var count = 0
    var namezz:String?=null
    private var idSong:Long?=null
    private lateinit var alladView: AdView

    private var preserveIdSong:Long?=null
    private var preserveIdPlaylist:Long?=null
    private var preserveIdFilepath:String?=null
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
            when(intent?.getStringExtra("ACTION")) {
                "ads"->{
                    playAds()
                }
                "hideads"->{
                    hideAds()
                }




            }

        }

    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =300
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()

        setContentView(R.layout.activity_add_to_play_list)

        alladView = findViewById(R.id.alladview)
        alladView.visibility = View.GONE
        window.exitTransition= Fade()
        window.enterTransition = Fade()
        recyclerView = findViewById(R.id.rvaddtoPLaylists)
        recyclerView.layoutManager = LinearLayoutManager(this)
        namezz = intent.getStringExtra("ido")
        numberAdded = findViewById(R.id.numberadded)
        MobileAds.initialize(this){}

        runningChecker22()


    }


    // fetch the uri
    private fun uriOriginal(filePath: String): Uri?{

        val projection = arrayOf(
            MediaStore.Audio.Media._ID
        )
        val selection = MediaStore.Audio.Media.DATA+"=?"
        val selectionArgs = arrayOf(filePath)
        val cursor: Cursor? = contentResolver.query(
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




    private fun addToPlayList(songsId: Long,
                              path: String,
                              playlistId: String,
                              size:Long,
                              duration:Long,
                              artist:String,
                              title:String,
                              album:String){
        Snackbar.make(recyclerView,"adding to playlist always wait for a second please..",Snackbar.LENGTH_SHORT).show()
        GlobalScope.launch (Dispatchers.IO){

            val uri = uriOriginal(path)

            withContext(Dispatchers.Main){
                if (uri!=null){
                    Snackbar.make(recyclerView,"adding to playlist always wait for a second please..",Snackbar.LENGTH_SHORT).show()

                    myService?.addToPlayList(songsId,path,playlistId,size,duration,artist,title,album)

                }else{
                    Toast.makeText(this@AddToPlayListActivity,"file  has an error",Toast.LENGTH_SHORT).show()
                }

            }
        }







    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1001&&resultCode==Activity.RESULT_OK){
            if (preserveIdPlaylist!=null&&preserveIdFilepath!=null&&preserveIdSong!=null){
              Snackbar.make(recyclerView,"permission granted but you have to repeat to add the song...",Snackbar.LENGTH_SHORT).show()

            }else{
                Toast.makeText(this,"some thing went wrong repeat again",Toast.LENGTH_SHORT).show()

            }

        }

    }

    private fun loadSongs(recyclerView: RecyclerView){
        if (ContextCompat.checkSelfPermission(this,android.Manifest.permission.READ_EXTERNAL_STORAGE)!= PackageManager.PERMISSION_GRANTED){
            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE),15)
        }else {

            GlobalScope.launch (Dispatchers.IO){

                val columns = arrayOf(
                    MediaStore.Audio.Media._ID,
                    MediaStore.Audio.Media.TITLE,
                    MediaStore.Audio.Media.DATA,
                    MediaStore.Audio.Media.ALBUM,
                    MediaStore.Audio.Media.DURATION,
                    MediaStore.Audio.Media.ARTIST,
                    MediaStore.Audio.Media.SIZE

                    )

                cursor = contentResolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    columns, null, null, MediaStore.Audio.Media.TITLE
                )
                cursor!!.let {
                    if (it.moveToFirst()) {
                        audioRows.clear()
                        do {
                            val newAudio = AddToListInfo()
                            newAudio.path = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA))
                            newAudio.title = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE))
                            newAudio.id = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                            newAudio.size = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE))
                            newAudio.duration = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION))
                            newAudio.album = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM))
                            newAudio.artist= it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST))
                            audioRows.add(newAudio)
                        } while (it.moveToNext())




                    }


                }


                withContext(Dispatchers.Main){

                    val adapter = AllPlayListAdapter(namezz!!,this@AddToPlayListActivity,this@AddToPlayListActivity,audioRows)
                    recyclerView.adapter = adapter
                    showAdsReceiver()
                }

            }


        }






    }

    override fun onDestroy() {
        super.onDestroy()
        preserveIdPlaylist = null
        preserveIdSong = null
        namezz = null
        idSong = null
        cursor!!.close()

    }

    private fun runningService(serviceClass:Class<*>):Boolean{
        val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)){
            if (serviceClass.name==service.service.className){
                return true
            }
        }
        return false
    }
    private fun runningChecker22(){
        GlobalScope.launch (Dispatchers.IO){
            if (runningService(MusicService::class.java)){
                val intent = Intent(this@AddToPlayListActivity,MusicService::class.java)
               bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(this@AddToPlayListActivity).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )


            }

            withContext(Dispatchers.Main){
                loadSongs(recyclerView)

            }
        }

    }






    //// adding song to playlist
    @SuppressLint("SuspiciousIndentation")
    fun passId(
        songsId: Long,
               path: String,
               size:Long,
               duration:Long,
               artist:String,
               title:String,
               playlistId: String,
               album:String){
        val pl:String? = namezz
        if (pl!=null){
            addToPlayList(songsId,path,playlistId,size,duration,artist,title,album)
            increase()

        }else{
            Toast.makeText(this,"error mode",Toast.LENGTH_SHORT).show()
            finish()
        }







    }
    @SuppressLint("SetTextI18n")
    private fun increase(){
        count++
        numberAdded.text = "$count song(s) added"
    }


    private fun showAdsReceiver(){
        checkWhenAdsShow()

    }

    private fun checkWhenAdsShow(){
      if (myService?.isConnected== true){
          playAds()
      }else{
          hideAds()
      }

    }

    private fun playAds(){
        GlobalScope.launch (Dispatchers.IO){
            val adRequest = AdRequest.Builder().build()

            withContext(Dispatchers.Main){
                alladView.visibility = View.VISIBLE
                alladView.loadAd(adRequest)

            }


        }



    }
    private fun hideAds(){
        alladView.visibility = View.GONE

    }

    





}