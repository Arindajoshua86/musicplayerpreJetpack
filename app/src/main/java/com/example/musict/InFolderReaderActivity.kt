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
import android.net.Uri
import android.os.Build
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
import java.io.File


@Suppress("DEPRECATION", "DEPRECATION")
class InFolderReaderActivity : AppCompatActivity() {
    private lateinit var totalPlayer:TextView
    private lateinit var progressPlayer:TextView
    private  var myService: MusicService?=null
    private lateinit var seekBarMode: ActualMiniSeekBar
    private lateinit var prevModee: ImageButton
    private lateinit var nextModee: ImageButton
    private lateinit var pausePlayModee: ImageButton
    private lateinit var cardmode: CardView
    private lateinit var cdmode: ImageView
    private lateinit var titlem: TextView
    private lateinit var recyclerView: RecyclerView
    private var cursor: Cursor?=null
    var id:Int?=null
    private lateinit var helperCursor: Cursor
    private lateinit var master:LinearLayout
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var inFolderNumbers:TextView
    private val sort = MediaStore.Audio.Media.TITLE
    private var rotateBehaviour: Boolean?=null
    private var rotateAnimator: ObjectAnimator?=null
    private var rotatingMode:Boolean = false
    private val az = MediaStore.Audio.Media.TITLE
    private  val za = "${MediaStore.Audio.Media.TITLE} DESC"
    private val newest = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
    private val longest = "${MediaStore.Audio.Media.DURATION} DESC"
    private val oldest = "${MediaStore.Audio.Media.DATE_ADDED} ASC"
    private val shortest = "${MediaStore.Audio.Media.DURATION} ASC"
    private val album = MediaStore.Audio.Media.ALBUM
    private val artist = MediaStore.Audio.Media.ARTIST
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
                "MASTAA"->{
                    nextModee.alpha = 0.0f
                    prevModee.alpha = 0.0f

                }
                "DMASTAA"->{
                    nextModee.alpha = 1.0f
                    prevModee.alpha = 1.0f


                }
                "DMASTAA"->{
                    nextModee.alpha = 1.0f
                    prevModee.alpha = 1.0f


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
                "ENDD"->{
                   stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.playall)

                }
                "Retry"->{
                    masterFolderCaller()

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


    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()
            ///  myService?.fullfillCursor(cursor!!)


        }

