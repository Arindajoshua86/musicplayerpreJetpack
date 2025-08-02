@file:Suppress("DEPRECATION")

package com.example.musict

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.provider.Settings
import android.text.InputType
import android.view.OrientationEventListener
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.NumberPicker
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout
import com.google.android.exoplayer2.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CountryVideoPlayer2 : AppCompatActivity() {
    private val redBull = "https://rbmn-live.akamaized.net/hls/live/590964/BoRB-AT/master.m3u8"
    private val duchBash = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"
    private lateinit var videoView: PlayerView
    private lateinit var exoPlayer: ExoPlayer
    private lateinit var progressBar: ProgressBar
    private lateinit var pausePlay: ImageButton
    private lateinit var audioManager: AudioManager
    private lateinit var videoFill:ImageButton
    private lateinit var videoFit:ImageButton
    private lateinit var numberPicker:NumberPicker
    private lateinit var ff:NumberPicker
    private lateinit var mute:ImageButton
    private lateinit var muteOff:ImageButton
    private lateinit var title:TextView
    private lateinit var back:ImageButton
    private var handler = Handler()


    // the
    private  var myService: MusicService?=null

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
    // orientation
    private var orientationEventListener:OrientationEventListener?=null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =300
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()

        setContentView(R.layout.activity_country_video_player2)
        videoView = findViewById(R.id.countrytvs)
        progressBar = findViewById(R.id.onlineprogressbar)
        pausePlay = findViewById(R.id.onlineexopause)
        videoFill = findViewById(R.id.onlinevideofill)
        videoFit = findViewById(R.id.onlinevideofit)
        numberPicker = findViewById(R.id.onlinebrightseek)
       ff = findViewById(R.id.onlinevolMover)
        mute = findViewById(R.id.onlinemutevideo)
        muteOff = findViewById(R.id.onlinemutevideooff)
        title = findViewById(R.id.onlinevideotitlerrr)
        back = findViewById(R.id.onlinebackvideo)


        val who = intent.getIntExtra("determine",0)
        val mn = intent.getStringExtra("moviename")

        startMan(who,mn!!)






    }

    private  fun startMan(x:Int,name: String){
        when(x){
            2->{
                playerMaster(redBull,name)

            }
            1->{
                playerMaster(duchBash,name)

            }
        }



    }
    private fun playerMaster(x:String,name: String){
        exoPlayer = ExoPlayer.Builder(this).build()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        progressBar.visibility = View.VISIBLE

        makeFullScreen()

        playChannel(x,name)
        volF()
        checkUs()
    }

    private fun volF(){
        changeNumber(ff)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ff.minValue = audioManager.getStreamMinVolume(AudioManager.STREAM_MUSIC)
        }else{
            ff.minValue = 0
        }

        ff.isFocusableInTouchMode = false

        ff.maxValue = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        ff.value  = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)

        ff.setOnValueChangedListener { _, _, newVal ->
            changeNumber(ff)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, newVal,0)

        }
        ff.setOnClickListener {
            changeNumber(ff)

        }

    }


    private fun playChannel(v: String,name:String) {
        val mediaItem = MediaItem.fromUri(v)
        videoView.player = exoPlayer

        videoView.keepScreenOn = true
        orientationMaster()
        exoPlayer.apply {
            setMediaItem(mediaItem)
            prepare()


            addListener(object : Player.Listener {
                @SuppressLint("SourceLockedOrientationActivity", "ClickableViewAccessibility")
                override fun onPlaybackStateChanged(playbackState: Int) {
                    when (playbackState) {
                        Player.STATE_BUFFERING -> {


                        }

                        Player.STATE_READY -> {
                            progressBar.visibility = View.GONE
                            pausePlay.visibility = View.VISIBLE
                            pausePlay.setImageResource(R.drawable.mpauser)
                            playWhenReady = true

                            // clicks
                            mute.setOnClickListener {
                                muteForMe()
                            }
                            // un mute
                            muteOff.setOnClickListener {
                                unMuteForMe()

                            }
                            back.setOnClickListener {
                                exoPlayer.playWhenReady = true
                                videoView.player = null
                                exoPlayer.release()
                                finish()
                            }
                            pausePlay.setOnClickListener {

                                if (exoPlayer.isPlaying){
                                    exoPlayer.playWhenReady = false
                                    pausePlay.setImageResource(R.drawable.vplay)
                                    exoPlayer.playbackState

                                }else{
                                    exoPlayer.playWhenReady = true
                                    pausePlay.setImageResource(R.drawable.vpause)
                                    exoPlayer.playbackState


                                }



                            }
                            title.apply {
                                text = name
                                title.isSelected = true

                            }
                            fullScreenAgo()


                           videoFill.setOnClickListener {

                                videoFit.visibility = View.VISIBLE
                                videoFill.visibility = View.GONE
                                videoView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FILL
                            }
                            videoFit.setOnClickListener {
                                videoFit.visibility = View.GONE
                                videoFill.visibility = View.VISIBLE
                                videoView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT

                            }




                        }

                        Player.STATE_ENDED -> {


                        }

                        Player.STATE_IDLE -> {

                        }
                    }
                }

            }
            )

        }
    }
    private fun  changeNumber(numberPicker: NumberPicker){
        numberPicker.isFocusableInTouchMode = false
        val counts = numberPicker.childCount
        for (x in 0 until counts){
            val child = numberPicker.getChildAt(x)

            if (child is EditText){
                hideKeyBoard(child)
            }
        }
    }


    @SuppressLint("ClickableViewAccessibility")
    fun hideKeyBoard(editText: EditText){
        var c: IBinder?=null

        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        editText.setTextColor(Color.CYAN)

        editText.textSize = 20f
        editText.isCursorVisible = false
        editText.isFocusable = false
        editText.inputType = InputType.TYPE_NULL
        editText.setOnTouchListener { v, event ->
            v.clearFocus()
            imm.hideSoftInputFromWindow(v.windowToken,0)
            c = v.windowToken

            true
        }
        editText.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus){

                imm.hideSoftInputFromWindow(v.windowToken,0)

            }
        }
        editText.setOnClickListener {
            imm.hideSoftInputFromWindow(c,0)

        }


    }
