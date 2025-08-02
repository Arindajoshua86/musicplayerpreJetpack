package com.example.musict


import android.animation.ObjectAnimator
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

import android.view.Menu
import android.view.MenuItem
import android.view.View

import android.view.animation.LinearInterpolator

import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout

import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast


import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

import com.google.android.gms.ads.AdView

import com.google.android.gms.ads.MobileAds
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Suppress("DEPRECATION")
class SongsInAlbumActivity : AppCompatActivity() {
    private lateinit var totalPlayer:TextView
    private lateinit var progressPlayer:TextView
    private lateinit var songsInAlbum:LinearLayout

    private val inAlbumRows = arrayListOf<InAlbumInfo>()
    private lateinit var listView: RecyclerView

    private var inAlbum: Cursor?=null
    private lateinit var helperCursor: Cursor
    var id:Int?=null
    private lateinit var titlem: TextView
    private lateinit var seekBarMode: ActualMiniSeekBar
    private lateinit var prevModee: ImageButton
    private lateinit var nextModee: ImageButton
    private lateinit var pausePlayModee: ImageButton
    private lateinit var cardmode: CardView

    private lateinit var cdmode: ImageView
    private  var myService: MusicService?=null
    private var sort = MediaStore.Audio.Media.TITLE
    private lateinit var  swipeRefreshLayout:SwipeRefreshLayout
    private var rotateBehaviour: Boolean?=null
    private var rotateAnimator: ObjectAnimator?=null
    private var rotatingMode:Boolean = false
    private lateinit var alladView: AdView
    private val sortby = MediaStore.Audio.Media.TITLE
    private  val sortb = "${MediaStore.Audio.Media.TITLE} DESC"
    private val added = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
    private val duration = "${MediaStore.Audio.Media.DURATION} DESC"
    private val oldestSort = "${MediaStore.Audio.Media.DATE_ADDED} ASC"
    private val album = MediaStore.Audio.Media.ALBUM
    private val artist = MediaStore.Audio.Media.ARTIST
    private val shortest = "${MediaStore.Audio.Media.DURATION} ASC"
    private val size = MediaStore.Audio.Media.SIZE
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
                "ads"->{
                    myService?.playAds(alladView)
                }
                "hideads"->{
                    myService?.hideAds(alladView)
                }
                "UPDATE_SEEKBAR" -> {
                    val currentPostion = intent.getLongExtra("CURRENT_POSITION", 0)
                    seekBarMode.progress = currentPostion.toInt()
                    progressPlayer.text = formatString(currentPostion)
                }

                "TITLE" -> {
                    val t = intent.getStringExtra("TITLE")
                    titlem.apply {
                        text = t
                        isSelected = true
                    }

                }
                "MASTAA"->{
                    nextModee.alpha = 0.0f
                    prevModee.alpha = 0.0f

                }
                "DMASTAA"->{
                    nextModee.alpha = 1.0f
                    prevModee.alpha = 1.0f


                }

                "PLAYING" -> {
                    cardmode.apply {
                        visibility = View.VISIBLE

                    }

                }


                "TOTAL" -> {
                    val maxDuration = intent.getLongExtra("TOTAL", 0)
                    seekBarMode.max = maxDuration.toInt()
                    totalPlayer.text = formatString(maxDuration)
                }
                "Retry"->{
                    loadAlbum(id!!,listView,sort)

                }
                "WW"->{
                    seekBarMode.visibility = View.VISIBLE




                }
                "HIDE"->{
                    seekBarMode.visibility = View.GONE



                }

                "PLAY" -> {
                    rotateBehaviour = true
                    cardmode.apply {
                        visibility = View.VISIBLE
                    }
                    // myService?.playLayer()
                    pausePlayModee.setImageResource(R.drawable.mpauser)
                    seekBarMode.isEnabled = true
                    seekBarMode.setOnSeekBarChangeListener(object :
                        SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(
                            seekBar: SeekBar?,
                            progress: Int,
                            fromUser: Boolean
                        ) {
                            if (fromUser) {
                                myService?.seekBarMove(progress)
                            }

                        }

                        override fun onStartTrackingTouch(seekBar: SeekBar?) {

                        }

                        override fun onStopTrackingTouch(seekBar: SeekBar?) {

                        }

                    })

