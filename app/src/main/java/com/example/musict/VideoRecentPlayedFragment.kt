package com.example.musict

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
import android.net.Uri
import android.os.Bundle
import android.os.IBinder
import android.provider.MediaStore
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class VideoRecentPlayedFragment : Fragment() {
    private lateinit var parent:LinearLayout
    private lateinit var rv:RecyclerView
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


                "Retry"->{
                   runningCheckerAftert()


                }
                "SHOWTIME"->{
                    runningCheckerAftert()

                }


            }

        }
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view =  inflater.inflate(R.layout.fragment_video_recent_played, container, false)
        parent = view.findViewById(R.id.videorecentParent)
        rv = view.findViewById(R.id.videorecentrv)

        runningChecker22()




        return view
    }

    override fun onResume() {
        super.onResume()
        runningCheckerAftert()
    }


    override fun onStop() {
        super.onStop()
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mediaPlayBackReceiver)



    }
    private fun runningChecker22(){

        val intent = Intent(requireContext(),MusicService::class.java)
        requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
        LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
            IntentFilter("MEDIA_PLAYER_STATUS")
        )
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
                retriveLastMemory222()



            }

        }

    }


    private fun retriveLastMemory222(){

        myService?.setUpRecyclerRecent(rv,
            parent,this@VideoRecentPlayedFragment)



    }

    // play specific
    fun moveToplayerSpecific(filecolumn:String,duration:Long){
        GlobalScope.launch (Dispatchers.IO){
            val f = getVideoUri(filecolumn)
            val tittle = f?.let { getVideoTitle(it) }
            val path = f?.let { getVideoPath(it) }
            val id = f?.let { getVideoId(it) }

            withContext(Dispatchers.Main){
                if (f==null){

                  Toast.makeText(requireContext(),"file error occurred",Toast.LENGTH_SHORT).show()
                }else{
                    stopForMe()
                    val intent = Intent(requireContext(), VideoPlayer::class.java)
                    intent.flags =  Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    intent.putExtra("tp",tittle)
                    intent.putExtra("idp",id)
                    intent.putExtra("ddp",duration)
                    intent.putExtra("rpp",path)
                    intent.putExtra("us","us2")
                    intent.setDataAndType(f, "video/")
                    startActivity(intent)

                }

            }
        }




    }
    private fun stopForMe(){
        myService?.videoPauser()

    }
    private  fun getVideoTitle(uri: Uri):String?{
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

    private  fun getVideoPath(uri: Uri):String?{
        val projection = arrayOf(MediaStore.Video.Media.DATA)
        val cursor = requireContext().contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
                return text
            }
            it.close()
        }
        return null



    }
    private  fun getVideoId(uri: Uri):Long?{
        val projection = arrayOf(MediaStore.Video.Media._ID)
        val cursor = requireContext().contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()){
                val text = it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                return text
            }
            it.close()
        }
        return null



    }


    private fun getVideoUri(filePath: String): Uri? {
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DATA

        )
        val selection = "${MediaStore.Video.Media.DATA}=?"
        val selectionArgs = arrayOf(filePath)
        val cursor: Cursor? =requireActivity().contentResolver.query(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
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



    fun deleteMovieInRecent(filePath: String){
        AlertDialog.Builder(requireContext(),R.style.customAlert)
            .setTitle("Delete from history..")
            .setMessage(filePath)
            .setPositiveButton("Remove"){d,_->
                myService?.deleteMovie(filePath)

                d.dismiss()

            }
            .setNegativeButton("Cancel"){d,_->
                d.dismiss()

            }
                .show()



    }





}
