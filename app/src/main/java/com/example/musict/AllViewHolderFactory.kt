package com.example.musict

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class AllViewHolderFactory(private val context: Context):ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(AllViewHolder::class.java)){
            @Suppress("UNCHECKED_CAST")
            return  AllViewHolder(context)as  T

        }
        throw IllegalArgumentException("unknown viewmodel class")
    }
}