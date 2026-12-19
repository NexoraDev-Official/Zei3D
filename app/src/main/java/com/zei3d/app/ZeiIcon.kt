package com.zei3d.app

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Zei3D's local vector icon registry.
 * Icons are Android VectorDrawables, so they remain crisp at every display density.
 */
@Composable
fun ZeiIcon(
    name: String,
    modifier: Modifier = Modifier,
    tint: Color? = Color(0xFFD6D6D6),
    size: Dp = 20.dp
) {
    val resource = when (name) {
        "tool-select" -> R.drawable.ic_tool_select
        "tool-cursor" -> R.drawable.ic_tool_cursor
        "tool-move" -> R.drawable.ic_tool_move
        "tool-rotate" -> R.drawable.ic_tool_rotate
        "tool-scale" -> R.drawable.ic_tool_scale
        "plus" -> R.drawable.ic_plus
        "folder-open" -> R.drawable.ic_folder_open
        "sun" -> R.drawable.ic_sun
        "moon" -> R.drawable.ic_moon
        "arrow-left" -> R.drawable.ic_arrow_left
        "cube" -> R.drawable.ic_cube
        "cursor" -> R.drawable.ic_cursor
        "crosshair" -> R.drawable.ic_crosshair
        "move" -> R.drawable.ic_move
        "scale" -> R.drawable.ic_scale
        "rotate" -> R.drawable.ic_rotate
        "camera" -> R.drawable.ic_camera
        "lightbulb" -> R.drawable.ic_lightbulb
        "layers" -> R.drawable.ic_layers
        "settings" -> R.drawable.ic_settings
        "extrude" -> R.drawable.ic_extrude
        "save" -> R.drawable.ic_save
        "undo" -> R.drawable.ic_undo
        "redo" -> R.drawable.ic_redo
        "search" -> R.drawable.ic_search
        "grid" -> R.drawable.ic_grid
        "blueprint" -> R.drawable.ic_blueprint
        else -> R.drawable.ic_cube
    }

    Image(
        painter = painterResource(resource),
        contentDescription = name,
        modifier = modifier.size(size),
        colorFilter = tint?.let { ColorFilter.tint(it) }
    )
}
