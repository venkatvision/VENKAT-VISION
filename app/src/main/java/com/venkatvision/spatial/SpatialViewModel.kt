package com.venkatvision.spatial

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.venkatvision.panels.UrlNormalizer

/** Holds window state plus per-panel data so minimizing a panel does not lose its content. */
class SpatialViewModel : ViewModel() {
    var wm by mutableStateOf(WindowManagerState())
        private set
    var browserUrl by mutableStateOf(UrlNormalizer.HOME)
        private set
    var photos by mutableStateOf<List<Uri>>(emptyList())
        private set

    fun open(type: PanelType) { wm = wm.open(type) }
    fun close(id: Int) { wm = wm.close(id) }
    fun minimize(id: Int) { wm = wm.minimize(id) }
    fun focus(id: Int) { wm = wm.bringToFront(id) }
    fun resize(id: Int, factor: Float) { wm = wm.resizeBy(id, factor) }
    fun reset(id: Int) { wm = wm.resetTransform(id) }
    fun gesture(id: Int, dx: Float, dy: Float, zoom: Float, rot: Float) { wm = wm.applyGesture(id, dx, dy, zoom, rot) }

    fun updateBrowserUrl(url: String) { browserUrl = url }
    fun addPhotos(uris: List<Uri>) { photos = (photos + uris).distinct() }
    fun clearPhotos() { photos = emptyList() }
}
