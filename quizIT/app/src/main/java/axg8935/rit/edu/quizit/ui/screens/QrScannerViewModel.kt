package axg8935.rit.edu.quizit.ui.screens

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface QrScannerUiState {
    object Idle : QrScannerUiState
    object ScanningCamera : QrScannerUiState
    object ProcessingImage : QrScannerUiState
    data class Detected(val detectedValue: String) : QrScannerUiState
    data class Error(val message: String) : QrScannerUiState
}

class QrScannerViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<QrScannerUiState>(QrScannerUiState.Idle)
    val uiState: StateFlow<QrScannerUiState> = _uiState.asStateFlow()

    fun onQrCodeDetectedFromCamera(value: String) {
        if (_uiState.value is QrScannerUiState.ScanningCamera) {
            _uiState.update { QrScannerUiState.Detected(value) }
        }
    }

    fun onErrorFromCamera(exception: Exception) {
        if (_uiState.value is QrScannerUiState.ScanningCamera || _uiState.value is QrScannerUiState.Idle) {
            _uiState.update { QrScannerUiState.Error(exception.message ?: "Camera scanning error") }
        }
    }

    fun setCameraScanning() {
        _uiState.update { QrScannerUiState.ScanningCamera }
    }

    fun setIdle() {
        _uiState.update { QrScannerUiState.Idle }
    }

    fun scanQrCodeFromUri(context: Context, uri: Uri) {
        if (_uiState.value !is QrScannerUiState.Idle) return

        viewModelScope.launch {
            _uiState.update { QrScannerUiState.ProcessingImage }
            try {
                val bitmap = loadBitmapFromUri(context, uri)
                if (bitmap != null) {
                    val inputImage = InputImage.fromBitmap(bitmap, 0)
                    processInputImage(inputImage)
                } else {
                    _uiState.update { QrScannerUiState.Error("Failed to load image from gallery.") }
                }
            } catch (e: Exception) {
                Log.e("ViewModel", "Error processing gallery image", e)
                _uiState.update { QrScannerUiState.Error(e.message ?: "Failed to process image.") }
            }
        }
    }

    private suspend fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                val bitmap: Bitmap? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                        decoder.isMutableRequired = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }

                bitmap?.copy(Bitmap.Config.ARGB_8888, true)

            } catch (e: Exception) {
                Log.e("ViewModel", "Bitmap Loading Failed for URI: $uri", e)
                null
            }
        }


    private fun processInputImage(inputImage: InputImage) {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
        val scanner = BarcodeScanning.getClient(options)

        scanner.process(inputImage)
            .addOnSuccessListener { barcodes ->
                if (_uiState.value !is QrScannerUiState.ProcessingImage) return@addOnSuccessListener

                if (barcodes.isNotEmpty()) {
                    val qrValue = barcodes[0].rawValue
                    if (qrValue != null) {
                        _uiState.update { QrScannerUiState.Detected(qrValue) }
                    } else {
                        _uiState.update { QrScannerUiState.Error("Detected QR code but could not read value.") }
                    }
                } else {
                    _uiState.update { QrScannerUiState.Error("No QR code found in the selected image.") }
                }
            }
            .addOnFailureListener { e ->
                if (_uiState.value !is QrScannerUiState.ProcessingImage) return@addOnFailureListener

                Log.e("ViewModel", "Gallery scanning ML Kit failed", e)
                _uiState.update {
                    QrScannerUiState.Error(
                        e.message ?: "ML Kit failed to process image."
                    )
                }
            }
    }


    fun resetStateToIdle() {
        if (_uiState.value is QrScannerUiState.Detected || _uiState.value is QrScannerUiState.Error) {
            _uiState.update { QrScannerUiState.Idle }
        }
    }
}
