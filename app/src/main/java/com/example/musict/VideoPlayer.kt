@file:Suppress("DEP RECATION", "DEPRECATION", "DEPRECATION")

package com.example.musict
import android.annotation.SuppressLint

import android.app.ActivityManager
import android.app.PictureInPictureParams
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.ContentUris



import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection

import android.content.pm.ActivityInfo
import android.content.pm.PackageManager

import android.database.Cursor
import android.graphics.Color

import android.media.AudioManager


import android.net.Uri
import android.os.Build
import android.os.Bundle


import android.os.Handler
import android.os.IBinder
import android.provider.MediaStore


import android.provider.Settings



import android.transition.Fade
import android.util.Log

import android.util.Rational
import android.view.Gravity
import android.view.MotionEvent

import android.view.OrientationEventListener


import android.view.View
import android.view.ViewGroup

import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager

import android.widget.Button

import android.widget.ImageButton
import android.widget.LinearLayout

import android.widget.RelativeLayout
import android.widget.SeekBar

import android.widget.TextView
import android.widget.Toast


import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment

import androidx.localbroadcastmanager.content.LocalBroadcastManager


import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackParameters
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout


import com.google.android.exoplayer2.ui.PlayerView

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@Suppress("DEPRECATION")
class VideoPlayer : AppCompatActivity(),

    ToBePlayedFragment.VideoPlayerLauncher
{
    private lateinit var leftSwipe:LinearLayout
    private lateinit var rightSwipe:LinearLayout
    private var recentIsPlaying:Boolean = false
    private val toBePlayedRows = arrayListOf<ToBeInfo>()
    private var finished:Boolean?= null

    private lateinit var videoView: PlayerView
    private lateinit var controllerParent:ViewGroup
   private lateinit var player: ExoPlayer
   private lateinit var h1:RelativeLayout
   private var speedHolder:Float = 1f
    private var pitchHolder:Float = 1f
    private lateinit var pause:ImageButton
    private lateinit var audioManager: AudioManager
    private lateinit var currentPosition2:TextView
    private lateinit var totalDuration:TextView
    private lateinit var seekBar: SeekBar
    private lateinit var mute:ImageButton
    private var handler = Handler()
    private lateinit var videoTitle:TextView
    private lateinit var back:ImageButton
    private val speed = arrayOf("0.5x","1x","1.5x","2x","2.5x")
    private lateinit var videoSpeed:ImageButton
    private lateinit var muteOff:ImageButton
    private lateinit var videoNext:ImageButton
    private lateinit var videoPrev:ImageButton
    private var titleR:String?=null
    private var cursor: Cursor?=null
    private var fromTo:Boolean?=null
    private lateinit var fullScreenButton:ImageButton
    private  var idxS:Long?=null
    private  var dataPS:String?=null
    private  var toDuration:Long?=null
    private  var loadMode:String?=null
    private var miniUri:Uri?=null
    private  var nnR2:Int?=null
    private var repeatMode:Boolean?=null

    private val sortby = MediaStore.Video.Media.TITLE

    private val dateAdded = "${MediaStore.Video.Media.DATE_ADDED} DESC"
    private val durationR = "${MediaStore.Video.Media.DURATION} DESC"



    private var fileToPlatAfter:Uri?=null

    private var folderLoaderR:String?=null
    private  var dataPSToSave:String?=null
   private var idxSToSave:Long?=null
   private var titleRToSave:String?=null
    private var folderName:String?=null
    private var yValue:Float = 0f
    private var xValue:Float= 0f
    private lateinit var playerviewoff:LinearLayout
    private lateinit var backfromoff:Button
    private  var myService: MusicService?=null
    private var uriToSave:Uri?=null
    private var orientationEventListener:OrientationEventListener?=null
    private lateinit var videofastbackward:ImageButton
    private lateinit var videofastforward:ImageButton
    private  var orientationState:String = "potrait"
    private lateinit var videoLock:ImageButton
    private lateinit var locked:ImageButton
    private lateinit var pictureInPicture:ImageButton
    private lateinit var toBePlayeFragment:ImageButton
    private lateinit var moreOptionsForVideo:ImageButton
    private lateinit var videoSpeedRate:TextView
    private lateinit var videoPitch:ImageButton
    private lateinit var videoPitchRate:TextView
    private lateinit var videoSoundParent:LinearLayout
    private lateinit var volumeTimeNumber:TextView
    private lateinit var videoLeftController:LinearLayout
    private lateinit var videoRightContoller:LinearLayout
    private lateinit var bottomControl:LinearLayout
    private var alreadyClicked:Boolean = false
    private lateinit var topInfoParent:LinearLayout
    private lateinit var seekBarParent:RelativeLayout
    private lateinit var brightnessRate:ImageButton
    private lateinit var brightnessNumberRate:TextView
    private lateinit var videoBrightnessParent:LinearLayout
    private lateinit var videoFit:TextView
    // aspect ratio
    private lateinit var aspectRatioFrameLayout:AspectRatioFrameLayout

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()
            ///  myService?.fullfillCursor(cursor!!)


        }

        override fun onServiceDisconnected(name: ComponentName?) {
            myService = null

        }

    }
    // helperHolders
    private var uriHolded:Uri?=null
    private var idXHolder:Long?=null
    private var tpHolder:String=""
    private var tpIdHolder:Long?=null
    private var tpPathHolder:String=""
    private var signalHolder:String?=null
    private var dataPHolder:String?=null
    private var doItForMe:Boolean = false
    private var doItFoMe2:Boolean = false
    private var  titleRHolder:String?=null
    private val mediaPlayBackReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.getStringExtra("ACTION")) {
                "VSPEED"->{
                    val t = intent.getStringExtra("VSPEED")
                    if (t != null) {
                        spinnerSpeedCall(t)
                    }
                }
                "VPITCH"->{
                    val t = intent.getStringExtra("VPITCH")
                    if (t != null) {
                        videoPitchDeterminer(t)
                    }
                }

                "ss"->{
                    val t = intent.getStringExtra("ss")
                    if (t != null) {
                       videoSizeDeterminer(videoView,t)
                    }

                }

            }
        }

    }
    private val az = "${MediaStore.Video.Media.TITLE} ASC"
    private val za = "${MediaStore.Video.Media.TITLE} DESC"
    private val newest = "${MediaStore.Video.Media.DATE_ADDED} DESC"
    private val oldest = "${MediaStore.Video.Media.DATE_ADDED} ASC"
    private val longest = "${MediaStore.Video.Media.DURATION} DESC"
    private val shortest = "${MediaStore.Video.Media.DURATION} ASC"
    private val artist = MediaStore.Video.Media.ARTIST
    private val album = MediaStore.Video.Media.ALBUM

    @SuppressLint("MissingInflatedId", "ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =300
        window.enterTransition = explode
        window.exitTransition = Fade()
        val intentr = intent?.data
        uriHolded = intentr
        val idx = intent.getLongExtra("idv",-1)
        idXHolder = idx
        val dataP = intent.getStringExtra("datap")
        dataPS = dataP
        dataPHolder = dataP
        val tp = intent.getStringExtra("tp")
        if (tp != null) {
            tpHolder = tp
        }
        val tpId = intent.getLongExtra("idp",0)
        tpIdHolder = tpId
        val tpdd = intent.getLongExtra("ddp",0)
        toDuration= tpdd
        val tpPath = intent.getStringExtra("rpp")
        if (tpPath != null) {
            tpPathHolder = tpPath
        }
        val nn = intent.getIntExtra("nn",0)
        nnR2= nn
        val load = intent.getStringExtra("load")
        val ffn = intent.getStringExtra("fnn")
        folderName =ffn
        val signal = intent.getStringExtra("us")
        signalHolder = signal
        val folderLoader = intent.getStringExtra("fload")
        folderLoaderR = folderLoader
        loadMode = load
        setContentView(R.layout.activity_video_player)
        leftSwipe = findViewById(R.id.leftswipe)
        rightSwipe = findViewById(R.id.rightswipe)
        videoFit = findViewById(R.id.videofit)
        videoBrightnessParent = findViewById(R.id.videoBrightnessParent)
        brightnessRate = findViewById(R.id.brightnessrate)
        brightnessNumberRate = findViewById(R.id.brightnesstimenumber)
        videoLeftController = findViewById(R.id.videoleftParent)
        videoRightContoller = findViewById(R.id.videorightparent)
        videoSoundParent = findViewById(R.id.videoSoundParent)
        topInfoParent = findViewById(R.id.topInfoParent)
        seekBarParent = findViewById(R.id.seekBarParent)
        bottomControl = findViewById(R.id.bottomControl)
        volumeTimeNumber = findViewById(R.id.volumetimenumber)
        videoPitch = findViewById(R.id.videopitch)
        videoPitchRate = findViewById(R.id.videopitchrate)
        videoSpeedRate = findViewById(R.id.videospeedrate)
        videoSpeed = findViewById(R.id.videospeed)
        moreOptionsForVideo = findViewById(R.id.moreoptionsforvideo)
        toBePlayeFragment = findViewById(R.id.tobeplayedfragment)
        pictureInPicture = findViewById(R.id.pip)
        videoLock = findViewById(R.id.videolock)
        locked = findViewById(R.id.videounlock)
        videofastbackward = findViewById(R.id.videofastbackward)
        videofastforward = findViewById(R.id.videofastforward)
        backfromoff = findViewById(R.id.backfromoff)
        playerviewoff = findViewById(R.id.playerviewoff)
        muteOff = findViewById(R.id.mutevideooff)
        // ff = findViewById(R.id.volMover)
        videoNext = findViewById(R.id.videonext)
        videoPrev = findViewById(R.id.videoprev)

        videoView = findViewById(R.id.videoview)

        pause = findViewById(R.id.exopause)
        seekBar =  findViewById(R.id.exoseekBar)
        currentPosition2 = findViewById(R.id.exoplayerposition)
        totalDuration = findViewById(R.id.exoplayertotal)

        videoTitle = findViewById(R.id.videotitlerrr)
        back = findViewById(R.id.backvideo)
        mute = findViewById(R.id.mutevideo)
        h1 = findViewById(R.id.controllerhead)

        fullScreenButton = findViewById(R.id.videofill)
        controllerParent = videoView.findViewById(com.google.android.exoplayer2.ui.R.id.exo_controller)

        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        videoView.showController()
        player = ExoPlayer.Builder(this).build()
        makeFullScreen()
        orientationMaster22()
        when(signal){
            "us1"->{
                titleR = intent.getStringExtra("t")
                idxS = idx
                dataPS = dataP
                playerMechanismActual(intentr!!)
                loadBySpecific(loadMode!!)
                recentIsPlaying = false

            }
            "us2"->{
                videoNext.visibility = View.GONE
                videoPrev.visibility = View.GONE
                fromTo =true
                val theUri = getAudioUri(tpPath!!)
                dataPS = tpPath
                idxS = tpId
                titleR = tp
                titleRHolder = titleR
                // recovery
                repeatMode = true
                fileToPlatAfter = theUri
                idxSToSave = idxS
                titleRToSave = titleR
                recentIsPlaying = true

                if (theUri!=null){
                    playerMechanismspecific(theUri, titleR!!)

                }else{
                    finish()
                    Toast.makeText(this,"error$theUri,$tpPath",Toast.LENGTH_SHORT).show()
                }



            }

            "us3"->{
                titleR = intent.getStringExtra("t")
                idxS = idx
                dataPS = dataP
                playerMechanismFolder(intentr!!)
                loadBySpecificFolder(folderName!!,folderLoaderR!!)
                recentIsPlaying = false

            }
            else->{
                finish()
            }



        }
        GlobalScope.launch (Dispatchers.IO){
            val uri = dataPS?.let { uriToMini(it) }
            withContext(Dispatchers.Main){
                miniUri = uri
                clickMan()

            }
        }




    }
    @SuppressLint("SuspiciousIndentation")
    private fun clickMan(){
        //pitch
        videoPitch.setOnClickListener {
            val pitchFragment = VideoPitchFragment(speed)
            pitchFragment.apply {
                setStyle(DialogFragment.STYLE_NO_TITLE,R.style.TRansparentDialog)
                show(supportFragmentManager,pitchFragment.tag)

            }
        }
        videoPitchRate.setOnClickListener {
            val pitchFragment = VideoPitchFragment(speed)
            pitchFragment.apply {
                setStyle(DialogFragment.STYLE_NO_TITLE,R.style.TRansparentDialog)
                show(supportFragmentManager,pitchFragment.tag)

            }

        }
        ///speed
        videoSpeedRate.setOnClickListener {
            val videoSpeedFragment = VideoSpeedFragment(speed)
            videoSpeedFragment.apply {
                setStyle(DialogFragment.STYLE_NO_TITLE,R.style.TRansparentDialog)
                show(supportFragmentManager,videoSpeedFragment.tag)
            }

        }
        videoSpeed.setOnClickListener {

            val videoSpeedFragment = VideoSpeedFragment(speed)
            videoSpeedFragment.apply {
                setStyle(DialogFragment.STYLE_NO_TITLE,R.style.TRansparentDialog)
                show(supportFragmentManager,videoSpeedFragment.tag)
            }
        }
        moreOptionsForVideo.setOnClickListener {
            GlobalScope.launch (Dispatchers.IO){
                val file = dataPS?.let { it1 -> File(it1) }
                val ext = file?.name
                val title:String? = file?.nameWithoutExtension

                withContext(Dispatchers.Main){
                    if (title!=null&&ext!=null){

                        val moreOptions = dataPS?.let { VideoMoreOptionsPlayerFragment(it,miniUri!!,title,ext) }
                        moreOptions?.setStyle(DialogFragment.STYLE_NO_TITLE,R.style.TRansparentDialog)
                        moreOptions?.show(supportFragmentManager,moreOptions.tag)

                    }

                }
            }
        }

        toBePlayeFragment.setOnClickListener {
            if (finished == true&&loadMode!=null){
                val toBePlayed = cursor?.let { it1 ->
                    ToBePlayedFragment(toBePlayedRows,
                        it1, loadMode!!
                    )
                }
                toBePlayed?.apply {
                    setStyle(DialogFragment.STYLE_NO_TITLE,R.style.TRansparentDialog)
                    show(supportFragmentManager,toBePlayed.tag)
                }

            }

        }
        pictureInPicture.setOnClickListener {
            checkPipPermission()
        }


        videofastbackward.setOnClickListener {
            rewind2()

        }
        videofastforward.setOnClickListener {
            forward2()
        }

        videoNext.setOnClickListener {
            nextVideo2()
        }
        videoPrev.setOnClickListener {
            prevVideo2()
        }



        fullScreenButton.setOnClickListener {
          val videoSizeFragment = VideoSizeFragment()
            videoSizeFragment.apply {
                setStyle(DialogFragment.STYLE_NO_TITLE,R.style.TRansparentDialog)
                show(supportFragmentManager,videoSizeFragment.tag)
            }



        }
        videoFit.setOnClickListener {
            val videoSizeFragment = VideoSizeFragment()
            videoSizeFragment.apply {
                setStyle(DialogFragment.STYLE_NO_TITLE,R.style.TRansparentDialog)
                show(supportFragmentManager,videoSizeFragment.tag)
            }

        }
        swipeMentor()


    }
    private fun getAudioUri(filePath: String): Uri? {
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DATA

        )
        val selection = "${MediaStore.Video.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor: Cursor? = contentResolver.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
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
    private fun playerMechanismspecific(intentr:Uri,x: String){
        uriToSave = intentr
        volF()
        checkUs()
        videoView.player = player
        val mediaItem = MediaItem.fromUri(intentr)
        pause.setImageResource(R.drawable.vpause)
        videoView.keepScreenOn = true
        videoView.hideController()
        player.apply {
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
            doItFoMe2 = true
            doItForMe = false

            addListener(object :Player.Listener{
                @SuppressLint("SourceLockedOrientationActivity", "ClickableViewAccessibility")
                override fun onPlaybackStateChanged(playbackState: Int) {
                    when(playbackState){
                        Player.STATE_BUFFERING->{

                        }
                        Player.STATE_READY->{
                            doItForMe2(x)

                        }

                        Player.STATE_ENDED -> {
                            handler.removeCallbacks(updateSeekBarRunnable)
                            seekBar.progress = 0
                            currentPosition2.text = formatString(0)
                            loadAtEndOnSpecific()


                        }

                        Player.STATE_IDLE -> {

                        }
                    }
                }

            })
        }


    }
    private fun playerMechanismFolder(intentr:Uri){
        uriToSave = intentr
        volF()
        checkUs()
        videoView.player = player
        val mediaItem = MediaItem.fromUri(intentr)
        pause.setImageResource(R.drawable.vpause)
        videoView.keepScreenOn = true
        doItForMe = true
        doItFoMe2 = false
        videoView.hideController()
        player.apply {
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
            addListener(object :Player.Listener{
                @SuppressLint("SourceLockedOrientationActivity", "ClickableViewAccessibility")
                override fun onPlaybackStateChanged(playbackState: Int) {
                    when(playbackState){
                        Player.STATE_BUFFERING->{




                        }
                        Player.STATE_READY->{


                            doItForMe()

                        }

                        Player.STATE_ENDED -> {
                            handler.removeCallbacks(updateSeekBarRunnable)
                            seekBar.progress = 0
                            currentPosition2.text = formatString(0)

                            loadAtEnd(cursor!!)




                        }

                        Player.STATE_IDLE -> {

                        }
                    }
                }

            })
        }



    }
    private fun playerMechanismActual(intentr:Uri){
        uriToSave = intentr
        volF()
        checkUs()
        videoView.player = player
        val mediaItem = MediaItem.fromUri(intentr)
        pause.setImageResource(R.drawable.vpause)
        videoView.keepScreenOn = true
        videoView.hideController()

        player.apply {
            setMediaItem(mediaItem)
            prepare()
            playWhenReady = true
            doItForMe = true
            doItFoMe2 = false

            addListener(object :Player.Listener{
                @SuppressLint("SourceLockedOrientationActivity", "ClickableViewAccessibility")
                override fun onPlaybackStateChanged(playbackState: Int) {
                    when(playbackState){
                        Player.STATE_BUFFERING->{




                        }
                        Player.STATE_READY->{



                                doItForMe()

                        }

                        Player.STATE_ENDED -> {
                            handler.removeCallbacks(updateSeekBarRunnable)
                            seekBar.progress = 0
                            currentPosition2.text = formatString(0)
                            loadAtEnd(cursor!!)




                        }

                        Player.STATE_IDLE -> {

                        }
                    }
                }

            })
        }


    }
    private fun spinnerSpeedCall(level:String){
        when(level){
                    "0.5x"->{
                        speedHolder = 0.5f
                        speedUpdater( "0.5x")
                        playBackSpeed()

                    }
                    "1x"->{
                        speedHolder = 1f
                        speedUpdater("1x")
                        playBackSpeed()

                    }
                    "1.5x"->{
                        speedHolder = 1.5f
                        speedUpdater("1.5x")
                        playBackSpeed()

                    }
                    "2x"->{
                        speedHolder = 2f
                        speedUpdater("2x")
                        playBackSpeed()

                    }
                    "2.5x"->{
                        speedHolder = 2.5f
                        speedUpdater( "2.5x")
                        playBackSpeed()



                    }


        }


    }
    private fun videoPitchDeterminer(level:String){
        when(level){
            "0.5x"->{
               pitchHolder = 0.5f
                pitchUpdater("0.5x")
                playBackSpeed()
            }
            "1x"->{
                pitchHolder = 1f
                pitchUpdater("1x")
                playBackSpeed()

            }
            "1.5x"->{
                pitchHolder = 1.5f
                pitchUpdater("1.5x")
                playBackSpeed()
            }
            "2x"->{
                pitchHolder = 2f
                 pitchUpdater("2x")
                playBackSpeed()
            }
            "2.5x"->{
                pitchHolder = 2.5f
                pitchUpdater("2.5x")
                playBackSpeed()



            }


        }


    }
    private fun playBackSpeed(){
        val parameters = PlaybackParameters(speedHolder,pitchHolder)
        player.playbackParameters = parameters

    }
    private fun speedUpdater(speed:String) {
        videoSpeedRate.text = speed
        videoSpeed.visibility = View.GONE
        videoSpeedRate.visibility = View.VISIBLE
    }
    private fun pitchUpdater(pitch:String){
        videoPitchRate.text = pitch
        videoPitch.visibility = View.GONE
        videoPitchRate.visibility = View.VISIBLE
    }
    @SuppressLint("ClickableViewAccessibility")
    fun doItForMe(){
        checkPlayingstate()
        locked.setOnClickListener {
            unLocked()
        }
        videoLock.setOnClickListener {

            videoLocking()
        }


        mute.setOnClickListener {
            muteForMe()
        }

        muteOff.setOnClickListener {
            unMuteForMe()

        }

        back.setOnClickListener {
            handler.removeCallbacksAndMessages(null)
            myService?.createMovieHandler(uriToSave,player.currentPosition)
            player.release()
            finish()
        }
        pause.setOnClickListener {

            if (player.isPlaying){
                player.playWhenReady = false
                pause.setImageResource(R.drawable.vplay)
                player.playbackState

            }else{
                player.playWhenReady = true
                pause.setImageResource(R.drawable.vpause)
                player.playbackState


            }



        }

        totalDuration.text = formatString(player.duration)
        seekBar.max = player.duration.toInt()
        videoTitle.text = titleR

        videoTitle.isSelected = true
        seekBar.setOnSeekBarChangeListener(object :SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                if (fromUser){
                    player.seekTo(progress.toLong())
                }

            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {

            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {

            }

        })
        updateSeekBar()
        //  makeFullScreen()
        fullScreenAgo()
        // go to landscape

        backfromoff.setOnClickListener {
            playAudioAndVideo(videoView)
        }
//        linkon.setOnClickListener {
//            playOnAudio(videoView)
//        }

    }

    @SuppressLint("ClickableViewAccessibility")
    fun doItForMe2(x:String){
        checkPlayingstate()
        locked.setOnClickListener {
            unLocked()
        }
        videoLock.setOnClickListener {

           videoLocking()
        }

        mute.setOnClickListener {
            muteForMe()
        }

        muteOff.setOnClickListener {
            unMuteForMe()

        }

        back.setOnClickListener {
            handler.removeCallbacksAndMessages(null)
            myService?.createMovieHandler(uriToSave,player.currentPosition)
            player.release()
            finish()
        }
        pause.setOnClickListener {

            if (player.isPlaying){
                player.playWhenReady = false
                pause.setImageResource(R.drawable.vplay)
                player.playbackState

            }else{
                player.playWhenReady = true
                pause.setImageResource(R.drawable.vpause)
                player.playbackState


            }



        }


        totalDuration.text = formatString(player.duration)
        seekBar.max = player.duration.toInt()
        videoTitle.text = x

        videoTitle.isSelected = true
        seekBar.setOnSeekBarChangeListener(object :SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                if (fromUser){
                    player.seekTo(progress.toLong())
                }

            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {

            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {

            }

        })
        updateSeekBar()
        //  makeFullScreen()
        fullScreenAgo()
        // go to landscape

        if (fromTo==true){
            player.seekTo(toDuration!!)
        }


        fromTo = false

        backfromoff.setOnClickListener {
            playAudioAndVideo(videoView)
        }
//        linkon.setOnClickListener {
//            playOnAudio(videoView)
//        }

    }
    @SuppressLint("SourceLockedOrientationActivity")
    private fun fullScreenAgo(){

        makeFullScreen()
        handler.postDelayed(updateFullScreen,8000)

    }
    private val updateFullScreen = Runnable { fullScreenAgo() }
    private fun updateSeekBar(){
        refreshVolumeForMe()
        seekBar.progress = player.currentPosition.toInt()
        currentPosition2.text = formatString(player.currentPosition)
        handler.postDelayed(updateSeekBarRunnable,1000)

    }

    private fun volF(){
        val currentVolume =  audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        volumeTimeNumber.text = "$currentVolume"

    }
    private val updateSeekBarRunnable = Runnable{updateSeekBar()}
    override fun onStart() {
        super.onStart()
        player.playWhenReady = true
    }
    override fun onResume() {
        super.onResume()
        runningChecker22()

    }
    override fun onRestart() {
        super.onRestart()
        player.playWhenReady = true
        pause.setImageResource(R.drawable.vpause)
        player.playbackState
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
    override fun onDestroy() {
        super.onDestroy()
        finished = null
        orientationEventListener?.disable()
        finishAll()
        toDuration = null
        resetForMe()
        dataPSToSave = null
        titleRToSave = null
        fromTo = null
        idxS = null

    }
    private fun muteForMe(){
       mute.visibility = View.GONE
        muteOff.visibility = View.VISIBLE
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
       // get the
       val c = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

        val editor = getSharedPreferences("vol",Context.MODE_PRIVATE).edit()
        editor.putInt("vl",c)
        editor.apply()
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC,0,0)
    }
    private fun unMuteForMe(){
        muteOff.visibility = View.GONE
        mute.visibility = View.VISIBLE

        //  back to sound
        val prefs = getSharedPreferences("vol",Context.MODE_PRIVATE)
        val f  = prefs.getInt("vl",6)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC,f,0)



    }
    private fun finishAll(){
        myService?.createMovieHandler(uriToSave,player.currentPosition)
        handler.removeCallbacksAndMessages(null)
        videoView.player = null
        player.release()


    }
    private fun makeFullScreen(){
        if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.R){

            window.insetsController?.let { controller->
                controller.hide(WindowInsets.Type.statusBars()or WindowInsets.Type.navigationBars())
                controller.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }else{
            window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or

                            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    )
            window.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)

        }
    }
    override fun onStop() {
        super.onStop()
        player.playWhenReady = false



    }
    private fun saveBrightness(x:Float){
    val editor = getSharedPreferences("brs",Context.MODE_PRIVATE).edit()
    editor.putFloat("br",x)
    editor.apply()
}
    private fun getBrightness( ){
        val prefs = getSharedPreferences("brs",Context.MODE_PRIVATE)
        val got =  prefs.getFloat("br",0.5f)
        settBrightness(got)

    }


    @SuppressLint("SetTextI18n")
    private fun checkUs(){
        getBrightness()
        val current = Settings.System.getInt(contentResolver,Settings.System.SCREEN_BRIGHTNESS)/255f
        val convertedBrightness:Int = (current*100).toInt()
        brightnessNumberRate.text = "$convertedBrightness%"

    }
    private fun settBrightness(b:Float){

        saveBrightness(b)

    }

    private fun reShow(){
        videoSoundParent.visibility = View.GONE
        videoBrightnessParent.visibility = View.GONE
        topInfoParent.visibility = View.VISIBLE
        seekBarParent.visibility = View.VISIBLE
        bottomControl.visibility =  View.VISIBLE
        testLeftParent()
        videoView.showController()

    }
    private fun testLeftParent(){

        videoLeftController.visibility = View.VISIBLE

    }
    private fun loadBySpecificFolder(folderNameto:String,sort: String){
    when(sort){
        "az"->{
            getMusicFilesInFolder(folderNameto,az)
        }
        "za"->{
            getMusicFilesInFolder(folderNameto,za)
        }
        "artist"->{
            getMusicFilesInFolder(folderNameto,artist)

        }
        "album"->{
            getMusicFilesInFolder(folderNameto,album)


        }
        "newest"->{
            getMusicFilesInFolder(folderNameto,newest)

        }

        "oldest"->{

            getMusicFilesInFolder(folderNameto,oldest)
        }

        "longest"->{
            getMusicFilesInFolder(folderNameto,longest)
        }
        "shortest"->{
            getMusicFilesInFolder(folderNameto,shortest)
        }
        else->{

           getMusicFilesInFolder(folderNameto,az)
        }
    }



}
    private fun loadBySpecific(sort: String){
        when(sort){
            "Artist"->{

                loadVideos(artist)

            }
            "Album"->{

                loadVideos(album)

            }
            "Date Added"->{

                loadVideos(dateAdded)

            }
            "ABC"->{

                loadVideos(sortby)

            }
            "Default"->{
                loadVideos(MediaStore.Video.Media.TITLE)

            }
            "Duration"->{

               loadVideos(durationR)


            }

            else->{
                loadVideos(MediaStore.Video.Media.TITLE)
            }
        }



    }
    private fun getMusicFilesInFolder(folderPath:String, sort:String){
    GlobalScope.launch(Dispatchers.IO) {
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DATA,
            MediaStore.Video.Media.SIZE,
            MediaStore.Video.Media.TITLE,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.WIDTH,
            MediaStore.Video.Media.HEIGHT,
            MediaStore.Video.Media.RESOLUTION,
            MediaStore.Video.Media.DISPLAY_NAME,
            MediaStore.Video.Media.MIME_TYPE

        )
        val selection ="${MediaStore.Video.Media.DATA} LIKE ? AND ${MediaStore.Video.Media.RESOLUTION} !=0"
        val selectionArgs = arrayOf("$folderPath/%")
        val uri = if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){
            MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        }else{
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }
        cursor = contentResolver.query(
            uri,
            projection,selection,selectionArgs,sort

        )
        cursor!!.let {
            if (it.moveToFirst()){
                toBePlayedRows.clear()
                do {
                    val videoId = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                    val videoPath = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                    val videoTitle = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                    val videoSize = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE))
                    val videoDuration = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION))
                    val videoResolution = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.RESOLUTION))
                    val videoWidth = it.getInt(it.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH))
                    val videoPosition  = it.position+1
                    val videoPositionBasedOnCursor = it.position
                    val videoImagePath = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,videoId)
                    val videoHeight = it.getInt(it.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT))
                    val videoMimeType = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE))
                    val videoDisplayName = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME))

                    val toBeInfo = ToBeInfo().apply {
                        filePathForVideo = videoPath
                        idCounting = videoPosition
                        durationForVideo = videoDuration
                        resolutionForVideo = videoResolution
                        sizeForVideo = videoSize
                        imageForVideo = videoImagePath
                        positionForVideo = videoPositionBasedOnCursor
                        displayNameForVideo = videoDisplayName
                        titleForVideo = videoTitle
                        mimeTypeForVideo = videoMimeType
                        widthForVideo = videoWidth
                        heightForVideo = videoHeight


                    }
                    toBePlayedRows.add(toBeInfo)

                }while (it.moveToNext())

            }

        }

        withContext(Dispatchers.Main){
            finished = true

            cursor!!.moveToPosition(nnR2!!)

        }



    }


}
    private fun loadVideos(sort:String){

        GlobalScope.launch(Dispatchers.IO) {
            val videoColumns2 = arrayOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DATA,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.TITLE,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.WIDTH,
                MediaStore.Video.Media.HEIGHT,
                MediaStore.Video.Media.RESOLUTION,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.MIME_TYPE
            )
            val uri = if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            }else{
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            }

            cursor = contentResolver.query(
                uri,
                videoColumns2, null, null, sort)
            cursor!!.let {
                if (it.moveToFirst()){
                    toBePlayedRows.clear()
                    do {
                        val videoId = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                        val videoPath = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                        val videoTitle = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                        val videoSize = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE))
                        val videoDuration = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION))
                        val videoResolution = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.RESOLUTION))
                        val videoWidth = it.getInt(it.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH))
                        val videoPosition  = it.position+1
                        val videoPositionBasedOnCursor = it.position
                        val videoImagePath = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,videoId)
                        val videoHeight = it.getInt(it.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT))
                        val videoMimeType = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE))
                        val videoDisplayName = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME))

                        val toBeInfo = ToBeInfo().apply {
                            filePathForVideo = videoPath
                            idCounting = videoPosition
                            durationForVideo = videoDuration
                            resolutionForVideo = videoResolution
                            sizeForVideo = videoSize
                            imageForVideo = videoImagePath
                            positionForVideo = videoPositionBasedOnCursor
                            displayNameForVideo = videoDisplayName
                            titleForVideo = videoTitle
                            mimeTypeForVideo = videoMimeType
                            widthForVideo = videoWidth
                            heightForVideo = videoHeight


                        }
                        toBePlayedRows.add(toBeInfo)

                    }while (it.moveToNext())










                }





            }

            withContext(Dispatchers.Main) {
                finished = true


            }


        }





    }
    private fun nextVideo2(){
        if (recentIsPlaying){
            allToastMan("not supported in this mode")



        }else{

            resetForMe()
            if(cursor?.position != cursor?.count?.minus(1)){
                if ( cursor!!.moveToNext()){
                    nnR2 = cursor!!.position
                    cursor!!.let {

                        val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                        val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                        val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                        titleR = title
                        idxS = idt2
                        dataPS = pp

                        val bb = uriOriginal(pp)
                        if (bb!=null){
                            playerMechanismActual(bb)

                        }

                    }

                }else{
                    cursor!!.moveToFirst()
                    nnR2 = cursor!!.position
                    cursor!!.let {
                        val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                        val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                        val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                        titleR = title
                        idxS = idt2
                        dataPS = pp
                        val bb = uriOriginal(pp)
                        if (bb!=null){
                            playerMechanismActual(bb)

                        }



                    }

                }


            }else{
                cursor!!.moveToFirst()
                nnR2 = cursor!!.position
                cursor!!.let {
                    val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                    val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                    val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                    titleR = title
                    idxS = idt2
                    dataPS = pp
                    val bb = uriOriginal(pp)
                    if (bb!=null){
                        playerMechanismActual(bb)

                    }



                }


            }
        }

    }
    private fun uriOriginal(filePath: String): Uri?{

        val projection = arrayOf(
            MediaStore.Video.Media._ID
        )
        val selection = MediaStore.Video.Media.DATA+"=?"
        val selectionArgs = arrayOf(filePath)
        val cursor: Cursor? = contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection, selection, selectionArgs, null
        )
        cursor?.let {
            if (it.moveToFirst()) {
                val id = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                return ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)

            }
            cursor.close()

        }

        return null
    }
    private fun uriToMini(path:String):Uri?{
        return uriOriginal(path)

    }
     private fun prevVideo2(){
         if (recentIsPlaying){
             allToastMan("not supported in this mode")

         }else{
             resetForMe()
             if(cursor!!.count!=0){
                 if (cursor!!.moveToPrevious()){
                     nnR2 = cursor!!.position
                     cursor!!.let {

                         val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                         val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                         val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                         titleR = title
                         idxS = idt2
                         dataPS = pp

                         val bb = uriOriginal(pp)
                         if (bb!=null){
                             playerMechanismActual(bb)

                         }

                     }
                 }else{
                     cursor!!.moveToLast()
                     nnR2 = cursor!!.position
                     cursor!!.let {

                         val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                         val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                         val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                         titleR = title
                         idxS = idt2
                         dataPS = pp

                         val bb = uriOriginal(pp)
                         if (bb!=null){
                             playerMechanismActual(bb)

                         }else{
                             allToastMan("error occurred")
                         }

                     }

                 }


             }else{
                 cursor!!.moveToLast()
                 nnR2 = cursor!!.position
                 cursor!!.let {

                     val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                     val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                     val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                     titleR = title
                     idxS = idt2
                     dataPS = pp

                     val bb = uriOriginal(pp)
                     if (bb!=null){
                         playerMechanismActual(bb)

                     }else{

                         allToastMan("error occurred")
                     }

                 }

             }

         }


    }
    @SuppressLint("SuspiciousIndentation")
    fun loadAtEnd(cursor: Cursor){
        resetForMe()
        if(cursor.position!=cursor.count-1){
            if ( cursor.moveToNext()){
                nnR2 = cursor.position
                cursor.let {
                    val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                    val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                    val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                    titleR = title
                    idxS = idt2
                    dataPS = pp
                    val uri = getAudioUri(pp)
                    if (uri != null) {
                        playerMechanismActual(uri)
                    }

                }

            }  else{
                cursor.moveToFirst()
                nnR2 = cursor.position
                cursor.let {

                    val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                    val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                    val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                    titleR = title
                    idxS = idt2
                    dataPS = pp

                    val bb = uriOriginal(pp)
                    if (bb!=null){
                        playerMechanismActual(bb)

                    }

                }

            }





        }  else{
            cursor.moveToFirst()
            nnR2 = cursor.position
            cursor.let {

                val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                titleR = title
                idxS = idt2
                dataPS = pp

                val bb = uriOriginal(pp)
                if (bb!=null){
                    playerMechanismActual(bb)

                }

            }

        }






    }
    fun loadAtEndOnSpecific(){
        if (repeatMode==true){
            val bb = fileToPlatAfter
            if (bb!=null){
                playerMechanismspecific(bb,titleRToSave!!)

            }


        }

    }
    private fun resetForMe(){
        nnR2 = null
        repeatMode = null
        titleR = null
        idxS = null
        dataPS = null

    }
    private fun refreshVolumeForMe(){
        //ff.value  = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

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
    private fun orientationMaster22() {
        orientationEventListener = object : OrientationEventListener(this) {
            override fun onOrientationChanged(orientation: Int) {
                when {
                    (orientation in 60..120 || orientation in 240..300) && orientationState != "landscape" -> {
                        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        orientationState = "landscape"
                        goForLandScape() // Called only if it wasn't already landscape
                    }

                    (orientation in 0..30 || orientation in 330..360) && orientationState != "portrait" -> {
                        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        orientationState = "portrait"
                        goForPotrait() // Called only if it wasn't already portrait
                    }
                }
            }
        }

        if (orientationEventListener?.canDetectOrientation() == true) {
            orientationEventListener?.enable()
        }
    }
    private fun viewMaster(){
        leftSwipe = findViewById(R.id.leftswipe)
        rightSwipe = findViewById(R.id.rightswipe)
        bottomControl = findViewById(R.id.bottomControl)
        topInfoParent = findViewById(R.id.topInfoParent)
        seekBarParent = findViewById(R.id.seekBarParent)
        videoFit = findViewById(R.id.videofit)
        videoBrightnessParent = findViewById(R.id.videoBrightnessParent)
        brightnessRate = findViewById(R.id.brightnessrate)
        brightnessNumberRate = findViewById(R.id.brightnesstimenumber)
        videoLeftController = findViewById(R.id.videoleftParent)
        videoRightContoller = findViewById(R.id.videorightparent)
        videoSoundParent = findViewById(R.id.videoSoundParent)
        volumeTimeNumber = findViewById(R.id.volumetimenumber)
        videoPitch = findViewById(R.id.videopitch)
        videoPitchRate = findViewById(R.id.videopitchrate)
        videoSpeedRate = findViewById(R.id.videospeedrate)
        videoSpeed = findViewById(R.id.videospeed)
        moreOptionsForVideo = findViewById(R.id.moreoptionsforvideo)
        toBePlayeFragment = findViewById(R.id.tobeplayedfragment)
        pictureInPicture = findViewById(R.id.pip)
        videoLock = findViewById(R.id.videolock)
        locked = findViewById(R.id.videounlock)
        videofastbackward = findViewById(R.id.videofastbackward)
        videofastforward = findViewById(R.id.videofastforward)
        backfromoff = findViewById(R.id.backfromoff)
        playerviewoff = findViewById(R.id.playerviewoff)
        muteOff = findViewById(R.id.mutevideooff)

        videoNext = findViewById(R.id.videonext)
        videoPrev = findViewById(R.id.videoprev)

        videoView = findViewById(R.id.videoview)

        pause = findViewById(R.id.exopause)
        seekBar =  findViewById(R.id.exoseekBar)
        currentPosition2 = findViewById(R.id.exoplayerposition)
        totalDuration = findViewById(R.id.exoplayertotal)

        videoTitle = findViewById(R.id.videotitlerrr)
        back = findViewById(R.id.backvideo)
        mute = findViewById(R.id.mutevideo)
        h1 = findViewById(R.id.controllerhead)
        fullScreenButton = findViewById(R.id.videofill)
        videoView.apply {
            controllerShowTimeoutMs = 4000
            showController()
        }

        makeFullScreen()
        clickMan()
        if (doItForMe){
            doItForMe()
        }else if(doItFoMe2){
            titleRHolder?.let { doItForMe2(it) }
        }
        if (recentIsPlaying){
            videoNext.visibility= View.GONE
            videoPrev.visibility = View.GONE
        }
        checkPlayingstate()
    }
    private fun checkPlayingstate(){
        if (player.isPlaying){
            pause.setImageResource(R.drawable.vpause)


        }else{
            pause.setImageResource(R.drawable.vplay)



        }

    }
    private fun goForLandScape(){
        controllerParent.removeAllViews()
        val landScapeLayout = layoutInflater.inflate(R.layout.videolandscape,controllerParent,
            false)
        controllerParent = videoView.findViewById(com.google.android.exoplayer2.ui.R.id.exo_controller)
        controllerParent.addView(landScapeLayout)

        viewMaster()
    }
    private fun goForPotrait(){
        controllerParent.removeAllViews()
        val landScapeLayout = layoutInflater.inflate(R.layout.originalcontrollers,
            controllerParent,false)
        controllerParent = videoView.findViewById(com.google.android.exoplayer2.ui.R.id.exo_controller)
        controllerParent.addView(landScapeLayout)
        viewMaster()



    }
    private fun videoLocking(){

        when(orientationState){
            "landscape"->{

                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                orientationEventListener?.disable()
                orientationEventListener= null
                videoLock.visibility = View.GONE
                locked.visibility = View.VISIBLE
                allToastMan("landscape mode")




            }
            "potrait"->{
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                orientationEventListener?.disable()
                orientationEventListener= null
                videoLock.visibility = View.GONE
                locked.visibility = View.VISIBLE
                allToastMan("potrait mode")

            }
            else->{
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                orientationEventListener?.disable()
                orientationEventListener= null
                videoLock.visibility = View.GONE
                locked.visibility = View.VISIBLE
                allToastMan("potrait mode")

            }

        }
    }
    private fun unLocked(){
        videoLock.visibility = View.VISIBLE
        locked.visibility = View.GONE
        orientationMaster22()
        allToastMan("unlocked")
    }
    private fun allToastMan(message:String){
        Toast.makeText(this,message,Toast.LENGTH_SHORT).apply {
            setGravity(Gravity.CENTER,0,0)
            show()
        }
    }
    private fun playOnAudio(playerView: PlayerView){
        playerView.videoSurfaceView?.visibility = View.GONE
        playerView.setBackgroundColor(Color.BLACK)
        playerviewoff.visibility = View.VISIBLE
        h1.visibility = View.GONE
        h1.isEnabled = false
        playerView.controllerShowTimeoutMs = 0



    }
    private fun playAudioAndVideo(playerView: PlayerView){
        playerView.videoSurfaceView?.visibility = View.VISIBLE
        playerView.setBackgroundColor(Color.TRANSPARENT)
       playerviewoff.visibility = View.GONE
        h1.visibility = View.VISIBLE
        h1.isEnabled = true
        playerView.controllerShowTimeoutMs = 4000
    }
    private fun rewind2() {
        val rewindDigit = 10000L
        val current = player.currentPosition

        if (current-rewindDigit>0){
            player.seekTo(current-rewindDigit)
        }else{
            player.seekTo(0)
        }
    }
    private fun forward2() {
        val rewindDigit = 10000L
        val current = player.currentPosition
        val duration = player.duration
        if (current+rewindDigit<duration){

            player.seekTo(current+rewindDigit)
        }else{
            player.seekTo(duration)
        }

    }
    private fun checkPipPermission(){
        val permission = ContextCompat.checkSelfPermission(this,android.Manifest.permission.SYSTEM_ALERT_WINDOW)

        if (permission!=PackageManager.PERMISSION_GRANTED){

            ActivityCompat.requestPermissions(this, arrayOf(android.Manifest.permission.SYSTEM_ALERT_WINDOW),99)
        }else{
            goToPip2()
        }
    }
    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty()&&requestCode==99){
          goToPip2()

        }else{
            allToastMan("permission is needed for this action try again")

        }
    }

    private fun goToPip2(){

            videoView.hideController()
            if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.O){
                val aspectRatio = Rational(16,9)
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(aspectRatio)
                    .build()
                enterPictureInPictureMode(params)


            }else{
                allToastMan("feature not supported by your device")
            }

    }

    private fun videoSizeDeterminer(playerView: PlayerView,aspect:String){
        aspectRatioFrameLayout = playerView.findViewById(com.google.android.exoplayer2.ui.R.id.exo_content_frame)
        when(aspect){
            "original"->{
                aspectRatioFrameLayout.setAspectRatio(16f/9f)
                playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                videoSizerShowMan(aspect)

            }
            "crop"->{
                playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                videoSizerShowMan(aspect)

            }
            "stretch"->{
                playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL
                videoSizerShowMan(aspect)

            }
            "18:9"->{
                aspectRatioFrameLayout.setAspectRatio(18f/9f)
                playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                videoSizerShowMan(aspect)


            }
            "16:9"->{
                aspectRatioFrameLayout.setAspectRatio(16f/9f)
                playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                videoSizerShowMan(aspect)

            }
            "4:3"->{
                aspectRatioFrameLayout.setAspectRatio(4f/3f)
                playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                videoSizerShowMan(aspect)

            }
            "1:1"->{
                aspectRatioFrameLayout.setAspectRatio(1f/1f)
                playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                videoSizerShowMan(aspect)

            }
            "9:16"->{
                aspectRatioFrameLayout.setAspectRatio(9f/16f)
                playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                videoSizerShowMan(aspect)

            }
            "9:18"->{
                aspectRatioFrameLayout.setAspectRatio(9f/18f)
                playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                videoSizerShowMan(aspect)

            }
        }
    }

    private fun videoSizerShowMan(aspect: String){
        when(aspect){
            "original"->{
                videoFit.text = "16:9"
                fullScreenButton.visibility = View.GONE
                videoFit.visibility = View.VISIBLE

            }
            else->{
                videoFit.text = aspect
                fullScreenButton.visibility = View.GONE
                videoFit.visibility = View.VISIBLE

            }
        }



    }

    override fun startPlayingAnotherVideo(position: Int) {
     playVideoAtPosition(position)
    }

    private fun playVideoAtPosition(position: Int){
        resetForMe()
        if (cursor!!.moveToPosition(position)){
                nnR2 = cursor!!.position
                cursor!!.let {
                    val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                    val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                    val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                    titleR = title
                    idxS = idt2
                    dataPS = pp

                    val bb = uriOriginal(pp)
                    if (bb!=null){
                        playerMechanismActual(bb)

                    }

                }


        }

    }
    /// touch audio
    private fun adjustVolume(distance: Float) {

        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

        // Define volume step based on swipe distance
        val step = when {
            distance < 50 -> 1
            distance in 50.0..150.0 -> 2
            else -> 3
        }
        if (currentVolume<maxVolume){
            increaseVolume(step
            )

        } }
    private fun adjustReduceVolume(distance: Float) {
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

        val step = when {
            distance < 50 -> 1
            distance in 50.0..150.0 -> 2
            else -> 3
        }

        if (currentVolume>0){
            decreaseVolume(step)

        } }


    private fun adjustBrightnessIncrease(distance: Float) {
        val step = when {
            distance < 50 -> 1
            distance in 50.0..150.0 -> 2
            else -> 3
        }
        when(step){
            1->{
                increaseBrightness(0.1f)
            }
            2->{
                increaseBrightness(0.2f)
            }
            else->{
                increaseBrightness(3f)
            }
        }
    }
    private fun adjustBrightnessDeIncrease(distance: Float) {
        val step = when {
            distance < 50 -> 1
            distance in 50.0..150.0 -> 2
            else -> 3
        }
        when(step){
            1->{
                decreaseBrightness(0.1f)
            }
            2->{
                decreaseBrightness(0.2f)
            }
            else->{
                decreaseBrightness(3f)
            }
        }
    }



    private fun swipeLeft(){

        bottomControl.visibility =  View.GONE
        topInfoParent.visibility = View.GONE
        seekBarParent.visibility = View.GONE
        videoSoundParent.visibility = View.GONE
        videoBrightnessParent.visibility = View.VISIBLE
        videoRightContoller.visibility = View.GONE
        videoLeftController.visibility = View.GONE
        videoView.showController()

    }
    private fun swipeRight(){
        bottomControl.visibility =  View.GONE
        topInfoParent.visibility = View.GONE
        seekBarParent.visibility = View.GONE
        videoBrightnessParent.visibility = View.GONE
        videoSoundParent.visibility = View.VISIBLE
        videoRightContoller.visibility = View.GONE
        videoLeftController.visibility = View.GONE
        videoView.showController()

    }


    private fun increaseVolume(toBeAdded:Int){
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val finalVolume  = currentVolume + toBeAdded
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, finalVolume,0)
            volF()


    }
    private fun decreaseVolume(toBeAdded: Int){
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val finalVolume  = currentVolume - toBeAdded

        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, finalVolume,0)
        volF()
    }
    @SuppressLint("SetTextI18n")
    private fun decreaseBrightness(value:Float){
        val layoutParams = window.attributes
        var current = layoutParams.screenBrightness
        if (current<0){
            current = 0.1f
        }
        val newBrightness = (current-value).coerceIn(0.1f,1.0f)
        layoutParams.screenBrightness = newBrightness
        window.attributes = layoutParams
        val convertedBrightness = layoutParams.screenBrightness
        val toBeShown = (convertedBrightness*100).toInt()
        brightnessNumberRate.text = "$toBeShown%"
        settBrightness(convertedBrightness)
    }
    @SuppressLint("SetTextI18n")
    private fun increaseBrightness(value:Float){
        val layoutParams = window.attributes
        var current = layoutParams.screenBrightness
        if (current < 1.0f){
            current = 0.1f
        }
        val newBrightness = (current+value).coerceIn(0.1f,1.0f)
        layoutParams.screenBrightness = newBrightness
        window.attributes = layoutParams
        val convertedBrightness = layoutParams.screenBrightness
        val toBeShown = (convertedBrightness*100).toInt()
        brightnessNumberRate.text = "$toBeShown%"
        settBrightness(convertedBrightness)



    }
    @SuppressLint("ClickableViewAccessibility")
    private fun swipeMentor(){
        rightSwipe.setOnTouchListener { _, event ->
            when(event.action){
                MotionEvent.ACTION_DOWN->{
                    xValue = event.y

                }
                MotionEvent.ACTION_MOVE->{
                   swipeRight()
                    val currentY = event.y
                    if (currentY>xValue){
                        adjustReduceVolume(currentY)


                    }else if (currentY<xValue){
                        adjustVolume(currentY)


                    }
                }


                MotionEvent.ACTION_UP->{
                    xValue = 0f
                    reShow()

                }
            }


            true
        }

        leftSwipe.setOnTouchListener { _, event ->
            when(event.action){
                MotionEvent.ACTION_DOWN->{
                    yValue = event.y
                    swipeLeft()

                }
                MotionEvent.ACTION_MOVE->{

                    val currentY = event.y
                    if (currentY>yValue){
                        adjustBrightnessDeIncrease(currentY)


                    }else if (currentY<yValue){
                        adjustBrightnessIncrease(currentY)


                    }




                }
                MotionEvent.ACTION_UP->{
                    yValue = 0f
                    reShow()

                }
            }


            true
        }

    }





}