                   rotate2(cdmode)
                }

                "END" -> {
                    seekBarMode.visibility = View.GONE
                   stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.playall)
                    seekBarMode.isEnabled = false


                }
                "ENDD"->{

                   stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.playall)

                }


                "PAUSE" -> {
                  stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.playall)
                    cardmode.apply {
                        visibility = View.VISIBLE
                    }

                }
                "WAKEN"->{
                    cardmode.apply {
                        visibility = View.VISIBLE
                    }

                }
            }
        }

    }
    private var names:String?=null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =300
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()
        setContentView(R.layout.activity_songs_in_album)
        setSupportActionBar(findViewById(R.id.toolbar1))

        alladView = findViewById(R.id.alladview)
        alladView.visibility = View.GONE
        val name = intent.getStringExtra("nm")
        names = name
        supportActionBar?.title = name
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_24)
        swipeRefreshLayout = findViewById(R.id.inalbumswipe)
        swipeRefreshLayout.setOnRefreshListener {
            fullCall()
            Snackbar.make(listView,"Refreshed", Snackbar.LENGTH_SHORT).show()

        }
        totalPlayer = findViewById(R.id.playertotalt)
        progressPlayer = findViewById(R.id.playerprogresst)
        listView = findViewById(R.id.listtt)
        songsInAlbum = findViewById(R.id.inalbumloadingcontent)

       // prevModee = findViewById(R.id.prevmode)
        prevModee = findViewById(R.id.prevmode)
        prevModee.setOnClickListener {
            myService?.prev()
        }
        nextModee = findViewById(R.id.nextmode)
        nextModee.setOnClickListener {
            myService?.next()
        }

        pausePlayModee = findViewById(R.id.pause_playmode)
        seekBarMode = findViewById(R.id.seekplaymode)
        cardmode = findViewById(R.id.containermode)
        cardmode.setOnClickListener {
            val intent = Intent(this, MusicPlayerActivity::class.java)
            startActivity(intent)

        }

        cardmode.visibility = View.GONE
        cdmode = findViewById(R.id.cdddmode)
        titlem = findViewById(R.id.titlem)


        pausePlayModee.setOnClickListener {
            myService?.pausePlayMusic()
        }
        id = intent.getIntExtra("id",0)
        MobileAds.initialize(this){}
        runningChecker22()
        checkSavedSheet()







    }
    private fun fullCall(){
        val prefs = getSharedPreferences("albumsorts",Context.MODE_PRIVATE)
        val sort = prefs.getString("albumsort","newest")
        when(sort){
            "newest"->{
                loadAlbum(id!!,listView,added)

            }
            "oldest"->{
                loadAlbum(id!!,listView,oldestSort)
            }
            "az"->{
                loadAlbum(id!!,listView,sortby)
            }
            "za"->{
                loadAlbum(id!!,listView,sortb)
            }
            "size"->{
                loadAlbum(id!!,listView,size)
            }
            "longest"->{
                loadAlbum(id!!,listView,duration)
            }
            "shortest"->{
                loadAlbum(id!!,listView,shortest)
            }
            "album"->{
                loadAlbum(id!!,listView,album)
            }
            "artist"->{
                loadAlbum(id!!,listView,artist)
            }
        }

    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.inalbum,menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.dateadded->{
                val albumSortFragment = AlbumSortFragment(this@SongsInAlbumActivity)
               albumSortFragment.show(supportFragmentManager,albumSortFragment.tag)

            }
            android.R.id.home->{
               stopRotate2(cdmode)
                LocalBroadcastManager.getInstance(this)
                    .unregisterReceiver(mediaPlayBackReceiver)
                finish()

            }
        }
        return true
    }


   fun toBeCalledOutSide(sort: String){
       loadAlbum(id!!,listView,sort)

   }
    private fun loadAlbum(id:Int, listView: RecyclerView, sort:String){
        songsInAlbum.visibility = View.VISIBLE
        GlobalScope.launch(Dispatchers.IO) {
            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.MIME_TYPE
            )
            val selection = "${MediaStore.Audio.Media.ALBUM_ID}=?"
            val selectionArgs = arrayOf(id.toString())
            inAlbum = contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,selection,selectionArgs,sort
            )

            inAlbum!!.let {
                if (it.moveToFirst()){


                    inAlbumRows.clear()
                    do {
                        val mimeType = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE))
                       val oooo3 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                        val id23 = it.position
                        val title23 = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE))
                       val filePath23 = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA))
                       val duration223 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION))
                        val size23 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE))
                       val  album223 = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM))
                        val  ooo23 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                       val artist223 = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST))

                        val newAlbum = InAlbumInfo().apply {
                            oooo = oooo3
                            id2 = id23
                            title2 = title23
                            filePath2 = filePath23
                            duration22 = duration223
                            size2 = size23
                            album22 = album223
                            ooo2 = ooo23
                            artist22 = artist223
                            mimeTypeSon = mimeType
                        }
                        inAlbumRows.add(newAlbum)
                    }while (it.moveToNext())



                }
            }


            withContext(Dispatchers.Main){
                listView.adapter = SongInAlbumAdapter(this@SongsInAlbumActivity,this@SongsInAlbumActivity,inAlbumRows)
                swipeRefreshLayout.isRefreshing = false
                songsInAlbum.visibility = View.GONE
              runningChecker22()




            }
        }

    }
    private fun getAudioUri(filePath: String): Uri? {


        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DATA

        )
        val selection = "${MediaStore.Audio.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor:Cursor? = contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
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
    @SuppressLint("SuspiciousIndentation")
    fun moveToMore(positionX:Int, idxx:Long, path:String, album:String, artist:String){
        val f = getAudioUri(path)
            if (f==null){
                Toast.makeText(this,"file is empty",Toast.LENGTH_SHORT).show()
                fullCall()
            }else{
                val a = AddMoreFragment(inAlbum!!,positionX,idxx,path,album,artist)
                a.show(supportFragmentManager,a.tag)



            }



    }
    @SuppressLint("SuspiciousIndentation")
    fun positionr(pos:Int){


                  id = pos
                inAlbum!!.moveToPosition(id!!)
                helperCursor = inAlbum!!
                myService?.playSpecific(helperCursor,"album")






    }
    override fun onDestroy() {
        super.onDestroy()
      stopRotate2(cdmode)
        LocalBroadcastManager.getInstance(this)
            .unregisterReceiver(mediaPlayBackReceiver)





    }
    private fun checkSavedSheet(){
        fullCall()
    }

    override fun onStop() {
        super.onStop()
        stopRotate2(cdmode)
        LocalBroadcastManager.getInstance(this)
            .unregisterReceiver(mediaPlayBackReceiver)

    }
    private fun runningChecker22(){
        if (runningService(MusicService::class.java)){
            val intent = Intent(this,MusicService::class.java)
           bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
            LocalBroadcastManager.getInstance(this).registerReceiver(mediaPlayBackReceiver,
                IntentFilter("MEDIA_PLAYER_STATUS")
            )

            myService?.hmm()


        }else{
            serviceStart()
        }
    }

    private fun serviceStart(){
        GlobalScope.launch(Dispatchers.IO) {
            val intent =Intent(this@SongsInAlbumActivity,MusicService::class.java)
           startService(intent)
         bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)

            withContext(Dispatchers.Main){
                runningChecker22()
            }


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

    @SuppressLint("SuspiciousIndentation")
    fun  stopRotate2(x: ImageView){

        if (rotatingMode){
            rotateAnimator?.cancel()
            x.rotation = 0f
            rotateAnimator = null
            rotatingMode = false


        }




    }
    fun rotate2(x: ImageView) {
        if (rotateBehaviour == true) {
            if (!rotatingMode){
                rotateAnimator = ObjectAnimator.ofFloat(x,"rotation",0f,360f).apply {
                    repeatCount = ObjectAnimator.INFINITE
                    repeatMode = ObjectAnimator.RESTART
                    this.duration = 4000L
                    interpolator =LinearInterpolator()
                }
                rotateAnimator?.start()
                rotatingMode = true

            }
        }



    }




}