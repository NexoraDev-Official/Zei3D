package com.zei3d.app

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.caverock.androidsvg.SVG

@Composable
fun ZeiIcon(name: String, modifier: Modifier = Modifier, tint: Color? = Color(0xFFD6D6D6), size: Dp = 20.dp) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val svgName = when (name) {
        "bl-select" -> "select_set"
        "bl-cursor" -> "cursor"
        "bl-move" -> "mouse_move"
        "bl-rotate", "bl-transform", "bl-shear" -> "con_transform"
        "bl-scale" -> "transform_origins"
        "bl-annotate" -> "brush_data"
        "bl-measure" -> "zoom_selected"
        "bl-cube" -> "mesh_cube"
        "bl-extrude", "bl-add" -> "add"
        "bl-inset", "bl-rip" -> "face_select"
        "bl-bevel" -> "mod_bevel"
        "bl-loopcut" -> "loop_back"
        "bl-polybuild" -> "gp_select_points"
        "bl-spin" -> "pivot_cursor"
        "bl-smooth" -> "mod_smooth"
        "bl-randomize" -> "group_vertex"
        "bl-edgeslide" -> "edge_select"
        "bl-vertexslide" -> "vertex_select"
        "bl-shrink" -> "normals_face"
        "bl-pushpull" -> "bordermove"
        "bl-sphere" -> "sphere"
        "bl-duplicate" -> "duplicate"
        else -> null
    }
    val px = with(density) { size.roundToPx().coerceAtLeast(1) }
    val bitmap = remember(svgName, px) {
        svgName?.let { file ->
            runCatching {
                val picture = SVG.getFromAsset(context.assets, "blender-icons/$file.svg").renderToPicture(px, px)
                Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888).also { AndroidCanvas(it).drawPicture(picture) }.asImageBitmap()
            }.getOrNull()
        }
    }
    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = name, modifier = modifier.size(size), colorFilter = tint?.let { ColorFilter.tint(it) })
    } else {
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
        Image(painter = painterResource(resource), contentDescription = name, modifier = modifier.size(size), colorFilter = tint?.let { ColorFilter.tint(it) })
    }
}
