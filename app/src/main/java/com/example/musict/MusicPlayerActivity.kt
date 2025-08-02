package com.example.musict

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.database.Cursor
import android.graphics.Color

import android.media.AudioManager
import android.media.AudioRecord
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.IBinder

import android.provider.MediaStore
import android.text.InputType

import android.view.Menu
import android.view.MenuItem
import android.view.View


import android.view.inputmethod.InputMethodManager

import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.RelativeLayout
import android.widget.SeekBar

import android.widget.TextView
import android.widget.Toast


import androidx.appcompat.app.AppCompatActivity

import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.DialogFragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.bumptech.glide.Glide
import de.hdodenhof.circleimageview.CircleImageView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope

import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random


@Suppress("DEPRECATION", "DEPRECATION")
class MusicPlayerActivity : AppCompatActivity(),
    MusicSpeedFragment.MusicSpeedDeterminant,
    MusicPitchFragment.MusicPitchDeterminant,
    MusicVolBaseFragment.VolumeBaseMaster
{
    private var menu:Menu? = null
    private var audioRecord: AudioRecord? = null
    private lateinit var pauesPlay: ImageButton
    private lateinit var img2: ImageView
    private lateinit var title: TextView
    private lateinit var next: ImageButton
    private lateinit var prev: ImageButton
    private lateinit var songPosition: TextView
    private lateinit var songDuration: TextView
    private lateinit var seekBar: ActualSeekBar
    private var myService: MusicService? = null
    private lateinit var volumeLevel: TextView
    private var songID1:Long?=null
    private var sl2:Int?=null
    private lateinit var myTextviewDrawable: MyTextviewDrawable
    private lateinit var proName: TextView
    private lateinit var cdd2:ImageView
    private lateinit var p: LinearLayout
    private lateinit var v: LinearLayout
    private lateinit var myvisualizerTwo: MyvisualizerTwo
    private lateinit var cc: RelativeLayout
    private var startVisual:Boolean?=null
    private var livemusic:Boolean?=null
    private lateinit var main: ConstraintLayout
    private lateinit var l4: RelativeLayout
    private var run:Boolean = false
    private var useless:Boolean = false
    private var wasRotating:Boolean = false
    private var finishedUrl:Boolean = false
    private lateinit var baseLevel2: TextView
    private lateinit var equalizerMode: TextView
    private lateinit var loadBoy: LinearLayout
    private var finalmanrotate:Boolean = false
    private lateinit var spinner: TextView
    private lateinit var picthSpinner: TextView
    private var bassCount:Int = 0
    private val mediaPlayBackReceiver = object : BroadcastReceiver() {
        @SuppressLint("SetTextI18n")
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.getStringExtra("ACTION")) {
                "UPDATE_SEEKBAR" -> {
                    val currentPostion = intent.getLongExtra("CURRENT_POSITION", 0)
                    seekBar.progress = currentPostion.toInt()
                    songPosition.text = formatString(currentPostion)
                    volumeListener()




                }
                "AGAIN"->{

                    allToastMan("tap again please")
                }
                "TT"->{
                    allToastMan("restricted in current playing mode ")


                }
                "MASTAA"->{
                    next.alpha = 0.0f
                    prev.alpha = 0.0f


                }
                "DMASTAA"->{
                    next.alpha = 1.0f
                    prev.alpha = 1.0f



                }
                "TITLE" -> {
                    val t = intent.getStringExtra("TITLE")
                    title.text = t
                    myService?.textMover(title)
                    playingConfirmation()
                    playingShuffling()

                }
                "A"->{
                    val a = intent.getStringExtra("A")
                    myTextviewDrawable = MyTextviewDrawable(this@MusicPlayerActivity,"$a",38f,
                        Color.WHITE,
                        Color.parseColor("#00080B08"))
                    proName.background = myTextviewDrawable
                }

                "CD" -> {
                 myService?.rotate2(img2)
                }






                "TOTAL" -> {

                    val maxDuration = intent.getLongExtra("TOTAL", 0)
                    seekBar.max = maxDuration.toInt()
                    songDuration.text = formatString(maxDuration)
                    proName.isSelected = true





                }
                "IN"->{
                    val maxDuration = intent.getShortExtra("IN", 50)
                    baseLevel2.text = "RBase $maxDuration"

                }

                "SID"->{

                    val sId = intent.getLongExtra("SID",0)
                    songID1 = sId
                    sendUri22()



                }
                "JPS"->{
                    recoveryImg(cdd2)

                }


                "PLAY" -> {
                    loadBoy.visibility = View.GONE
                    finalmanrotate = true
                    rotateHelper()
                    pauesPlay.setImageResource(R.drawable.vpause)
                    seekBar.isEnabled = true

                    seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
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





                }
                "NAME"->{
                    val t = intent.getStringExtra("NAME")
                    equalizerMode.text = t!!



                }

                "BAX"->{
                    val v = intent.getIntExtra("BAX",0)
                    bassCount = v


                }
                "WW"->{
                    baseLevel2.alpha = 1.0f
                    baseLevel2.isEnabled = true
                    equalizerMode.alpha = 1.0f
                    equalizerMode.isEnabled = true
                    volumeLevel.alpha = 1.0f
                    volumeLevel.isEnabled = true
                    seekBar.visibility = View.VISIBLE
                    img2.alpha = 1.0f



                }
                "MAJOREND"->{
                    loadBoy.visibility = View.VISIBLE
                    myService?.stopRotate2(img2)
                    seekBar.progress = 0
                    baseLevel2.alpha = 0.2f
                    baseLevel2.isEnabled = false
                    equalizerMode.alpha = 0.2f
                    equalizerMode.isEnabled = false
                    volumeLevel.alpha = 0.2f
                    volumeLevel.isEnabled = false
                    title.isSelected = false
                    img2.alpha = 0.2f


                }
                "HIDE"->{
                    seekBar.visibility = View.GONE
                    baseLevel2.alpha = 0.2f
                    baseLevel2.isEnabled = false
                    equalizerMode.alpha = 0.2f
                    equalizerMode.isEnabled = false
                    volumeLevel.alpha = 0.2f
                    volumeLevel.isEnabled = false
                    myService?.stopRotate2(img2)
                    img2.alpha = 0.2f


                }

                "END" -> {
                    seekBar.visibility = View.GONE
                    finalmanrotate = true
                    baseLevel2.alpha = 0.2f
                    baseLevel2.isEnabled = false
                    equalizerMode.alpha = 0.2f
                    equalizerMode.isEnabled = false
                   volumeLevel.alpha = 0.2f
                    volumeLevel.isEnabled = false
                    wasRotating = false
                    myService?.stopRotate2(img2)
                    seekBar.isEnabled = false
                    img2.alpha = 0.2f
                    finishedUrl = false


                }
                "ENDD"->{
                    finalmanrotate = true
                    myService?.stopRotate2(img2)

                }

                "REPEAT"->{
                    repeatIconMaster(true)
                    allToastMan("repeating current song")


                }
                "NXT"->{
                    playingConfirmation()
                }
                "RENO"->{
                    repeatIconMaster(false)
                    allToastMan("Repeat all songs")



                }
                "PAUSE" -> {

              myService?.stopRotate2(img2)
                    pauesPlay.setImageResource(R.drawable.vplay)

                }
                "VISUAL"->{
                    visualizerSetUp2()

                }
                "SPEED"->{

                    val t = intent.getFloatExtra("SPEED",1.0f)

                }
                "PITCH"->{

                    val t = intent.getFloatExtra("PITCH",1.0f)


                }
                "SHUFFLING_START"->{

                    musicShuffling()

                }



            }
        }

    }
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()



        }

        override fun onServiceDisconnected(name: ComponentName?) {
            myService = null

        }

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val explode:android.transition.Explode = android.transition.Explode()
        explode.duration =300
        window.enterTransition = explode
        window.exitTransition = android.transition.Fade()
        setContentView(R.layout.activity_music_player)
        setSupportActionBar(findViewById(R.id.mtoolbar1))
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_24)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        spinner = findViewById(R.id.musicplayspeed)
        spinner.setOnClickListener {
           val musicSpeedFragment = MusicSpeedFragment()
            musicSpeedFragment.apply {
                setStyle(DialogFragment.STYLE_NO_TITLE,R.style.TRansparentDialog)
                show(supportFragmentManager,musicSpeedFragment.tag)

            }
        }

        picthSpinner = findViewById(R.id.musicplaypitch)
        picthSpinner.setOnClickListener {
           val musicPitchFragment = MusicPitchFragment()
            musicPitchFragment.apply {
                setStyle(DialogFragment.STYLE_NO_TITLE,R.style.TRansparentDialog)
                show(supportFragmentManager,musicPitchFragment.tag)
            }
        }


        loadBoy = findViewById(R.id.loadboy)
        main = findViewById(R.id.musicmain)

        baseLevel2 = findViewById(R.id.baselevel2)
        p = findViewById(R.id.cdparent)
        v = findViewById(R.id.vparent)
        cc = findViewById(R.id.ccparent)
        l4 = findViewById(R.id.linearLayout4)
        myvisualizerTwo = findViewById(R.id.visualizermm)

        proName = findViewById(R.id.mediapro)



        cdd2 = findViewById(R.id.cdd2)

        img2 = findViewById(R.id.cdd)

        img2.setOnClickListener {
            imgClick()




        }


        cdd2.setOnClickListener {
            cddClick()



        }
        myvisualizerTwo.setOnClickListener {
            visualizerClick()

        }

        title = findViewById(R.id.title)
        equalizerMode = findViewById(R.id.equalizermode)
        equalizerMode.setOnClickListener {
            val equalizerMore = EqualizerMore()
            equalizerMore.show(supportFragmentManager,equalizerMore.tag)
        }
        title.isSelected = true
        songPosition = findViewById(R.id.sond_Posion)
        songDuration = findViewById(R.id.songDuration)
        seekBar = findViewById(R.id.seekBar)
        pauesPlay = findViewById(R.id.pause_play)
        next = findViewById(R.id.nextt)
        next.setOnClickListener {
            myService?.next()
        }
        prev = findViewById(R.id.prevm)
        prev.setOnClickListener {
            myService?.prev()
        }

        pauesPlay.setOnClickListener {
            myService?.pausePlayMusic()

        }


        volumeLevel = findViewById(R.id.volumelevel)
        volumeLevel.setOnClickListener {
            val musicVolBaseFragment = MusicVolBaseFragment()
            musicVolBaseFragment.apply {
                setStyle(DialogFragment.STYLE_NO_TITLE,R.style.TRansparentDialog)
                show(supportFragmentManager,musicVolBaseFragment.tag)
            }
        }

        baseLevel2.setOnClickListener {
            val musicVolBaseFragment = MusicVolBaseFragment()
            musicVolBaseFragment.apply {
                setStyle(DialogFragment.STYLE_NO_TITLE,R.style.TRansparentDialog)
                show(supportFragmentManager,musicVolBaseFragment.tag)
            }


        }

        runningChecker()

    }
    @SuppressLint("SetTextI18n")
    private fun volumeListener() {

        volumeLevel.text = "Volume ${myService?.volumeCent()}"
        baseLevel2.text = "RBase ${myService?.bassCent()}"
    }


    override fun onDestroy() {
        super.onDestroy()


    myService?.stopRotate2(img2)
        myService?.stopVisualizer()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mediaPlayBackReceiver)






    }
    private fun allToastMan(message:String){
        Toast.makeText(this,message,Toast.LENGTH_SHORT).show()

    }

    private fun beforeShuffle(){
        if (myService?.shuffle==false){
            myService?.setUpShuffleState()

        }else{
            myService?.setUpShuffleState()

        }
    }
    private fun playingShuffling(){
        val item = menu?.findItem(R.id.musicplayingshuffle)
        if (myService?.shuffle==false){
            item?.setIcon(R.drawable.round_shuffle_24)
        }else{
            item?.setIcon(R.drawable.round_shuffle_on_24)

        }

    }
    private fun musicShuffling(){
        val item = menu?.findItem(R.id.musicplayingshuffle)
        if (myService?.shuffle==true){
            item?.setIcon(R.drawable.round_shuffle_on_24)
            allToastMan("shuffle ON")



        }else{
            item?.setIcon(R.drawable.round_shuffle_24)
            allToastMan("shuffle OFF")

        }



    }

    private fun  repeatIconMaster(condition:Boolean){
        val item = menu?.findItem(R.id.musicplayingrepeat)
        if (condition){
            item?.setIcon(R.drawable.round_repeat_one_24)

        }else{
            item?.setIcon(R.drawable.round_repeat_24all)

        }

    }
    private fun playingConfirmation(){
        val item = menu?.findItem(R.id.musicplayingrepeat)
        if (myService?.mustRepeat==false||myService?.mustRepeat==null){
            item?.setIcon(R.drawable.round_repeat_24all)
        }else{
            item?.setIcon(R.drawable.round_repeat_one_24)
        }

    }
    private fun checkRepeatSession(){
        if (myService?.mustRepeat==false||myService?.mustRepeat==null){
            startRepeatMode()
        }else{
            exitRepeatMethod()
        }
    }
    private fun startRepeatMode(){
        if (myService?.uriPlaying == false){
            myService?.updateRepeat()

        }else{
            allToastMan("restricted in current mode")


        }
    }
    private fun exitRepeatMethod(){
        if (myService?.uriPlaying==false){
            myService?.exitRepeatMode()

        }else{
            allToastMan("restricted in current mode")

        }

    }


    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.musicplaying,menu)
        this.menu = menu
        return true
    }



    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.musicplayingequalizer->{
                val equalizerMasterFragment = EqualizerMasterFragment()
                equalizerMasterFragment.show(supportFragmentManager,equalizerMasterFragment.tag)

            }
            R.id.musicplayingrepeat->{
                checkRepeatSession()

            }
            R.id.musicplayingmore->{
               val playerMoreFragment = PlayerMoreFragment()
                playerMoreFragment.show(supportFragmentManager,playerMoreFragment.tag)
            }
            R.id.musicplayingshare->{
                startShare()
            }
            R.id.musicplayingshuffle->{
              beforeShuffle()
            }

            android.R.id.home->{
                myService?.stopRotate2(img2)
                myService?.stopVisualizer()
                LocalBroadcastManager.getInstance(this)
                    .unregisterReceiver(mediaPlayBackReceiver)
                audioRecord?.stop()
                audioRecord?.release()
                run = false
                finish()




            }


        }
        return true
    }

    override fun onStop() {
        super.onStop()

       myService?.stopRotate2(img2)
        myService?.stopVisualizer()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(mediaPlayBackReceiver)


    }




    private fun runningChecker22(){
        GlobalScope.launch(Dispatchers.IO) {
            if (runningService(MusicService::class.java)){
                val intent = Intent(this@MusicPlayerActivity,MusicService::class.java)
               bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(this@MusicPlayerActivity).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )
                livemusic =  true
            }
            withContext(Dispatchers.Main){
                if (livemusic==true){
                    myService?.hmm()
                    fullFillTheId()
                    playingShuffling()


                }else{
                    val intent = Intent(this@MusicPlayerActivity,MainActivity::class.java)
                    intent.flags =  Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()

                }




            }

        }

    }


    private fun runningChecker(){

            if (runningService(MusicService::class.java)){
                val intent = Intent(this@MusicPlayerActivity,MusicService::class.java)
                bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(this@MusicPlayerActivity).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )
                myService?.hmm()

            }



    }





    private fun runningService(serviceClass: Class<*>): Boolean {
        val manager =
          getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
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

    private fun visualizerSetUp2(){

        myService?.visualizerAll(myvisualizerTwo)



    }







    fun recoveryImg(imageView: ImageView){
        GlobalScope.launch(Dispatchers.IO) {
            val art = loadImageList()
            val size = 405
            val h = 390
            val displayMetrics = resources.displayMetrics
            val pixelSize = (size*displayMetrics.density).toInt()
            val hp = (h*displayMetrics.density).toInt()
            withContext(Dispatchers.Main){
                Glide.with(this@MusicPlayerActivity)
                    .load(art)
                    .override(pixelSize,hp)
                    .circleCrop()
                    .error(art)
                    .into(imageView)

            }



        }



    }


    private fun setCD22(y: Uri?, imageView: ImageView) {
        GlobalScope.launch(Dispatchers.IO) {
            val art = loadImageList()


            val size = 405
            val h = 390
            val displayMetrics = resources.displayMetrics
            val pixelSize = (size*displayMetrics.density).toInt()
            val hp = (h*displayMetrics.density).toInt()
            withContext(Dispatchers.Main){
                Glide.with(this@MusicPlayerActivity)
                    .load(y)
                    .override(pixelSize,hp)
                    .circleCrop()
                    .error(art)
                    .into(imageView)

            }



        }







    }
    fun sendUri22(){
        if (!finishedUrl){
            finishedUrl = true
            val albumUri = getAlbumArt22(this,songID1!!)
            if (albumUri ==null){
                loadImageList()


            }else{

                setCD22(albumUri,cdd2)




            }


        }


    }

    private fun loadImageList(): Int {

        val speed: List<Int> = listOf(

            R.drawable.musicbggg,
            R.drawable.r5



        )

        return speed[Random.nextInt(speed.size)]


    }
    private fun  getAlbumArt22(context: Context, audioId:Long): Uri?{


        val projection = arrayOf(MediaStore.Audio.Media.ALBUM_ID)
        val selection = "${MediaStore.Audio.Media._ID}=?"
        val selectionArgs = arrayOf(audioId.toString())

        val uri = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val cursor = context.contentResolver.query(uri,projection,selection
            ,selectionArgs,null)
        if (cursor!=null && cursor.moveToFirst()){
            val albumId = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID))

            val sArtWorkUri = Uri.parse("content://media/external/audio/albumart")
            return ContentUris.withAppendedId(sArtWorkUri,albumId)

        }
        cursor!!.close()
        return null


    }




    ///
    private fun visualizerClick(){

        myService?.sendFuckinCd()
        v.visibility = View.GONE
        cc.visibility = View.VISIBLE
        proName.visibility = View.VISIBLE
        proName.isSelected = true
        saveLastState(3)
        reUpdateVisualizerSaved()
        myService?.stopVisualizer()
        title.setTextColor(Color.parseColor("#0FD3B8"))
        songDuration.setTextColor(Color.parseColor("#0FD3B8"))
        songPosition.setTextColor(Color.parseColor("#0FD3B8"))
        main.setBackgroundColor(Color.parseColor("#0F1113"))







    }

    private fun cddClick(){
        saveLastState(2)
        myService?.stopRotate2(cdd2)
        p.visibility = View.GONE
        cc.visibility = View.GONE
        startVisual = true
        v.visibility = View.VISIBLE
        myService?.wakeUp()
        title.setTextColor(Color.parseColor("#4AD6E8"))
        songDuration.setTextColor(Color.parseColor("#4AD6E8"))
        songPosition.setTextColor(Color.parseColor("#4AD6E8"))
        main.setBackgroundColor(Color.parseColor("#0F1113"))






    }
    private fun imgClick(){
        GlobalScope.launch(Dispatchers.IO) {
            saveLastState(1)
            updateVisualizerSaved()
            withContext(Dispatchers.Main){
                myService?.sendSongID2()
                myService?.sendFuckinCd()
                cc.visibility = View.GONE
                proName.visibility = View.GONE
                p.visibility = View.VISIBLE
                visualizerSetUp2()
                title.setTextColor(Color.parseColor("#03EA63"))
                songDuration.setTextColor(Color.parseColor("#03EA63"))
                songPosition.setTextColor(Color.parseColor("#03EA63"))
                main.setBackgroundResource(R.drawable.mainbgimage)


            }

        }




    }

    private fun updateVisualizerSaved(){
        val e = getSharedPreferences("viss",Context.MODE_PRIVATE).edit()
        e.putBoolean("vis",true)
        e.apply()
    }

    private fun reUpdateVisualizerSaved(){
        val e = getSharedPreferences("viss",Context.MODE_PRIVATE).edit()
        e.putBoolean("vis",false)
        e.apply()

    }

    private fun saveLastState(x:Int){
        val editor = getSharedPreferences("sls",Context.MODE_PRIVATE).edit()
        editor.putInt("sl",x)
        editor.apply()
    }
    private fun checkStates2(){
        val prefs = getSharedPreferences("sls",Context.MODE_PRIVATE)
        val  sl = prefs.getInt("sl",0)
        sl2 = sl
        myService?.hmm()
        changeToNextView2(sl)


    }

    override fun onResume() {
        super.onResume()
        runningChecker22()

    }
    private fun fullFillTheId(){
        useless = true
        loadBoy.visibility = View.GONE
        l4.visibility = View.VISIBLE
        checkStates2()
        playingShuffling()




    }

    @SuppressLint("SuspiciousIndentation")
    private fun changeToNextView2(k:Int){
        when(k){
            1->{
                imgClick()

            }
            2->{

                updateVisualizerSaved()
                cddClick()
                visualizerSetUp2()
            }
            3->{


                visualizerClick()

            }
            else->{


            }

        }

    }

    fun rotateHelper(){
        if (finalmanrotate){
            myService?.rotate2(img2)
            finalmanrotate = false
        }
    }



    private fun startShare(){
        val h = myService?.bringBackPath()
        if (h==null){
            Toast.makeText(this,"file error .. path error",Toast.LENGTH_SHORT).show()
        }else{
            shareAudio(h)

        }
    }
    private fun shareAudio(filePath:String){

        val fileUrl = getAudioUri(filePath)
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_STREAM,fileUrl)
            type = "audio/*"
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent,"Share to"))
        Toast.makeText(this,"starting sharing",Toast.LENGTH_SHORT).show()


    }

    private fun getAudioUri(filePath: String): Uri? {
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DATA
        )
        val selection = "${MediaStore.Audio.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor: Cursor? = contentResolver.query(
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

    override fun startSetSpeed(speed: String) {
        when(speed){
            "1x"->{
                myService?.setMusicSpeed(1f)
                spinner.text = speed
            }
            "0.5x"->{
                myService?.setMusicSpeed(0.5f)
                spinner.text = speed
            }
            "1.5x"->{
                myService?.setMusicSpeed(1.5f)
                spinner.text = speed
            }
            "2x"->{
                myService?.setMusicSpeed(2f)
                spinner.text = speed
            }
            "2.5x"->{
                myService?.setMusicSpeed(2.5f)
                spinner.text = speed
            }
            "3x"->{
                myService?.setMusicSpeed(3f)
                spinner.text = speed
            }

        }
    }

    override fun setPitch(pitch: String) {
        when(pitch){
            "1x"->{
                myService?.setMusicPitch(1f)
                picthSpinner.text = pitch
            }
            "0.5x"->{
                myService?.setMusicPitch(0.5f)
                picthSpinner.text = pitch
            }
            "1.5x"->{
                myService?.setMusicPitch(1.5f)
                picthSpinner.text = pitch
            }
            "2x"->{
                myService?.setMusicPitch(2f)
                picthSpinner.text = pitch
            }
            "2.5x"->{
                myService?.setMusicPitch(2.5f)
                picthSpinner.text = pitch
            }
            "3x"->{
                myService?.setMusicPitch(3f)
                picthSpinner.text = pitch
            }

        }
    }

    override fun setVolumeLevel(seekBar: SeekBar,textView: TextView) {
        setBaseAndVolume(seekBar,textView)
    }

    override fun setBaseLevel(seekBar: SeekBar,textView: TextView) {
       baseMan(seekBar,textView)
    }

    private fun baseMan(seekBar: SeekBar,textView: TextView){
        myService?.setBaseMe(seekBar,textView)


    }


   private fun setBaseAndVolume(seekBar: SeekBar,textView: TextView) {
        myService?.logicalBase(seekBar,textView)
    }



}