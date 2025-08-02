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
import android.content.pm.PackageManager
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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Suppress("DEPRECATION")
class Video : Fragment() {
    private lateinit var lastplayedParent: LinearLayout
    private lateinit var recyclerView: RecyclerView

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
                "SHOWTIME"->{
                    retriveLastMemory222()

                }


            }

        }
    }




    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_video, container, false)
        if (ContextCompat.checkSelfPermission(requireContext(),android.Manifest.permission.READ_EXTERNAL_STORAGE)!= PackageManager.PERMISSION_GRANTED){
            ActivityCompat.requestPermissions(requireActivity(), arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE),15)
        }else{
            bb(view)

        }


        return view
    }
    @SuppressLint("UseCompatLoadingForDrawables")
    private fun bb(view: View){
        lastplayedParent = view.findViewById(R.id.lastplayedparent)
        recyclerView = view.findViewById(R.id.videohistoryplay)

        val viewPager = view.findViewById<androidx.viewpager2.widget.ViewPager2>(R.id.viewpager2)
        val tabLayout = view.findViewById<TabLayout>(R.id.tablayout2)
        viewPager.adapter = VideoPagerAdapter(requireActivity())
        TabLayoutMediator(tabLayout,viewPager){tab,position->

            tab.text = when(position){
                0->"Videos"

                1->"Folders"
                2->"Recently played"


                else->null
            }


        }.attach()



    }

    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty()&&requestCode==15){
            bb(requireView())

        }else{

            ActivityCompat.requestPermissions(requireActivity(), arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE),15)

        }
    }

    /// RETRIVE
    private fun retriveLastMemory222(){
        myService?.setUpRecyclerForHistory(recyclerView, lastplayedParent,this@Video)

    }


    override fun onResume() {
        super.onResume()
        runningChecker()
    }
    private fun runningChecker(){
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
    private fun runningService(serviceClass:Class<*>):Boolean{
        val manager = requireActivity().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)){
            if (serviceClass.name==service.service.className){
                return true
            }
        }
        return false
    }


    // go to player
    // size
    private  fun getVideoTitle(uri: Uri):String?{
        val projection = arrayOf(MediaStore.Video.Media.TITLE)
        val cursor = requireContext().contentResolver.query(
            uri,projection,null,null,null
        )
        cursor!!.let {
            if (it.moveToFirst()) {
                return it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE))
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
            if (it.moveToFirst()) {
                return it.getString(it.getColumnIndexOrThrow(MediaStore.Video.Media.DATA))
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
            if (it.moveToFirst()) {
                return it.getLong(it.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
            }
            it.close()
        }
        return null



    }


    private fun getAudioUri(filePath: String): Uri? {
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


    private fun stopForMe(){
        myService?.videoPauser()

    }



    fun moveToplayerSpecific(filecolumn:String,duration:Long){
        GlobalScope.launch (Dispatchers.IO){
            val f = getAudioUri(filecolumn)
            val tittle = f?.let { getVideoTitle(it) }
            val path = f?.let { getVideoPath(it) }
            val id = f?.let { getVideoId(it) }

            withContext(Dispatchers.Main){
                if (f==null){
                    lastplayedParent.visibility = View.GONE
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



}