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
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.provider.MediaStore
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast


import androidx.appcompat.app.AppCompatActivity

import androidx.localbroadcastmanager.content.LocalBroadcastManager

import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File


@Suppress("DEPRECATION")
class VideoInsideReader : AppCompatActivity() {
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private var idToDialog:Int?=null
    private var idToDelete:Long?=null
    private lateinit var recyclerView: RecyclerView
    private var cursor: Cursor?=null
    var id:Int?=null
    private lateinit var helperCursor: Cursor
  var titleR:String?=null
    var folderLoad:String?=null


    private val az = "${MediaStore.Video.Media.TITLE} ASC"
    private val za = "${MediaStore.Video.Media.TITLE} DESC"
    private val newest = "${MediaStore.Video.Media.DATE_ADDED} DESC"
    private val oldest = "${MediaStore.Video.Media.DATE_ADDED} ASC"
    private val longest = "${MediaStore.Video.Media.DURATION} DESC"
    private val shortest = "${MediaStore.Video.Media.DURATION} ASC"
    private val artist = MediaStore.Video.Media.ARTIST
    private val album = MediaStore.Video.Media.ALBUM

    private lateinit var  folderRefresher:TextView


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
                "Retry"->{
                    val sortWay:String? = getSavedSort()
                    sortWay?.let { queryAndCheck(it) }


                }
                "R" -> {


                    runningChecker22()



                }



            }

        }

    }



    private val folderRow = arrayListOf<VideoInsideReaderInfo>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =300
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()

        setContentView(R.layout.activity_video_inside_reader)
        swipeRefreshLayout = findViewById(R.id.insideswipe)
        swipeRefreshLayout.setColorSchemeColors(Color.CYAN)
        swipeRefreshLayout.setOnRefreshListener {
            val sortWay:String? = getSavedSort()
            sortWay?.let { queryAndCheck(it) }
        }
        recyclerView = findViewById(R.id.rvvideoinsidereader)

        val title = intent.getStringExtra("v")
        val folderName:String = title!!
        val actual=   folderName.substring(folderName.lastIndexOf("/")+1)
        setSupportActionBar(findViewById(R.id.toolbarfolderreader222))
        supportActionBar?.title = actual
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_24)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        titleR = title
        folderRefresher = findViewById(R.id.folderrefreshingman)
        runningChecker22()





    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.playlisrreader,menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){

            android.R.id.home->{
                LocalBroadcastManager.getInstance(this)
                    .unregisterReceiver(mediaPlayBackReceiver)
               finish()



            }
            R.id.playlistdateadded->{
                val folderSortFragment = FolderSortFragment(this@VideoInsideReader)
                folderSortFragment.show(supportFragmentManager,folderSortFragment.tag)

            }

        }
        return true
    }



    override fun onResume() {
        super.onResume()
        val sortWay:String? = getSavedSort()
        sortWay?.let { queryAndCheck(it) }
    }
    override fun onStop() {
        super.onStop()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mediaPlayBackReceiver)



    }
    @SuppressLint("SetTextI18n")
    private fun getMusicFilesInFolder(folderPath:String, sort:String){
        folderRefresher.text = "Refreshing..."
        GlobalScope.launch(Dispatchers.IO) {
            val projection = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DATA,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.TITLE,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.WIDTH,
                MediaStore.Video.Media.HEIGHT,
                MediaStore.Video.Media.RESOLUTION,
                MediaStore.Video.Media.MIME_TYPE

            )
            val selection ="${MediaStore.Video.Media.DATA} LIKE ? AND ${MediaStore.Video.Media.RESOLUTION} !=0"
            val selectionArgs = arrayOf("$folderPath/%")
            cursor = contentResolver.query(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                projection,selection,selectionArgs,sort

            )
            cursor!!.let {
                if (it.moveToFirst()) {
                    folderRow.clear()
                    do {
                        val newAudio = VideoInsideReaderInfo()

                        val idt = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                        newAudio.idDelete =
                            idt

                        val contentUri =
                            ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,idt)
                        newAudio.filePath222 =
                            it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                        newAudio.title222 =
                            it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                        newAudio.id222 = it.position

                        newAudio.duration222 =
                            it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION))
                        newAudio.mimeType =
                            it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE))
                        newAudio.size222 =
                            it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE))
                        newAudio.resolution =
                            it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.RESOLUTION))
                        newAudio.widthv =
                            it.getInt(it.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH))
                        newAudio.heightv =
                            it.getInt(it.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT))

                        newAudio.idtfilepath = contentUri
                        folderRow.add(newAudio)
                    }  while (it.moveToNext())

                    withContext(Dispatchers.Main){
                        val adapter = VideoFolderReaderAdapter(folderRow,this@VideoInsideReader,this@VideoInsideReader)
                        recyclerView.adapter = adapter
                        folderRefresher.text = "${it.count} videos"
                        swipeRefreshLayout.isRefreshing = false


                    }


                }
            }


        }


    }
    /// save and get saved
    private fun saveSort(sort:String){
        val editor = getSharedPreferences("foldersorts",Context.MODE_PRIVATE).edit()
        editor.putString("foldersort",sort)
        editor.apply()

    }
    private fun getSavedSort():String?{
        val prefs = getSharedPreferences("foldersorts",Context.MODE_PRIVATE)
        return prefs.getString("foldersort","newest")

    }
     fun helperCaller(sortMode:String){
         queryAndCheck(sortMode)

     }
   private fun  queryAndCheck(sortM:String){
       folderLoad = sortM
       when(sortM){
           "az"->{
              saveSort(sortM)
               getMusicFilesInFolder(titleR!!,az)
           }
           "za"->{
               saveSort(sortM)
               getMusicFilesInFolder(titleR!!,za)
           }
            "artist"->{
                saveSort(sortM)
                getMusicFilesInFolder(titleR!!,artist)


            }
            "album"->{
                saveSort(sortM)
                getMusicFilesInFolder(titleR!!,album)


            }
            "newest"->{
                saveSort(sortM)
                getMusicFilesInFolder(titleR!!,newest)

            }

            "oldest"->{
                saveSort(sortM)
                getMusicFilesInFolder(titleR!!,oldest)
            }

           "longest"->{
               saveSort(sortM)
                getMusicFilesInFolder(titleR!!,longest)
            }
           "shortest"->{
               saveSort(sortM)
               getMusicFilesInFolder(titleR!!,shortest)
           }
            else->{
                saveSort(sortM)
               getMusicFilesInFolder(titleR!!,newest)
            }
        }

    }
    fun doItForMe2(){
        myService?.videoPauser()

    }
    fun moveToPlayer(pos:Int,path: String){
        val f = getAudioUri(path)
        if (f==null){
            Toast.makeText(this,"file is empty",Toast.LENGTH_SHORT).show()
        }else{
            doItForMe2()
            id = pos
            cursor!!.moveToPosition(id!!)
            helperCursor = cursor!!
            val cp = helperCursor.position
            helperCursor.let {
                val filecolumn = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                val uri = getVideoUri(filecolumn)
                val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                val file = File(filecolumn)
                val intent = Intent(this, VideoPlayer::class.java)
                intent.putExtra("t",title)
                intent.putExtra("nn",cp)
                intent.putExtra("idv",idt2)
                intent.putExtra("datap",pp)
                intent.putExtra("fnn",titleR)
                intent.putExtra("fload",folderLoad)
                intent.putExtra("us","us3")
                intent.setDataAndType(uri, "video/")
                startActivity(intent)


            }


        }


    }


    fun moveToMoreOptions(path: String,x:Int,y:Long){

        showDialog(x,y,path)
    }
    private fun showDialog(x:Int, y:Long,path:String){
        val f = getAudioUri(path)
        if (f==null){
            Toast.makeText(this,"file is empty",Toast.LENGTH_SHORT).show()
            val sortWay:String? = getSavedSort()
            sortWay?.let { queryAndCheck(it) }

        }else{
            idToDialog = x
            idToDelete = y
            cursor!!.moveToPosition(idToDialog!!)
            helperCursor = cursor!!
            val dialog = VideoInsiderMoreFragment(path,helperCursor, idToDelete!!,this)
            dialog.show(supportFragmentManager, dialog.tag)


        }


    }
    private fun getAudioUri(filePath: String): Uri? {

        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DATA

        )
        val selection = "${MediaStore.Video.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor:Cursor? =contentResolver.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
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


    fun deleteForMe(idt:String){
        val f = getAudioUri(idt)!!

        if (Build.VERSION.SDK_INT>= Build.VERSION_CODES.Q){
            AlertDialog.Builder(this,R.style.customAlert)
                .setTitle("Android privacy policy")
                .setMessage("for android version 10 and above you must use File manager to delete")
                .setPositiveButton("Yes"){d,_->
                    if (f == null) {

                        Toast.makeText(this, "file is empty", Toast.LENGTH_SHORT).show()
                        val sortWay:String? = getSavedSort()
                        sortWay?.let { queryAndCheck(it) }
                        d.dismiss()
                    } else {
                        // launch delete

                    }


                    d.dismiss()

                }

                .show()

        }else {
            if (f == null) {
                Toast.makeText(this, "file is empty", Toast.LENGTH_SHORT).show()
                val sortWay:String? = getSavedSort()
                sortWay?.let { queryAndCheck(it) }
            } else {

                AlertDialog.Builder(this, R.style.customAlert)
                    .setMessage("This video will bw deleted are you sure?")
                    .setPositiveButton("Yes") { d, _ ->
                        myService?.deleteVideo(idt)
                        d.dismiss()

                    }
                    .setNegativeButton("No") { d, _ ->
                        d.dismiss()
                    }

                    .show()

            }
        }

    }



    private fun runningChecker22(){
        if (runningService(MusicService::class.java)){



            val intent = Intent(this,MusicService::class.java)
           bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
            LocalBroadcastManager.getInstance(this).registerReceiver(mediaPlayBackReceiver,
                IntentFilter("MEDIA_PLAYER_STATUS")
            )









        }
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
    fun getVideoUri(filePath: String): Uri? {
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DATA

        )
        val selection = "${MediaStore.Video.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor:Cursor? = contentResolver.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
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


     fun getHeight(context: Context,uri: Uri):Int?{
        val projection = arrayOf(MediaStore.Video.Media.HEIGHT)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()) {
                return it.getInt(it.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT))
            }
            it.close()
        }
        return null



    }

}




