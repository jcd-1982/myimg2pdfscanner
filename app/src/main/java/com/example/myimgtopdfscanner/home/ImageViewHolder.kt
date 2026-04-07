package com.example.myimgtopdfscanner.home

import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.myimgtopdfscanner.R

open class ImageViewHolder(itemView: View,onImageClickListener: OnImageClickListener?) : RecyclerView.ViewHolder(itemView) {
    val imageView: ImageView = itemView.findViewById(R.id.imageView)
    val buttonRemoveImage: ImageButton = itemView.findViewById(R.id.buttonRemoveImage)

    init {
        buttonRemoveImage.setOnClickListener {
            val position = adapterPosition

            if (position != RecyclerView.NO_POSITION) {
                onImageClickListener!!.onImageRemove(position)
            }
        }

        imageView.setOnClickListener {
            val position = adapterPosition
            if (position != RecyclerView.NO_POSITION) {
                onImageClickListener!!.onImageClick( position)
            }
        }
    }

}
