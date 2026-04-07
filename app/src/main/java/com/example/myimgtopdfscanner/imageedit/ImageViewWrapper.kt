package com.example.myimgtopdfscanner.imageedit

import android.net.Uri
import android.widget.ImageView
import com.example.myimgtopdfscanner.R
import com.squareup.picasso.Picasso

class ImageViewWrapper(var imageUri: Uri, var imageView: ImageView) {
    init {
        updateImage(imageUri)
    }

    fun updateImage(uri:Uri){
        imageUri=uri
        Picasso.get()
            .load(imageUri)
            .error(R.drawable.ic_launcher_foreground)
            .placeholder(R.drawable.ic_launcher_foreground)
            .into(imageView)
    }

}