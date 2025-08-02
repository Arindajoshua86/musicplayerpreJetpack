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
import android.os.Bundle

import android.os.IBinder
import android.provider.MediaStore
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



import androidx.cardview.widget.CardView

import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout



import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit


@Suppress("DEPRECATION")
class AlbumFragment : Fragment() {
    private var audoiSession:Int?=null
    private lateinit var totalPlayer:TextView
    private lateinit var progressPlayer:TextView
    private var rotateBehaviour: Boolean?=null
    private var rotateAnimator: ObjectAnimator?=null
    private var rotatingMode:Boolean = false

    private lateinit var titlem: TextView
    private  var myService: MusicService?=null
    private var albumCursor:Cursor?=null
    var id:Int?=null
    private val albumRows = arrayListOf<AlbumInfo>()
    private  var helperCursor: Cursor?=null
    private lateinit var recyclerView: RecyclerView
    private lateinit var seekBarMode: ActualMiniSeekBar
    private lateinit var prevModee: ImageButton
    private lateinit var nextModee: ImageButton
    private lateinit var pausePlayModee: ImageButton
    private lateinit var cardmode: CardView
    private lateinit var cdmode: ImageView
    private lateinit var adView: AdView
    private lateinit var linearLayout: LinearLayout
    private lateinit var albumWaker:RelativeLayout
    private lateinit var noAlbum:LinearLayout
    private lateinit var albumLoading:LinearLayout
    private lateinit var swiper:SwipeRefreshLayout
    private lateinit var albumNumbers:TextView
    private val mediaPlayBackReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.getStringExtra("ACTION")) {


                "ads"->{
                    myService?.playAds(adView)

                }
                "hideads"->{

                    myService?.hideAds(adView)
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
                "WW"->{
                    seekBarMode.visibility = View.VISIBLE




                }
                "HIDE"->{
                    seekBarMode.visibility = View.GONE



                }
                "MASTAA"->{
                    nextModee.alpha = 0.0f
                    prevModee.alpha = 0.0f

                }
                "DMASTAA"->{
                    nextModee.alpha = 1.0f
                    prevModee.alpha = 1.0f


                }


                "PLAY" -> {
                    rotateBehaviour= true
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
                    audoiSession = null
                    seekBarMode.isEnabled = false


                }
                "ENDD"->{
                   stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.playall)


                }
                "WAKEN"->{
                    cardmode.apply {
                        visibility = View.VISIBLE


                    }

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
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()
            ///  myService?.fullfillCursor(cursor!!)


        }

        override fun onServiceDisconnected(name: ComponentName?) {
            myService = null

        }

    }

    @SuppressLint("SuspiciousIndentation")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_album, container, false)
        albumNumbers = view.findViewById(R.id.albumnumbers)
        albumLoading = view.findViewById(R.id.albumloading)
        noAlbum = view.findViewById(R.id.noalbum)
        swiper = view.findViewById(R.id.albumswipe)
        swiper.setColorSchemeColors(Color.MAGENTA)
        swiper.setOnRefreshListener {
            loadAlbums()
            Snackbar.make(recyclerView,"Refreshed",Snackbar.LENGTH_SHORT).show()

        }
        albumWaker = view.findViewById(R.id.albumloadingcontent)
        linearLayout = view.findViewById(R.id.albumparent)
        totalPlayer = view.findViewById(R.id.playertotalt)
        progressPlayer = view.findViewById(R.id.playerprogresst)
        adView = view.findViewById(R.id.alladview)
        adView.visibility = View.GONE
        prevModee = view.findViewById(R.id.prevmode)
      recyclerView = view.findViewById(R.id.rvalbum)
      recyclerView.layoutManager = LinearLayoutManager(requireContext())
        prevModee.setOnClickListener {
            myService?.prev()
        }
        nextModee = view.findViewById(R.id.nextmode)
        nextModee.setOnClickListener {
            myService?.next()
        }
        pausePlayModee = view.findViewById(R.id.pause_playmode)
        seekBarMode = view.findViewById(R.id.seekplaymode)
        cardmode = view.findViewById(R.id.containermode)
        cardmode.setOnClickListener {
            val intent = Intent(requireContext(), MusicPlayerActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)

        }
        cardmode.visibility = View.GONE
        cdmode = view.findViewById(R.id.cdddmode)
        titlem = view.findViewById(R.id.titlem)
        pausePlayModee.setOnClickListener {
            myService?.pausePlayMusic()
        }
        albumWaker.visibility = View.VISIBLE
        val schedulers = Executors.newSingleThreadScheduledExecutor()
        schedulers.schedule({
            MobileAds.initialize(requireContext()){}
            schedulers.shutdown()
        },0,TimeUnit.SECONDS)





        return  view
    }


    override fun onResume() {
        super.onResume()
        runningChecker22()
        loadAlbums()
    }

    private fun runningChecker22(){
        GlobalScope.launch (Dispatchers.IO) {
            if (runningService(MusicService::class.java)) {
                val intent = Intent(requireContext(), MusicService::class.java)
                requireActivity().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(requireContext()).registerReceiver(
                    mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )


                withContext(Dispatchers.Main) {
                    myService?.hmm()

                }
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



    override fun onDestroy() {
        super.onDestroy()
       stopRotate2(cdmode)
        id = null


        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(mediaPlayBackReceiver)






    }



    override fun onStop() {
        super.onStop()

       stopRotate2(cdmode)
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(mediaPlayBackReceiver)
    }


    @SuppressLint("SetTextI18n")
    private fun loadAlbums(){


        GlobalScope.launch(Dispatchers.IO) {
            val columns = arrayOf(
                MediaStore.Audio.Albums._ID,
                MediaStore.Audio.Albums.ALBUM,
                MediaStore.Audio.Albums.NUMBER_OF_SONGS
            )

            albumCursor = requireContext().contentResolver.query(MediaStore.Audio.Albums.EXTERNAL_CONTENT_URI,
                columns,null,null,null)
            albumCursor!!.let {
                if (it.moveToFirst()){
                    albumRows.clear()
                    do {

                       val id22 = it.position
                       val id23 = it.position+1
                        val album2 = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Albums.ALBUM))
                        val number2 = it.getInt(it.getColumnIndexOrThrow(MediaStore.Audio.Albums.NUMBER_OF_SONGS))

                        val newAlbum = AlbumInfo().apply {
                            id = id22
                            id2 = id23
                            album = album2
                            number = number2 }

                        albumRows.add(newAlbum)

                    }while (it.moveToNext())
                }
            }


            withContext(Dispatchers.Main){


                if (albumRows.size==0){
                    noAlbum.visibility = View.VISIBLE
                    albumLoading.visibility = View.GONE
                    recyclerView.adapter = AlbumRecyclerAdapter(requireContext(),this@AlbumFragment,albumRows)
                    recyclerView.layoutManager = LinearLayoutManager(requireContext())
                    swiper.isRefreshing = false
                    albumNumbers.text = "${albumCursor!!.count} albums"
                    runningChecker22()



                }else{
                    recyclerView.adapter = AlbumRecyclerAdapter(requireContext(),this@AlbumFragment,albumRows)
                    recyclerView.layoutManager = LinearLayoutManager(requireContext())
                    swiper.isRefreshing = false
                    albumWaker.visibility = View.GONE
                    albumNumbers.text = "${albumCursor!!.count} albums"






                }



            }
        }


        }


    fun passId(pos: Int){
        id = pos
        albumCursor!!.moveToPosition(id!!)
        helperCursor = albumCursor!!

       helperCursor.let {
            val id  = it!!.getInt(it.getColumnIndexOrThrow(MediaStore.Audio.Albums._ID))
           val name = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Albums.ALBUM))

          val intent = Intent(requireContext(),SongsInAlbumActivity::class.java)
           intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
          intent.putExtra("id",id)

           intent.putExtra("nm",name)
          startActivity(intent)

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