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
import android.graphics.Color
import android.net.ConnectivityManager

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
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView

import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Suppress("DEPRECATION", "DEPRECATION")
class ArtistReaderActivity : AppCompatActivity() {
    private val az = MediaStore.Audio.Media.TITLE
    private  val za = "${MediaStore.Audio.Media.TITLE} DESC"
    private val newest = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
    private val longest = "${MediaStore.Audio.Media.DURATION} DESC"
    private val oldest = "${MediaStore.Audio.Media.DATE_ADDED} ASC"
    private val shortest = "${MediaStore.Audio.Media.DURATION} ASC"
    private val album = MediaStore.Audio.Media.ALBUM
    private val artist = MediaStore.Audio.Media.ARTIST

    private lateinit var totalPlayer:TextView
    private lateinit var progressPlayer:TextView
    private lateinit var seekBarMode: ActualMiniSeekBar
    private lateinit var prevModee: ImageButton
    private lateinit var nextModee: ImageButton
    private lateinit var pausePlayModee: ImageButton
    private lateinit var cardmode: CardView
    private lateinit var titlem: TextView
    private lateinit var cdmode: ImageView

    private  var cursor: Cursor?=null
    private var helperCursor:Cursor?=null
    private var at2:Int?=null
    private val inArtistRows = arrayListOf<SongsInArtist>()
    private lateinit var recyclerView: RecyclerView
    private  var myService: MusicService?=null
    private lateinit var inArtist:LinearLayout
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout

    private lateinit var numberinArtist:TextView

    private var rotateBehaviour: Boolean?=null
    private var rotateAnimator: ObjectAnimator?=null
    private var rotatingMode:Boolean = false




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
                "Retry"->{
                   vercelCall()

                }

                "PLAYING" -> {
                    cardmode.apply {
                        visibility = View.VISIBLE

                    }


                }
                "WAKEN"->{
                    cardmode.apply {
                        visibility = View.VISIBLE

                    }

                }
                "ENDD"->{

                stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.playall)

                }


                "TOTAL" -> {
                    val maxDuration = intent.getLongExtra("TOTAL", 0)
                    seekBarMode.max = maxDuration.toInt()
                    totalPlayer.text = formatString(maxDuration)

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
                "WW"->{
                    seekBarMode.visibility = View.VISIBLE




                }
                "HIDE"->{
                    seekBarMode.visibility = View.GONE



                }


                "END" -> {
                    seekBarMode.visibility = View.GONE

                 stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.playall)
                    seekBarMode.isEnabled = false


                }

                "PAUSE" -> {
                  stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.playall)
                    cardmode.apply {
                        visibility = View.VISIBLE
                    }

                }
            }
        }

    }
    private var names:String?=null
    private lateinit var alladView: AdView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =300
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()

        setContentView(R.layout.activity_album_reader)
        setSupportActionBar(findViewById(R.id.toolbar5))
        supportActionBar?.setDisplayShowHomeEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_24)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        initialiser()

        val at = intent.getIntExtra("at",0)
        at2 = at
        val k = intent.getStringExtra("nn")
        supportActionBar?.title = k
        names = k
    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.artist,menu)
        return true
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.artistdateadded->{
               val artistSortFragment = ArtistSortFragment(this@ArtistReaderActivity)
                artistSortFragment.show(supportFragmentManager,artistSortFragment.tag)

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
    private fun vercelCall(){
        val prefs = getSharedPreferences("artistsorts",
            Context.MODE_PRIVATE)
        val theSort = prefs.getString("artistsort","newest")
        when(theSort){
            "newest"->{
                loadSong2(at2!!,newest)
            }
            "oldest"->{
                loadSong2(at2!!,oldest)
            }
            "az"->{
                loadSong2(at2!!,az)
            }
            "za"->{
                loadSong2(at2!!,za)
            }
            "longest"->{
                loadSong2(at2!!,longest)
            }
            "shortest"->{
                loadSong2(at2!!,shortest)
            }
            "album"->{
                loadSong2(at2!!,album)
            }
            "artist"->{
                loadSong2(at2!!,artist)
            }
        }

    }
    @SuppressLint("SetTextI18n")
    private fun loadSong2(id:Int, sort:String){
        inArtist.visibility = View.VISIBLE
        GlobalScope.launch(Dispatchers.IO) {
            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.ARTIST,

                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.SIZE
            )
            inArtistRows.clear()

            val selection = "${MediaStore.Audio.Media.ARTIST}=?"
            val selectionArgs = arrayOf(names)
            cursor = contentResolver.query( MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,selection,selectionArgs,sort
            )


            cursor!!.let {
                if (it.moveToFirst()){


                    do {
                        val ss = SongsInArtist()
                        ss.idCount = it.position
                        ss.id2 = it.position+1
                        ss.title2 = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE))
                        ss.filePath2 = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA))
                        ss.duration22 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION))
                        ss.size2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE))
                        ss.album22 = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM))
                        ss.idNeeded = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                        ss.artist223 = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST))
                        inArtistRows.add(ss)

                    }while (it.moveToNext())

                }

            }

            withContext(Dispatchers.Main){
                recyclerView.adapter= SongInArtistAdapter(this@ArtistReaderActivity,
                    this@ArtistReaderActivity,inArtistRows)
                swipeRefreshLayout.isRefreshing = false
                inArtist.visibility = View.GONE
                numberinArtist.text = "${cursor!!.count} songs"
                runningChecker22()


            }
        }





    }

    fun passPosition(position:Int,path: String){


            val f = getAudioUri(path)
            if (f==null){
                Toast.makeText(this,"file is empty", Toast.LENGTH_SHORT).show()



            }else{
                cursor!!.moveToPosition(position)
                helperCursor = cursor
                helperCursor!!.let {
                    myService?.playSpecific(it,"artist")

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
                Toast.makeText(this,"file is empty", Toast.LENGTH_SHORT).show()

            }else{
                val a = AddMoreFragment(cursor!!,positionX,idxx,path,album,artist)
                a.show(supportFragmentManager,a.tag)



            }




    }

    fun outCallerMan(sortMethod:String){
        loadSong2(at2!!,sortMethod)

    }




    private fun initialiser(){
        recyclerView = findViewById(R.id.rv5)
        numberinArtist = findViewById(R.id.inartistumbers)
        swipeRefreshLayout = findViewById(R.id.inartistswipe)
        swipeRefreshLayout.setColorSchemeColors(Color.MAGENTA)
        swipeRefreshLayout.setOnRefreshListener {
           vercelCall()
            Snackbar.make(recyclerView,"Refreshed",Snackbar.LENGTH_SHORT).show()


        }
        inArtist = findViewById(R.id.inartistloadingcontent)

        totalPlayer = findViewById(R.id.playertotalt)
        progressPlayer = findViewById(R.id.playerprogresst)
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

        alladView = findViewById(R.id.alladview)
        alladView.visibility = View.GONE



        runningChecker22()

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
            val intent =Intent(this@ArtistReaderActivity,MusicService::class.java)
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

    override fun onDestroy() {
        super.onDestroy()
      stopRotate2(cdmode)

        LocalBroadcastManager.getInstance(this)
            .unregisterReceiver(mediaPlayBackReceiver)

    }

    override fun onResume() {
        super.onResume()
        vercelCall()




    }

    override fun onStop() {
        super.onStop()

        stopRotate2(cdmode)
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mediaPlayBackReceiver)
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