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

import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Suppress("DEPRECATION")
class FolderFragment : Fragment() {
    private lateinit var totalPlayer:TextView
    private lateinit var progressPlayer:TextView
    private lateinit var titlem: TextView
    private  var myService: MusicService?=null
    private lateinit var listView: RecyclerView
    private val folderRows = arrayListOf<FolderInfo>()
    private var cursor:Cursor?=null
    private lateinit var seekBarMode: ActualMiniSeekBar
    private lateinit var prevModee: ImageButton
    private lateinit var nextModee: ImageButton
    private lateinit var pausePlayModee: ImageButton
    private lateinit var cardmode: CardView
    private lateinit var cdmode: ImageView
    private  var helperCursor:Cursor?=null
    private lateinit var par:LinearLayout
    private lateinit var folderParent:LinearLayout
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout


    var id:Int?=null
    private lateinit var nofolder:LinearLayout
    private lateinit var fParent:RelativeLayout
    private lateinit var folderNumbers:TextView
    private var rotateAnimator: ObjectAnimator?=null
    private var rotateBehaviour: Boolean?=null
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
                    }

                }
                "WW"->{
                    seekBarMode.visibility = View.VISIBLE




                }
                "HIDE"->{
                    seekBarMode.visibility = View.GONE




                }

                "PLAYING" -> {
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

                "END" -> {
                    seekBarMode.visibility = View.GONE
                   stopRotate2(cdmode)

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





    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_folder, container, false)
        folderNumbers = view.findViewById(R.id.foldernumbers)
        swipeRefreshLayout = view.findViewById(R.id.folderswipe)
        swipeRefreshLayout.setColorSchemeColors(Color.MAGENTA)
        swipeRefreshLayout.setOnRefreshListener {
            getAllFolders()
            Snackbar.make(listView,"Refreshed",Snackbar.LENGTH_SHORT).show()

        }
        // loading logic
        folderParent = view.findViewById(R.id.folderloadingcontent)
        fParent = view.findViewById(R.id.fParent)
        nofolder = view.findViewById(R.id.nofolder)

        totalPlayer = view.findViewById(R.id.playertotalt)
        progressPlayer = view.findViewById(R.id.playerprogresst)

        par = view.findViewById(R.id.folderparent)

        listView = view.findViewById(R.id.folderPlaylist)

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





        return view
    }







    override fun onDestroy() {
        super.onDestroy()
        stopRotate2(cdmode)

        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(mediaPlayBackReceiver)





    }




    override fun onResume() {
        super.onResume()
        getAllFolders()
        runningChecker22()





    }

    override fun onStop() {
        super.onStop()
        stopRotate2(cdmode)
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mediaPlayBackReceiver)
    }



    @SuppressLint("SetTextI18n")
    private fun getAllFolders(){
        folderParent.visibility = View.VISIBLE
        GlobalScope.launch(Dispatchers.IO){
            val musicFolderPaths = mutableSetOf<String>()

            val projection = arrayOf(
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.DATA


            )
            val selection = "${MediaStore.Audio.Media.IS_MUSIC} !=0"
            cursor = requireActivity().contentResolver.query(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,selection,null,null
            )
            cursor!!.let {
                folderRows.clear()
                if (it.moveToFirst()){
                    do {
                        val nr = FolderInfo()

                        val filePath = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA))
                        nr.postion = it.position
                        val folderPath = filePath.substring(0,filePath.lastIndexOf("/"))
                        if (musicFolderPaths.add(folderPath)){
                            val folderName = folderPath.substring(folderPath.lastIndexOf("/")+1)
                            val actualFolder =  filePath.substring(0,filePath.lastIndexOf("/"))
                            nr.folderPath = folderName
                            nr.actualUrl = actualFolder

                            folderRows.add(nr)
                        }




                    }while (it.moveToNext())

                }
            }


            withContext(Dispatchers.Main){
                if (folderRows.size==0){
                    listView.adapter = FolderAdapter(requireContext(),folderRows,this@FolderFragment)
                    swipeRefreshLayout.isRefreshing = false
                    folderParent.visibility = View.GONE
                    nofolder.visibility = View.VISIBLE
                    folderNumbers.text = "${folderRows.count()} folders"


                }else{
                    listView.adapter = FolderAdapter(requireContext(),folderRows,this@FolderFragment)
                    swipeRefreshLayout.isRefreshing = false
                    fParent.visibility = View.GONE
                    folderNumbers.text = "${folderRows.count()} folders"
                    runningChecker22()

                }


            }
        }


    }


    fun positionr(pos:Int){
        id = pos
        val musicFolderPaths2 = mutableSetOf<String>()

        cursor!!.moveToPosition(id!!)
        helperCursor = cursor!!
        helperCursor!!.let {
            val filePath = it.getString(it.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA))
            val folderPath = filePath.substring(0,filePath.lastIndexOf("/"))
            if (musicFolderPaths2.add(folderPath)){

                val i = Intent(requireContext(),InFolderReaderActivity::class.java)
                i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                i.putExtra("path",folderPath)
                startActivity(i)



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



    private fun runningService(serviceClass:Class<*>):Boolean{
        val manager = requireActivity().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)){
            if (serviceClass.name==service.service.className){
                return true
            }
        }
        return false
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
