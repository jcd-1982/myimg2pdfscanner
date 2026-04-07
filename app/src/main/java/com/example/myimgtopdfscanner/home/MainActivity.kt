package com.example.myimgtopdfscanner.home

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myimgtopdfscanner.R
import com.example.myimgtopdfscanner.imageedit.ImageEditActivity
import com.example.myimgtopdfscanner.pdfcreation.Image2PdfConverter
import com.example.myimgtopdfscanner.pdfcreation.PdfCreationCallbackImpl
import com.example.myimgtopdfscanner.utils.ImagePicker


class MainActivity : AppCompatActivity(), OnImageClickListener {
    private lateinit var listImagesAdapter : ListImagesAdapter
    private lateinit var listImagesViewModel: ListImagesViewModel
    private val editImageLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult())
            { result -> onImageEdited(result) }
    private val pickImagesLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult())
            { result -> onImagesPicked(result) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        setListImagesAdapter(ListImagesAdapter(mutableListOf(), this))
        setListImagesViewModel(ViewModelProvider(this)[ListImagesViewModel::class.java],listImagesAdapter)
        setupButtonAddImages()
        setupRecyclerViewListImages()
        setupButtonGeneratePdf()
    }

    fun setListImagesAdapter(listImagesAdapter: ListImagesAdapter) {
        this.listImagesAdapter = listImagesAdapter
    }

    fun setListImagesViewModel(listImagesViewModel: ListImagesViewModel,listImagesAdapter: ListImagesAdapter) {
        this.listImagesViewModel = listImagesViewModel
        this.listImagesViewModel.imagesUris.observe(this) { uris ->
            listImagesAdapter.updateData(uris)
        }
    }

    fun setupButtonAddImages() {
        val buttonAddImages: Button = findViewById(R.id.buttonAddImages)
        buttonAddImages.setOnClickListener {
            ImagePicker.pickImages(pickImagesLauncher)
        }
    }

    fun setupRecyclerViewListImages() {
        val recyclerView: RecyclerView = findViewById(R.id.listImages)
        recyclerView.layoutManager = GridLayoutManager(this, 3)
        recyclerView.adapter = listImagesAdapter
        val spaceInPixels = resources.getDimensionPixelSize(R.dimen.item_spacing_1dp)
        val itemDecoration = SpacesItemDecoration(spaceInPixels)
        recyclerView.addItemDecoration(itemDecoration)
    }

    private fun setupButtonGeneratePdf() {
        val buttonGeneratePdf: Button = findViewById(R.id.buttonGeneratePdf)
        buttonGeneratePdf.setOnClickListener {
            Image2PdfConverter.convertImagesToPdf(context = this,  listImagesViewModel.getUris(),  PdfCreationCallbackImpl(this))
        }
    }

    fun onImagesPicked (result: ActivityResult){
        val uris:List<Uri>? = ImagePicker.extractUrisFromResult(result)
        uris?.let {listImagesViewModel.addImagesUris(uris)}
    }

    override fun onImageClick(position: Int) {
        val uri = listImagesViewModel.imagesUris.value?.get(position)
        uri?.let {
            launchEditImageActivity(it, position)
        }
    }

    private fun launchEditImageActivity(uri: Uri, position: Int) {
        val intent = Intent(this, ImageEditActivity::class.java).apply {
            putExtra("uri", uri.toString())
            putExtra("position", position)
        }
        editImageLauncher.launch(intent)
    }

    fun onImageEdited(result: ActivityResult) {
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val editedUriString = result.data!!.getStringExtra("uri")
            val position = result.data!!.getIntExtra("position", -1)
            if (editedUriString != null && position != -1) {
                val editedUri = Uri.parse(editedUriString)
                listImagesViewModel.updateImage(position, editedUri)
            }
            else {
                Log.e("MainActivity", "Image edit failed or canceled : bad uri or bad position")
            }
        }
        else {
            Log.e("MainActivity", "Image edit failed or canceled : result not ok or empty result")
        }
    }

    override fun onImageRemove(position: Int) {
        listImagesViewModel.removeImage(position)
    }


}