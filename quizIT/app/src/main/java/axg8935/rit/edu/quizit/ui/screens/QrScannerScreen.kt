package axg8935.rit.edu.quizit.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.google.accompanist.permissions.*
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun QrScannerScreen(
    navController: NavHostController,
    viewModel: QrScannerViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()

    val cameraPermissionState = rememberPermissionState(permission = Manifest.permission.CAMERA)
    var permissionRequestedPreviously by remember { mutableStateOf(false) }

    DisposableEffect(cameraPermissionState.status) {
        onDispose {
            viewModel.setIdle()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            if (uri != null) {
                viewModel.scanQrCodeFromUri(context, uri)
            } else {
                viewModel.resetStateToIdle()
            }
        }
    )

    val requestPermission: () -> Unit = {
        permissionRequestedPreviously = true
        cameraPermissionState.launchPermissionRequest()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan QR Code") },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.setIdle()
                        navController.navigateUp()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)) {

            when (val state = uiState) {
                is QrScannerUiState.Idle -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        PermissionStatusText(
                            status = cameraPermissionState.status,
                            permissionRequestedPreviously = permissionRequestedPreviously,
                            context = context
                        )
                        Spacer(Modifier.height(32.dp))

                        Button(onClick = {
                            if (cameraPermissionState.status.isGranted) {
                                viewModel.setCameraScanning()
                            } else {
                                requestPermission()
                            }
                        }) { Text("Scan with Camera") }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(onClick = { galleryLauncher.launch("image/*") }) {
                            Icon(
                                Icons.Filled.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.IconSize)
                            )
                            Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                            Text("Scan from Gallery")
                        }
                    }
                }

                is QrScannerUiState.ScanningCamera -> {
                    if (cameraPermissionState.status.isGranted) {
                        CameraPreview(
                            context = context,
                            lifecycleOwner = lifecycleOwner,
                            onQrCodeDetected = { value -> viewModel.onQrCodeDetectedFromCamera(value) },
                            onError = { exception -> viewModel.onErrorFromCamera(exception) }
                        )
                        Text(
                            "Point camera at QR code",
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 80.dp),
                            color = Color.White, style = MaterialTheme.typography.bodyLarge
                        )
                    } else {
                        LaunchedEffect(Unit) { viewModel.setIdle() }
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) { Text("Camera permission needed.") }
                    }
                }

                is QrScannerUiState.ProcessingImage -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(); Text(
                        "Processing image...",
                        modifier = Modifier.padding(top = 60.dp)
                    )
                    }
                }

                is QrScannerUiState.Detected -> {
                    Box(modifier = Modifier.fillMaxSize()) {}
                }

                is QrScannerUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize()) {}
                }
            }

            val currentState = uiState
            when {
                cameraPermissionState.status.shouldShowRationale -> {
                    PermissionRationaleDialog(
                        onConfirm = { requestPermission() },
                        onDismiss = { }
                    )
                }

                currentState is QrScannerUiState.Detected -> {
                    ResultDialog(
                        title = "QR Code Detected",
                        message = "Value:\n\n${currentState.detectedValue}",
                        onDismiss = { viewModel.resetStateToIdle() }
                    )
                }

                currentState is QrScannerUiState.Error -> {
                    ResultDialog(
                        title = "Scanner Error",
                        message = currentState.message,
                        onDismiss = { viewModel.resetStateToIdle() }
                    )
                }
            }

        }
    }
}


@OptIn(ExperimentalPermissionsApi::class)
@Composable
private fun PermissionStatusText(
    status: PermissionStatus,
    permissionRequestedPreviously: Boolean,
    context: Context
) {
    when {
        status.isGranted -> {
            Text("Ready to scan.", textAlign = TextAlign.Center)
        }

        status.shouldShowRationale -> {
            Text("Camera permission needed to scan codes.", textAlign = TextAlign.Center)
        }

        !status.isGranted && !status.shouldShowRationale && permissionRequestedPreviously -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "Camera permission denied. Go to settings to enable.",
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = { context.openAppSettings() }) { Text("Open Settings") }
            }
        }

        else -> {
            Text("Choose scanning method or grant camera permission.", textAlign = TextAlign.Center)
        }
    }
}


@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraPreview(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    onQrCodeDetected: (String) -> Unit,
    onError: (Exception) -> Unit
) {
    val cameraExecutor: ExecutorService = remember { Executors.newSingleThreadExecutor() }
    val previewView = remember { PreviewView(context) }
    LaunchedEffect(Unit) {
        val cameraProvider = suspendCoroutine<ProcessCameraProvider> { continuation ->
            ProcessCameraProvider.getInstance(context).also { future ->
                future.addListener(
                    { continuation.resume(future.get()) },
                    ContextCompat.getMainExecutor(context)
                )
            }
        }
        try {
            val preview = Preview.Builder().build()
                .also { it.setSurfaceProvider(previewView.surfaceProvider) }
            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also { it.setAnalyzer(cameraExecutor, QrCodeAnalyzer(onQrCodeDetected, onError)) }
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalysis)
        } catch (exc: Exception) {
            Log.e("CameraPreview", "Use case binding failed", exc); onError(exc)
        }
    }
    DisposableEffect(Unit) { onDispose { cameraExecutor.shutdown(); } }
    AndroidView({ previewView }, modifier = Modifier.fillMaxSize())
}


@ExperimentalGetImage
private class QrCodeAnalyzer(
    private val onQrCodeDetected: (String) -> Unit,
    private val onError: (Exception) -> Unit
) : ImageAnalysis.Analyzer {
    private val options =
        BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
    private val scanner = BarcodeScanning.getClient(options)
    @Volatile
    private var isProcessing = false

    override fun analyze(imageProxy: ImageProxy) {
        if (isProcessing) {
            imageProxy.close(); return
        }
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            isProcessing = true
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            scanner.process(image)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val barcodes = task.result
                        if (!barcodes.isNullOrEmpty()) {
                            barcodes[0]?.rawValue?.let { onQrCodeDetected(it) }
                        }
                    } else {
                        Log.e("QrCodeAnalyzer", "Scan failed", task.exception)
                        task.exception?.let { onError(it) }
                    }
                    imageProxy.close()
                    isProcessing = false
                }
        } else {
            imageProxy.close()
        }
    }
}


@Composable
private fun PermissionRationaleDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Camera Permission Needed") },
        text = { Text("This app needs access to your camera to scan QR codes using the camera.") },
        confirmButton = { Button(onClick = onConfirm) { Text("Grant Permission") } },
        dismissButton = { Button(onClick = onDismiss) { Text("Cancel") } }
    )
}

fun Context.openAppSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
    val uri = Uri.fromParts("package", packageName, null)
    intent.data = uri
    startActivity(intent)
}

@Composable
private fun ResultDialog(title: String, message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = { Button(onClick = onDismiss) { Text("OK") } }
    )
}
