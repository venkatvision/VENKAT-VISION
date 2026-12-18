package com.venkatvision.spatial

/** Apps that can be opened as floating panels. One instance per type (Phase 1). */
enum class PanelType(val title: String, val widthDp: Int, val heightDp: Int) {
    CLOCK("Clock", 260, 190),
    BROWSER("Browser", 340, 500),
    PHOTOS("Photos", 300, 400),
}
