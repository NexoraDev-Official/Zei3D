package com.zei3d.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val BlenderOrange = Color(0xFFF57900)
private val DarkBg = Color(0xFF1E1E1E)
private val DarkPanel = Color(0xFF2B2B2B)
private val DarkPanelAlt = Color(0xFF353535)
private val LightBg = Color(0xFFD6D6D6)
private val LightPanel = Color(0xFFFFFFFF)
private val LightPanelAlt = Color(0xFFE5E5E5)

private fun Modifier.zeiPanel(): Modifier = this
    .drawBehind {
        drawRect(
            brush = androidx.compose.ui.graphics.Brush.linearGradient(
                colors = listOf(Color(0xFF303030), Color(0xFF292929), Color(0xFF323232)),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )
        )
        var x = -size.height
        while (x < size.width) {
            drawLine(
                color = Color.White.copy(alpha = 0.018f),
                start = Offset(x, 0f),
                end = Offset(x + size.height, size.height),
                strokeWidth = 1f
            )
            x += 12f
        }
    }
    .border(1.dp, Color(0xFF414141))

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Zei3DApp() }
    }
}

@Composable
private fun Zei3DApp() {
    var darkMode by remember { mutableStateOf(true) }
    var inWorkspace by remember { mutableStateOf(false) }
    var projectName by remember { mutableStateOf("Untitled Project") }

    val nativeMeshStatus = remember {
        runCatching {
            val vertices = NativeBridge.getCubeVertices(2.0f)
            val indices = NativeBridge.getCubeTriangleIndices()
            "Connected · ${vertices.size / 3} vertices · ${indices.size / 3} triangles"
        }.getOrElse { "Unavailable · ${it.javaClass.simpleName}" }
    }

    val background = if (darkMode) DarkBg else LightBg
    val panel = if (darkMode) DarkPanel else LightPanel
    val panelAlt = if (darkMode) DarkPanelAlt else LightPanelAlt
    val foreground = if (darkMode) Color(0xFFEAF3F4) else Color(0xFF20313A)
    val muted = if (darkMode) Color(0xFFA4B6BC) else Color(0xFF71838A)

    MaterialTheme(
        colorScheme = if (darkMode) darkColorScheme(
            primary = BlenderOrange, background = background, surface = panel,
            onBackground = foreground, onSurface = foreground
        ) else lightColorScheme(
            primary = BlenderOrange, background = background, surface = panel,
            onBackground = foreground, onSurface = foreground
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = background) {
            if (inWorkspace) {
                WorkspaceScreen(
                    projectName, darkMode, foreground, muted, panel, panelAlt,
                    nativeMeshStatus, onBack = { inWorkspace = false }
                )
            } else {
                HomeScreen(
                    darkMode, foreground, muted, panel,
                    onThemeToggle = { darkMode = !darkMode },
                    onNewProject = {
                        projectName = "Untitled Project"
                        inWorkspace = true
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    darkMode: Boolean,
    foreground: Color,
    muted: Color,
    panel: Color,
    onThemeToggle: () -> Unit,
    onNewProject: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Zei3D", color = BlenderOrange, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                Text("3D MODELING WORKSPACE  ·  0.2.0", color = muted, fontSize = 10.sp, letterSpacing = 1.sp)
            }
            ZeiIcon(if (darkMode) "sun" else "moon", tint = foreground,
                modifier = Modifier.clickable { onThemeToggle() }.padding(10.dp), size = 22.dp)
        }
        Spacer(Modifier.height(8.dp))
        Text("Create something.", color = foreground, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
        Text("A touch-first 3D modeling workspace.", color = muted, fontSize = 12.sp)
        ActionCard("plus", "New Project", "Start a new 3D scene", panel, foreground, onNewProject)
        ActionCard("folder-open", "Open Project", "Project loading will be added in a later milestone", panel, foreground) { }
        Spacer(Modifier.weight(1f))
        Text("Modeling engine first. Built for touch.", color = muted, fontSize = 11.sp)
    }
}

@Composable
private fun ActionCard(
    icon: String, title: String, subtitle: String,
    panel: Color, foreground: Color, onClick: () -> Unit
) {
    Surface(
        color = panel, shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            ZeiIcon(icon, tint = BlenderOrange, size = 25.dp)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, color = foreground, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(subtitle, color = foreground.copy(alpha = 0.65f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun WorkspaceScreen(
    projectName: String, darkMode: Boolean, foreground: Color, muted: Color,
    panel: Color, panelAlt: Color, nativeMeshStatus: String, onBack: () -> Unit
) {
    var activeTool by remember { mutableStateOf("Select") }
    var editMode by remember { mutableStateOf("Object Mode") }
    var selectedObject by remember { mutableStateOf("Cube") }
    var activeWorkspace by remember { mutableStateOf("Layout") }
    var activePropertyTab by remember { mutableStateOf("Object") }
    var showModelingMenu by remember { mutableStateOf(false) }
    var showFileMenu by remember { mutableStateOf(false) }
    var showEditMenu by remember { mutableStateOf(false) }
    var showViewMenu by remember { mutableStateOf(false) }
    var showSelectMenu by remember { mutableStateOf(false) }
    var showObjectMenu by remember { mutableStateOf(false) }
    var viewport by remember { mutableStateOf<ZeiViewport?>(null) }
    var tx by remember { mutableFloatStateOf(0f) }
    var ty by remember { mutableFloatStateOf(0f) }
    var tz by remember { mutableFloatStateOf(0f) }
    var rx by remember { mutableFloatStateOf(0f) }
    var ry by remember { mutableFloatStateOf(0f) }
    var rz by remember { mutableFloatStateOf(0f) }
    var sx by remember { mutableFloatStateOf(1f) }
    var sy by remember { mutableFloatStateOf(1f) }
    var sz by remember { mutableFloatStateOf(1f) }
    fun applyTransform() { viewport?.setObjectTransform(tx, ty, tz, rx, ry, rz, sx, sy, sz) }
    val line = muted.copy(alpha = 0.25f)
    val tools = listOf("Select", "Move", "Rotate", "Scale")
    val modelingTools = listOf("Add Cube", "Add UV Sphere", "Add Cylinder", "Add Plane", "Extrude", "Inset", "Bevel", "Loop Cut", "Knife", "Boolean")

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().background(DarkBg).padding(2.dp)) {
        Row(Modifier.fillMaxWidth().height(27.dp).zeiPanel().padding(horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            ZeiIcon("cube", tint = BlenderOrange, size = 18.dp)
            Box {
                Text("File", color = foreground, fontSize = 10.sp, modifier = Modifier.clickable { showFileMenu = true }.padding(horizontal = 7.dp, vertical = 5.dp))
                DropdownMenu(expanded = showFileMenu, onDismissRequest = { showFileMenu = false }) {
                    listOf("New Project", "Open", "Save", "Save As", "Export").forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { showFileMenu = false }) }
                }
            }
            Box {
                Text("Edit", color = foreground, fontSize = 10.sp, modifier = Modifier.clickable { showEditMenu = true }.padding(horizontal = 7.dp, vertical = 5.dp))
                DropdownMenu(expanded = showEditMenu, onDismissRequest = { showEditMenu = false }) {
                    listOf("Undo", "Redo", "Preferences").forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = { showEditMenu = false }) }
                }
            }
            listOf("Render", "Window", "Help").forEach { Text(it, color = foreground, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 7.dp)) }
            Spacer(Modifier.weight(1f))
            listOf("Layout", "Modeling", "Sculpting", "UV Editing").forEach { tab ->
                Text(tab, color = if (activeWorkspace == tab) foreground else muted, fontSize = 9.sp,
                    modifier = Modifier.background(if (activeWorkspace == tab) DarkPanelAlt else Color.Transparent, RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                        .clickable { activeWorkspace = tab }.padding(horizontal = 8.dp, vertical = 6.dp))
            }
        }

        Row(Modifier.weight(1f).fillMaxWidth().padding(top = 2.dp)) {
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Row(Modifier.fillMaxWidth().height(29.dp).zeiPanel().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (editMode == "Object Mode") "◧  Object Mode  ▾" else "◧  Edit Mode  ▾", color = foreground, fontSize = 9.sp,
                        modifier = Modifier.clickable { editMode = if (editMode == "Object Mode") "Edit Mode" else "Object Mode" }.padding(horizontal = 4.dp, vertical = 5.dp))
                    listOf("View", "Select", "Add", "Object").forEach { item ->
                        Box {
                            Text(item, color = foreground, fontSize = 9.sp,
                                modifier = Modifier.clickable {
                                    when (item) {
                                        "View" -> showViewMenu = true
                                        "Select" -> showSelectMenu = true
                                        "Add" -> showModelingMenu = true
                                        "Object" -> showObjectMenu = true
                                    }
                                }.padding(horizontal = 7.dp, vertical = 5.dp))
                            DropdownMenu(expanded = when(item) { "View" -> showViewMenu; "Select" -> showSelectMenu; "Object" -> showObjectMenu; else -> false },
                                onDismissRequest = { showViewMenu = false; showSelectMenu = false; showObjectMenu = false }) {
                                val entries = when(item) {
                                    "View" -> listOf("Reset View", "Frame Selected", "Perspective")
                                    "Select" -> listOf("Select All", "Deselect")
                                    else -> listOf("Duplicate", "Delete", "Apply Transform")
                                }
                                entries.forEach { entry -> DropdownMenuItem(text = { Text(entry) }, onClick = {
                                    if (entry == "Reset View") viewport?.resetView()
                                    if (entry == "Delete") selectedObject = "None"
                                    if (entry == "Duplicate") selectedObject = "$selectedObject Copy"
                                    if (entry == "Apply Transform") { tx=0f; ty=0f; tz=0f; rx=0f; ry=0f; rz=0f; sx=1f; sy=1f; sz=1f; applyTransform() }
                                    showViewMenu = false; showSelectMenu = false; showObjectMenu = false
                                }) }
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Global  ▾", color = muted, fontSize = 8.sp, modifier = Modifier.clickable { showViewMenu = true }.padding(horizontal = 3.dp))
                        Text("⊕", color = foreground, fontSize = 13.sp, modifier = Modifier.clickable { showModelingMenu = true }.padding(horizontal = 3.dp))
                        Text("▦", color = foreground, fontSize = 13.sp, modifier = Modifier.clickable { viewport?.resetView() }.padding(horizontal = 3.dp))
                    }
                }
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    Column(Modifier.width(46.dp).fillMaxHeight().zeiPanel().padding(horizontal = 3.dp, vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        val railTools = listOf("Select", "Cursor", "Move", "Rotate", "Scale", "Transform", "Annotate", "Measure", "Add")
                        railTools.forEach { tool ->
                            val active = activeTool == tool
                            Box(Modifier.fillMaxWidth().height(39.dp)
                                .background(if (active) BlenderOrange.copy(alpha = 0.22f) else Color.Transparent, RoundedCornerShape(3.dp))
                                .border(if (active) 1.dp else 0.dp, if (active) BlenderOrange.copy(alpha = 0.8f) else Color.Transparent, RoundedCornerShape(3.dp))
                                .clickable { activeTool = tool }, contentAlignment = Alignment.Center) {
                                ZeiIcon(when (tool) {
                                    "Select" -> "cursor"; "Cursor" -> "target"; "Move" -> "move"; "Rotate" -> "rotate"
                                    "Scale" -> "scale"; "Transform" -> "maximize"; "Annotate" -> "edit-3"
                                    "Measure" -> "ruler"; else -> "plus-square"
                                }, tint = if (active) BlenderOrange else foreground, size = 21.dp)
                            }
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxHeight()) {
                        AndroidView(factory = { context -> ZeiViewport(context).also { viewport = it } }, modifier = Modifier.fillMaxSize(), update = {})
                        Text("User Perspective  ·  Collection | $selectedObject", color = Color.White.copy(alpha = 0.82f), fontSize = 9.sp,
                            modifier = Modifier.align(Alignment.TopStart).padding(9.dp))
                        DropdownMenu(expanded = showModelingMenu, onDismissRequest = { showModelingMenu = false }) {
                            modelingTools.forEach { item -> DropdownMenuItem(text = { Text(item) }, onClick = {
                                if (item.startsWith("Add ")) selectedObject = item.removePrefix("Add ")
                                showModelingMenu = false
                            }) }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().height(29.dp).zeiPanel().padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Modeling  ▾", color = BlenderOrange, fontSize = 9.sp, modifier = Modifier.clickable { showModelingMenu = true }.padding(end = 8.dp))
                    listOf("Extrude", "Inset", "Bevel", "Loop Cut", "Knife").forEach { item ->
                        Text(item, color = foreground, fontSize = 8.sp, modifier = Modifier.clickable { if (editMode == "Edit Mode") activeTool = item }.padding(horizontal = 5.dp, vertical = 5.dp))
                    }
                }
                Row(Modifier.fillMaxWidth().height(48.dp).zeiPanel().padding(horizontal = 7.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Playback  ▾", color = foreground, fontSize = 8.sp)
                    Text("  Keying  ▾", color = foreground, fontSize = 8.sp)
                    Spacer(Modifier.width(10.dp))
                    Text("◀◀   ◀   ▶   ▶▶", color = foreground, fontSize = 11.sp)
                    Spacer(Modifier.weight(1f))
                    Text("1", color = foreground, fontSize = 9.sp, modifier = Modifier.background(DarkPanelAlt).padding(horizontal = 13.dp, vertical = 5.dp))
                }
            }

            Column(Modifier.width(174.dp).fillMaxHeight().padding(start = 2.dp)) {
                Column(Modifier.weight(0.36f).fillMaxWidth().zeiPanel()) {
                    Row(Modifier.fillMaxWidth().height(29.dp).padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Outliner", color = foreground, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f)); Text("⌕  ⋮", color = muted, fontSize = 13.sp)
                    }
                    Divider(color = line)
                    listOf("▾  Scene Collection", "   ▾  Collection", "      ◉  Camera", "      ◈  Cube", "      ☼  Light").forEach { item ->
                        val obj = when { item.contains("Camera") -> "Camera"; item.contains("Cube") -> "Cube"; item.contains("Light") -> "Light"; else -> "" }
                        Text(item, color = if (obj == selectedObject) Color.White else foreground, fontSize = 9.sp,
                            modifier = Modifier.fillMaxWidth().background(if (obj == selectedObject) Color(0xFF365B91) else Color.Transparent)
                                .clickable { if (obj.isNotEmpty()) selectedObject = obj }.padding(horizontal = 7.dp, vertical = 5.dp))
                    }
                }
                Spacer(Modifier.height(2.dp))
                Column(Modifier.weight(0.64f).fillMaxWidth().zeiPanel()) {
                    Row(Modifier.fillMaxWidth().height(29.dp).padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Properties", color = foreground, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f)); Text("⌕  ⋮", color = muted, fontSize = 12.sp)
                    }
                    Divider(color = line)
                    Row(Modifier.fillMaxWidth().weight(1f)) {
                        Column(Modifier.width(31.dp).fillMaxHeight().zeiPanel().padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            listOf("Tool", "Render", "Output", "World", "Object", "Modifier", "Data").forEach { tab ->
                                Box(Modifier.fillMaxWidth().height(32.dp)
                                    .background(if (activePropertyTab == tab) BlenderOrange.copy(alpha = 0.2f) else Color.Transparent)
                                    .clickable { activePropertyTab = tab }, contentAlignment = Alignment.Center) {
                                    ZeiIcon(when(tab) { "Tool" -> "wrench"; "Render" -> "camera"; "Output" -> "printer"; "World" -> "globe"; "Object" -> "box"; "Modifier" -> "sliders"; else -> "share-2" },
                                        tint = if (activePropertyTab == tab) BlenderOrange else muted, size = 17.dp)
                                }
                            }
                        }
                        Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(horizontal = 7.dp, vertical = 4.dp)) {
                        Text(selectedObject, color = foreground, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(7.dp))
                        Text(if (activePropertyTab == "Object") "Transform" else activePropertyTab, color = foreground, fontSize = 10.sp)
                        Divider(color = line, modifier = Modifier.padding(vertical = 5.dp))
                        listOf("Location", "Rotation", "Scale").forEach { group ->
                            Text(group, color = foreground, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                            listOf("X", "Y", "Z").forEach { axis ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(axis, color = muted, fontSize = 8.sp, modifier = Modifier.width(16.dp))
                                    Text(
                                        when (group to axis) {
                                            "Location" to "X" -> "$tx m"
                                            "Location" to "Y" -> "$ty m"
                                            "Location" to "Z" -> "$tz m"
                                            "Rotation" to "X" -> "$rx°"
                                            "Rotation" to "Y" -> "$ry°"
                                            "Rotation" to "Z" -> "$rz°"
                                            "Scale" to "X" -> "$sx"
                                            "Scale" to "Y" -> "$sy"
                                            else -> "$sz"
                                        },
                                        color = foreground, fontSize = 8.sp,
                                        modifier = Modifier.weight(1f).background(DarkPanelAlt, RoundedCornerShape(2.dp))
                                            .clickable {
                                                val step = if (group == "Scale") 0.1f else if (group == "Rotation") 15f else 0.25f
                                                when (group to axis) {
                                                    "Location" to "X" -> tx += step
                                                    "Location" to "Y" -> ty += step
                                                    "Location" to "Z" -> tz += step
                                                    "Rotation" to "X" -> rx += step
                                                    "Rotation" to "Y" -> ry += step
                                                    "Rotation" to "Z" -> rz += step
                                                    "Scale" to "X" -> sx += step
                                                    "Scale" to "Y" -> sy += step
                                                    else -> sz += step
                                                }
                                                applyTransform()
                                            }.padding(horizontal = 5.dp, vertical = 4.dp))
                                }
                            }
                            Spacer(Modifier.height(5.dp))
                        }
                        Text(nativeMeshStatus, color = BlenderOrange, fontSize = 7.sp)
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().height(19.dp).zeiPanel().padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Ready  ·  Tap transform values to increase", color = muted, fontSize = 8.sp)
            Spacer(Modifier.weight(1f)); Text("$projectName  ·  Zei3D 0.2.0", color = muted, fontSize = 8.sp)
        }
    }
}