//  set volume

    /// brightness
    private fun checkUs(){
        changeNumber(numberPicker)
        getBrightness()

        numberPicker.minValue = 0
        val current = Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS)/255f

        val d:Int = (current*100).toInt()

        numberPicker.value = d
        numberPicker.maxValue = 100
        numberPicker.setOnValueChangedListener { _, _, newVal ->
            changeNumber(numberPicker)
            val b: Float = newVal / 100f
            if (checkIfAllowed()){
                settBrightness(b)

            }else{
                callIntent()
            }

        }


    }
    // save and get brightness's
    private fun saveBrightness(x:Float){
        val editor = getSharedPreferences("brs",Context.MODE_PRIVATE).edit()
        editor.putFloat("br",x)
        editor.apply()
    }
    private fun getBrightness(){
        val prefs = getSharedPreferences("brs",Context.MODE_PRIVATE)
        val got =  prefs.getFloat("br",0.5f)
        settBrightness(got)

    }


    private fun settBrightness(b:Float){

        brightnessLevel(b)

    }

    private fun brightnessLevel(x:Float){
        if (checkIfAllowed()){

            if (Settings.System.canWrite(this@CountryVideoPlayer2)){
                val layoutParams = window.attributes
                layoutParams.screenBrightness = x
                saveBrightness(x)
                window.attributes = layoutParams



            }else{
                callIntent()

            }



        }
    }


    private fun checkIfAllowed():Boolean{
        return Settings.System.canWrite(this)

    }


    private fun callIntent(){
        val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
        intent.data = Uri.parse("package:$packageName")
        startActivity(intent)
        Toast.makeText(this,"Requiring permission ",
            Toast.LENGTH_LONG).show()


    }






    private fun fullScreenAgo(){

        makeFullScreen()


        handler.postDelayed(updateFullScreen,4000)

    }
    private val updateFullScreen = Runnable { fullScreenAgo() }


    override fun onStop() {
        super.onStop()
       exoPlayer.playWhenReady = false



    }

    override fun onStart() {
        super.onStart()
       exoPlayer.playWhenReady = true



    }

    override fun onResume() {
        super.onResume()
        runningChecker22()
    }

    @SuppressLint("SuspiciousIndentation")
    override fun onRestart() {
        super.onRestart()

   exoPlayer.playWhenReady = true
        pausePlay.setImageResource(R.drawable.mpauser)

    }

    override fun onDestroy() {
        super.onDestroy()
        orientationEventListener?.disable()
        exoPlayer.playWhenReady = true
        videoView.player = null
        exoPlayer.release()

    }


    private fun makeFullScreen(){
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE
                        or
                        View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or
                        View.SYSTEM_UI_FLAG_FULLSCREEN
                        or
                        View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )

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

    private fun  orientationMaster(){
        orientationEventListener = object : OrientationEventListener(this){
            override fun onOrientationChanged(orientation: Int) {
                if (orientation in 60..120||orientation in 240..300){

                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                }else if(orientation in 0..30||orientation in 330..360){

                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

                }
            }

        }
        if (orientationEventListener?.canDetectOrientation()==true){
            orientationEventListener?.enable()
        }

    }



}




