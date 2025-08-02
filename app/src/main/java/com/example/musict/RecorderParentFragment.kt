package com.example.musict


import android.os.Bundle

import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class RecorderParentFragment : Fragment() {


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.downloderrealmain, container, false)

            bb(view)

        return view
    }

    private fun bb(view: View){
        val viewPager = view.findViewById<androidx.viewpager2.widget.ViewPager2>(R.id.dviewpager2)
        val tabLayout = view.findViewById<TabLayout>(R.id.dtablayout2)
        viewPager.adapter = RecorderPagerAdapter(requireActivity())
        TabLayoutMediator(tabLayout,viewPager){tab,position->

            tab.text = when(position){
                0->"Record"
                1->"RecordedFiles"
                else->null
            }


        }.attach()


    }




}