        override fun onServiceDisconnected(name: ComponentName?) {
            myService = null

        }

    }
    private val inFolderInfo = arrayListOf<InFolderInfo>()
    private var titleR:String?=null

    private lateinit var alladView: AdView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration = 300
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()
        setContentView(R.layout.activity_in_folder_reader)

        val title = intent.getStringExtra("path")
        titleR = title
        val folderName:String = title!!
        val actual=   folderName.substring(folderName.lastIndexOf("/")+1)
        setSupportActionBar(findViewById(R.id.toolbarfolderreader))
        supportActionBar?.title = actual
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_24)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        master = findViewById(R.id.inmusicfolderreaderloadingcontent)
        inFolderNumbers = findViewById(R.id.infoldernumbers)

        swipeRefreshLayout = findViewById(R.id.infolderswiper)
        swipeRefreshLayout.setColorSchemeColors(Color.MAGENTA)
        swipeRefreshLayout.setOnRefreshListener {
           masterFolderCaller()
            Snackbar.make(recyclerView,"Refreshed",Snackbar.LENGTH_SHORT).show()

        }

        totalPlayer = findViewById(R.id.playertotalt)
        progressPlayer = findViewById(R.id.playerprogresst)

        prevModee = findViewById(R.id.prevmode)
        recyclerView = findViewById(R.id.folderrecycler)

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
            intent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)

        }

        cardmode.visibility = View.GONE
        cdmode = findViewById(R.id.cdddmode)
        titlem = findViewById(R.id.titlem)


        pausePlayModee.setOnClickListener {
            myService?.pausePlayMusic()
        }

        master.visibility = View.VISIBLE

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
            val intent =Intent(this@InFolderReaderActivity,MusicService::class.java)
            startService(intent)
            bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)

            withContext(Dispatchers.Main){
                runningChecker22()
            }


        }

    }



    override fun onDestroy() {
        super.onDestroy()
        stopRotate2(cdmode)

        LocalBroadcastManager.getInstance(this)
            .unregisterReceiver(mediaPlayBackReceiver)





    }

    override fun onResume() {
        super.onResume()
        masterFolderCaller()


    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.musicfolder,menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.musicsortings->{
               val musicFolderSortFragment = MusicFolderSortFragment(this@InFolderReaderActivity)
                musicFolderSortFragment.show(supportFragmentManager,musicFolderSortFragment.tag)


            }
            android.R.id.home->{

               stopRotate2(cdmode)
                LocalBroadcastManager.getInstance(this).unregisterReceiver(mediaPlayBackReceiver)
                finish()
            }        }
        return true
    }




    fun positionr(pos:Int,path: String) {

        if (Build.VERSION.SDK_INT>= Build.VERSION_CODES.Q){
            val f = getAudioUri(path)
            if (f==null){
                Toast.makeText(this,"file is empty", Toast.LENGTH_SHORT).show()



            }else{
                id = pos

                cursor!!.moveToPosition(id!!)
                helperCursor = cursor!!
                myService?.playSpecific(helperCursor,"folder")


            }

        }else{
            val f = File(path)
            if (f.exists()){
                id = pos

                cursor!!.moveToPosition(id!!)
                helperCursor = cursor!!
                myService?.playSpecific(helperCursor,"folder")



            }else{
                Toast.makeText(this,"file is empty", Toast.LENGTH_SHORT).show()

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


    fun moveToMore(positionX:Int,idxx:Long,path:String,album:String,artist:String){
        if (Build.VERSION.SDK_INT>= Build.VERSION_CODES.Q){
            val f = getAudioUri(path)
            if (f==null){
                Toast.makeText(this,"file is empty", Toast.LENGTH_SHORT).show()



            }else{
                val a = AddMoreFragment(cursor!!,positionX,idxx,path,album,artist)
                a.show(supportFragmentManager,a.tag)


            }

        }else{
            val f = File(path)
            if (f.exists()){
                val a = AddMoreFragment(cursor!!,positionX,idxx,path,album,artist)
                a.show(supportFragmentManager,a.tag)



            }else{
                Toast.makeText(this,"file is empty", Toast.LENGTH_SHORT).show()

            }
        }



    }

    override fun onStop() {
        super.onStop()

       stopRotate2(cdmode)
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mediaPlayBackReceiver)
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
    private fun masterFolderCaller(){
        val prefs = getSharedPreferences("foldersorts",Context.MODE_PRIVATE)
        val sorting = prefs.getString("foldersort","newest")
        if (sorting != null) {
           folderVercelCaller(sorting)
        }
    }
    fun folderVercelCaller(sort: String){
        when(sort){
            "newest"->{
                getMusicFilesInFolder2(titleR!!,newest)

            }
            "oldest"->{
                getMusicFilesInFolder2(titleR!!,oldest)

            }
            "az"->{
                getMusicFilesInFolder2(titleR!!,az)
            }
            "za"->{
                getMusicFilesInFolder2(titleR!!,za)
            }
            "longest"->{
                getMusicFilesInFolder2(titleR!!,longest)
            }
            "shortest"->{
                getMusicFilesInFolder2(titleR!!,shortest)
            }
            "album"->{
                getMusicFilesInFolder2(titleR!!,album)
            }
            "artist"->{
                getMusicFilesInFolder2(titleR!!,artist)

            }
        }


    }
    @SuppressLint("SetTextI18n")
    private fun getMusicFilesInFolder2(folderPath:String, sort:String){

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
            inFolderInfo.clear()
            val selection ="${MediaStore.Audio.Media.DATA} LIKE ? AND ${MediaStore.Audio.Media.IS_MUSIC} !=0"
            val selectionArgs = arrayOf("$folderPath/%")
            cursor = contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,selection,selectionArgs,sort

            )

            cursor!!.let {
                if (it.moveToFirst()) {

                    do {
                        val newAudio = InFolderInfo()
                        newAudio.filePath =
                            it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA))
                        newAudio.title =
                            it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE))
                        newAudio.id = it.position
                        newAudio.id22 = it.position+1
                        newAudio.duration =
                            it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION))
                        newAudio.artist =
                            it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST))
                        newAudio.album =
                            it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM))
                        newAudio.size =
                            it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE))
                        newAudio.ooo = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                        inFolderInfo.add(newAudio)
                    }  while (it.moveToNext())


                }
            }


            withContext(Dispatchers.Main){

                val adapter = InFolderAdapter(this@InFolderReaderActivity,inFolderInfo,this@InFolderReaderActivity)
                recyclerView.adapter = adapter
                swipeRefreshLayout.isRefreshing = false
                master.visibility  = View.GONE
                inFolderNumbers.text = "${cursor!!.count} songs"
              runningChecker22()


            }
        }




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