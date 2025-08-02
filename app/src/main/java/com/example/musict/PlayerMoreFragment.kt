package com.example.musict

import android.content.ContentUris
import android.content.Context
import android.content.Intent

import android.media.RingtoneManager
import android.net.Uri
import android.os.Bundle

import android.provider.MediaStore
import android.provider.Settings

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.coordinatorlayout.widget.CoordinatorLayout

import com.google.android.material.bottomsheet.BottomSheetDialogFragment

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Suppress("DEPRECATION")
class PlayerMoreFragment :BottomSheetDialogFragment() {
    private lateinit var ringtoneP:LinearLayout
    private lateinit var playerringtone22:TextView
    private lateinit var playerfav:LinearLayout
    private lateinit var playerfav22:TextView
    private lateinit var playerMoreConverter:TextView

    override fun onStart() {
        super.onStart()
        dialog?.let {
            val bottomSheet = it.findViewById<CoordinatorLayout>(R.id.playermore)
            bottomSheet?.layoutParams?.height = (resources.displayMetrics.heightPixels*0.26).toInt()
            bottomSheet?.viewTreeObserver?.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener{
                override fun onGlobalLayout() {
                    bottomSheet.viewTreeObserver?.removeOnGlobalLayoutListener(this)

                }

            })

        }

    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

       val view =  inflater.inflate(R.layout.fragment_player_more, container, false)
       playerMoreConverter = view.findViewById(R.id.playermoreconverter)
        playerMoreConverter.setOnClickListener {
            allToast("under development")
        }
        ringtoneP = view.findViewById(R.id.playerringtone)
        ringtoneP.setOnClickListener {
            val editor = requireActivity().getSharedPreferences("songids",Context.MODE_PRIVATE)
           val id =  editor.getLong("songidd", 0L)
            if (id>0){
                checkRingTone(id)

            }



        }
        playerringtone22 = view.findViewById(R.id.playerringtone22)
        playerringtone22.setOnClickListener {
            val editor = requireActivity().getSharedPreferences("songids",Context.MODE_PRIVATE)
            val id =  editor.getLong("songidd", 0L)
            if (id>0){
                checkRingTone(id)

            }


        }

        playerfav = view.findViewById(R.id.playerfav)
        playerfav22 = view.findViewById(R.id.playerfav22)
        playerfav.setOnClickListener {
            val playerMoreFragment = PlaylistMiniFragment()
            playerMoreFragment.show(requireActivity().supportFragmentManager,playerMoreFragment.tag)
            this@PlayerMoreFragment.dismiss()


        }
        playerfav22.setOnClickListener {
            val playerMoreFragment = PlaylistMiniFragment()
            playerMoreFragment.show(requireActivity().supportFragmentManager,playerMoreFragment.tag)
            this@PlayerMoreFragment.dismiss()


        }



        return  view
    }




    private fun allToast(message:String){
        Toast.makeText(requireContext(),message, Toast.LENGTH_SHORT).show()


    }





    private fun checkRingTone(audioId:Long){
        GlobalScope.launch(Dispatchers.IO) {
            val audioUrl = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,audioId)

            withContext(Dispatchers.Main){
                if (!Settings.System.canWrite(requireContext())){
                    val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
                    intent.data = Uri.parse("package:${requireActivity().packageName}")
                    startActivityForResult(intent,44)
                    Toast.makeText(requireContext(),"Requiring permission please repeat the process  for ringtone setup",Toast.LENGTH_LONG).show()

                }else{
                    setUpRingTone(audioUrl,requireContext())
                }

            }
        }




    }




    private fun setUpRingTone(audioId: Uri,context: Context){
        if (Settings.System.canWrite(context)){
            RingtoneManager.setActualDefaultRingtoneUri(context,
                RingtoneManager.TYPE_RINGTONE,audioId)

            allToast("Ringtone set successfully")
            this.dismiss()

        }else{
            val intent = Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS)
            intent.data = Uri.parse("package:${requireActivity().packageName}")
            startActivityForResult(intent,44)
            allToast("Requiring permission please repeat the process  for ringtone setup")

        }

    }











}