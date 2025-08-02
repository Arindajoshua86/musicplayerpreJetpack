package com.example.musict
import android.animation.ObjectAnimator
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
import android.content.pm.PackageManager
import android.database.Cursor
import android.graphics.Color

import android.media.RingtoneManager

import android.net.Uri
import android.os.Build

import android.os.Bundle


import android.os.IBinder
import android.provider.MediaStore
import android.provider.Settings


import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import android.view.animation.LinearInterpolator



import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.SeekBar

import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

import androidx.localbroadcastmanager.content.LocalBroadcastManager

import androidx.recyclerview.widget.LinearLayoutManager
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
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.log10
import kotlin.math.pow


@Suppress("DEPRECATION")
class ListFragment :Fragment() {
    private var cursor: Cursor?=null
    var id:Int?=null
    private lateinit var helperCursor: Cursor
    private var rotateAnimator: ObjectAnimator?=null
    private var rotateBehaviour: Boolean?=null
    private  var myService: MusicService?=null
   private lateinit var recyclerView: RecyclerView
    private lateinit var titlem:TextView
    private lateinit var allSongs:TextView
    private lateinit var seekBarMode:ActualMiniSeekBar
    private lateinit var totalt:TextView
    private lateinit var progresst:TextView
    private lateinit var pausePlayModee:ImageButton
    private lateinit var cardmode:CoordinatorLayout
    private lateinit var cdmode:ImageView
    private val audioRows = arrayListOf<AudioInfo>()
    private lateinit var adView: AdView
    private lateinit var sortParent: TextView
    private val sortby = MediaStore.Audio.Media.TITLE
    private  val sortb = "${MediaStore.Audio.Media.TITLE} DESC"
    private val added = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
    private val duration = "${MediaStore.Audio.Media.DURATION} DESC"
    private val oldest = "${MediaStore.Video.Media.DATE_ADDED} ASC"
    private val shortest = "${MediaStore.Audio.Media.DURATION} ASC"
    private val album = MediaStore.Audio.Media.ALBUM
    private val artist = MediaStore.Audio.Media.ARTIST
    private lateinit var noMusic:LinearLayout
    private lateinit var listReloding:LinearLayout

    private lateinit var fontPicker:LinearLayout
    private lateinit var fontName:TextView
    private var rotatingMode:Boolean = false


