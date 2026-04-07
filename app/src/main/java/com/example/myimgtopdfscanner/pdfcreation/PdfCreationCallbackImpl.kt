package com.example.myimgtopdfscanner.pdfcreation

import android.content.Context
import android.widget.Toast

class PdfCreationCallbackImpl(private val context: Context) :
    Image2PdfConverter.Companion.PdfCreationCallback {
    override fun onPdfCreated(success: Boolean, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}