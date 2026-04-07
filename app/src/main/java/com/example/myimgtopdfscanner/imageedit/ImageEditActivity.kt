package com.example.myimgtopdfscanner.imageedit

import android.app.Activity
import android.content.Intent
import android.graphics.ColorMatrixColorFilter
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import com.example.myimgtopdfscanner.R
import com.example.myimgtopdfscanner.utils.BitmapUtils
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class   ImageEditActivity : AppCompatActivity() {
    private lateinit var imageViewWrapper: ImageViewWrapper
    private lateinit var uCropLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_image_edit)

        setupImageViewWrapper()
        setupUCropLauncher()

        setupButtonCancel()
        setupButtonValidate()
        setupSliderContrast()
        setupSliderBrightness()
        setupButtonCrop()
    }

    fun setImageWrapper(imageViewWrapper: ImageViewWrapper) {
        this.imageViewWrapper = imageViewWrapper
    }

    private fun setupImageViewWrapper() {
        val uri = intent.getStringExtra("uri")!!.toUri()
        val imageView = findViewById<ImageView>(R.id.editedImageView)
        setImageWrapper(ImageViewWrapper(uri,imageView))
    }

    fun setUCropLauncher(uCropLauncher: ActivityResultLauncher<Intent>) {
        this.uCropLauncher = uCropLauncher
    }

    private fun setupUCropLauncher () {
        uCropLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()){
                result -> handleUCropLauncherResult(result)
        }
    }

    fun handleUCropLauncherResult(result: ActivityResult) {
        val uri = UCropManager.handleUCropResult(result.resultCode, result.data)
        uri?.let {imageViewWrapper.updateImage(uri)}
    }

    private fun setupButtonCancel() {
        val buttonCancel: ImageButton = findViewById(R.id.buttonCancel)
        buttonCancel.setOnClickListener {
            setResult(Activity.RESULT_CANCELED, null)
            finish()
        }
    }

    private fun setupButtonValidate() {
        val buttonValidate: ImageButton = findViewById(R.id.buttonValidate)
        buttonValidate.setOnClickListener {
            val brightness = findViewById<SeekBar>(R.id.sliderBrightness).progress
            val contrast = findViewById<SeekBar>(R.id.sliderContrast).progress

            val originalBitmap = BitmapUtils.loadBitmapFromUri(this, imageViewWrapper.imageUri)
            val editedBitmap = BitmapUtils.applyFilters(originalBitmap, brightness, contrast)

            val uri = BitmapUtils.saveBitmapToPath(editedBitmap, cacheDir.absolutePath)

            val resultIntent = Intent().apply {
                putExtra("uri", uri.toString())
                putExtra("position", intent.getIntExtra("position", -1))
            }
            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }

    private fun setupSliderBrightness () {
        val sliderBrightness: SeekBar = findViewById(R.id.sliderBrightness)
        val sliderContrast: SeekBar = findViewById(R.id.sliderContrast)
        val textViewBrightness: TextView = findViewById(R.id.textViewBrightness)
        sliderBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateImagePreview(progress, sliderContrast.progress)
                textViewBrightness.text = getString(R.string.brightness_label_with_value, progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {/*not required*/}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {/*not required*/}
        })
    }

    private fun setupSliderContrast () {
        val sliderContrast: SeekBar = findViewById(R.id.sliderContrast)
        val sliderBrightness: SeekBar = findViewById(R.id.sliderBrightness)
        val textViewContrast: TextView = findViewById(R.id.textViewContrast)
        sliderContrast.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateImagePreview(sliderBrightness.progress, progress)
                textViewContrast.text = getString(R.string.contrast_label_with_value, progress)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {/*not required*/}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {/*not required*/}
        })
    }

    /**
     * Updates the preview by combining both filters so the user sees the real result.
     */
    private fun updateImagePreview(brightness: Int, contrast: Int) {
        val finalMatrix = BitmapUtils.getContrastMatrix(contrast)
        finalMatrix.postConcat(BitmapUtils.getBrightnessMatrix(brightness))
        imageViewWrapper.imageView.colorFilter = ColorMatrixColorFilter(finalMatrix)
    }

    private fun setupButtonCrop() {
        val buttonCrop: Button = findViewById(R.id.buttonCrop)
        buttonCrop.setOnClickListener {
            val destinationUri = Uri.fromFile(File(cacheDir, "${SimpleDateFormat("yyyyMMddHHmmss",
                Locale.getDefault()).format(Date())}-croppedImage.jpg"))
            UCropManager.startUCrop(uCropLauncher, imageViewWrapper.imageUri, destinationUri, this)
        }
    }

}