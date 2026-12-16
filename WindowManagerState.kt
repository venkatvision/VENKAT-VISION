package com.venkatvision.spatial

import kotlin.math.cos
import kotlin.math.sin

const val MIN_SCALE = 0.5f
const val MAX_SCALE = 2.2f
const val MAX_ROTATION_DEG = 45f

/** One floating panel. x/y are pixel offsets of the panel's top-left on the home surface. */
data class PanelState(
    val id: Int,
    val type: PanelType,
    val x: Float,
    val y: Float,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val minimized: Boolean = false,
)

/**
 * Immutable window-manager state. Every operation returns a new state, so the logic is
 * trivially unit-testable and has no Android dependencies.
 * List order is z-order: last element is drawn on top.
 */
data class WindowManagerState(
    val panels: List<PanelState> = emptyList(),
    val nextId: Int = 1,
) {
    fun panel(id: Int): PanelState? = panels.firstOrNull { it.id == id }
    fun panelOf(type: PanelType): PanelState? = panels.firstOrNull { it.type == type }
    val visible: List<PanelState> get() = panels.filter { !it.minimized }

    /** Open a panel: create it, or restore + raise it if it already exists. */
    fun open(type: PanelType): WindowManagerState {
        val existing = panelOf(type)
        if (existing != null) return update(existing.id) { it.copy(minimized = false) }.bringToFront(existing.id)
        val slot = panels.size % 5
        val p = PanelState(
            id = nextId,
            type = type,
            x = 48f + 40f * slot,
            y = 160f + 56f * slot,
        )
        return copy(panels = panels + p, nextId = nextId + 1)
    }

    fun close(id: Int): WindowManagerState = copy(panels = panels.filterNot { it.id == id })
    fun minimize(id: Int): WindowManagerState = update(id) { it.copy(minimized = true) }
    fun restore(id: Int): WindowManagerState = update(id) { it.copy(minimized = false) }.bringToFront(id)

    fun bringToFront(id: Int): WindowManagerState {
        val p = panel(id) ?: return this
        if (panels.last().id == id) return this
        return copy(panels = panels.filterNot { it.id == id } + p)
    }

    fun moveBy(id: Int, dx: Float, dy: Float): WindowManagerState =
        update(id) { it.copy(x = it.x + dx, y = it.y + dy) }

    fun resizeBy(id: Int, factor: Float): WindowManagerState =
        update(id) { it.copy(scale = (it.scale * factor).coerceIn(MIN_SCALE, MAX_SCALE)) }

    fun rotateBy(id: Int, deg: Float): WindowManagerState =
        update(id) { it.copy(rotationDeg = (it.rotationDeg + deg).coerceIn(-MAX_ROTATION_DEG, MAX_ROTATION_DEG)) }

    fun resetTransform(id: Int): WindowManagerState = update(id) { it.copy(scale = 1f, rotationDeg = 0f) }

    /**
     * Apply a two-finger/drag gesture measured in the panel's LOCAL (scaled+rotated) space.
     * The pan is converted to screen space using the panel's current scale and rotation.
     */
    fun applyGesture(id: Int, localDx: Float, localDy: Float, zoom: Float, rotationDeltaDeg: Float): WindowManagerState {
        val p = panel(id) ?: return this
        val (sx, sy) = PanelGeometry.localDeltaToParent(localDx, localDy, p.scale, p.rotationDeg)
        return moveBy(id, sx, sy).resizeBy(id, zoom).rotateBy(id, rotationDeltaDeg)
    }

    private fun update(id: Int, f: (PanelState) -> PanelState): WindowManagerState =
        if (panel(id) == null) this else copy(panels = panels.map { if (it.id == id) f(it) else it })
}

object PanelGeometry {
    /** Convert a delta measured inside a scaled+rotated panel into a delta on its parent surface. */
    fun localDeltaToParent(dx: Float, dy: Float, scale: Float, rotationDeg: Float): Pair<Float, Float> {
        val r = Math.toRadians(rotationDeg.toDouble())
        val c = cos(r).toFloat()
        val s = sin(r).toFloat()
        val sx = dx * scale
        val sy = dy * scale
        return Pair(sx * c - sy * s, sx * s + sy * c)
    }
}
