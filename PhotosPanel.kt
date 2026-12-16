package com.venkatvision.panels

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.venkatvision.ui.theme.Ink
import com.venkatvision.ui.theme.InkDim
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private sealed interface Load {
    data object Loading : Load
    data class Ok(val bmp: Bitmap) : Load
    data class Failed(val reason: String) : Load
}

/**
 * Photos via the system Photo Picker: no storage permission is requested. The app only receives
 * the images the user selects. Picked URIs are held in memory only (not persisted, not uploaded).
 */
@Composable
fun PhotosPanel(photos: List<Uri>, onPicked: (List<Uri>) -> Unit, onClear: () -> Unit) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(20)) { onPicked(it) }
    fun pick() = picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))

    if (photos.isEmpty()) {
        // Empty state
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("No photos yet", color = Ink, fontSize = 17.sp)
            Text(
                "Choose pictures with the system picker. VENKAT VISION only sees what you select.",
                color = InkDim, fontSize = 13.sp, modifier = Modifier.padding(vertical = 10.dp),
            )
            Button(onClick = { pick() }) { Text("Choose photos") }
        }
        return
    }

    var index by remember(photos.size) { mutableIntStateOf(0.coerceAtMost(photos.lastIndex)) }
    val uri = photos[index.coerceIn(0, photos.lastIndex)]
    val resolver = LocalContext.current.contentResolver
    var state by remember(uri) { mutableStateOf<Load>(Load.Loading) }
    LaunchedEffect(uri) {
        state = withContext(Dispatchers.IO) { decodeScaled(resolver, uri, 1280) }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 10.dp)) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (val s = state) {
                Load.Loading -> CircularProgressIndicator()
                is Load.Ok -> Image(s.bmp.asImageBitmap(), "Photo ${index + 1} of ${photos.size}", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                is Load.Failed -> Text("Couldn't load this photo.\n${s.reason}", color = InkDim, fontSize = 13.sp)
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { index = (index - 1 + photos.size) % photos.size }, enabled = photos.size > 1) { Text("‹") }
            Text("${index + 1} / ${photos.size}", color = Ink, fontSize = 13.sp)
            OutlinedButton(onClick = { index = (index + 1) % photos.size }, enabled = photos.size > 1) { Text("›") }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { pick() }, modifier = Modifier.weight(1f)) { Text("Add", fontSize = 12.sp) }
            OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f)) { Text("Clear all", fontSize = 12.sp) }
        }
    }
}

/** Two-pass decode so large camera photos never blow up memory. */
private fun decodeScaled(resolver: ContentResolver, uri: Uri, maxSide: Int): Load = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, bounds) }
    var sample = 1
    while (bounds.outWidth / sample > maxSide * 2 || bounds.outHeight / sample > maxSide * 2) sample *= 2
    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
    val bmp = resolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, opts) }
    if (bmp == null) Load.Failed("Unsupported or unreadable image.") else Load.Ok(bmp)
} catch (e: Exception) {
    Load.Failed(e.javaClass.simpleName)
}
