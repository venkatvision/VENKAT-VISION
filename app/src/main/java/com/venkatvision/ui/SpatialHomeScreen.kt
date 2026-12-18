package com.venkatvision.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.venkatvision.panels.BrowserPanel
import com.venkatvision.panels.ClockPanel
import com.venkatvision.panels.PhotosPanel
import com.venkatvision.spatial.PanelType
import com.venkatvision.spatial.SpatialViewModel
import com.venkatvision.ui.theme.InkDim

@Composable
fun SpatialHomeScreen(vm: SpatialViewModel = viewModel()) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.radialGradient(listOf(Color(0xFF12324A), Color(0xFF05070C)), radius = 1400f)),
    ) {
        // Honest status chip: Phase 1 has no camera, AR or hand tracking.
        Text(
            "Phase 1 · 2D spatial shell · AR and hand tracking not active yet",
            color = InkDim,
            fontSize = 11.sp,
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 8.dp)
                .align(Alignment.TopCenter)
                .background(Color(0x80000000), RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 6.dp),
        )

        vm.wm.visible.forEach { p ->
            key(p.id) {
                PanelWindow(
                    panel = p,
                    onFocus = { vm.focus(p.id) },
                    onGesture = { dx, dy, z, r -> vm.gesture(p.id, dx, dy, z, r) },
                    onResize = { vm.resize(p.id, it) },
                    onReset = { vm.reset(p.id) },
                    onMinimize = { vm.minimize(p.id) },
                    onClose = { vm.close(p.id) },
                ) {
                    when (p.type) {
                        PanelType.CLOCK -> ClockPanel()
                        PanelType.BROWSER -> BrowserPanel(vm.browserUrl, vm::updateBrowserUrl)
                        PanelType.PHOTOS -> PhotosPanel(vm.photos, vm::addPhotos, vm::clearPhotos)
                    }
                }
            }
        }

        Dock(
            wm = vm.wm,
            onLaunch = vm::open,
            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp),
        )
    }
}
