package com.venkatvision.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.venkatvision.spatial.PanelState
import com.venkatvision.ui.theme.GlassBorder
import com.venkatvision.ui.theme.GlassFill
import com.venkatvision.ui.theme.Ink
import com.venkatvision.ui.theme.InkDim
import kotlin.math.roundToInt

/**
 * A floating glass window. Touch controls (always available, independent of hand tracking):
 *  - drag title bar: move; two-finger pinch/twist on title bar: resize/rotate
 *  - corner handle drag: resize; double-tap title bar: reset size/rotation
 *  - [-] minimize, [x] close
 */
@Composable
fun PanelWindow(
    panel: PanelState,
    onFocus: () -> Unit,
    onGesture: (dx: Float, dy: Float, zoom: Float, rotDeg: Float) -> Unit,
    onResize: (factor: Float) -> Unit,
    onReset: () -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
    content: @Composable () -> Unit,
) {
    val shape = RoundedCornerShape(26.dp)
    Box(
        Modifier
            .offset { IntOffset(panel.x.roundToInt(), panel.y.roundToInt()) }
            .graphicsLayer {
                scaleX = panel.scale
                scaleY = panel.scale
                rotationZ = panel.rotationDeg
                transformOrigin = TransformOrigin.Center
            }
            .size(panel.type.widthDp.dp, panel.type.heightDp.dp)
            .shadow(24.dp, shape)
            .clip(shape)
            .background(GlassFill)
            .border(BorderStroke(1.dp, GlassBorder), shape)
            .semantics { contentDescription = "${panel.type.title} panel" }
            // Raise on any touch without consuming it (Initial pass).
            .pointerInput(Unit) {
                awaitEachGesture { awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial); onFocus() }
            }
    ) {
        Column(Modifier.fillMaxSize().padding(1.dp)) {
            Row(
                Modifier.fillMaxWidth().height(44.dp).padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .pointerInput(Unit) { detectTransformGestures { _, pan, zoom, rot -> onGesture(pan.x, pan.y, zoom, rot) } }
                        .pointerInput(Unit) { detectTapGestures(onDoubleTap = { onReset() }) },
                    contentAlignment = Alignment.CenterStart,
                ) { Text(panel.type.title, color = Ink, fontSize = 15.sp) }
                IconButton(onClick = onMinimize) { Icon(Icons.Rounded.Remove, "Minimize ${panel.type.title}", tint = InkDim) }
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Close ${panel.type.title}", tint = InkDim) }
            }
            Box(Modifier.weight(1f).fillMaxWidth()) { content() }
        }
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .size(44.dp)
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        onResize(1f + (drag.x + drag.y) / 600f)
                    }
                },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.OpenInFull, "Resize ${panel.type.title}", tint = InkDim, modifier = Modifier.size(16.dp)) }
    }
}
