# MyImgToPdfScanner

A simple and efficient Android application that allows users to scan or select images, edit them (crop, rotate, adjust brightness/contrast), and convert them into high-quality PDF documents.

## Features

- **Image Selection:** Pick multiple images from your gallery or capture them using the camera.
- **Image Editing:**
  - **Crop & Rotate:** Precision cropping and rotation using [uCrop](https://github.com/Yalantis/uCrop).
  - **Brightness & Contrast:** Real-time adjustment of image levels.
  - **Full Resolution Processing:** Edits are applied to the original high-resolution pixels to ensure no quality loss.
- **High-Quality PDF Generation:**
  - **DPI Preservation:** PDF pages are automatically sized to match the image dimensions, ensuring sharpness.
  - **Batch Conversion:** Convert multiple images into a single multi-page PDF.
- **Easy Sharing:** Generated PDFs are saved directly to the **Downloads** folder for easy access and sharing.

## Tech Stack

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI:** XML Layouts with Material Design.
- **Image Loading:** [Picasso](https://square.github.io/picasso/)
- **Image Editing:** [uCrop](https://github.com/Yalantis/uCrop)
- **PDF Creation:** Native Android `PdfDocument` API.

## Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/jcd-1982/myimg2pdfscanner.git
   ```
2. Open the project in **Android Studio**.
3. Sync Gradle and build the project.
4. Run on an emulator or a physical Android device (Android 7.0+ recommended).

## Usage

1. **Add Images:** Click the "Add Images" button to select photos from your device.
2. **Edit:** Tap on any image in the gallery to open the editor.
   - Use the sliders to adjust brightness and contrast.
   - Use the "Crop/Rotate" button to modify the image framing.
   - Click "Validate" to save your changes.
3. **Generate:** Once satisfied, click "Generate PDF". The file will be saved in your device's `Downloads` folder and opened automatically.

## Download
[📥 Download APK](https://github.com/jcd-1982/myimg2pdfscanner/releases/latest)