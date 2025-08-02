@file:Suppress("DEPRECATION")

package com.example.musict


import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.app.Notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo

import android.database.Cursor
import android.database.MatrixCursor
import android.graphics.Bitmap

import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable

import android.media.AudioManager
import android.media.MediaRecorder
import android.media.MediaScannerConnection
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Visualizer
import android.net.ConnectivityManager
import android.support.v4.media.session.MediaSessionCompat
import android.net.Uri
import android.os.Binder
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.IBinder

import android.provider.MediaStore
import android.text.TextUtils



import android.view.KeyEvent
import android.view.View

import android.view.animation.LinearInterpolator

import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RemoteViews


import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast


import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore


import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.media.app.NotificationCompat.MediaStyle
import androidx.media.session.MediaButtonReceiver
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.bumptech.glide.request.transition.Transition

import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackParameters
import com.google.android.exoplayer2.Player
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds


import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope

import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

import org.apache.commons.io.IOUtils
import java.io.File

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService

import java.util.concurrent.TimeUnit
import kotlin.math.log10
import kotlin.math.pow
import kotlin.random.Random


@Suppress("DEPRECATION")
class MusicService : Service(),LifecycleOwner {
    private var isRemoteViewTrue:Boolean = false
    private  var schedulers = Executors.newSingleThreadScheduledExecutor()
    private val executor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor()
    private var masterNotification:Boolean = false
    private lateinit var remoteViews:RemoteViews
    private lateinit var remoteViewMini:RemoteViews
    private var existingNotification: Notification? = null
    var isConnected:Boolean = false
    var shuffle:Boolean = false
    private lateinit var visualizer: Visualizer
    private lateinit var mediaSession: MediaSessionCompat
    private var bassBoost: BassBoost? = null
    private var equalizer: Equalizer? = null
    private var handler = Handler()
    private var recordingHandler = Handler()
    private lateinit var callReceiver: CallReceiver
    private var cursor: Cursor? = null
    private var recentCursor: MatrixCursor? = null
    private var recentPlaying:Boolean = false
    private var title: String? = null
    private var artist: Long? = null
    private var realArtist:String = "Testiung"
    var ismPlaying: Boolean? = null
    private var visualizerOn: Boolean = false
     var mustRepeat: Boolean? = null
    private var oncechecker: Boolean=false
    private var equalizerOn: Boolean = false
    var shower: Boolean = false
    private var repeatStation: Int? = null
   private var songID: Long? = null
    var recentComerMentor:Boolean = false
    private var ready: Boolean? = null
    private var bb: Boolean? = null
    private var startTime:Long = 0L
    private var masterPlayer: Boolean? = null
    private var masterCheen: Boolean = false
    private var executorMaster: Boolean = false
    private var recentPlayer:Boolean = false
    private var shouldChange: Boolean? = null
    private lateinit var audioManager: AudioManager
    private lateinit var notificationReceiver: NotificationReceiver
    private lateinit var connectionsReceiver: ConnectionsReceiver
    private lateinit var manager: NotificationManager
    private lateinit var recordManager: NotificationManager
    private var mediaPlayer: ExoPlayer? = null
    private var fmPlayer: ExoPlayer? = null
    private var radioPlay = false
    private var radioName: String? = null
    private var radioCountyName: String? = null
    private var radioUrl: String? = null
    private var mainPlayer: Boolean = false
    private var musicSpeed:Float = 1f
    private var musicPitch:Float = 1f
    private var rotatingMode:Boolean = false
    private var postionMover:Boolean = false
    private var pathToBeSaved: String? = null
    private var radioName22:String =""
    private var radioCountry22:String = ""
    private var recordingTitle:String = ""
    private lateinit var mediaRecorder: MediaRecorder
    private var rotateMaster: Boolean = false
    private var i: Boolean = false
   var isRecording:Boolean = false
    private  var recordingFiles:File?=null
    private var rotateAnimator:ObjectAnimator?=null
     var uriPlaying:Boolean=false
    private var urlPlay:Uri?=null
    private var urlPlay2:Uri?=null
    private var titleUri:String?=null
    private var artistUri:String?=null
    private lateinit var allViewHolder: AllViewHolder
    private var viewModeStore = ViewModelStore()
    private val lifecycleRegistry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle = lifecycleRegistry
    private var playListRows2 = arrayListOf<PlayListInfo>()
    private val inPlaylistRows = arrayListOf<InPlayList>()
    private val inMovieRows = arrayListOf<InMovieList>()
    private val recentRows = arrayListOf<RecenttRows>()
    private lateinit var cursorRecent:MatrixCursor
    private lateinit var cursorRecentForPlaylist:MatrixCursor
    private lateinit var movieCursor:MatrixCursor
    private var outPutFile:File?=null
    private lateinit var intent:Intent
    private   var flags:Int = 0
    private lateinit var pendingIntent:PendingIntent
    private var  broadCastFlags:Int = 0
    private lateinit var pauseIntent:PendingIntent
    private lateinit var nextIntent:PendingIntent
    private  lateinit var backIntent :PendingIntent
    private lateinit var rewind :PendingIntent
  private lateinit var forward :PendingIntent
  private lateinit var shufflimgOn:PendingIntent
  private lateinit var realRepaet:PendingIntent
  private  var buttonPause :Int = 0
    private var buttonPlay:Int = 0
    private var buttonRepeat:Int = 0
    private var buttonNoRepeating:Int = 0
    private var buttonShuffle:Int = 0
    private var buttonShuffleNo:Int = 0
    private var artistHolder:String?= null
    private var mimeTypeHolder:String?=null
    private lateinit var reduceSpeedPending:PendingIntent
    private lateinit var increaseSpeedPending:PendingIntent
    private lateinit var reducePitchPending:PendingIntent
    private lateinit var increasePitchPending:PendingIntent
    inner class MyBinder(private val servc: MusicService) : Binder() {
        fun getService(): MusicService {


            return servc
        }
    }
    private var binder: IBinder = MyBinder(this)
    override fun onBind(intent: Intent): IBinder {
        return binder

    }

    override fun onCreate() {
        super.onCreate()
        buttonPlay = R.drawable.notiplay
        buttonPause = R.drawable.notipause
        buttonRepeat = R.drawable.notirepeating
        buttonNoRepeating = R.drawable.notirepeat
        buttonShuffle = R.drawable.notishuffling
        buttonShuffleNo = R.drawable.notishuffi
        schedulers.schedule({
          MobileAds.initialize(this@MusicService){}

       },0,TimeUnit.SECONDS)
       intent  = Intent(this, MusicPlayerActivity::class.java)
        flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_IMMUTABLE
        } else {
            0
        }
        pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)
        broadCastFlags =  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        pauseIntent = PendingIntent.getBroadcast(this, 0,
            Intent("ACTION_PAUSE"), broadCastFlags)
        nextIntent = PendingIntent.getBroadcast(this, 0,
            Intent("ACTION_Next"), broadCastFlags)
        backIntent = PendingIntent.getBroadcast(this, 0,
            Intent("ACTION_FORWARD"), broadCastFlags)
        rewind  = PendingIntent.getBroadcast(this, 0,
            Intent("REWIND"), broadCastFlags)
        forward = PendingIntent.getBroadcast(this, 0,
            Intent("FORWARD"), broadCastFlags)
        realRepaet = PendingIntent.getBroadcast(this,0,Intent("REPEAT_NOW"),broadCastFlags)
        shufflimgOn = PendingIntent.getBroadcast(this,0,
            Intent("SHUFFLE_NOW"),broadCastFlags)
        reduceSpeedPending = PendingIntent.getBroadcast(this,0,
            Intent("SPEED_DECREASE"),broadCastFlags)
        reducePitchPending = PendingIntent.getBroadcast(this,0,
            Intent("PITCH_DECREASE"),broadCastFlags)

        increaseSpeedPending = PendingIntent.getBroadcast(this,0,
            Intent("SPEED_INCREASE"),broadCastFlags
        )
        increasePitchPending = PendingIntent.getBroadcast(this,0,
            Intent("PITCH_INCREASE"),broadCastFlags
        )
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        notificationReceiver = NotificationReceiver()
        notificationReceiver.setService(this)
       connectionsReceiver = ConnectionsReceiver()
        connectionsReceiver.setService(this)

        val filter = IntentFilter().apply {
            addAction("SPEED_INCREASE")
            addAction("PITCH_INCREASE")
            addAction("PITCH_DECREASE")
            addAction("SPEED_DECREASE")
            addAction("ACTION_PAUSE")
            addAction("ACTION_Next")
            addAction("ACTION_FORWARD")
            addAction("REWIND")
            addAction("FORWARD")
            addAction("RADIOPAUSE")
            addAction("URI_PLAY")
            addAction("STOP_RECORDING")
            addAction("REPEAT_NOW")
            addAction("SHUFFLE_NOW")

        }
        val connectionFilter = IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        button()
       if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
           registerReceiver(notificationReceiver, filter, RECEIVER_NOT_EXPORTED)
           registerReceiver(connectionsReceiver,connectionFilter, RECEIVER_NOT_EXPORTED)

       }else{
           registerReceiver(notificationReceiver,filter)
           registerReceiver(connectionsReceiver,connectionFilter)

       }
        createNotificationChannel()
        createNotificationChannel2()
        createRecordingChannel()
        mediaPlayer = ExoPlayer.Builder(this).build()
        fmPlayer = ExoPlayer.Builder(this).build()
        lifecycleRegistry.currentState = Lifecycle.State.CREATED
        handler.removeCallbacksAndMessages(null)
        initializeDb()
        remoteViews =  if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){
            RemoteViews(packageName,R.layout.majornotification)
        }else{
            RemoteViews(packageName,R.layout.majornotificationbelow)
        }

        remoteViewMini = if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){
            RemoteViews(packageName,R.layout.notificationsmini)
        }else{
            RemoteViews(packageName,R.layout.notificationsminibelow)

        }
    }


    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        MediaButtonReceiver.handleIntent(mediaSession, intent)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                66, createNotificationSplashReal(
                    " music,video download converter ",
                    "From knowhere86studios"
                ), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )

        } else {
            startForeground(
                66, createNotificationSplashReal(
                    " music,video download converter  ",
                    "From knowhere86studios"
                )
            )

        }
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
        initializeDb()





        return START_NOT_STICKY
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        super.onTaskRemoved(rootIntent)
        schedulers.shutdown()
        executor.shutdown()
        GlobalScope.launch {
            handler.removeCallbacksAndMessages(null)
            withContext(Dispatchers.Main){
                lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
                if (fmPlayer!!.isPlaying) {
                    fmPlayer!!.release()


                }
                if (mediaPlayer!!.isPlaying) {
                    unregisterReceiver(notificationReceiver)
                    unregisterReceiver(callReceiver)
                    unregisterReceiver(connectionsReceiver)

                    mediaPlayer!!.release()
                    manager.cancel(66)
                    mediaSession.release()
                    equalizer!!.release()
                    triggerNotify()

                }
                if (visualizerOn == true) {
                    visualizer.release()
                }
                viewModeStore.clear()
                if (ismPlaying == true&& !uriPlaying){
                    saveForExit(mediaPlayer!!.currentPosition)
                }
                exitRecording()
                stopSelf()

            }
        }

    }
    fun selfDestruct(){
        schedulers.shutdown()
        executor.shutdown()
        GlobalScope.launch {
            handler.removeCallbacksAndMessages(null)
            withContext(Dispatchers.Main){
                lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
                if (fmPlayer!!.isPlaying) {
                    fmPlayer!!.release()
                }
                if (mediaPlayer!!.isPlaying) {
                    unregisterReceiver(notificationReceiver)
                    unregisterReceiver(callReceiver)
                    unregisterReceiver(connectionsReceiver)
                    mediaPlayer!!.release()
                    manager.cancel(66)
                    mediaSession.release()
                    equalizer!!.release()
                    triggerNotify()

                }
                if (visualizerOn == true) {
                    visualizer.release()
                }
                viewModeStore.clear()
                if (ismPlaying == true&& !uriPlaying){
                    saveForExit(mediaPlayer!!.currentPosition)
                }
                exitRecording()
                stopSelf()

            }
        }

    }


    private fun button() {
        mediaSession = MediaSessionCompat(this, "MusicService")
        mediaSession.setCallback(object : MediaSessionCompat.Callback() {
            override fun onMediaButtonEvent(mediaButtonIntent: Intent): Boolean {
                val keyEvent =
                    mediaButtonIntent.getParcelableExtra<KeyEvent>(Intent.EXTRA_KEY_EVENT)
                if (keyEvent?.action == KeyEvent.ACTION_DOWN) {

                    when (keyEvent.keyCode) {

                        KeyEvent.KEYCODE_MEDIA_NEXT -> {
                            next()
                        }

                        KeyEvent.KEYCODE_MEDIA_PREVIOUS -> {
                            prev()
                        }

                        KeyEvent.KEYCODE_MEDIA_PAUSE, KeyEvent.KEYCODE_MEDIA_PLAY -> {
                            pausePlayMusic()
                        }
                    }
                }

                return super.onMediaButtonEvent(mediaButtonIntent)
            }
        })

        // activate
        mediaSession.isActive = true
        callReceiver = CallReceiver()
        registerReceiver(callReceiver, IntentFilter("android.intent.action.PHONE_STATE"))

    }
    // pause

     private fun radioPause(){
        if (mediaPlayer!!.isPlaying) {

                rotateMaster = false
                sendPlayBackStatus("PAUSE")
                sendPlayBackStatus("ENDD")
                masterPlayer = false
            mediaPlayer!!.playWhenReady = false





        }

    }

    fun pausePlayMusic() {

        isRemoteViewTrue = false
        handler.removeCallbacksAndMessages(null)

        if (uriPlaying) {
            if (fmPlayer!!.isPlaying) {
                fmPlayer!!.release()


            }
            if (mediaPlayer!!.isPlaying) {

                rotateMaster = false
                sendPlayBackStatus("PAUSE")
                sendPlayBackStatus("ENDD")
                masterPlayer = false
                mediaPlayer!!.playWhenReady = false
                uriForeground(title!!, artist!!)


            } else {
                rotateMaster = true
                masterPlayer = true
                mediaPlayer!!.playWhenReady = true
                uriForeground(title!!, artist!!)
                hmm()

            }

        } else {
            if (fmPlayer!!.isPlaying) {
                fmPlayer!!.release()
            }
            if (mediaPlayer!!.isPlaying) {
                rotateMaster = false
                masterPlayer = false
                sendPlayBackStatus("PAUSE")
                sendPlayBackStatus("ENDD")
                mediaPlayer!!.playWhenReady = false
                foreGroundLogic(mediaPlayer!!.duration)


            } else {
                rotateMaster = true
                masterPlayer = true
                mediaPlayer!!.playWhenReady = true
                foreGroundLogic(mediaPlayer!!.duration)

            }


        }
    }
    fun videoPauser(){
        isRemoteViewTrue = false
        if (mediaPlayer!!.isPlaying) {
            rotateMaster = false
            masterPlayer = false
            sendPlayBackStatus("PAUSE")
            sendPlayBackStatus("ENDD")
            mediaPlayer!!.playWhenReady = false
            foreGroundLogic(mediaPlayer!!.duration)
        }
        if (fmPlayer!!.isPlaying) {
           pauseFm()
        }

    }

    private fun checkPlaying() {
        if (!mediaPlayer!!.isPlaying) {
            sendPlayBackStatus("P")

        }
    }

    fun wakeUp() {
            hmm()
        }

    fun pppppp() {
        if (mediaPlayer!!.isPlaying) {
            mediaPlayer!!.playWhenReady = true
            hmm()
        }else if(radioPlay){
            fmPlayer!!.playWhenReady = true

        }
    }

    fun seekBarMove(position:Int) {
        mediaPlayer!!.seekTo(position.toLong())



    }


        private fun sendPlayBackStatus(action: String) {
            val intent = Intent("MEDIA_PLAYER_STATUS")
            intent.putExtra("ACTION", action)
            LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)

            }
   @SuppressLint("SuspiciousIndentation")
   private fun sendcdStatus(action: String) {

           val intent = Intent("MEDIA_PLAYER_STATUS").apply {
               putExtra("ACTION", action) }
       LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)

   }


    fun h() {
        hmm()
    }


    fun sendSongID2() {
        val intent = Intent("MEDIA_PLAYER_STATUS").apply {
            putExtra("ACTION", "SID")
            putExtra("SID", songID)
        }

            LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)
    }

    fun sendArtist() {
            val intent = Intent("MEDIA_PLAYER_STATUS").apply{
                putExtra("ACTION", "A")
                putExtra("A", realArtist)

            }

            LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)


    }


