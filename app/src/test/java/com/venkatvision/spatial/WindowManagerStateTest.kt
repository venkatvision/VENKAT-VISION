package com.venkatvision.spatial

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowManagerStateTest {
    private val empty = WindowManagerState()

    @Test fun openCreatesPanelWithUniqueId() {
        val s = empty.open(PanelType.CLOCK).open(PanelType.BROWSER)
        assertEquals(2, s.panels.size)
        assertEquals(2, s.panels.map { it.id }.toSet().size)
    }

    @Test fun openTwiceDoesNotDuplicate() {
        val s = empty.open(PanelType.CLOCK).open(PanelType.CLOCK)
        assertEquals(1, s.panels.size)
    }

    @Test fun openRaisesExistingPanelToFront() {
        val s = empty.open(PanelType.CLOCK).open(PanelType.BROWSER).open(PanelType.CLOCK)
        assertEquals(PanelType.CLOCK, s.panels.last().type)
    }

    @Test fun minimizeHidesAndOpenRestores() {
        val a = empty.open(PanelType.PHOTOS)
        val id = a.panels.single().id
        val m = a.minimize(id)
        assertTrue(m.visible.isEmpty())
        val r = m.open(PanelType.PHOTOS)
        assertEquals(1, r.visible.size)
        assertFalse(r.panel(id)!!.minimized)
    }

    @Test fun closeRemovesAndReopenCreatesFresh() {
        val a = empty.open(PanelType.BROWSER)
        val oldId = a.panels.single().id
        val c = a.close(oldId)
        assertNull(c.panel(oldId))
        val b = c.open(PanelType.BROWSER)
        assertNotNull(b.panelOf(PanelType.BROWSER))
        assertTrue(b.panels.single().id != oldId)
    }

    @Test fun moveAccumulates() {
        val a = empty.open(PanelType.CLOCK)
        val id = a.panels.single().id
        val x0 = a.panel(id)!!.x
        val b = a.moveBy(id, 10f, -5f).moveBy(id, 2f, 2f)
        assertEquals(x0 + 12f, b.panel(id)!!.x, 0.001f)
    }

    @Test fun scaleIsClamped() {
        val a = empty.open(PanelType.CLOCK)
        val id = a.panels.single().id
        assertEquals(MAX_SCALE, a.resizeBy(id, 100f).panel(id)!!.scale, 0.001f)
        assertEquals(MIN_SCALE, a.resizeBy(id, 0.001f).panel(id)!!.scale, 0.001f)
    }

    @Test fun rotationIsClamped() {
        val a = empty.open(PanelType.CLOCK)
        val id = a.panels.single().id
        assertEquals(MAX_ROTATION_DEG, a.rotateBy(id, 500f).panel(id)!!.rotationDeg, 0.001f)
        assertEquals(-MAX_ROTATION_DEG, a.rotateBy(id, -500f).panel(id)!!.rotationDeg, 0.001f)
    }

    @Test fun resetRestoresScaleAndRotation() {
        val a = empty.open(PanelType.CLOCK)
        val id = a.panels.single().id
        val r = a.resizeBy(id, 1.5f).rotateBy(id, 20f).resetTransform(id).panel(id)!!
        assertEquals(1f, r.scale, 0.001f)
        assertEquals(0f, r.rotationDeg, 0.001f)
    }

    @Test fun unknownIdIsNoOp() {
        val a = empty.open(PanelType.CLOCK)
        assertEquals(a, a.moveBy(999, 1f, 1f).resizeBy(999, 2f).minimize(999).close(999).bringToFront(999))
    }

    @Test fun gestureConvertsLocalPanToScreenSpace() {
        val a = empty.open(PanelType.CLOCK)
        val id = a.panels.single().id
        // Rotation is clamped to 45deg; at 2x scale, local +10 x-pan maps to
        // equal positive screen-space X and Y deltas.
        val t = a.resizeBy(id, 2f).rotateBy(id, 45f).rotateBy(id, 45f)
        val before = t.panel(id)!!
        val after = t.applyGesture(id, 10f, 0f, 1f, 0f).panel(id)!!
        val expectedDelta = 20f / kotlin.math.sqrt(2f)
        assertEquals(before.x + expectedDelta, after.x, 0.01f)
        assertEquals(before.y + expectedDelta, after.y, 0.01f)
    }

    @Test fun geometryIdentity() {
        val (x, y) = PanelGeometry.localDeltaToParent(3f, 4f, 1f, 0f)
        assertEquals(3f, x, 0.001f); assertEquals(4f, y, 0.001f)
    }
}
