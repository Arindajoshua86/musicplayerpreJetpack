package com.example.musict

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
import android.database.Cursor


import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build

import android.os.Bundle
import android.os.IBinder
import android.provider.MediaStore

import android.transition.Fade

import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout

import android.widget.TextView
import android.widget.Toast
import androidx.localbroadcastmanager.content.LocalBroadcastManager


import androidx.recyclerview.widget.LinearLayoutManager

import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


@Suppress("DEPRECATION")
class VideosFragment : Fragment() {
    private val videoRows = arrayListOf<VideoInfo>()

    private var cursor: Cursor?=null

    private lateinit var list:RecyclerView
    private lateinit var txt:TextView
    private val added = "${MediaStore.Video.Media.DATE_ADDED} DESC"
    var id:Int?=null
    var loadwayR:String?=null
    private var idToDialog:Int?=null
    private var idToDelete:Long?=null
    private lateinit var helperCursor: Cursor
    private lateinit var swipeRefreshLayout: SwipeRefreshLayout
    private lateinit var adView: AdView

    private lateinit var videoLoading:LinearLayout
    private lateinit var videoSort:TextView

    private val sortby = "${MediaStore.Video.Media.TITLE} ASC"
    private val za = "${MediaStore.Video.Media.TITLE} DESC"
    private val dateAdded = "${MediaStore.Video.Media.DATE_ADDED} DESC"
    private val sortOldest = "${MediaStore.Video.Media.DATE_ADDED} ASC"
    private val durationR = "${MediaStore.Video.Media.DURATION} DESC"
    private val shortest = "${MediaStore.Video.Media.DURATION} ASC"
    private val artist = MediaStore.Video.Media.ARTIST
    private val album = MediaStore.Video.Media.ALBUM
    private  var myService: MusicService?=null
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            myService = (service as MusicService.MyBinder).getService()



        }

        override fun onServiceDisconnected(name: ComponentName?) {
            myService = null

        }
    }
    private val mediaPlayBackReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.getStringExtra("ACTION")) {
                "ads"->{
                    playAds()
                }
                "hideads"->{
                    hideAds()
                }

                "R" -> {


                    runningChecker22()



                }

                "Retry"->{
                    videoLoading.visibility = View.VISIBLE
                    queryAndCheck()


                }
                "SHOWTIME"->{
                   runningCheckerAftert()

                }


            }

        }
    }



    @SuppressLint("SetTextI18n", "SuspiciousIndentation")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        requireActivity().window.exitTransition= Fade()
        requireActivity().window.enterTransition = Fade()


        val view = inflater.inflate(R.layout.fragment_videos, container, false)



        videoSort = view.findViewById(R.id.videosort)
        videoSort.setOnClickListener {
         val sv = VideoSortFragment(this)
            sv.show(requireActivity().supportFragmentManager,sv.tag)

        }
        videoLoading = view.findViewById(R.id.videoloadingcontent)

        swipeRefreshLayout = view.findViewById(R.id.videorefresher)
        list = view.findViewById(R.id.lll)
        txt = view.findViewById(R.id.allvideos)
        MobileAds.initialize(requireContext()){}
        adView = view.findViewById(R.id.alladview)
        adView.visibility = View.GONE
        swipeRefreshLayout.setColorSchemeColors(resources.getColor(R.color.green))
        swipeRefreshLayout.setOnRefreshListener {
          queryAndCheck()
        }
        runningChecker22()
        queryAndCheck()







        return  view
    }

    override fun onResume() {
        super.onResume()
        runningCheckerAftert()

    }


    fun stopForMe(){
        myService?.videoPauser()

    }
     // move to player
     private  fun titleTo(uri: Uri):String?{
         val projection = arrayOf(MediaStore.Video.Media.TITLE)
         val cursor = requireContext().contentResolver.query(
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

    fun moveToPlayer(pos:Int, path: String){

        val f = getAudioUri(path)
        if (f==null){
            Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
        }else{

            id = pos
            cursor!!.moveToPosition(id!!)
            helperCursor = cursor!!
            val cp = helperCursor.position
           stopForMe()
            helperCursor.let {

                val filecolumn = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                val pp = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                val idt2 = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                val title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
               val uri = getAudioUri(filecolumn)
                val intent = Intent(requireContext(), VideoPlayer::class.java)
                intent.flags =  Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                intent.putExtra("t",title)
                intent.putExtra("nn",cp)
                intent.putExtra("load",loadwayR)
                intent.putExtra("idv",idt2)
                intent.putExtra("datap",pp)
                intent.putExtra("us","us1")
                intent.setDataAndType(uri, "video/")
                startActivity(intent)



            }

        }


    }
    fun showDialog(x:Int,y:Long,path: String){
        val f = getAudioUri(path)


        if (f==null){
            Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
        }else{
            idToDialog = x
            idToDelete = y
            cursor!!.moveToPosition(idToDialog!!)
            helperCursor = cursor!!
            val dialog = VideoMoreFragment(path,helperCursor, this)
            dialog.show(requireActivity().supportFragmentManager, dialog.tag)

        }



    }
    fun saveIt(name:String){
        val editor = requireActivity().getSharedPreferences("vs",Context.MODE_PRIVATE).edit()
        editor.putString("v",name)
        editor.apply()
    }
    @SuppressLint("SetTextI18n")
    fun  queryAndCheck(){


        val prefs = requireActivity().getSharedPreferences("vs",Context.MODE_PRIVATE)
        val sortM = prefs.getString("v","Default")

        when(sortM){
            "oldest"->{
                videoSort.text = "Oldest"
                loadwayR = "Oldest"
                loadVideos(sortOldest)

            }
            "va"->{

                videoSort.text = "Artist"
                loadwayR = "Artist"
                loadVideos(artist)
            }
            "vab"->{

                videoSort.text = "Album"
                loadwayR = "Album"
                loadVideos(album)

            }
            "vd"->{

                videoSort.text = "Newest"
                loadwayR = "Newest"
                loadVideos(dateAdded)
            }

            "az"->{

                videoSort.text = "A-Z"
                loadwayR = "A-Z"
                loadVideos(sortby)
            }
            "za"->{
                videoSort.text = "Z-A"
                loadwayR = "Z-A"
                loadVideos(za)

            }
            "shortest"->{
                videoSort.text = "Shortest"
                loadwayR = "Shortest"
                loadVideos(shortest)

            }


            "du"->{

                videoSort.text = "Duration"
                loadwayR = "Duration"
                loadVideos(durationR)
            }
            else->{
                loadwayR = "Newest"
                loadVideos(added)
            }
        }

    }
    @SuppressLint("SetTextI18n")
    fun loadVideos(sort:String){
        videoLoading.visibility = View.VISIBLE

        GlobalScope.launch(Dispatchers.IO) {

            val videoColumns = arrayOf(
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




            cursor = requireActivity().contentResolver.query(
               uri,
                videoColumns, null, null, sort)

            cursor!!.let {
                if (it.moveToFirst()){

                    videoRows.clear()
                    do {

                        val newVideos = VideoInfo()

                        val idt = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                        newVideos.idDelete = idt
                        newVideos.mimeType = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE))
                        newVideos.filePath = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                        newVideos.title = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
                        newVideos.size = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE))
                        newVideos.duration = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION))
                        newVideos.resolution = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.RESOLUTION))
                        newVideos.widthv = it.getInt(it.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH))
                        newVideos.id  = it.position
                        val contentUri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,idt)
                        newVideos.idtfilepath = contentUri
                        newVideos.heightv = it.getInt(it.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT))

                        videoRows.add(newVideos)

                    }while (it.moveToNext())










                }





            }
            withContext(Dispatchers.Main){
                list.adapter = VideoListAdapter(this@VideosFragment, requireContext(), videoRows)
                list.layoutManager = LinearLayoutManager(requireContext())
                swipeRefreshLayout.isRefreshing = false
                videoLoading.visibility = View.GONE
                txt.text = "Scanned: ${cursor!!.count } videos"







            }




        }




        }
    private fun playAds(){
        val adRequest = AdRequest.Builder().build()
       adView.visibility = View.VISIBLE
        adView.loadAd(adRequest)

    }
    private fun hideAds(){
       adView.visibility = View.GONE

    }


    private fun showAdsReceiver(){
        if (myService?.isConnected== true){
            playAds()
        }else{
            hideAds()
        }



    }

    override fun onStop() {
        super.onStop()
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mediaPlayBackReceiver)



    }



    private fun getAudioUri(filePath: String): Uri? {
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DATA

        )
        val selection = "${MediaStore.Video.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor:Cursor? =requireActivity().contentResolver.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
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



    @SuppressLint("SuspiciousIndentation")
    private fun runningChecker22(){

        val intent = Intent(requireContext(),MusicService::class.java)
                requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )
    }
    private fun runningCheckerAftert(){
        GlobalScope.launch (Dispatchers.IO){
            if (runningService(MusicService::class.java)){

                val intent = Intent(requireContext(),MusicService::class.java)
                requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )
            }

            withContext(Dispatchers.Main){

                showAdsReceiver()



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

   fun deleteVideo(path: String){
       GlobalScope.launch (Dispatchers.IO){
           val s = getAudioUri(path)
           val title = s?.let { titleTo(it) }
           withContext(Dispatchers.Main){

               if (s==null){
                   Toast.makeText(requireContext(),"file is empty",Toast.LENGTH_SHORT).show()
               }else {
                   if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                       AlertDialog.Builder(requireContext(),R.style.customAlert)
                           .setTitle("Android privacy policy")
                           .setMessage("for android version 10 and above you must use File manager to delete or rename")
                           .setPositiveButton("Ok"){d,_->

                               d.dismiss()

                           }

                           .show()

                   } else {
                       AlertDialog.Builder(requireContext(), R.style.customAlert)
                           .setTitle("Delete video..")
                           .setMessage(title)
                           .setPositiveButton("Yes") { d, _ ->
                               myService?.deleteVideo(path)
                               d.dismiss()
                               queryAndCheck()

                           }
                           .setNegativeButton("No") { d, _ ->
                               d.dismiss()

                           }
                           .show()

                   }
               }

           }
       }

   }


















}



