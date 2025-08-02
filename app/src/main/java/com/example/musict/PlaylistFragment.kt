package com.example.musict

import android.app.ActivityManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ServiceConnection
import android.database.Cursor
import android.os.Bundle

import android.os.IBinder
import android.provider.MediaStore
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton

import android.widget.RelativeLayout
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContentProviderCompat.requireContext

import androidx.localbroadcastmanager.content.LocalBroadcastManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File


@Suppress("DEPRECATION")
class PlaylistFragment : Fragment() {
    private lateinit var recyclerView : RecyclerView
    private lateinit var fab:ImageButton
    var id:Int?=null

    private lateinit var noPlaylist:RelativeLayout

    private lateinit var context: Context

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
            when(intent?.getStringExtra("ACTION")) {

                "NOEMPTY"->{
                   noPlaylist.visibility = View.GONE


                }
                "POMBE"->{
                    runningCheckerAfter()
                }
                "EMPTY"->{
                    noPlaylist.visibility = View.VISIBLE
                   Snackbar.make(recyclerView,"No playlist",Snackbar.LENGTH_SHORT).show()

                }
                "NNY"->{

                    val name = intent.getStringExtra("NNN")

                  deletePlaylist(name)



                }
                "RRID"->{

                    val playListName = intent.getStringExtra("RRNAME")
                    moveToReader(playListName)




                }


            }

        }

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_song_play_list, container, false)
        noPlaylist = view.findViewById(R.id.noplaylist)


        recyclerView = view.findViewById(R.id.playlistss)
        fab = view.findViewById(R.id.fab)
        fab.setOnClickListener {
            createDialog(requireContext())

        }
        context = requireContext()

       runningChecker22()
        return view
    }

    private fun createDialog(context: Context){
        val builder = AlertDialog.Builder(context,R.style.customAlert)
        builder.setTitle("Create new Playlist")

        val input = EditText(context)
        builder.setView(input)

        builder.setPositiveButton("Ok"){_,_->
            val userInPut = input.text.toString().trim()
            GlobalScope.launch(Dispatchers.IO) {
                if (userInPut.isNotEmpty()){
                    loadAll(userInPut)

                }
                withContext(Dispatchers.Main){
                    runningCheckerAfter()


                }

            }


        }
        builder.setNegativeButton("Cancel"){ d, _ ->
            d.cancel()
        }
        val dialog = builder.create()
        dialog.show()



    }
    private fun loadAll(userInput:String){
          makeNew(userInput)


    }

// move to reader
    private fun moveToReader(name: String?){
        val intent = Intent(requireContext(),PlayListReader::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        intent.putExtra("name",name)
        startActivity(intent)
    }


    private fun deletePlaylist(name: String?) {
        val n = name?.lowercase()
        if (n=="favourites"||n=="recently played"){
            Snackbar.make(recyclerView,"delete access denied $name",Snackbar.LENGTH_SHORT).show()
        }else{
            android.app.AlertDialog.Builder(requireContext(), R.style.customAlert)
                .setMessage("$name playlist will be deleted are you Sure?")
                .setPositiveButton("Delete") { d, _ ->

                    deleteBoy(name)

                    d.dismiss()

                }
                .setNegativeButton("Cancel") { d, _ ->
                    d.dismiss()

                }
                .show()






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



    private fun runningChecker22(){
        GlobalScope.launch (Dispatchers.IO){
            if (runningService(MusicService::class.java)){
                val intent = Intent(requireContext(),MusicService::class.java)
                requireActivity().bindService(intent,serviceConnection, Context.BIND_AUTO_CREATE)
                LocalBroadcastManager.getInstance(requireContext()).registerReceiver(mediaPlayBackReceiver,
                    IntentFilter("MEDIA_PLAYER_STATUS")
                )


            }

            withContext(Dispatchers.Main){
                runningCheckerAfter()
            }
        }

    }
    private fun runningCheckerAfter(){

        myService?.showResults(recyclerView)

    }

    private fun makeNew(f:String){
        myService?.createPlaylist(f)
    }

    override fun onStop() {
        super.onStop()
        myService?.shower = false

    }

    override fun onDestroy() {
        super.onDestroy()
        LocalBroadcastManager.getInstance(requireContext()).unregisterReceiver(mediaPlayBackReceiver)
    }


    private fun deleteBoy(name: String?) {
        myService?.shower = false
        myService?.actaulPlaylistDelete(name!!)




    }








}