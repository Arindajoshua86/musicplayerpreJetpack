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
import android.database.MatrixCursor
import android.net.ConnectivityManager
import android.net.Uri

import android.os.Bundle

import android.os.IBinder
import android.provider.MediaStore

import android.transition.Fade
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
import com.google.android.gms.ads.MobileAds
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Suppress("DEPRECATION")
class PlayListReader : AppCompatActivity() {
    private lateinit var totalPlayer:TextView
    private lateinit var progressPlayer:TextView
    var id2:Int?=null

    private lateinit var recyclerView:RecyclerView

    private var playListCursor:MatrixCursor?=null
    private var helperCursor:MatrixCursor?=null

    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var floatingActionButton: LinearLayout
    private lateinit var titlem: TextView
    private lateinit var seekBarMode: ActualMiniSeekBar
    private lateinit var prevModee: ImageButton
    private lateinit var nextModee: ImageButton
    private lateinit var pausePlayModee: ImageButton
    private lateinit var cardmode: CardView
    private lateinit var cdmode: ImageView
    var run:Boolean?=false
    var id:Long?=null
    private lateinit var rvLoader:LinearLayout
    private var namezz:String?=null
    private  var myService: MusicService?=null
    private lateinit var playListReader:LinearLayout
    private lateinit var numberInPlaylist:TextView
    private var rotateBehaviour: Boolean?=null
    private var rotateAnimator: ObjectAnimator?=null
    private var rotatingMode:Boolean = false
    private val mediaPlayBackReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.getStringExtra("ACTION")) {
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
                        run = true
                    }

                }

                "PLAYING" -> {
                    cardmode.apply {
                        visibility = View.VISIBLE
                        run = true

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



                "TOTAL" -> {
                    val maxDuration = intent.getLongExtra("TOTAL", 0)
                    seekBarMode.max = maxDuration.toInt()
                    totalPlayer.text = formatString(maxDuration)
                }
                "WW"->{
                    seekBarMode.visibility = View.VISIBLE




                }
                "HIDE"->{
                    seekBarMode.visibility = View.GONE



                }

                "PLAY" -> {
                    rotateBehaviour= true

                    cardmode.apply {
                        visibility = View.VISIBLE
                        run = true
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
                "POMBE"->{
                    myService?.showResultsForSongs(
                        recyclerView,
                        this@PlayListReader,this@PlayListReader
                        ,numberInPlaylist,
                        swipeRefreshLayout,
                        rvLoader,
                        playListReader,
                        floatingActionButton,
                        namezz!!

                    )
                }
                "WAKEN"->{
                    cardmode.apply {
                        visibility = View.VISIBLE
                    }

                }
                "PP2"->{
                    val path = intent.getStringExtra("PP2")
                    if (path!=null){
                        moveToMore(path)
                    }

                }

            }
        }

    }
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()
            ///  myService?.fullfillCursor(cursor!!)


        }

        override fun onServiceDisconnected(name: ComponentName?) {
            myService = null

        }

    }
    private lateinit var alladView: AdView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =300
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()

        setContentView(R.layout.activity_play_list_reader)
        setSupportActionBar(findViewById(R.id.toolbar))

        namezz = intent.getStringExtra("name")
        supportActionBar?.title = namezz
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_24)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        window.exitTransition= Fade()
        window.enterTransition = Fade()
        id =  intent.getLongExtra("x",-1)
        alladView = findViewById(R.id.alladview)
        alladView.visibility = View.GONE
        rvLoader = findViewById(R.id.mainrecyler)
        playListReader = findViewById(R.id.inplaylistloadingcontent)
        numberInPlaylist = findViewById(R.id.playlistreadernumber)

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
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)

        }

        cardmode.visibility = View.GONE
        cdmode = findViewById(R.id.cdddmode)
        titlem = findViewById(R.id.titlem)


        pausePlayModee.setOnClickListener {
            myService?.pausePlayMusic()
        }
        recyclerView = findViewById(R.id.playlistsreader)
        floatingActionButton = findViewById(R.id.fabtry)
        swipeRefreshLayout = findViewById(R.id.refresher)
        swipeRefreshLayout.setColorSchemeColors(resources.getColor(R.color.blue))
        swipeRefreshLayout.setOnRefreshListener {
            myService?.showResultsForSongs(
                recyclerView,
                this@PlayListReader,this@PlayListReader
                ,numberInPlaylist,
                swipeRefreshLayout,
                rvLoader,
                playListReader,
                floatingActionButton,
                namezz!!
            )

        }

        if (namezz=="Recently played"){
            floatingActionButton.isEnabled = false
            floatingActionButton.visibility = View.GONE

        }
        floatingActionButton.setOnClickListener {
            val intent = Intent(this,AddToPlayListActivity::class.java)
            intent.putExtra("ido",namezz)
            startActivity(intent)
        }
        showAdsReceiver()
        GlobalScope.launch (Dispatchers.IO){

            withContext(Dispatchers.Main){
                runningChecker22()


            }
        }

    }



    private fun getAllSongs2(name:String){
        myService?.fetchSongs(name)

    }

    private fun simpleRunningChecker22(){

        myService?.hmm()
            if (namezz!=null){

                getAllSongs2(namezz!!)

            }








    }


    private fun runningChecker22(){
        GlobalScope.launch (Dispatchers.IO){
            if (runningService(MusicService::class.java)){
                val intent = Intent(this@PlayListReader,MusicService::class.java)
                bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(this@PlayListReader).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )




            }else{
                serviceStart()
            }

            withContext(Dispatchers.Main){

                simpleRunningChecker22()

            }
        }


    }
    private fun serviceStart(){
        GlobalScope.launch(Dispatchers.IO) {
            val intent =Intent(this@PlayListReader,MusicService::class.java)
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
    fun moveToMore(path:String){
        if (namezz=="Recently played"){
            Snackbar.make(recyclerView,"action restricted in Recent playlist",Snackbar.LENGTH_SHORT).show()

        }else{

            if (getAudioUri(path)==null){
                    Toast.makeText(this,"file is empty", Toast.LENGTH_SHORT).show()
                }else{
                    if (namezz!=null){
                        val a = AddMoreFragment2(path,namezz!!)
                        a.show(supportFragmentManager,a.tag)

                    }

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
        val cursor:Cursor? = contentResolver.query(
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
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.forplaylist,menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){

            android.R.id.home->{
                id= null
                run = false
                namezz = null
               stopRotate2(cdmode)
                LocalBroadcastManager.getInstance(this)
                    .unregisterReceiver(mediaPlayBackReceiver)
                finish()



            }
        }
        return true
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

    override fun onStop() {
        super.onStop()

        stopRotate2(cdmode)


    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mediaPlayBackReceiver)
    }


    private fun showAdsReceiver(){
        checkWhenAdsShow()

    }

    private fun checkWhenAdsShow(){
       if (myService?.isConnected==true){
           playAds()
       }else{
           hideAds()
       }

    }

    override fun onResume() {
        super.onResume()
       simpleRunningChecker22()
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


    fun positionGo(pos:Int,path: String){

        GlobalScope.launch (Dispatchers.IO){

            withContext(Dispatchers.Main){

                val f = getAudioUri(path)

                if (f==null){
                    Toast.makeText(this@PlayListReader,"file is empty",Toast.LENGTH_SHORT).show()


                }else{
                    if (namezz=="Recently played"){
                        playListCursor = myService?.bringTheActaulRecentPlaylist()
                        helperCursor = playListCursor
                        helperCursor?.moveToPosition(pos)
                        helperCursor!!.let {
                            myService?.playlistMusicPlayer(it)


                        }


                    }else{
                        playListCursor = myService?.bringRecentsCursors()
                        helperCursor = playListCursor
                        helperCursor?.moveToPosition(pos)
                        helperCursor!!.let {
                            myService?.playlistMusicPlayer(it)


                        }
                    }


                }




            }
        }








    }








}