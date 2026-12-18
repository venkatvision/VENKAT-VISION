package com.venkatvision.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.venkatvision.spatial.PanelType
import com.venkatvision.spatial.WindowManagerState
import com.venkatvision.ui.theme.Accent
import com.venkatvision.ui.theme.GlassBorder
import com.venkatvision.ui.theme.GlassFill
import com.venkatvision.ui.theme.Ink
import com.venkatvision.ui.theme.InkDim

private fun iconFor(t: PanelType): ImageVector = when (t) {
    PanelType.CLOCK -> Icons.Rounded.AccessTime
    PanelType.BROWSER -> Icons.Rounded.Language
    PanelType.PHOTOS -> Icons.Rounded.PhotoLibrary
}

private fun tintFor(t: PanelType): Color = when (t) {
    PanelType.CLOCK -> Color(0xFFF5A623)
    PanelType.BROWSER -> Color(0xFF3D7CFF)
    PanelType.PHOTOS -> Color(0xFFFF4F9A)
}

/** Launcher dock. Tap = open / restore minimized / bring to front. Dot: bright = open, dim = minimized. */
@Composable
fun Dock(wm: WindowManagerState, onLaunch: (PanelType) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(32.dp),
        color = GlassFill,
        border = BorderStroke(1.dp, GlassBorder),
        shadowElevation = 16.dp,
    ) {
        Row(Modifier.padding(horizontal = 18.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            PanelType.entries.forEach { type ->
                val p = wm.panelOf(type)
                Column(
                    Modifier
                        .clickable(role = Role.Button) { onLaunch(type) }
                        .semantics { contentDescription = "Open ${type.title}" },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.size(56.dp).background(tintFor(type), CircleShape), contentAlignment = Alignment.Center) {
                        Icon(iconFor(type), contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                    }
                    Text(type.title, color = Ink, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    Box(
                        Modifier.padding(top = 3.dp).size(5.dp).background(
                            when {
                                p == null -> Color.Transparent
                                p.minimized -> InkDim
                                else -> Accent
                            }, CircleShape,
                        ),
                    )
                }
            }
        }
    }
}
