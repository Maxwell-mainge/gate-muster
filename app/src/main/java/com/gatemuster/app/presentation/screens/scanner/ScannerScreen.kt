package com.gatemuster.app.presentation.screens.scanner

import android.Manifest
import android.content.pm.PackageManager
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageAnalysis
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.gatemuster.app.presentation.theme.StatusSuccess
import com.google.mlkit.vision.barcode.BarcodeScanning

private val FRAME = 260.dp
private const val HOLD_MS = 900L     // how long a code must be held steady
private const val MAX_GAP_MS = 300L  // tolerated missed frames

@Composable
fun ScannerScreen(onCode: (String) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED)
    }
    val request = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        granted = it
        if (!it) {
            Toast.makeText(context, "Camera permission denied. Type the ID instead.",
                Toast.LENGTH_LONG).show()
            onClose()
        }
    }
    LaunchedEffect(Unit) { if (!granted) request.launch(Manifest.permission.CAMERA) }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        var holding by remember { mutableStateOf(false) }
        if (granted) Camera(onCode) { holding = it }
        // Centred on the full preview, so it matches the area the analyzer accepts
        Box(Modifier.align(Alignment.Center).size(FRAME)
            .border(3.dp, if (holding) StatusSuccess else Color.White, RoundedCornerShape(16.dp)))
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Position the National ID barcode or QR code inside the frame.",
                color = Color.White, textAlign = TextAlign.Center,
                modifier = Modifier.background(Color.Black.copy(alpha = 0.6f)).padding(12.dp))
            Button(onClose) { Text("Cancel") }
        }
    }
}

@Composable
private fun Camera(onCode: (String) -> Unit, onHolding: (Boolean) -> Unit) {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    val controller = remember { LifecycleCameraController(context) }
    var torch by remember { mutableStateOf(false) }
    val preview = remember { PreviewView(context).also { it.controller = controller } }
    val framePx = with(LocalDensity.current) { FRAME.toPx() }

    DisposableEffect(owner) {
        val scanner = BarcodeScanning.getClient()
        val executor = ContextCompat.getMainExecutor(context)
        var done = false  // one scan, one lookup
        var candidate: String? = null
        var since = 0L
        var lastSeen = 0L
        controller.setImageAnalysisAnalyzer(executor, MlKitAnalyzer(
            listOf(scanner), ImageAnalysis.COORDINATE_SYSTEM_VIEW_REFERENCED, executor
        ) { result ->
            if (done) return@MlKitAnalyzer
            val left = (preview.width - framePx) / 2
            val top = (preview.height - framePx) / 2
            // Only codes lying wholly inside the frame count
            val inside = result.getValue(scanner).orEmpty().filter { b ->
                val r = b.boundingBox
                r != null && r.left >= left && r.top >= top &&
                    r.right <= left + framePx && r.bottom <= top + framePx
            }.mapNotNull { it.rawValue }.distinct()
            val now = SystemClock.elapsedRealtime()
            val code = inside.singleOrNull()
            if (code != null) {
                if (code != candidate || now - lastSeen > MAX_GAP_MS) {
                    candidate = code
                    since = now
                }
                lastSeen = now
                onHolding(true)
                if (now - since >= HOLD_MS) {
                    done = true
                    controller.clearImageAnalysisAnalyzer()
                    onCode(code)
                }
            } else if (inside.size > 1 || now - lastSeen > MAX_GAP_MS) {
                candidate = null
                onHolding(false)
            }
        })
        controller.bindToLifecycle(owner)
        onDispose {
            done = true
            controller.unbind()
            scanner.close()
        }
    }

    AndroidView({ preview }, Modifier.fillMaxSize())

    if (context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH))
        Box(Modifier.fillMaxSize().navigationBarsPadding().padding(bottom = 88.dp),
            contentAlignment = Alignment.BottomCenter) {
            Button({ torch = !torch; controller.enableTorch(torch) }) {
                Text(if (torch) "Flashlight off" else "Flashlight on")
            }
        }
}