    private val mediaPlayBackReceiver = object :BroadcastReceiver(){
        override fun onReceive(context: Context?, intent: Intent?) {
            when(intent?.getStringExtra("ACTION")){
                "ads"->{
                    myService?.playAds(adView)

                }
                "hideads"->{

                    myService?.hideAds(adView)
                }
                "UPDATE_SEEKBAR"->{
                    val currentPostion = intent.getLongExtra("CURRENT_POSITION",0)
                    seekBarMode.progress = currentPostion.toInt()
                    progresst.text = formatString(currentPostion)
                }
                "TITLE"->{

                        val t = intent.getStringExtra("TITLE")
                        titlem.apply {
                            text = t
                            isSelected = true


                        }



                }
                "PLAYING"->{
                    cardmode.apply {
                        visibility = View.VISIBLE


                    }

                }



                "TOTAL"->{
                    val maxDuration = intent.getLongExtra("TOTAL",0)
                    seekBarMode.max = maxDuration.toInt()
                    totalt.text = formatString(maxDuration)

                }


                "PLAY"->{

                    rotateBehaviour = true
                    cardmode.apply {
                        visibility = View.VISIBLE

                    }

                    pausePlayModee.setImageResource(R.drawable.minipause)
                    seekBarMode.isEnabled = true
                    seekBarMode.setOnSeekBarChangeListener(object :SeekBar.OnSeekBarChangeListener{
                        override fun onProgressChanged(
                            seekBar: SeekBar?,
                            progress: Int,
                            fromUser: Boolean
                        ) {
                            if (fromUser){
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
                "END"->{

                    stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.miniplay)
                    seekBarMode.isEnabled = false



                }
                "ENDD"->{

                   stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.miniplay)


                }
                "PAUSE"->{

                   stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.miniplay)
                    cardmode.apply {
                        visibility = View.VISIBLE
                    }

                }
                "WAKEN"->{
                    cardmode.apply {
                        visibility = View.VISIBLE
                    }

                }
                "CD"->{
                    rotateBehaviour = true

                    rotate2(cdmode)

                }
                "FSIZE"->{
                    val maxDuration = intent.getLongExtra("FSIZE",0L)
                    fontName.text = formatFileSizeCame(maxDuration)




                }
                "SAVED"->{
                   fontName.text = "Record"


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
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var loadingContent:RelativeLayout
    private lateinit var list:LinearLayout




    @SuppressLint("SuspiciousIndentation")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_list, container, false)


        fontPicker = view.findViewById(R.id.fontpicker)
        fontPicker.setOnClickListener {
            val fontFragment = FontFragment2(this)
            fontFragment.show(requireActivity().supportFragmentManager,fontFragment.tag)
        }

        fontName = view.findViewById(R.id.fontname)



        listReloding = view.findViewById(R.id.listloading)
        noMusic = view.findViewById(R.id.nomusic)
        sortParent = view.findViewById(R.id.sortParent)
        sortParent.setOnClickListener {
            val sortFragment = SortFragment(this)
            sortFragment.show(requireActivity().supportFragmentManager,sortFragment.tag)
        }
        list = view.findViewById(R.id.listFragment)
        loadingContent = view.findViewById(R.id.loadingcontent)
        swipeRefreshLayout = view.findViewById(R.id.swipe)
        swipeRefreshLayout.setColorSchemeColors(Color.MAGENTA)
        swipeRefreshLayout.setOnRefreshListener {
          queryFirst()

        }



        adView = view.findViewById(R.id.alladview)
        adView.visibility = View.GONE
        recyclerView = view.findViewById(R.id.list_view)

        pausePlayModee = view.findViewById(R.id.pause_playmode)
        totalt = view.findViewById(R.id.totalt)
        progresst = view.findViewById(R.id.progresst)
        seekBarMode = view.findViewById(R.id.seekplaymode)
        cardmode = view.findViewById(R.id.playermmmm)
        cardmode.setOnClickListener{
          val intent = Intent(requireContext(),MusicPlayerActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)

        }
        allSongs = view.findViewById(R.id.all_songs)
        cardmode.visibility = View.GONE
        cdmode = view.findViewById(R.id.cdddmode)
        titlem = view.findViewById(R.id.titlem)


        pausePlayModee.setOnClickListener {
            myService?.pausePlayMusic()
        }

        queryFirst()







        return  view
    }

    fun loadSongs(sort: String){
        if (ContextCompat.checkSelfPermission(requireContext(),android.Manifest.permission.READ_EXTERNAL_STORAGE)!=PackageManager.PERMISSION_GRANTED){
            ActivityCompat.requestPermissions(requireActivity(), arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE),15)
        }else {
            loadFinal(sort)



        }






    }
    private fun getAudioUri(filePath: String): Uri? {


        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DATA

        )
        val selection = "${MediaStore.Audio.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor:Cursor? =requireActivity().contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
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
    fun positionr(pos:Int,path: String){

        GlobalScope.launch (Dispatchers.IO){

            withContext(Dispatchers.Main){

                    val f = getAudioUri(path)
                    if (f==null){

                       myService?.fileErrorHandler(requireContext())
                        queryFirst()


                    }else{
                        id = pos
                        cursor!!.moveToPosition(id!!)
                        helperCursor = cursor!!
                        myService?.playSpecific(helperCursor,"normal")




                    }



            }
        }








    }
    @SuppressLint("SuspiciousIndentation")
    private fun formatFileSizeCame(size:Long):String{
        if (size<=0) return "0 B"

        val units = arrayOf("B","KB","MB","GB","TB")
        val digitGroups =(log10(size.toDouble()) / log10(1024.0)).toInt()

        return String.format("%.1f %s",size/ 1024.0.pow(digitGroups.toDouble()),
            units[digitGroups]
        )
    }

    fun deleteSong(idt:String){
        val u = getAudioUri(idt)
        if (u==null){
           myService?.fileErrorHandler(requireContext())
            queryFirst()


        }else{
            if (Build.VERSION.SDK_INT>= Build.VERSION_CODES.Q){
                AlertDialog.Builder(requireContext(),R.style.customAlert)
                    .setTitle("Android privacy policy")
                    .setMessage("for android version 10 and above you must use File manager to delete")
                    .setPositiveButton("continue"){d,_->
                        // needed to be handled

                        queryFirst()
                        d.dismiss()

                    }
                    .show()


            }else{
                AlertDialog.Builder(requireContext(), R.style.customAlert)
                    .setTitle(getString(R.string.deletefile))
                    .setMessage(idt)
                    .setPositiveButton(getString(R.string.deleteFileNow)) { d, _ ->
                        myService?.deleteMusicNow(idt)
                        d.dismiss()
                    }
                    .setNegativeButton(getString(R.string.deleteFileNow)) { d, _ ->
                        d.dismiss()
                    }
                    .show()

            }


        }


    }
    private fun runningService(serviceClass:Class<*>):Boolean{
        val manager = requireActivity().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)){
            if (serviceClass.name==service.service.className){
                return true
            }
        }
        return false
    }
    override fun onStop() {
        super.onStop()

        stopRotate2(cdmode)
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mediaPlayBackReceiver)


    }
    private fun runningChecker22(){
        GlobalScope.launch(Dispatchers.IO) {
            if (runningService(MusicService::class.java)){
                val intent = Intent(requireContext(),MusicService::class.java)
                requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )

            }

            withContext(Dispatchers.Main){
                myService?.hmm()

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
    fun showDialog( y:Int,bb:Long,path:String,album:String,artist:String){
        val dialod = DialogFragment2(this,y,bb, path,album,artist)
        dialod.show(requireActivity().supportFragmentManager,dialod.tag)
    }

    fun checkRingTone(audioId:Long){
        val audioUrl = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,audioId)
        if (!Settings.System.canWrite(requireContext())){
            AlertDialog.Builder(requireContext(),R.style.customAlert)
                .setTitle(getString(R.string.permissionRequest))
                .setMessage(getString(R.string.grant))
                .setNegativeButton(getString(R.string.deny)){d,_->
                    d.dismiss()
                    Toast.makeText(requireContext(),getString(R.string.permission),Toast.LENGTH_LONG).show()

                }
                .setPositiveButton(getString(R.string.allow)){d,_->
                    d.dismiss()
                    val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
                    intent.data = Uri.parse("package:${requireActivity().packageName}")
                    startActivityForResult(intent,44)

                }
                .show()



        }else{
            setUpRingTone(audioUrl)
        }


    }



    private fun setUpRingTone(audioId: Uri){
        if (Settings.System.canWrite(requireContext())){
            RingtoneManager.setActualDefaultRingtoneUri(requireContext(),RingtoneManager.TYPE_RINGTONE,audioId)
            Snackbar.make(recyclerView,getString(R.string.successful),Snackbar.LENGTH_SHORT).show()
        }else{
            Snackbar.make(recyclerView,getString(R.string.somethingWentWrong),Snackbar.LENGTH_SHORT).show()
        }

    }

    @SuppressLint("SetTextI18n")
    private fun loadFinal(sort: String){
        audioRows.clear()
        GlobalScope.launch(Dispatchers.IO){
            val columns = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.MIME_TYPE
            )

            cursor = requireActivity().contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                columns, null, null, sort
            )
            cursor!!.let {
                if (it.moveToFirst()) {


                    do {
                        val filePat2 = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA))
                        val titlef = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE))
                        val idf = it.position
                        val id22f = it.position+1
                        val durationf = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION))
                        val artistf = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST))
                        val albumf = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM))
                        val sizef = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE))
                        val ooof = it.getLong(it.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                        val mimeType = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE))
                        if(durationf>0||sizef!=0L){
                            val newAudio = AudioInfo().apply {
                                filePath = filePat2
                                id = idf
                                id22 = id22f
                                duration = durationf
                                artist = artistf
                                album = albumf
                                size = sizef
                                ooo = ooof
                                title = titlef
                                listMimeType = mimeType
                            }

                            audioRows.add(newAudio)
                        }



                    } while (it.moveToNext())



                }


            }


            withContext(Dispatchers.Main){


                if(audioRows.size==0){
                    noMusic.visibility = View.VISIBLE
                    listReloding.visibility = View.GONE
                    retrieve()
                    runningChecker22()
                    swipeRefreshLayout.isRefreshing = false
                    allSongs.text = "${cursor!!.count} songs"
                    val adapter = ListRecyclerViewAdapter(this@ListFragment,audioRows)
                    recyclerView.adapter = adapter
                    recyclerView.layoutManager = LinearLayoutManager(requireContext())
                }else{
                    recyclerView.layoutManager = LinearLayoutManager(requireContext())
                    allSongs.text = "${cursor!!.count} songs"
                    val adapter = ListRecyclerViewAdapter(this@ListFragment,audioRows)
                    recyclerView.adapter = adapter
                    recyclerView.layoutManager = LinearLayoutManager(requireContext())
                    runningChecker22()
                    retrieve()
                    loadingContent.visibility = View.GONE
                    swipeRefreshLayout.isRefreshing = false
                    if (myService?.uriPlaying==false){
                        if (myService?.ismPlaying==false||myService?.ismPlaying==null){
                            myService?.meLater()

                        } }
                }

            }
        } }


    private fun updateState(x:String){
        sortParent.text = x

    }
    fun saveState(x:String){
        val editor = requireActivity().getSharedPreferences("sorts",Context.MODE_PRIVATE).edit()
        editor.putString("sort",x)
        editor.apply()

    }
    fun retrieve(){
        val prefs = requireActivity().getSharedPreferences("sorts",Context.MODE_PRIVATE)
        val s = prefs.getString("sort","")
        if(s!=""){
            updateState(s!!)
        }else{
            updateState("Newest")
        }

    }

   fun queryFirst(){
        val prefs = requireActivity().getSharedPreferences("sorts",Context.MODE_PRIVATE)
        val s = prefs.getString("sort","")
        when(s){
            "Artist"->{
                loadFinal(artist)

            }
            "Album"->{
                loadFinal(album)

            }
            "Newest"->{
                loadFinal(added)
            }
            "A-Z"->{
                loadFinal(sortby)
            }
            "Z-A"->{
                loadFinal(sortb)
            }
            "Size"->{
                loadFinal(MediaStore.Audio.Media.SIZE)
            }
            "Duration"->{
                loadFinal(duration)
            }
            "Oldest"->{
                loadFinal(oldest)
            }
            "Shortest"->{
                loadFinal(shortest)

            }
            else->{
                loadFinal(added)

            }

        }

    }
    override fun onResume() {
        super.onResume()
        runningChecker22()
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

    fun recordingBg(){
        Snackbar.make(recyclerView,"microphone recording in background",Snackbar.LENGTH_LONG).show()
    }
    fun recordingBgNot(){
        Snackbar.make(recyclerView,"mediaPro is recording already",Snackbar.LENGTH_LONG).show()
    }

















}