private fun totalDuration() {
    val exactDuration = mediaPlayer!!.duration

        val intent = Intent("MEDIA_PLAYER_STATUS").apply {
            putExtra("ACTION", "TOTAL")
            putExtra("TOTAL",exactDuration)
        }

        LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)
    }

    private fun titlepp(title: String) {
        val intent = Intent("MEDIA_PLAYER_STATUS").apply {
            putExtra("ACTION", "TITLE")
            putExtra("TITLE", title)
        }
        LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)

    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("ts", "ts", NotificationManager.IMPORTANCE_LOW)
            manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }




    private fun getAudioUri(filePath: String): Uri? {
        val projection = arrayOf(
            MediaStore.Audio.Media._ID
        )
        val selection = "${MediaStore.Audio.Media.DATA}=?"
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





    fun myNext() {
        next()
    }

    fun next() {

        GlobalScope.launch (Dispatchers.IO){
            isRemoteViewTrue = false
            handler.removeCallbacksAndMessages(null)
            withContext(Dispatchers.Main){
                recentComerMentor = false
                when{
                    recentPlaying->{
                        if (fmPlayer!!.isPlaying) {
                            fmPlayer!!.release()
                        }
                        stopVisualizer()
                        recentPlayer = false
                        executorMaster = false
                        masterPlayer = false
                        masterCheen = false
                        shouldChange = true
                        mustRepeat = false
                        visualizerOn = false
                        sendPlayBackStatus("RENOR")
                        sendPlayBackStatus("NXT")
                        if (shuffle){
                            val totalNumber:Int = recentCursor!!.count + 1
                            val randomNumber:Int = Random.nextInt(0,totalNumber)
                            recentCursor!!.moveToPosition(randomNumber)
                            titlepp(title!!)
                            sendArtist()
                            recentPlayLogic222(recentCursor!!)

                        }else{
                            if (!recentCursor!!.isLast) {
                                recentCursor!!.moveToNext()
                                titlepp(title!!)
                                sendArtist()
                                recentPlayLogic222(recentCursor!!)
                            } else {
                                recentCursor!!.moveToFirst()
                                titlepp(title!!)
                                sendArtist()
                                recentPlayLogic222(recentCursor!!)
                            }

                        }



                    }
                    uriPlaying->{
                        executorMaster = false
                        replayAfterDone()

                    }
                    mainPlayer->{
                        if (fmPlayer!!.isPlaying) {
                            fmPlayer!!.release()


                        }
                        stopVisualizer()
                        recentPlayer = false
                        executorMaster = false
                        masterPlayer = false
                        masterCheen = false
                        shouldChange = true
                        mustRepeat = false
                        visualizerOn = false
                        sendPlayBackStatus("RENOR")
                        if (shuffle){
                            val totalNumber:Int = cursor!!.count + 1
                            val randomNumber:Int = Random.nextInt(0,totalNumber)
                            cursor!!.moveToPosition(randomNumber)
                            titlepp(title!!)
                            sendArtist()
                            playMusic(cursor!!)

                        }else{
                            if (!cursor!!.isLast) {
                                cursor!!.moveToNext()
                                titlepp(title!!)
                                sendArtist()
                                playMusic(cursor!!)


                            } else {
                                cursor!!.moveToFirst()
                                titlepp(title!!)
                                sendArtist()
                                playMusic(cursor!!)

                            }
                        }



                    }


                }
                sendPlayBackStatus("NXT")




            }
        }


    }

    @SuppressLint("SuspiciousIndentation")
    fun prev() {
        GlobalScope.launch (Dispatchers.IO){
            isRemoteViewTrue = false
            handler.removeCallbacksAndMessages(null)
            withContext(Dispatchers.Main){
                recentComerMentor = false
                when{
                    recentPlaying->{
                        if (fmPlayer!!.isPlaying) {
                            fmPlayer!!.release()


                        }
                        stopVisualizer()

                        recentPlayer = false
                        executorMaster = false
                        masterCheen = false
                        shouldChange = true
                        masterPlayer = false
                        visualizerOn = false
                        mustRepeat = false
                        sendPlayBackStatus("RENOR")
                        if (shuffle){
                            val totalNumber:Int = recentCursor!!.count + 1
                            val randomNumber:Int = Random.nextInt(0,totalNumber)
                            recentCursor!!.moveToPosition(randomNumber)
                            titlepp(title!!)
                            sendArtist()
                            recentCursor!!.moveToPrevious()
                            recentPlayLogic222(recentCursor!!)

                        }else{
                            if (!recentCursor!!.isFirst) {

                                titlepp(title!!)
                                sendArtist()
                                recentCursor!!.moveToPrevious()
                                recentPlayLogic222(recentCursor!!)

                            } else {
                                recentCursor!!.moveToLast()
                                titlepp(title!!)
                                sendArtist()
                                recentPlayLogic222(recentCursor!!)

                            }


                        }

                    }
                    uriPlaying->{
                        executorMaster = false
                        replayAfterDone()

                    }
                    mainPlayer->{
                        if (fmPlayer!!.isPlaying) {
                            fmPlayer!!.release()


                        }
                        stopVisualizer()

                        recentPlayer = false
                        executorMaster = false
                        masterCheen = false

                        shouldChange = true
                        masterPlayer = false
                        visualizerOn = false
                        mustRepeat = false
                        sendPlayBackStatus("RENOR")
                        if (shuffle){
                            val totalNumber:Int = cursor!!.count + 1
                            val randomNumber:Int = Random.nextInt(0,totalNumber)
                            cursor!!.moveToPosition(randomNumber)
                            titlepp(title!!)
                            sendArtist()
                            cursor!!.moveToPrevious()
                            playMusic(cursor!!)

                        }else{
                            if (!cursor!!.isFirst) {

                                titlepp(title!!)
                                sendArtist()
                                cursor!!.moveToPrevious()
                                playMusic(cursor!!)

                            } else {
                                cursor!!.moveToLast()
                                titlepp(title!!)
                                sendArtist()
                                playMusic(cursor!!)

                            }

                        }


                    }
                }
                sendPlayBackStatus("NXT")


            }
        }


    }

    fun playSpecific(cursor: Cursor, from: String) {

        mustRepeat = false
        playMusic(cursor)


    }

    private fun createNotificationChannel2() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("tz", "tz", NotificationManager.IMPORTANCE_LOW)
            manager = this.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun sendFuckinCd() {
        sendPlayBackStatus("CD")
    }
    fun repeatFromNotification(){
        if (mustRepeat==false||mustRepeat==null){
            updateRepeat()
        }else{
            exitRepeatMode()
        }
    }

    fun updateRepeat() {
        when {
            mainPlayer -> {

                    val x = cursor!!.position
                    mustRepeat = true
                    repeatStation = x
                    sendPlayBackStatus("REPEAT")
                afterEveryCall()

            }

            recentPlaying -> {

                    mustRepeat = true
                    repeatStation = recentCursor!!.position
                    sendPlayBackStatus("REPEAT")

            }

            else -> {

            }
        }




    }

    private fun afterEveryCall(){
        isRemoteViewTrue = false
       foreGroundLogic(mediaPlayer!!.duration)

    }
    private fun checkWhetherToRepeat() {
        if (mustRepeat == true) {
            sendPlayBackStatus("RPTG")
        }
    }

    fun moveToPositionNeeded(y: Int) {
        if (recentPlaying){
           recentCursor!!.moveToPosition(y)
           recentPlayLogic222(recentCursor!!)

        }else{
            cursor!!.moveToPosition(y)
            playMusic(cursor!!)

        }


    }


    fun exitRepeatMode() {
        if (!uriPlaying) {
            mustRepeat = false
            sendPlayBackStatus("RENO")
            afterEveryCall()
        }


    }


    fun r() {
        sendPlayBackStatus("R")
    }


    private fun setURl(): Int {
        if (shouldChange == true) {
            val speed: List<Int> = listOf(

                R.drawable.r5
            )
            return speed[Random.nextInt(speed.size)]

        } else {
            return R.drawable.r5
        }


    }

    fun rewind2() {
        val rewindDigit = 10000L
        val current = mediaPlayer!!.currentPosition

        if (current-rewindDigit>0){
            mediaPlayer!!.seekTo(current-rewindDigit)
        }else{
            mediaPlayer!!.seekTo(0)
        }


    }

    fun forward2() {
        val rewindDigit = 10000L
        val current = mediaPlayer!!.currentPosition
        val duration = mediaPlayer!!.duration
        if (current+rewindDigit<duration){

            mediaPlayer!!.seekTo(current+rewindDigit)
        }else{
            mediaPlayer!!.seekTo(duration)
        }




    }


    fun deleteMusicNow(path: String) {
        val audioToDelete = getAudioDeleteUri(path)
        if (audioToDelete!=null){
            val rowsDeleted = contentResolver.delete(audioToDelete,null,null)
            if (rowsDeleted>0){
                contentResolver.notifyChange(audioToDelete,null)
                sendRetry()
            }

        }


    }
// video deleting
private fun getAudioDeleteUri(filePath: String): Uri? {



    val projection = arrayOf(
        MediaStore.Files.FileColumns._ID

    )
    val selection = "${MediaStore.Files.FileColumns.DATA}=?"
    val selectionArgs = arrayOf(filePath)
    val cursor:Cursor? = contentResolver.query(
        MediaStore.Files.getContentUri("external"),
        projection,selection,selectionArgs,null
    )
    cursor?.let{
        if (it.moveToFirst()){
            val id = it.getLong(it.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID))
            return ContentUris.withAppendedId(MediaStore.Files.getContentUri("external"),id)

        }
        cursor.close()

    }

    return  null

}

    @SuppressLint("SuspiciousIndentation")
    fun deleteVideo(path: String) {
        val deleteVideo = getAudioDeleteUri(path)
            if (deleteVideo!=null){

                val rowsDeleted = contentResolver.delete(deleteVideo,null,null)
                if (rowsDeleted>0){
                    contentResolver.notifyChange(deleteVideo,null)
                    sendRetry()
                    deleteMovie(path)
                }
            }



    }



    private fun sendRetry() {
        sendPlayBackStatus("Retry")
    }



    fun fmPlayer(n: String, name: String, country: String) {
        if (mediaPlayer!!.isPlaying) {

            radioPause()
            playMeyhod(n, name, country)

        } else {
            playMeyhod(n, name, country)
        }

    }


    private fun playMeyhod(n: String, name: String, country: String) {
        radioName22 = name
        radioCountry22 = country
        radioUrl = n
        fmPlayer?.release()
        fmPlayer = null
        radioPlay = false
        if (mediaPlayer!!.isPlaying) {
            mediaPlayer!!.playWhenReady = false
        }
        fmPlayer = ExoPlayer.Builder(this).build()
        val mediaItem = MediaItem.fromUri(radioUrl!!)


        fmPlayer?.apply {
            setMediaItem(mediaItem)
            prepare()

            addListener(object : Player.Listener {
                @SuppressLint("SourceLockedOrientationActivity")
                override fun onPlaybackStateChanged(playbackState: Int) {
                    when (playbackState) {

                        Player.STATE_READY -> {
                            playWhenReady = true
                            radioPlay = true
                            radioForeground(name, country)
                            radioName = name
                            radioCountyName = country

                            radioPlay = true


                        }

                        Player.STATE_ENDED -> {


                        }


                        Player.STATE_BUFFERING -> {
                            sendPlayBackStatus("BUFFER")

                        }

                        Player.STATE_IDLE -> {

                        }
                    }
                }

            })


        }
    }

    private fun setURlRadio(): Int {

        val speed: List<Int> = listOf(
            R.drawable.prof

        )
        return speed[Random.nextInt(speed.size)]


    }

    private fun createNotificationSplash3(title: String, art: String, h: Int): Notification {
        val intent = Intent(this, MainActivity::class.java)
        // flags
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_IMMUTABLE
        } else {
            0
        }

        val broadCastFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }


        val pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)
        val pausRadio = PendingIntent.getBroadcast(this, 0, Intent("RADIOPAUSE"), broadCastFlags)




        return NotificationCompat.Builder(this, "ts")
            .setContentTitle(title)
            .setContentText(art)
            .setSmallIcon(R.drawable.round_radio_24)
            .setLargeIcon(BitmapFactory.decodeResource(resources, setURlRadio()))
            .setContentIntent(pendingIntent)
            .addAction(h, "Pause", pausRadio)
            .setStyle(MediaStyle().setShowActionsInCompactView(0))
            .build()
    }

    private fun createNotificationSplashReal(title: String, art: String): Notification {
        val intent = Intent(this, MainActivity::class.java)
        // flags
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_IMMUTABLE
        } else {
            0
        }


        val pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)


        return NotificationCompat.Builder(this, "ts")
            .setContentTitle(title)
            .setContentText(art)
            .setSmallIcon(R.drawable.album)
            .setLargeIcon(BitmapFactory.decodeResource(resources, R.drawable.musicbggg))

            .setContentIntent(pendingIntent)
            .build()
    }


    fun pauseFm() {
        if (fmPlayer!!.isPlaying) {
            fmPlayer!!.playWhenReady = false
            sendPlayBackStatus("RPPP")
            radioForeground(radioName22, radioCountry22)




        } else {

                sendPlayBackStatus("PPP")
                fmPlayer!!.playWhenReady = true

            radioForeground(radioName22, radioCountry22)







        }
    }


    fun radioForeground(x: String, y: String) {

        if (fmPlayer!!.isPlaying) {

                manager.notify(66,createNotificationSplash3(x, y, R.drawable.round_pause_24))

            }else {

            manager.notify(66, createNotificationSplash3(x, y, R.drawable.notiplayy))
        }




    }


    fun setEqualizer(n: Short, y: Short) {
        equalizer!!.setBandLevel(n, y)
    }


    @SuppressLint("SetTextI18n")
    fun blackManEqualizer(

        b: Array<SeekBar>,
        c: Array<TextView>


    ) {
        if (equalizerOn == true) {
            val bands = intArrayOf(60, 230, 910, 3600, 14000)
            for (x in bands.indices) {
                val band = bands[x]
                val seekBar = b[x]
                val label = c[x]
                // use them
                val bandIndex = findBandsIndex(band)
                label.text = "${band}Hz"
                seekBar.max = equalizer!!.bandLevelRange[1] - equalizer!!.bandLevelRange[0]
                seekBar.progress =
                    equalizer!!.getBandLevel(bandIndex) - equalizer!!.bandLevelRange[0]
                seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        if (fromUser) {
                            setEqualizer(
                                bandIndex,
                                (progress + equalizer!!.bandLevelRange[0]).toShort()
                            )

                        }
                    }

                    override fun onStartTrackingTouch(seekBar: SeekBar?) {

                    }

                    override fun onStopTrackingTouch(seekBar: SeekBar?) {

                    }
                })

            }

        } else {
            equalizer!!.enabled = true
            val bands = intArrayOf(60, 230, 910, 3600, 14000)
            for (x in bands.indices) {
                val band = bands[x]
                val seekBar = b[x]
                val label = c[x]
                // use them
                val bandIndex = findBandsIndex(band)
                label.text = "${band}Hz"
                seekBar.max = equalizer!!.bandLevelRange[1] - equalizer!!.bandLevelRange[0]
                seekBar.progress =
                    equalizer!!.getBandLevel(bandIndex) - equalizer!!.bandLevelRange[0]
                seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        if (fromUser) {
                            setEqualizer(
                                bandIndex,
                                (progress + equalizer!!.bandLevelRange[0]).toShort()
                            )

                        }
                    }

                    override fun onStartTrackingTouch(seekBar: SeekBar?) {

                    }

                    override fun onStopTrackingTouch(seekBar: SeekBar?) {

                    }
                })

            }

        }


    }

    private fun findBandsIndex(frequency: Int): Short {
        val bandCount = equalizer!!.numberOfBands
        for (y in 0 until bandCount) {
            val centerFreq = equalizer!!.getCenterFreq(y.toShort())
            if (Math.abs(centerFreq / 1000 - frequency) < 50) {
                return y.toShort()
            }
        }
        return -1

    }


    fun releaseEqualizer() {
        if (equalizerOn == true) {
            setUpPresetAll("Flat")


        }


    }

    fun visualizerAll(myvisualizerTwo: MyvisualizerTwo) {
        if (visualizerOn==false){
            val e = getSharedPreferences("viss",Context.MODE_PRIVATE)
            val state =  e.getBoolean("vis",false)
            if (state){
                myvisualizerTwo.alpha = 0.6f
                visualizer = Visualizer(mediaPlayer!!.audioSessionId).apply {
                    enabled = false
                    captureSize = Visualizer.getCaptureSizeRange()[1] // maximum capture
                    setDataCaptureListener(object : Visualizer.OnDataCaptureListener {
                        override fun onWaveFormDataCapture(
                            visualizer: Visualizer?,
                            waveform: ByteArray?,
                            samplingRate: Int
                        ) {
                            myvisualizerTwo.updateVisualizer(waveform!!)
                        }

                        override fun onFftDataCapture(
                            visualizer: Visualizer?,
                            fft: ByteArray?,
                            samplingRate: Int
                        ) {

                        }


                    }, Visualizer.getMaxCaptureRate() / 2, true, false)
                    enabled = true
                    visualizerOn = true
                }

            }

        }




    }

    fun stopVisualizer() {
        if (visualizerOn == true) {
            visualizer.release()
            visualizerOn = false
        }
    }


    private fun retrieveIt2() {
        val bassHolder = bassBoost?.roundedStrength
        val intent = Intent("MEDIA_PLAYER_STATUS")
        intent.putExtra("ACTION", "IN")
        intent.putExtra("IN", bassHolder)
        LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)

    }
    fun setUpPresetAll(name: String) {
        if (equalizerOn == true) {
            setUpPreset(name)
        }
    }


    private fun setUpPreset(name: String) {

        for (i in 0 until equalizer!!.numberOfPresets) {
                if (equalizer!!.getPresetName(i.toShort()).equals(name, ignoreCase = true)) {
                    equalizer!!.usePreset(i.toShort())
                    saveEqState(name)

                    break
                }
        }
        sendPlayBackStatus("EQ")
        remeberEqualizer()
    }

    fun resetPreset2() {
        if(equalizerOn==true) {

            for (i in 0 until equalizer!!.numberOfPresets) {
                if (equalizer!!.getPresetName(i.toShort()).equals("Normal", ignoreCase = true)) {
                    equalizer!!.usePreset(i.toShort())

                    break

                }
            }


            saveEqState("Flat")
            sendPlayBackStatus("EQBACK")

        }







    }

    @SuppressLint("SuspiciousIndentation")
    private fun saveEqState(x: String) {
        val editor = getSharedPreferences("equalizers", Context.MODE_PRIVATE).edit()
            editor.putString("equalizer", x)
            editor.apply()

    }
    private fun remeberEqualizer() {
        val prefs = getSharedPreferences("equalizers", Context.MODE_PRIVATE)
        val name = prefs.getString("equalizer", "Normal")
        val intent = Intent("MEDIA_PLAYER_STATUS")
        intent.putExtra("ACTION", "NAME")
        intent.putExtra("NAME", name)
        LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)
    }
    private fun initializeBassAndEqualizer() {
        val audioSessionId = mediaPlayer!!.audioSessionId
        bassBoost = BassBoost(0, audioSessionId)
        equalizer = Equalizer(0, audioSessionId)
        bassBoost!!.enabled = false
        equalizer!!.enabled = false
        equalizerOn = true

    }

    private fun seekBareSenderUpdater(playingDuration:Long){
        val intent = Intent("MEDIA_PLAYER_STATUS")
        intent.putExtra("ACTION", "UPDATE_SEEKBAR")
        intent.putExtra("CURRENT_POSITION", playingDuration)
        LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)
    }

    private fun updateSeekBar() {
        GlobalScope.launch (Dispatchers.IO){
            handler.removeCallbacksAndMessages(null)

            withContext(Dispatchers.Main){
                handler.postDelayed(object : Runnable {
                    override fun run() {
                        if (ismPlaying == true) {
                            seekBareSenderUpdater(mediaPlayer!!.currentPosition)
                            handler.postDelayed(this, 1000)
                        }
                    }

                }, 1000)

            }
        }





    }


   @SuppressLint("SetTextI18n")
   private fun setVolume(textView: TextView, progress:Int){
       audioManager.setStreamVolume(AudioManager.STREAM_MUSIC,progress,0)
       val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
       textView.text = "Volume $currentVolume"

   }

    @SuppressLint("SetTextI18n")
    fun logicalBase(seekBar: SeekBar,textView: TextView) {
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val miniVolume = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            audioManager.getStreamMinVolume(AudioManager.STREAM_MUSIC)
        } else {
           0
        }
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        seekBar.max = maxVolume
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            seekBar.min = miniVolume
        }
        seekBar.progress = currentVolume
        seekBar.setOnSeekBarChangeListener(object :SeekBar.OnSeekBarChangeListener{
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser){
                    setVolume(textView,progress)

                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {

            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {

            }

        })
    }


    fun bassCent(): Int {
        return bassBoost!!.roundedStrength.toInt()

    }
    fun volumeCent(): Int {
        return audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

    }
    private fun updateBaseCurrently(textView: TextView){
        val base = bassBoost!!.roundedStrength.toInt()
        textView.text = "RoundBase $base"
    }

    @SuppressLint("SuspiciousIndentation")
    fun setBaseMe(baseSeekBar: SeekBar,textView: TextView) {
        baseSeekBar.max = 1000
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            baseSeekBar.min = 0
        }
        if (equalizerOn == true) {
            val x2 = bassBoost!!.roundedStrength.toInt()
            baseSeekBar.progress = x2
            baseSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        if (equalizerOn == true) {
                            bassBoost!!.setStrength(progress.toShort())
                            updateBaseCurrently(textView)

                        }


                    }

                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {

                }
                override fun onStopTrackingTouch(seekBar: SeekBar?) {

                    saveBaseForMe(bassBoost!!.roundedStrength.toInt())
                }

            })

        } else {

                sendPlayBackStatus("AGAIN")
                bassBoost = null
                equalizer = null


                    if (ismPlaying == true) {
                        chainThem2()
                    }



        }

    }
    @SuppressLint("SuspiciousIndentation")
    fun setBaseMe2(baseSeekBar: SeekBar,textView: TextView) {
        baseSeekBar.max = 1000
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            baseSeekBar.min = 0
        }
        if (equalizerOn == true) {
            val x2 = bassBoost!!.roundedStrength.toInt()
            baseSeekBar.progress = x2
            baseSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    seekBar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        if (equalizerOn == true) {
                            bassBoost!!.setStrength(progress.toShort())
                            textView.text = "$progress"
                        }


                    }

                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {

                }
                override fun onStopTrackingTouch(seekBar: SeekBar?) {

                    saveBaseForMe(bassBoost!!.roundedStrength.toInt())
                }

            })

        } else {

            sendPlayBackStatus("AGAIN")
            bassBoost = null
            equalizer = null


            if (ismPlaying == true) {
                chainThem2()
            }



        }

    }

    fun saveBaseForMe(h: Int) {
        val editor = getSharedPreferences("basemens", Context.MODE_PRIVATE).edit()
        editor.putInt("baseman", h)
        editor.apply()
    }

    private fun getBaseForMe(): Int {
        val prefs = getSharedPreferences("basemens", Context.MODE_PRIVATE)
        return prefs.getInt("baseman", 20)

    }

    private fun startCurrentBase(n: Int) {
        if (equalizerOn == true) {
            bassBoost!!.setStrength(n.toShort())
            retrieveIt2()
            setUpPresetAll(fetchEqualizer()!!)

        }
    }

    private fun fetchEqualizer(): String? {
        val prefs = getSharedPreferences("equalizers", Context.MODE_PRIVATE)
        return prefs.getString("equalizer", "Normal")


    }

    private fun triggerNotify() {
        val editor = getSharedPreferences("radiostates", Context.MODE_PRIVATE).edit()
        editor.putInt("radiostate", 0)
        editor.apply()

    }








    private fun saveSongId(){

            if (songID!=null) {
                val editor = getSharedPreferences("songids", Context.MODE_PRIVATE).edit()
                editor.putLong("songidd", songID!!)
                editor.apply()

            }


    }

    private fun setThemLater(){
        executorMaster = true
        val schedulers = Executors.newSingleThreadScheduledExecutor()
        schedulers.schedule({
                            chainThem2()
            schedulers.shutdown()


        },0,TimeUnit.SECONDS)
        schedulers.shutdown()



    }
    private fun hmmmLater(){

        val schedulers = Executors.newSingleThreadScheduledExecutor()
        schedulers.schedule({
           hmm()
            schedulers.shutdown()


        },1,TimeUnit.SECONDS)
        schedulers.shutdown()



    }

    private fun  equalizerLoader(){
        if (!masterCheen){
            initializeBassAndEqualizer()
            equalizer!!.enabled = true
            bassBoost!!.enabled = true
            masterCheen = true

        }

    }


    private fun chainThem2() {

        startCurrentBase(getBaseForMe())
    }
    private fun rotateMoster(){
        if (rotateMaster) {
                sendPlayBackStatus("PLAY")
                sendcdStatus("CD")
            } else {
                sendPlayBackStatus("PAUSE")
                sendPlayBackStatus("ENDD")
            }
    }

    fun hmm() {
        handler.removeCallbacksAndMessages(null)
        if (uriPlaying){
                    sendPlayBackStatus("MASTAA")
                }
                if (mainPlayer){
                    sendPlayBackStatus("DMASTAA")
                }
                if (mediaPlayer!!.audioSessionId != null) {
                    sendSongID2()

                }
                if (ismPlaying == true) {

                    totalDuration()
                    rotateMoster()
                    updateSeekBar()
                    checkPlaying()
                    checkWhetherToRepeat()
                    titlepp(title!!)
                    sendArtist()
                    if (mediaPlayer!!.isPlaying) {
                        remeberEqualizer()

                    }

                    if (equalizerOn == true) {
                        retrieveIt2()
                    }


                }



    }



    private fun foreGroundLogic(duration: Long) {
        if (!isRemoteViewTrue) {
            masterNotification = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                if (mediaPlayer!!.isPlaying) {

                    existingNotification = createNotificationForRemoteVie(
                        title!!, artist!!,
                        buttonPause, duration
                    )
                    manager.notify(66, existingNotification)

                } else {

                    sendPlayBackStatus("ENDD")
                    sendPlayBackStatus("PAUSE")
                    existingNotification = createNotificationForRemoteVie(
                        title!!, artist!!,
                        buttonPlay, duration
                    )
                    manager.notify(66, existingNotification)
                }


            } else {

                if (mediaPlayer!!.isPlaying) {

                    existingNotification = createNotificationForRemoteVie(
                        title!!, artist!!,
                        buttonPause, duration
                    )
                    manager.notify(66, existingNotification)


                } else {
                    sendPlayBackStatus("ENDD")
                    sendPlayBackStatus("PAUSE")
                    existingNotification = createNotificationForRemoteVie(
                        title!!, artist!!,
                        buttonPlay, duration
                    )
                    manager.notify(66, existingNotification)
                }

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
    private fun formatFileSize(size:Long):String{
        if (size<=0) return "0 B"

        val units = arrayOf("B","KB","MB","GB","TB")
        val digitGroups =(log10(size.toDouble()) / log10(1024.0)).toInt()

        return String.format("%.1f %s",size/ 1024.0.pow(digitGroups.toDouble()),
            units[digitGroups]
        )
    }




    private fun comboCaller(uri: Uri){
        val executors = Executors.newSingleThreadScheduledExecutor()
        executors.schedule({
                           mimeTypeBringer(uri)
                           artistBringer(uri)
            executors.shutdown()
        },0,TimeUnit.SECONDS)


    }
    private fun mimeTypeBringer(uri: Uri){
        val projection = arrayOf(MediaStore.Audio.Media.MIME_TYPE)
        val cursor = contentResolver.query(uri,projection,null,null,null)
        cursor!!.let {
            if (it.moveToFirst()){
                val original = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE))
                mimeTypeHolder = when(original){
                    "audio/mpeg" -> ".mp3"
                    "audio/mp4", "audio/m4a" -> ".m4a"
                    "audio/wav" -> ".wav"
                    "audio/amr" -> ".amr"
                    "audio/ogg", "application/ogg" -> ".ogg"
                    "audio/x-aiff", "audio/aiff" -> ".aiff"
                    else->"unknown"


                }
            }
            it.close()
        }

    }
    private  fun artistBringer(uri: Uri){
        val projection = arrayOf(MediaStore.Audio.Media.ARTIST)
        val cursor = contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                artistHolder = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST))

            }
            it.close()
        }




    }
    fun setUpShuffleState(){

            if (shuffle){
                shuffle = false
            }else{
                shuffle = true
            }
            sendPlayBackStatus("SHUFFLING_START")
    }


    private fun createNotificationForRemoteVie(title: String,
                                               art: Long,
                                               pauseT: Int,
                                               duration:Long

    )
   :Notification{
       isRemoteViewTrue = true

        remoteViewMini.apply{
           setTextViewText(R.id.notificationartist,artistHolder)
            setTextViewText(R.id.notificationmimetype,mimeTypeHolder)
           setOnClickPendingIntent(R.id.notificationforward,forward)
           setOnClickPendingIntent(R.id.notificationbackwardv,rewind)
           setTextViewText(R.id.notificationstarttime, formatFileSize(art))
           setImageViewResource(R.id.notificationplaypause,pauseT)
           setOnClickPendingIntent(R.id.notificationplaypause,pauseIntent)
           setOnClickPendingIntent(R.id.notificationnext,nextIntent)
           setOnClickPendingIntent(R.id.notificationprev,backIntent)
            setOnClickPendingIntent(R.id.notificationspeedadd,increaseSpeedPending)
            setOnClickPendingIntent(R.id.notificationspeedminus,reduceSpeedPending)

           setTextViewText(R.id.notificationtitle,title)
           setTextViewText(R.id.notificationduration,formatString(duration))
            if (mustRepeat==true){
                setImageViewResource(R.id.notificationrepeat,buttonRepeat)
            }else{
                setImageViewResource(R.id.notificationrepeat,buttonNoRepeating)
            }
            if (shuffle){
                setImageViewResource(R.id.notificationshuffle,buttonShuffle)
            }else{
                setImageViewResource(R.id.notificationshuffle,buttonShuffleNo)

            }
            setOnClickPendingIntent(R.id.notificationrepeat,realRepaet)
            setOnClickPendingIntent(R.id.notificationshuffle,shufflimgOn)

       }
        remoteViews.apply {
            setTextViewText(R.id.notificationartist,artistHolder)
            setTextViewText(R.id.notificationmimetype,mimeTypeHolder)
            setOnClickPendingIntent(R.id.notificationforward,forward)
            setOnClickPendingIntent(R.id.notificationbackwardv,rewind)
            setTextViewText(R.id.notificationstarttime, formatFileSize(art))
            setImageViewResource(R.id.notificationplaypause,pauseT)
            setOnClickPendingIntent(R.id.notificationplaypause,pauseIntent)
            setOnClickPendingIntent(R.id.notificationnext,nextIntent)
            setOnClickPendingIntent(R.id.notificationprev,backIntent)
            setOnClickPendingIntent(R.id.notificationspeedadd,increaseSpeedPending)
            setOnClickPendingIntent(R.id.notificationspeedminus,reduceSpeedPending)
            setTextViewText(R.id.notificationtitle,title)
            setTextViewText(R.id.notificationduration,formatString(duration))
            if (mustRepeat==true){
                setImageViewResource(R.id.notificationrepeat,buttonRepeat)
            }else{
                setImageViewResource(R.id.notificationrepeat,buttonNoRepeating)
            }
            if (shuffle){
                setImageViewResource(R.id.notificationshuffle,buttonShuffle)
            }else{
                setImageViewResource(R.id.notificationshuffle,buttonShuffleNo)

            }
            setOnClickPendingIntent(R.id.notificationrepeat,realRepaet)
            setOnClickPendingIntent(R.id.notificationshuffle,shufflimgOn)
            setOnClickPendingIntent(R.id.notificationpitchminus,reducePitchPending)
            setOnClickPendingIntent(R.id.notificationpitchadd,increasePitchPending)
            setTextViewText(R.id.notificationspeedlevel,getTheSpeedLevel())
            setTextViewText(R.id.notificationpitchlevel,getThePitchLevel())


        }

        Glide.with(this@MusicService)
            .asBitmap()
            .override(310,160)
            .centerCrop()
            .load(R.drawable.m2)
            .into(object :CustomTarget<Bitmap>(){
                override fun onResourceReady(resource: Bitmap, transition: Transition<in Bitmap>?) {
                    remoteViewMini.setImageViewBitmap(R.id.notificationimg,resource)
                    remoteViews.setImageViewBitmap(R.id.notificationimg,resource)
                }

                override fun onLoadCleared(placeholder: Drawable?) {

                }

            })


        masterNotification = true
       return NotificationCompat.Builder(this, "ts")
           .setContentIntent(pendingIntent)
           .setSmallIcon(R.drawable.album)
           .setCustomContentView(remoteViewMini)
           .setCustomBigContentView(remoteViews)
           .setOnlyAlertOnce(true)
           .setOngoing(true)
           .setPriority(NotificationCompat.PRIORITY_LOW)
           .build()


   }
    private fun createNotification(title: String, art: String, pauseT: Int): Notification {

        val intent = Intent(this, MusicPlayerActivity::class.java)
        // flags
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_IMMUTABLE
        } else {
            0
        }


        val pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)
        val broadCastFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }


        val pauseIntent =
            PendingIntent.getBroadcast(this, 0, Intent("ACTION_PAUSE"), broadCastFlags)
        val nextIntent = PendingIntent.getBroadcast(this, 0, Intent("ACTION_Next"), broadCastFlags)
        val backIntent =
            PendingIntent.getBroadcast(this, 0, Intent("ACTION_FORWARD"), broadCastFlags)
        val rewind =
            PendingIntent.getBroadcast(this, 0, Intent("REWIND"), broadCastFlags)
        val forward =
            PendingIntent.getBroadcast(this, 0, Intent("FORWARD"), broadCastFlags)



        /// icons


        return NotificationCompat.Builder(this, "ts")

            .setContentIntent(pendingIntent)
            .setContentTitle(title)
            .setContentText(art)
            .setSmallIcon(R.drawable.album)
            .addAction(R.drawable.notiprev, "Back", backIntent)
            .addAction(pauseT, "Pause", pauseIntent)
            .addAction(R.drawable.notinext, "Next", nextIntent)
            .addAction(R.drawable.round_replay_10_24,"Rewind",rewind)
            .addAction(R.drawable.round_forward_10_24,"Forward",forward)

            .setOnlyAlertOnce(true)
            .setOngoing(true)

            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setLargeIcon(BitmapFactory.decodeResource(resources, setURl()))
            .setStyle(MediaStyle().setShowActionsInCompactView(0, 1, 2))
            .build()
    }
    fun bringBackPath():String?{
        return pathToBeSaved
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

    fun textMover(textView: TextView){
        textView.apply {
            ellipsize = TextUtils.TruncateAt.MARQUEE
            marqueeRepeatLimit = -1
            isSingleLine = true
            isFocusable = true
            isFocusableInTouchMode = true
            setHorizontallyScrolling(true)
            setLayerType(View.LAYER_TYPE_HARDWARE,null)
            requestFocus()


        }


    }






     private  fun uriForeground(x: String, y:Long) {

        if (mediaPlayer!!.isPlaying) {

            manager.notify(66,fromUriNotification(x, realArtist, R.drawable.round_pause_24))


        }else {

            manager.notify(66, fromUriNotification(x, realArtist, R.drawable.notiplayy))

        }




    }

    private fun replayAfterDone(){

            handler.removeCallbacksAndMessages(null)

        if (fmPlayer!!.isPlaying) {
                    fmPlayer!!.release()

                }
                stopVisualizer()
                recentPlayer = false
                executorMaster = false
                masterPlayer = false
                masterCheen = false
                shouldChange = true
                mustRepeat = false
                visualizerOn = false
                playMusicFromUri(urlPlay2!!,titleUri!!,artistUri!!)
                hmmmLater()


    }
    @SuppressLint("SuspiciousIndentation")
    fun playMusicFromUri(uri: Uri, v:String?, x:String?){
        GlobalScope.launch (Dispatchers.IO){
            isRemoteViewTrue = false
            handler.removeCallbacksAndMessages(null)
            withContext(Dispatchers.Main){

                // re init
                title = v
                urlPlay = uri
                urlPlay2 = uri
              //  artist = x
                titleUri = v
                artistUri = x
                uriPlaying = true

                sendPlayBackStatus("HIDE")


                mediaPlayer?.release()
                mediaPlayer = null
                handler.removeCallbacksAndMessages(null)


                if (fmPlayer!!.isPlaying) {
                    fmPlayer!!.release()


                }
                if (equalizerOn == true) {
                    bassBoost?.release()
                    bassBoost = null
                    equalizer?.release()
                    equalizer = null

                }

                mediaPlayer = ExoPlayer.Builder(this@MusicService).build()
                val mediaItem = MediaItem.fromUri(uri)
                ismPlaying = true
                mainPlayer = false
                urlPlay = uri
                mediaPlayer?.apply {
                    setMediaItem(mediaItem)
                    prepare()

                    addListener(object : Player.Listener {
                        @SuppressLint("SourceLockedOrientationActivity")
                        override fun onPlaybackStateChanged(playbackState: Int) {
                            when (playbackState) {

                                Player.STATE_READY -> {
                                    bb = true
                                    masterPlayer = true
                                    ready = true
                                    rotateMaster = true
                                    playWhenReady = true

                                    uriForeground(title!!,artist!!)
                                    totalDuration()
                                    titlepp(title!!)
                                    sendArtist()
                                    updateSeekBar()
                                    equalizerLoader()
                                    if (!executorMaster){
                                        setThemLater()

                                    }
                                    if (rotateMaster){
                                        sendPlayBackStatus("PLAY")
                                        sendcdStatus("CD")
                                        sendPlayBackStatus("WW")
                                    }
                                    sendPlayBackStatus("JPS")

                                }

                                Player.STATE_ENDED -> {
                                    stopVisualizer()
                                    recentPlayer = false
                                    executorMaster = false
                                    masterPlayer = false
                                    shouldChange = false
                                    ready = false

                                    visualizerOn = false
                                    ismPlaying = false
                                    sendPlayBackStatus("END")
                                    replayAfterDone()






                                }


                                Player.STATE_BUFFERING -> {

                                }

                                Player.STATE_IDLE -> {

                                }
                            }
                        }


                    })


                }

            }

        }


    }
    private fun fromUriNotification(title: String, art: String, h: Int): Notification {
        val intent = Intent(this,MusicPlayerActivity::class.java)
        // flags
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_IMMUTABLE
        } else {
            0
        }

        val broadCastFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }


        val pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)
        val pausRadio = PendingIntent.getBroadcast(this, 0, Intent("URI_PLAY"), broadCastFlags)
        val rewind =
            PendingIntent.getBroadcast(this, 0, Intent("REWIND"), broadCastFlags)
        val forward =
            PendingIntent.getBroadcast(this, 0, Intent("FORWARD"), broadCastFlags)





        return NotificationCompat.Builder(this, "ts")
            .setContentTitle(title)
            .setContentText(art)
            .setSmallIcon(R.drawable.audioin)
            .setLargeIcon(BitmapFactory.decodeResource(resources, setURlRadio()))
            .setContentIntent(pendingIntent)
            .addAction(R.drawable.round_replay_10_24,"Rewind",rewind)
            .addAction(h, "Pause", pausRadio)
            .addAction(R.drawable.round_forward_10_24,"Forward",forward)
            .setStyle(MediaStyle().setShowActionsInCompactView(0,1,2))
            .build()
    }



    private fun moveToRecentPosition(where: Long){
        mediaPlayer!!.seekTo(where)
        postionMover = false



    }

    private fun initializeDb(){
      if(!i){
          val factory = AllViewHolderFactory(applicationContext)
          val provider = ViewModelProvider(viewModeStore,factory)
          allViewHolder = provider[AllViewHolder::class.java]
          i = true

      }else{
          fetchPlaylist()
          fetchMovies()


      }



    }
    // random
    private fun randomLong(min:Long=1000,max:Long=2000):Long{
        require(min<max){"min should be less than max"}
        return (min..max).random()
    }



    fun createPlaylist(names: String){

        val schedulers = Executors.newSingleThreadScheduledExecutor()
        schedulers.schedule({
            val dd:Long = randomLong()
            val playlist = Playlist(playlistId =dd , nameP = names)
            allViewHolder.createPlaylist(playlist)
            schedulers.shutdown()

        },0,TimeUnit.SECONDS)






    }

    private  fun getVideoTitle(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Video.Media.TITLE)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                return text
            }
            it.close()
        }
        return null



    }

    private  fun getVideoDuration(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Video.Media.DURATION)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION))
                return text
            }
            it.close()
        }
        return null



    }

    private  fun getVideoHeight(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Video.Media.HEIGHT)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT))
                return text
            }
            it.close()
        }
        return null



    }

    private  fun getVideoResolution(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Video.Media.RESOLUTION)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()) {
                return it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.RESOLUTION))
            }
            it.close()
        }
        return null



    }

    private  fun getVideoSize(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Video.Media.SIZE)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()) {
                return it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE))
            }
            it.close()
        }
        return null



    }

    private  fun getVideoId(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Video.Media._ID)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()) {
                return it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
            }
            it.close()
        }
        return null



    }

    private  fun getVideoPath(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Video.Media.DATA)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()) {
                return it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
            }
            it.close()
        }
        return null



    }
    fun createMovieHandler(uri: Uri?,lastDuration:Long){
        val context:Context = this@MusicService
        GlobalScope.launch (Dispatchers.IO){

            val videoId = uri?.let { getVideoId(context, it) }
            val path = uri?.let { getVideoPath(context,it) }
            val title = uri?.let { getVideoTitle(context,it) }
            val size  = uri?.let { getVideoSize(context,it) }
            val resolution = uri?.let { getVideoResolution(context,it) }
            val duration = uri?.let { getVideoDuration(context,it) }
            val lastD = lastDuration
            val height = uri?.let { getVideoHeight(context,it) }

            withContext(Dispatchers.Main){
                if (videoId!=null&&path!=null&&
                    title!=null&&size!=null&&resolution!=null&&duration!=null&&
                    lastD!=null&&height!=null
                    ){

                    createMove(videoId,path,title,size,resolution,duration,lastD,height)
                }


            }
        }

    }

    // create movie
    private fun createMove(
        videoID:Long,
        path:String,
        title: String,
        size:Long,
        resolution:Long,
        duration:Long,
        lastDuration:Long,
        height:Long

    ){
        val schedulers = Executors.newSingleThreadScheduledExecutor()
        schedulers.schedule({
            val movie = Movie(
                id = videoID,
                path = path,
                title = title,
                size = size,
                resolution = resolution,
                duration = duration,
                lastDuration = lastDuration,
                height = height


            )
            allViewHolder.createMovie(movie)
            schedulers.shutdown()

        },0,TimeUnit.SECONDS)


    }
    //  get video uri
    private fun getVideoUri22(filePath: String): Uri? {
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
                return Uri.withAppendedPath(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,id.toString())

            }
            cursor.close()

        }

        return  null
    }
    // fetch movies
    fun fetchMovies() {
        allViewHolder.movies.observe(this) {movies ->

            val columns = arrayOf(
                "id",
                "path",
                "title",
                "size",
                "resolution",
                "duration",
                "lastDuration",
                "height"

                )
            movieCursor = MatrixCursor(columns)

            movies?.let {
                for (song in it) {
                    val safeToEnter = getVideoUri22(song.path)
                    if (safeToEnter!=null){
                        movieCursor.addRow(arrayOf(
                            song.id,
                            song.path,
                            song.title,
                            song.size,
                            song.resolution,
                            song.duration,
                            song.lastDuration,
                            song.height

                          ))

                    }




                }

                changeMoviesToCursor(movieCursor)
            }
        }


    }

    private fun changeMoviesToCursor(matrixCursor: MatrixCursor){
        inMovieRows.clear()
        GlobalScope.launch (Dispatchers.IO){
            matrixCursor.let {
                if (it.moveToFirst()){
                    do {
                        val id = it.getLong(it.getColumnIndexOrThrow("id"))
                        val path = it.getString(it.getColumnIndexOrThrow("path"))
                        val titleTo = it.getString(it.getColumnIndexOrThrow("title"))
                        val size = it.getLong(it.getColumnIndexOrThrow("size"))
                        val duration = it.getLong(it.getColumnIndexOrThrow("duration"))
                        val lastDuration = it.getLong(it.getColumnIndexOrThrow("lastDuration"))
                        val resolution = it.getLong(it.getColumnIndexOrThrow("resolution"))
                        val height = it.getLong(it.getColumnIndexOrThrow("height"))
                        val pf = it.position+1
                        val realPosition = it.position
                        val contentUri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,id)

                        val newMovie = InMovieList().apply {
                            postionX = pf
                            pathX = path
                            idX = id
                            titleX = titleTo
                            sizeX = size
                            durationX = duration
                            resolutionX = resolution
                           lastDurationX = lastDuration
                            realPositionX = realPosition
                            heightX = height
                            imgPath = contentUri
                        }
                        inMovieRows.add(newMovie)
                    }while (it.moveToNext())


                }
            }


            withContext(Dispatchers.Main){
                sendPlayBackStatus("SHOWTIME")

            }
        }




    }


    fun setUpRecyclerForHistory(
        recyclerView: RecyclerView,
       linearLayout: LinearLayout,
        video: Video

    ){
        if (movieCursor.count==0){
            linearLayout.visibility = View.GONE

        }else{
            linearLayout.visibility = View.VISIBLE
            val adapter = VideoHistoryAdapter(video,this,inMovieRows)
            recyclerView.adapter = adapter
            recyclerView.layoutManager = LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false)


        }





    }
    fun setUpRecyclerRecent(
        recyclerView: RecyclerView,
        linearLayout: LinearLayout,
        videoRecentPlayedFragment: VideoRecentPlayedFragment

    ){
        if (movieCursor.count==0){
            linearLayout.visibility = View.VISIBLE

        }else{
            linearLayout.visibility = View.GONE
            val adapter = VideoRecentAdapter(this,inMovieRows,videoRecentPlayedFragment)
            recyclerView.adapter = adapter
            recyclerView.layoutManager = LinearLayoutManager(this)

        }





    }
    fun waitSecondRecent(name:String){
        val schedulers = Executors.newSingleThreadScheduledExecutor()
        schedulers.schedule({
            val dd:Long = randomLong()
            val playlist = Playlist(playlistId =dd , nameP = name)
            allViewHolder.createPlaylist(playlist)
            schedulers.shutdown()

                            },0,TimeUnit.SECONDS)





    }



    private fun fetchPlaylist() {
        allViewHolder.playlists.observe(this) { playlists ->
            val columns = arrayOf("id", "name", "createdAt")
            val cursor = MatrixCursor(columns)
            playlists?.let {
                for (playlist in it) {

                    cursor.addRow(arrayOf(playlist.playlistId, playlist.nameP, playlist.createdAt))


                }
                changeToCursor(cursor)

            }
        }
    }

 fun fetchSongs(name:String) {
     allViewHolder.bringAllSongsByPlaylist(name).observe(this) { songs ->

                val columns = arrayOf(
                    "id",
                    "path",
                    "playlistName",
                    "createdAt",
                    "size",
                    "duration",
                    "artist",
                    "title",
                    "album"

                )
                cursorRecent = MatrixCursor(columns)

                songs?.let {
                    for (song in it) {
                        val safeToEnter = getAudioUri(song.path)
                        if (safeToEnter!=null){
                            cursorRecent.addRow(arrayOf(
                                song.id,
                                song.path,
                                song.nameP,
                                song.createdAt,
                                song.size,
                                song.duration,
                                song.artist,
                                song.title,
                                song.album))

                        }




                    }

                    changeSongsToCursor(cursorRecent)
                }
            }







    }
    @SuppressLint("SuspiciousIndentation")

    private fun changeSongsToCursor(matrixCursor: MatrixCursor){
       inPlaylistRows.clear()
        GlobalScope.launch (Dispatchers.IO){
            matrixCursor.let {
                if (it.moveToFirst()){
                    do {
                        val id = it.getLong(it.getColumnIndexOrThrow("id"))
                        val path = it.getString(it.getColumnIndexOrThrow("path"))
                        val playListID = it.getString(it.getColumnIndexOrThrow("playlistName"))
                        val createdAt2 = it.getLong(it.getColumnIndexOrThrow("createdAt"))
                        val size = it.getLong(it.getColumnIndexOrThrow("size"))
                        val duration = it.getLong(it.getColumnIndexOrThrow("duration"))
                        val artist = it.getString(it.getColumnIndexOrThrow("artist"))
                        val title = it.getString(it.getColumnIndexOrThrow("title"))
                        val album = it.getString(it.getColumnIndexOrThrow("album"))
                        val pf = it.position+1
                        val realPosition = it.position
                        val newPlaylist = InPlayList().apply {
                            p2 = pf
                            id222 = id
                            title222 = title
                            createdAt = createdAt2
                            size22 = size
                            duration22 = duration
                            artist22 = artist
                            album222 = album
                            path22 = path
                            playListName = playListID
                            postion = realPosition
                        }

                        inPlaylistRows.add(newPlaylist)
                    }while (it.moveToNext())


                }
            }


            withContext(Dispatchers.Main){
                sendPlayBackStatus("POMBE")

            }
        }




    }

    private fun changeToCursor(matrixCursor: MatrixCursor){

        GlobalScope.launch (Dispatchers.IO){
            playListRows2.clear()
            matrixCursor.let {
                if (it.moveToFirst()){

                    do {
                        val id = matrixCursor.getLong(matrixCursor.getColumnIndexOrThrow("id"))
                        val name = matrixCursor.getString(matrixCursor.getColumnIndexOrThrow("name"))
                        val createdAt2 = matrixCursor.getLong(matrixCursor.getColumnIndexOrThrow("createdAt"))
                        val newPlaylist = PlayListInfo().apply {
                            idTT = id
                            nameTT = name
                            createdAt = createdAt2
                        }
                        playListRows2.add(newPlaylist)




                    }while (it.moveToNext())


                }
            }

            withContext(Dispatchers.Main){
                sendPlayBackStatus("POMBE")

            }
        }




    }


    @SuppressLint("SuspiciousIndentation")
    fun showResults(recyclerView: RecyclerView) {

            sendPlayBackStatus("NOEMPTY")
            val adapter = PlayListAdapter(this, playListRows2, this@MusicService)
            recyclerView.adapter = adapter
    }
    fun showPlaylistResults(recyclerView: RecyclerView,playlistMiniFragment: PlaylistMiniFragment){
        val adapter = PlaylistMiniAdapter(playListRows2,playlistMiniFragment)
        recyclerView.adapter = adapter

    }

    fun deletePlaylistStart(name: String?){
        val intent = Intent("MEDIA_PLAYER_STATUS")
        intent.putExtra("ACTION", "NNY")
        intent.putExtra("NNN",name)
        LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)
    }

    fun prepareReader(d:Long,name: String){
        val intent = Intent("MEDIA_PLAYER_STATUS")
        intent.putExtra("ACTION", "RRID")
        intent.putExtra("RRID",d)
        intent.putExtra("RRNAME",name)
        LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)

    }

    fun actaulPlaylistDelete(x:String){
        val schedulers = Executors.newSingleThreadScheduledExecutor()
        schedulers.schedule({
            allViewHolder.deletePlaylist(x)
            schedulers.shutdown()


        },0,TimeUnit.SECONDS)



    }
    // delete Playlist
    fun deleteMovie(filePath:String){
        val scheduler = Executors.newSingleThreadScheduledExecutor()
        scheduler.schedule({
                           allViewHolder.deleteMovie(filePath)
            scheduler.shutdown()


        },0,TimeUnit.SECONDS)


    }
    // add to playlist 2

    fun bringRecentsCursors():MatrixCursor{
        return cursorRecent


    }
    private fun uriOriginal(filePath: String,context: Context):Uri?{

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DATA

        )
        val selection = "${MediaStore.Audio.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor: Cursor? = context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,selection,selectionArgs,null
        )
        cursor?.let{
            if (it.moveToFirst()){
                val id = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                return ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,id)

            }
            it.close()

        }

        return  null
    }

