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
import android.transition.Fade
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.LinearInterpolator
import android.view.animation.RotateAnimation
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.SeekBar
import android.widget.TextView


import androidx.cardview.widget.CardView
import androidx.localbroadcastmanager.content.LocalBroadcastManager


import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

import com.google.android.gms.ads.MobileAds
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Suppress("DEPRECATION", "DEPRECATION")
class ArtistFragment : Fragment() {
    private lateinit var totalPlayer: TextView
    private lateinit var progressPlayer: TextView
    private lateinit var recyclerView: RecyclerView
    private val artistRows = arrayListOf<ArtistInfo>()
    private var albumListCursor: Cursor? = null
    private var myService: MusicService? = null
    var id: Int? = null
    private lateinit var seekBarMode: ActualMiniSeekBar
    private lateinit var prevModee: ImageButton
    private lateinit var nextModee: ImageButton
    private lateinit var pausePlayModee: ImageButton
    private lateinit var cardmode: CardView
    private lateinit var cdmode: ImageView
    private lateinit var titlem: TextView
    private var rotatingMode:Boolean = false
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var laodingArtist: LinearLayout
    private lateinit var artistLoadingParent: RelativeLayout
    private lateinit var noArtist: LinearLayout
    private lateinit var artistNumbers: TextView
    private var rotateAnimator: ObjectAnimator?=null
    private var rotateBehaviour: Boolean?=null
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
                    rotateBehaviour =  true
                    cardmode.apply {
                        visibility = View.VISIBLE

                    }

                    pausePlayModee.setImageResource(R.drawable.mpauser)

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

                "WAKEN" -> {
                    cardmode.apply {
                        visibility = View.VISIBLE

                    }


                }
                "ENDD"->{

                    seekBarMode.isEnabled = false
                   stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.playall)

                }

                "END" -> {
                    pausePlayModee.setImageResource(R.drawable.playall)

                   stopRotate2(cdmode)
                    seekBarMode.isEnabled = false


                }

                "PAUSE" -> {
                    stopRotate2(cdmode)
                    pausePlayModee.setImageResource(R.drawable.playall)
                    cardmode.apply {
                        visibility = View.VISIBLE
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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_artist, container, false)
        artistNumbers = view.findViewById(R.id.artistumbers)
        noArtist = view.findViewById(R.id.noartist)
        artistLoadingParent = view.findViewById(R.id.artistloadingParent)
        laodingArtist = view.findViewById(R.id.artistloadingcontent)
        swipeRefreshLayout = view.findViewById(R.id.artistswipe)
        swipeRefreshLayout.setColorSchemeColors(Color.MAGENTA)
        swipeRefreshLayout.setOnRefreshListener {
            x()


        }


        totalPlayer = view.findViewById(R.id.playertotalt)
        progressPlayer = view.findViewById(R.id.playerprogresst)

        recyclerView = view.findViewById(R.id.rv2)
        prevModee = view.findViewById(R.id.prevmode)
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

        laodingArtist.visibility = View.VISIBLE



        x()


        return view
    }


    @SuppressLint("SetTextI18n")
    fun x() {
        // out of main Thread
        GlobalScope.launch(Dispatchers.IO) {

            val columns = arrayOf(
                MediaStore.Audio.Artists._ID,
                MediaStore.Audio.Artists.ARTIST,
                MediaStore.Audio.Artists.NUMBER_OF_ALBUMS,
                MediaStore.Audio.Artists.NUMBER_OF_TRACKS
            )
            albumListCursor = requireActivity().contentResolver.query(
                MediaStore.Audio.Artists.EXTERNAL_CONTENT_URI,
                columns, null, null, null
            )

            albumListCursor!!.let {
                if (it.moveToFirst()) {
                    artistRows.clear()
                    do {
                        val nb = ArtistInfo().apply {
                            id = it.getInt(it.getColumnIndexOrThrow(MediaStore.Audio.Artists._ID))
                            artista = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Artists.ARTIST))
                            numberof = it.getInt(it.getColumnIndexOrThrow(MediaStore.Audio.Artists.NUMBER_OF_ALBUMS))
                            numberoftracks = it.getInt(it.getColumnIndexOrThrow(MediaStore.Audio.Artists.NUMBER_OF_TRACKS))
                        }
                        artistRows.add(nb)
                    } while (it.moveToNext())


                }

            }

            withContext(Dispatchers.Main) {
                if (artistRows.size == 0) {
                    recyclerView.adapter =
                        ArtistAdapter(requireContext(), this@ArtistFragment, artistRows)
                    runningChecker22()
                    swipeRefreshLayout.isRefreshing = false
                    laodingArtist.visibility = View.GONE
                    noArtist.visibility = View.VISIBLE
                    artistNumbers.text = "${albumListCursor!!.count}"

                } else {
                    recyclerView.adapter =
                        ArtistAdapter(requireContext(), this@ArtistFragment, artistRows)
                    runningChecker22()
                    swipeRefreshLayout.isRefreshing = false
                    artistLoadingParent.visibility = View.GONE
                    artistNumbers.text = "${albumListCursor!!.count} artist category"


                }


            }


        }

    }

    fun passPosition(position: Int, name: String) {
        val intent = Intent(requireContext(), ArtistReaderActivity::class.java)
        id = position
        intent.putExtra("at", id)
        intent.putExtra("nn", name)
        startActivity(intent)

    }

    override fun onResume() {
        super.onResume()
        x()
        runningChecker22()


    }

    override fun onStop() {
        super.onStop()

      stopRotate2(cdmode)
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mediaPlayBackReceiver)
    }

    override fun onDestroy() {
        super.onDestroy()
      stopRotate2(cdmode)
        id = null
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mediaPlayBackReceiver)


    }






    private fun runningChecker22(){
        if (runningService(MusicService::class.java)){
            val intent = Intent(requireContext(),MusicService::class.java)
            requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
            LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
                IntentFilter("MEDIA_PLAYER_STATUS")
            )

            myService?.hmm()

        }else{
            serviceStart()
        }
    }
    private fun serviceStart(){
        GlobalScope.launch(Dispatchers.IO) {
            val intent =Intent(requireContext(),MusicService::class.java)
            requireActivity().startService(intent)
            requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)

            withContext(Dispatchers.Main){
                runningChecker22()
            }


        }

    }



    private fun runningService(serviceClass: Class<*>): Boolean {
        val manager =
            requireActivity().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }


    private fun formatString(s: Long): String {
        val h = s / 3600000
        val m = (s % 3600000) / 60000
        val ss = ((s % 3600000) % 60000) / 1000
        return if (h > 0) {
            String.format("%02d:%02d:%02d", h, m, ss)

        } else {
            String.format("%02d:%02d", m, ss)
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




