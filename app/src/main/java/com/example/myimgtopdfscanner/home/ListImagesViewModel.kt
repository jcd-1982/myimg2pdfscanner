package com.example.myimgtopdfscanner.home

import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ListImagesViewModel: ViewModel() {

    private val _imagesUris = MutableLiveData<List<Uri>>()
    val imagesUris: LiveData<List<Uri>> = _imagesUris

    fun addImagesUris(uris: List<Uri>) {
        val currentUris = _imagesUris.value.orEmpty().toMutableList()
        currentUris.addAll(uris)
        _imagesUris.value = currentUris
    }

    fun removeImage(position: Int) {
        val currentUris = _imagesUris.value.orEmpty().toMutableList()
        currentUris.removeAt(position)
        _imagesUris.value = currentUris

    }

    fun updateImage(position: Int, newUri: Uri) {
        val currentUris = _imagesUris.value.orEmpty().toMutableList()
        currentUris[position] = newUri
        _imagesUris.value = currentUris
    }

    fun getUris(): List<Uri> {
        return _imagesUris.value.orEmpty()
    }

}