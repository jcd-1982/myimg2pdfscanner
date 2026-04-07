package com.example.myimgtopdfscanner.home

import android.annotation.SuppressLint
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myimgtopdfscanner.R
import com.squareup.picasso.Picasso

class ListImagesAdapter(private val images: MutableList<Uri>,
                        private val onImageClickListener: OnImageClickListener?) : RecyclerView.Adapter<ImageViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_list_images, parent, false)
        return ImageViewHolder(view,onImageClickListener)
    }

    override fun getItemCount() = images.size

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        val uri = images[position]
        Picasso.get()
            .load(uri)
            .error(R.drawable.ic_launcher_foreground)
            .placeholder(R.drawable.ic_launcher_foreground)
            .into(holder.imageView)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newImages: List<Uri>) {
        images.clear()
        images.addAll(newImages)
        notifyDataSetChanged()
    }



}