//  duration
    private  fun duration(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Audio.Media.DURATION)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION))
                return text
            }
            it.close()
        }
        return null



    }
    // size
    private  fun getSize(context: Context,uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Audio.Media.SIZE)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE))
                return text
            }
            it.close()
        }
        return null



    }
    // id
    private  fun getId(context: Context,uri: Uri):Long?{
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
    // artist
    private  fun getArtist(context: Context,uri: Uri):String?{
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
    //title
    private  fun getTitle(context: Context,uri: Uri):String?{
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
    private  fun getAlbum(context: Context,uri: Uri):String?{
        val projection = arrayOf(MediaStore.Audio.Media.ALBUM)
        val cursor = context.contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM))
                return text
            }
            it.close()
        }
        return null



    }
    // wrapper add finder
    fun addToPlayList(
        id: Long,
        path: String,
        playlistName:String,
        size:Long,
        duration:Long,
        artist:String,
        title:String,
        album:String){
        val songTo = Song(id = id,
            path = path, nameP = playlistName,
            size = size, duration = duration,
            artist = artist, title = title,
            album = album

        )

        val schedulers = Executors.newSingleThreadScheduledExecutor()
        schedulers.schedule({
            allViewHolder.addSongToPlayList(songTo)
            schedulers.shutdown()


        },0,TimeUnit.SECONDS)





    }

    // add to recent
    private fun addToRecentTableDataBase(
        id: Long,
        path: String,
        createdAt:Long,
        size:Long,
        duration:Long,
        artist:String,
        title:String,
        album:String) {
        val recentToAdd = RecentTableDataBase(
            id = id,
            path =  path,
            createdAt = createdAt,
            size = size,
            duration = duration,
            artist = artist,
            title = title,
            album = album
        )
        val schedulers = Executors.newSingleThreadScheduledExecutor()
        schedulers.schedule({
            allViewHolder.addToRecentlyPlayed(recentToAdd)
            schedulers.shutdown()

                            },0,TimeUnit.SECONDS)




    }
    // saving to the recently
    private fun addSongToRecentForEveryPlay(filePath: String, context: Context) {
        val uriToSaveToRecent = uriOriginal(filePath, context)
        if (uriToSaveToRecent != null) {
            GlobalScope.launch(Dispatchers.IO) {
                val id = getId(context, uriToSaveToRecent)
                val path = filePath
                val size = getSize(context, uriToSaveToRecent)
                val duration = duration(context, uriToSaveToRecent)
                val artist = getArtist(context, uriToSaveToRecent)
                val title = getTitle(context, uriToSaveToRecent)
                val createdAt = System.currentTimeMillis()
                val album = getAlbum(context, uriToSaveToRecent)
                withContext(Dispatchers.Main) {
                    if (id!=null&&path!=null&&createdAt!=null&&size!=null&&duration!=null&&artist!=null&&title!=null&&album!=null){
                        addToRecentTableDataBase(id,path,createdAt,size,duration,artist,title,album)

                    }


                }

            }
        }
    }
    // before call
    private fun beforeCaller(filePath: String){
        addSongToRecentForEveryPlay(filePath,this)

    }
    // worker and save for every play
    private fun workerStarter(filePath: String){
        if (!uriPlaying){
            beforeCaller(filePath)

        }
    }

    //  get from recent Actual
    private fun fetchSongsForRecent2() {

        allViewHolder.recentlyPlayed.observe(this) { songs ->
            val columns = arrayOf(
                "id",
                "path",
                "createdAt",
                "size",
                "duration",
                "artist",
                "title",
                "album"

            )
            cursorRecentForPlaylist = MatrixCursor(columns)

            songs?.let {
                for (song in it) {
                    val safeToEnter = getAudioUri(song.path)
                    if (safeToEnter!=null){
                        cursorRecentForPlaylist.addRow(arrayOf(
                            song.id,
                            song.path,
                            song.createdAt,
                            song.size,
                            song.duration,
                            song.artist,
                            song.title,
                            song.album))

                    }




                }
                if (!mainPlayer){
                    if (oncechecker==false){
                        changeRecentSongsToCursor( cursorRecentForPlaylist)
                        oncechecker = true

                    }


                }

            }
        }
    }




    private fun changeRecentSongsToCursor(matrixCursor: MatrixCursor){
        recentRows.clear()
        GlobalScope.launch (Dispatchers.IO){
            matrixCursor.let {
                if (it.moveToFirst()){
                    do {
                        val path = it.getString(it.getColumnIndexOrThrow("path"))
                        val id = it.getLong(it.getColumnIndexOrThrow("id"))

                        val createdAt2 = it.getLong(it.getColumnIndexOrThrow("createdAt"))
                        val size = it.getLong(it.getColumnIndexOrThrow("size"))
                        val duration = it.getLong(it.getColumnIndexOrThrow("duration"))
                        val artist = it.getString(it.getColumnIndexOrThrow("artist"))
                        val title = it.getString(it.getColumnIndexOrThrow("title"))
                        val album = it.getString(it.getColumnIndexOrThrow("album"))
                        val pf = it.position+1
                        val realPosition = it.position
                        val recentRow = RecenttRows().apply {
                            p2 = pf
                            id222 = id
                            title222 = title
                            createdAt = createdAt2
                            size22 = size
                            duration22 = duration
                            artist22 = artist
                            album222 = album
                            path22 = path
                            postion = realPosition
                        }
                        recentRows.add(recentRow)
                    }while (it.moveToNext())


                }
            }
            val saved = getSaveEveryPlay()

            withContext(Dispatchers.Main){
                matrixCursor.let {
                    if (saved!=null){
                        it.moveToPosition(saved)
                        recentPlayLogic222(matrixCursor)
                    }
                }
            }
        }

    }

    //  bring the actual

    fun bringTheActaulRecentPlaylist():MatrixCursor{
        return cursorRecentForPlaylist

    }

    @SuppressLint("SetTextI18n")
    fun showResultsForSongs(recyclerView: RecyclerView,
                            context: Context,
                            playListReader: PlayListReader,
                            textView: TextView,
                            swipeRefreshLayout: SwipeRefreshLayout,
                            main: LinearLayout,
                            loader:LinearLayout,
                            floatingActionButton:LinearLayout,
                            name:String

    ){
        if (name=="Recently played"){
            val adapter = InPlaylistAdapterTrueForRecent(floatingActionButton,
                name,playListReader,context,recentRows)
            recyclerView.layoutManager = LinearLayoutManager(context)
            recyclerView.adapter = adapter
            textView.text = "${recentRows.size} songs"
            swipeRefreshLayout.isRefreshing = false
            loader.visibility = View.GONE
            main.visibility = View.VISIBLE



        }else{
            val adapter = InPlaylistAdapterTrue(floatingActionButton,
                name,playListReader,context,inPlaylistRows)
            recyclerView.layoutManager = LinearLayoutManager(context)
            recyclerView.adapter = adapter
            textView.text = "${inPlaylistRows.size} songs"
            swipeRefreshLayout.isRefreshing = false
            loader.visibility = View.GONE
            main.visibility = View.VISIBLE


        }





    }


    private fun playMusic(scursor: Cursor) {
        mainPlayer = true
        masterCheen = false
        GlobalScope.launch (Dispatchers.IO){
            sendPlayBackStatus("MAJOREND")
            isRemoteViewTrue = false
            handler.removeCallbacksAndMessages(null)
            withContext(Dispatchers.Main){
                uriPlaying = false
                recentPlaying = false
                cursor = scursor
                val filePath = scursor.getString(scursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA))
                pathToBeSaved = filePath
                title = scursor.getString(scursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE))
                artist = scursor.getLong(scursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE))

                songID = scursor.getLong(scursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                saveSongId()
                val audioUri = getAudioUri(filePath)
                if (audioUri!=null) {
                    mediaPlayer?.release()
                    mediaPlayer = null

                    stopVisualizer()
                    if (equalizerOn == true) {
                        bassBoost?.release()
                        bassBoost = null
                        equalizer?.release()
                        equalizer = null

                    }

                    if (fmPlayer!!.isPlaying) {
                        fmPlayer!!.release()


                    }

                    mediaPlayer = ExoPlayer.Builder(this@MusicService).build()
                    val mediaItem = MediaItem.fromUri(audioUri)
                    ismPlaying = true
                    comboCaller(audioUri)
                    mediaPlayer?.apply {
                        setMediaItem(mediaItem)
                        prepare()

                        addListener(object : Player.Listener {
                            @SuppressLint("SourceLockedOrientationActivity")
                            override fun onPlaybackStateChanged(playbackState: Int) {
                                when (playbackState) {

                                    Player.STATE_READY -> {
                                        equalizerLoader()
                                        masterPlayer = true
                                        bb = true
                                        ready = true
                                        rotateMaster = true
                                        playWhenReady = true
                                        sendSongID2()
                                        totalDuration()
                                        titlepp(title!!)
                                        sendArtist()
                                        workerStarter(filePath)
                                        saveForEveryPlay(filePath)
                                        if (rotateMaster){
                                            sendPlayBackStatus("PLAY")
                                            sendcdStatus("CD")
                                            sendPlayBackStatus("WW")
                                        }
                                        setSpeedAndPitch(musicSpeed,musicPitch)
                                        if (!executorMaster){
                                            setThemLater()
                                        }
                                        foreGroundLogic(mediaPlayer!!.duration)
                                        hmm()
                                    }

                                    Player.STATE_ENDED -> {

                                        stopVisualizer()
                                        rotateMaster = false
                                        recentPlayer=false
                                        executorMaster = false
                                        masterPlayer = false
                                        shouldChange = false
                                        ready = false
                                        songID = null
                                        visualizerOn = false
                                        if (mustRepeat == true) {
                                            ismPlaying = false
                                            sendPlayBackStatus("END")
                                            moveToPositionNeeded(repeatStation!!)


                                        } else {
                                            ismPlaying = false
                                            sendPlayBackStatus("END")
                                            myNext()
                                        }
                                    }


                                    Player.STATE_BUFFERING -> {

                                    }

                                    Player.STATE_IDLE -> {

                                    }
                                }
                            }

                        })


                    }

                } else {
                    next()

                }
            }






        }


    }
    fun playlistMusicPlayer(scursor: MatrixCursor) {
        GlobalScope.launch (Dispatchers.IO){
            isRemoteViewTrue = false
            masterCheen =  false
            handler.removeCallbacksAndMessages(null)
            withContext(Dispatchers.Main){
                recentPlaying = true
                uriPlaying = false
                mainPlayer = false
                recentCursor = scursor
                val filePath = scursor.getString(scursor.getColumnIndexOrThrow("path"))
                pathToBeSaved = filePath
                title = scursor.getString(scursor.getColumnIndexOrThrow("title"))
                artist = scursor.getLong(scursor.getColumnIndexOrThrow("size"))
                songID = scursor.getLong(scursor.getColumnIndexOrThrow("id"))
                val audioUri = getAudioUri(filePath)

                saveSongId()
                if (audioUri!=null) {
                    mediaPlayer?.release()
                    mediaPlayer = null
                    stopVisualizer()
                    if (equalizerOn == true) {
                        bassBoost?.release()
                        bassBoost = null
                        equalizer?.release()
                        equalizer = null

                    }

                    if (fmPlayer!!.isPlaying) {
                        fmPlayer!!.release()


                    }

                    mediaPlayer = ExoPlayer.Builder(this@MusicService).build()
                    val mediaItem = MediaItem.fromUri(audioUri)
                    comboCaller(audioUri)
                    ismPlaying = true
                    mediaPlayer?.apply {
                        setMediaItem(mediaItem)
                        prepare()


                        addListener(object : Player.Listener {
                            @SuppressLint("SourceLockedOrientationActivity")
                            override fun onPlaybackStateChanged(playbackState: Int) {
                                when (playbackState) {
                                    Player.STATE_READY -> {

                                        equalizerLoader()
                                        masterPlayer = true
                                        bb = true
                                        ready = true
                                        rotateMaster = true
                                        playWhenReady = true
                                        sendSongID2()
                                        totalDuration()
                                        titlepp(title!!)
                                        sendArtist()
                                        if (rotateMaster){
                                            sendPlayBackStatus("PLAY")
                                            sendcdStatus("CD")
                                            sendPlayBackStatus("WW")
                                        }
                                        workerStarter(filePath)
                                        saveForEveryPlay(filePath)
                                        setSpeedAndPitch(musicSpeed,musicPitch)
                                        if (!executorMaster){
                                            setThemLater()
                                        }
                                        foreGroundLogic(mediaPlayer!!.duration)
                                        hmm()
                                    }

                                    Player.STATE_ENDED -> {

                                        stopVisualizer()
                                        rotateMaster = false
                                        recentPlayer=false
                                        executorMaster = false
                                        masterPlayer = false
                                        shouldChange = false
                                        ready = false
                                        songID = null
                                        visualizerOn = false
                                        if (mustRepeat == true) {
                                            ismPlaying = false
                                            sendPlayBackStatus("END")
                                            moveToPositionNeeded(repeatStation!!)


                                        } else {
                                            ismPlaying = false
                                            sendPlayBackStatus("END")
                                            myNext()
                                        }
                                    }


                                    Player.STATE_BUFFERING -> {

                                    }

                                    Player.STATE_IDLE -> {

                                    }
                                }
                            }

                        })


                    }

                } else {
                    next()

                }
            }






        }


    }
    private fun recentPlayLogic222(scursor: MatrixCursor, from: String="recent"){
        if (!mainPlayer){
            GlobalScope.launch (Dispatchers.IO){
                isRemoteViewTrue = false
                masterCheen = false
                handler.removeCallbacksAndMessages(null)
               val where = getTheSavedOnExit()

                withContext(Dispatchers.Main){
                    recentPlaying = true
                    uriPlaying = false
                    mainPlayer = false
                    recentCursor = scursor
                    val filePath = scursor.getString(scursor.getColumnIndexOrThrow("path"))
                    pathToBeSaved = filePath
                    title = scursor.getString(scursor.getColumnIndexOrThrow("title"))
                    artist = scursor.getLong(scursor.getColumnIndexOrThrow("size"))
                    songID = scursor.getLong(scursor.getColumnIndexOrThrow("id"))
                    val audioUri = getAudioUri(filePath)
                    if (audioUri!=null) {
                        mediaPlayer?.release()
                        mediaPlayer = null
                        stopVisualizer()
                        if (equalizerOn) {
                            bassBoost?.release()
                            bassBoost = null
                            equalizer?.release()
                            equalizer = null

                        }

                        if (fmPlayer!!.isPlaying) {
                            fmPlayer!!.release()


                        }

                        mediaPlayer = ExoPlayer.Builder(this@MusicService).build()
                        val mediaItem = MediaItem.fromUri(audioUri)
                        comboCaller(audioUri)
                        ismPlaying = true
                        mediaPlayer?.apply {
                            setMediaItem(mediaItem)
                            prepare()
                            if (postionMover){
                                moveToRecentPosition(where)

                            }


                            addListener(object : Player.Listener {
                                @SuppressLint("SourceLockedOrientationActivity")
                                override fun onPlaybackStateChanged(playbackState: Int) {
                                    when (playbackState) {

                                        Player.STATE_READY -> {
                                            if (recentComerMentor){
                                                sendPlayBackStatus("PAUSE")
                                                recentComerMentor = false
                                                masterPlayer = true
                                                bb = true
                                                ready = true
                                                sendSongID2()
                                                totalDuration()
                                                titlepp(title!!)
                                                sendArtist()
                                                equalizerLoader()
                                                if (!executorMaster){
                                                    setThemLater()
                                                }

                                                saveForEveryPlay(filePath)
                                                setSpeedAndPitch(musicSpeed,musicPitch)

                                                foreGroundLogic(mediaPlayer!!.duration)

                                            }else{
                                                masterPlayer = true
                                                bb = true
                                                ready = true
                                                playWhenReady = true
                                                sendSongID2()
                                                totalDuration()
                                                titlepp(title!!)
                                                sendArtist()
                                                equalizerLoader()
                                                if (!executorMaster){
                                                    setThemLater()
                                                }

                                                saveForEveryPlay(filePath)
                                                setSpeedAndPitch(musicSpeed,musicPitch)

                                                rotateMaster = true
                                                if (rotateMaster){
                                                    sendPlayBackStatus("PLAY")
                                                    sendcdStatus("CD")
                                                    sendPlayBackStatus("WW")
                                                    foreGroundLogic(mediaPlayer!!.duration)
                                                }


                                            }
                                            hmm()

                                        }

                                        Player.STATE_ENDED -> {
                                            stopVisualizer()
                                            recentPlayer = false
                                            executorMaster = false
                                            masterPlayer = false
                                            shouldChange = false
                                            ready = false
                                            songID = null
                                            visualizerOn = false

                                            if (mustRepeat == true) {
                                                ismPlaying = false
                                                sendPlayBackStatus("END")
                                                moveToPositionNeeded(repeatStation!!)

                                            } else {
                                                ismPlaying = false
                                                sendPlayBackStatus("END")
                                                myNext()

                                            }


                                        }


                                        Player.STATE_BUFFERING -> {

                                        }

                                        Player.STATE_IDLE -> {

                                        }
                                    }
                                }

                            })







                        }

                    } else {
                        myNext()

                    }



                }

            }

        }



    }
    @SuppressLint("SuspiciousIndentation")
    fun meLater(){
        postionMover = true
        recentComerMentor = true
        fetchSongsForRecent2()
    }



    private fun saveForEveryPlay(filePath: String){
        val s = getSharedPreferences("songsplays",Context.MODE_PRIVATE).edit()
        s.putString("songsplay",filePath)
        s.apply()
    }

    private fun getSaveEveryPlay():Int?{
        val s = getSharedPreferences("songsplays",Context.MODE_PRIVATE)
        val path = s.getString("songsplay","nn")

         val itsUri = getAudioUri(path!!)
        if (itsUri!=null){
            if (path!="nn"){
                val x = recentRows.find { it.path22== path}

                if (x != null) {
                    return x.postion
                }

            }


        }
        return null


    }
    // where save
    @SuppressLint("SuspiciousIndentation")
    private fun saveForExit(where:Long){

        val s = getSharedPreferences("wheres",Context.MODE_PRIVATE).edit()
            s.putLong("where",where)
            s.apply()


    }

    // get saved
    private fun getTheSavedOnExit():Long{
        val s = getSharedPreferences("wheres",Context.MODE_PRIVATE)
      return   s.getLong("where",0)

    }

    private fun setSpeedAndPitch(speed:Float,pitch:Float){
        val parameters = PlaybackParameters(speed,pitch)
        mediaPlayer!!.playbackParameters = parameters

    }
     fun increaseSpeedFromNotification(){
         val maxSpeed= 3.0f
        val step = 0.5f
        val  currentSpeed = mediaPlayer!!.playbackParameters.speed
        val newSpeed = if(currentSpeed < maxSpeed){
            currentSpeed + step
        }else{
            maxSpeed
        }
        setMusicSpeed(newSpeed)

    }
     fun decreaseSpeedFromNotification(){
        val maxSpeed= 0.5f
        val step = 0.5f
        val  currentSpeed = mediaPlayer!!.playbackParameters.speed
        val newSpeed = if(currentSpeed > maxSpeed){
            currentSpeed - step
        }else{
            1.5f
        }
        setMusicSpeed(newSpeed)

    }
    fun decreasePitchFromNotification(){
        val maxSpeed= 0.5f
        val step = 0.5f
        val  currentSpeed = mediaPlayer!!.playbackParameters.pitch
        val newSpeed = if(currentSpeed > maxSpeed){
            currentSpeed - step
        }else{
            1.5f
        }
        setMusicPitch(newSpeed)

    }

    fun increasePitchFromNotification(){
        val maxSpeed= 3.0f
        val step = 0.5f
        val  currentSpeed = mediaPlayer!!.playbackParameters.pitch
        val newSpeed = if(currentSpeed < maxSpeed){
            currentSpeed + step
        }else{
            maxSpeed
        }
        setMusicPitch(newSpeed)

    }
    private fun getThePitchLevel():String{
        val  currentSpeed = mediaPlayer!!.playbackParameters.pitch
        return when(currentSpeed){
            0.5f-> "0.5X"
            1.0f-> "1X"
            1.5f-> "1.5X"
            2.0f-> "2X"
            2.5f-> "2.5X"
            3f-> "3X"
            else->"XX"

        }


    }
    private fun getTheSpeedLevel():String{
        val  currentSpeed = mediaPlayer!!.playbackParameters.speed
        return when(currentSpeed){
            0.5f-> "0.5X"
            1.0f-> "1X"
            1.5f-> "1.5X"
            2.0f-> "2X"
            2.5f-> "2.5X"
            3f-> "3X"
            else->"XX"

        }


    }
  fun setMusicSpeed(speed: Float){
        musicSpeed = speed
        setSpeedAndPitch(musicSpeed,musicPitch)
        afterEveryCall()
    }

    fun setMusicPitch(pitch: Float) {
        musicPitch = pitch
        setSpeedAndPitch(musicSpeed,musicPitch)
        afterEveryCall()

    }





    private fun sendSongId(uri: Uri,context: Context):Long?{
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

    private fun uriOriginal22(filePath: String): Uri?{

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


    fun deleteSong(playlistName: String,uri: Uri){
        GlobalScope.launch (Dispatchers.IO){

            val id = sendSongId(uri,this@MusicService)
            withContext(Dispatchers.Main){
                val schedulers = Executors.newSingleThreadScheduledExecutor()
                schedulers.schedule({
                    if (id != null) {
                        allViewHolder.deleteSong(playlistName,id)
                    }


                                    },0,TimeUnit.SECONDS)

                schedulers.shutdown()

            }
        }

    }

    private val fileSizeLoggerRunnable = object :Runnable{
        override fun run() {
            recordingFiles?.let { logFileSize(it) }
            recordingHandler.postDelayed(this,1000)
        }

    }
    private fun recordingTitle(x:String){
        GlobalScope.launch (Dispatchers.IO){
            val intent = Intent("MEDIA_PLAYER_STATUS")
            intent.putExtra("ACTION", "FTITLE")
            intent.putExtra("FTITLE", x)
            LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)
            withContext(Dispatchers.Main){}
        }



    }
    @SuppressLint("SuspiciousIndentation")
    private fun logFileSize(file: File){
        GlobalScope.launch (Dispatchers.IO){
            if (file.exists()){
                val s = file.length()
                val intent = Intent("MEDIA_PLAYER_STATUS")
                intent.putExtra("ACTION", "FSIZE")
                intent.putExtra("FSIZE", s)
                LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)
            }
            withContext(Dispatchers.Main){}
        }

    }



    fun startRecording(){
        recordingHandler.removeCallbacksAndMessages(null)
        GlobalScope.launch (Dispatchers.IO){
            isRecording = true
            val directory = getExternalFilesDir(Environment.DIRECTORY_MUSIC)
            val t = "Media_pro_${convertToFromEpoch(System.currentTimeMillis())}"
            recordingTitle = t
            outPutFile = File.createTempFile(t,".m4a",directory)
            recordingFiles = outPutFile
            withContext(Dispatchers.Main){
                sendPlayBackStatus("RECORDING")
                recordManager.notify(1001, createRecordingNotification(t,"from microphone"))
                mediaRecorder = MediaRecorder().apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                    setAudioEncodingBitRate(128000)
                    setAudioSamplingRate(44100)
                    setOutputFile(outPutFile?.absolutePath)
                    prepare()
                    start()
                }
                recordingTitle(t)
                startTime = System.currentTimeMillis()

                recordingHandler.post(fileSizeLoggerRunnable)



            }
        }
    }

    fun showIfRecording(){

        GlobalScope.launch (Dispatchers.IO){
            recordingHandler.removeCallbacksAndMessages(null)

            withContext(Dispatchers.Main){
                recordingTitle(recordingTitle)
                sendPlayBackStatus("RECORDING")
                recordingHandler.post(fileSizeLoggerRunnable)

            }
        }

    }


    fun stopRecording(){
        GlobalScope.launch (Dispatchers.IO){
            recordingHandler.removeCallbacksAndMessages(null)
            withContext(Dispatchers.Main){
                if (isRecording){
                    mediaRecorder.apply {
                        stop()
                        reset()
                        release()

                    }
                    sendPlayBackStatus("STOPRECORDING")
                    isRecording = false
                    recordManager.cancel(1001)
                    saveToMs(outPutFile!!,this@MusicService)



                }

            }
        }



    }


    private fun convertToFromEpoch(x:Long):String{
        val dateInMills = x*1000
        val date = Date(dateInMills)
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        return dateFormat.format(date)
    }

    private fun saveToMs(audioFile:File, context: Context){
      sendPlayBackStatus("SAVING")
        val ellapsed = System.currentTimeMillis()-startTime

        GlobalScope.launch (Dispatchers.IO){

            val values = ContentValues().apply {
                put(MediaStore.Audio.Media.TITLE, recordingTitle)
                put(MediaStore.Audio.Media.DISPLAY_NAME, audioFile.name)
                put(MediaStore.Audio.Media.MIME_TYPE, "audio/mp4")
                put(MediaStore.Audio.Media.DATE_ADDED, System.currentTimeMillis() / 1000)
                put(MediaStore.Audio.Media.ALBUM,"MediaPro Converter")
                put(MediaStore.Audio.Media.DURATION,ellapsed)
                put(MediaStore.Audio.Media.IS_MUSIC,true)
                put(MediaStore.Audio.Media.SIZE,audioFile.length())
                if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){

                    put(MediaStore.Audio.Media.RELATIVE_PATH,Environment.DIRECTORY_MUSIC)
                }else{
                    put(MediaStore.Audio.Media.DATA,audioFile.absolutePath)
                }
            }

            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,values)

            if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){
                val outPut = resolver.openOutputStream(uri!!)
                val inPut = audioFile.inputStream()
                IOUtils.copy(inPut,outPut)

            }

            MediaScannerConnection.scanFile(context,
                arrayOf(audioFile.absolutePath),
                arrayOf("audio/mp4")){path,url->
                recordingTitle(path)
                if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q){
                    /// delete from the
                if (outPutFile?.exists() == true){
                    outPutFile?.delete()
                }

                }





            }
            withContext(Dispatchers.Main){

                sendPlayBackStatus("SAVED")





            }

        } }




    private fun createRecordingChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("rs", "rs", NotificationManager.IMPORTANCE_LOW)
            recordManager = this.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            recordManager.createNotificationChannel(channel)
        }
    }

    private fun createRecordingNotification(title: String, art: String): Notification {
        val intent = Intent(this, MainActivity::class.java)
        // flags
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_IMMUTABLE
        } else {
            0
        }
        val broadCastFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }
        val stopRecording =
            PendingIntent.getBroadcast(this, 0, Intent("STOP_RECORDING"), broadCastFlags)

        val pendingIntent = PendingIntent.getActivity(this, 0, intent, flags)
        return NotificationCompat.Builder(this, "rs")
            .setContentTitle(title)
            .setContentText(art)
            .setSmallIcon(R.drawable.recod)
            .setLargeIcon(BitmapFactory.decodeResource(resources, R.drawable.prof))
            .setContentIntent(pendingIntent)
            .addAction(R.drawable.stpp, "Pause",stopRecording)
            .setStyle(MediaStyle().setShowActionsInCompactView(0))
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun  exitRecording(){
        if (isRecording){
            recordManager.cancel(1001)
        }

    }



     fun determineVideoPlaybackSpeed(speed:String){

             val intent = Intent("MEDIA_PLAYER_STATUS")
             intent.putExtra("ACTION", "VSPEED")
             intent.putExtra("VSPEED", speed)
             LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)


     }
    fun determineVideoPlaybackPitch(pitch:String){

            val intent = Intent("MEDIA_PLAYER_STATUS")
            intent.putExtra("ACTION", "VPITCH")
            intent.putExtra("VPITCH", pitch)
            LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)


    }


    fun sendSizeOfVideo(size:String){
        val intent = Intent("MEDIA_PLAYER_STATUS")
        intent.putExtra("ACTION", "ss")
        intent.putExtra("ss",size)
        LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)

    }
    fun connected(){
        isConnected = true
        val intent = Intent("MEDIA_PLAYER_STATUS")
        intent.putExtra("ACTION", "ads")
        intent.putExtra("ads","ads")
        LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)
    }
    fun disConnected(){
        isConnected = false
        val intent = Intent("MEDIA_PLAYER_STATUS")
        intent.putExtra("ACTION", "hideads")
        intent.putExtra("hideads","hideads")
        LocalBroadcastManager.getInstance(this@MusicService).sendBroadcast(intent)
    }

     fun playAds(adView: AdView){
        GlobalScope.launch (Dispatchers.IO){
            val adRequest = AdRequest.Builder().build()

            withContext(Dispatchers.Main){
                adView.visibility = View.VISIBLE
                adView.loadAd(adRequest)

            }


        }



    }
     fun hideAds(adView: AdView){
        adView.visibility = View.GONE

    }
    fun fileErrorHandler(context: Context){
        Toast.makeText(context,"File is error occurred", Toast.LENGTH_SHORT).show()

    }




























}














































































