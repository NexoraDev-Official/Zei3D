package com.zei3d.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
                Text("3D MODELING WORKSPACE  ·  0.1.0", color = muted, fontSize = 10.sp, letterSpacing = 1.sp)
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
    projectName: String,
    darkMode: Boolean,
    foreground: Color,
    muted: Color,
    panel: Color,
    panelAlt: Color,
    nativeMeshStatus: String,
    onBack: () -> Unit
) {
    var activeTool by remember { mutableStateOf("Select") }
    var editMode by remember { mutableStateOf("Object Mode") }
    var selectedObject by remember { mutableStateOf("Cube") }
    var selectedModelTool by remember { mutableStateOf("Modeling") }
    var propertiesExpanded by remember { mutableStateOf(false) }
    var explorerExpanded by remember { mutableStateOf(false) }
    var modelingExpanded by remember { mutableStateOf(false) }
    val line = muted.copy(alpha = 0.28f)
    val tools = listOf("Select", "Move", "Rotate", "Scale")
    val modelingTools = listOf("Add Cube", "Add UV Sphere", "Add Cylinder", "Extrude", "Inset", "Bevel", "Loop Cut", "Knife", "Boolean")

    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 7.dp, vertical = 5.dp)
            .background(panel, RoundedCornerShape(5.dp)).padding(4.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().height(34.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ZeiIcon("arrow-left", tint = foreground,
                modifier = Modifier.clickable { onBack() }.padding(end = 8.dp), size = 20.dp)
            ZeiIcon("cube", tint = BlenderOrange, size = 17.dp)
            Text("  Zei3D", color = foreground, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("  :  $projectName", color = foreground, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text("0.1.0", color = muted, fontSize = 9.sp)
        }
        Divider(color = line, thickness = 1.dp)

        // Blender-like editor header: Properties and Outliner are collapsible menus.
        Row(
            Modifier.fillMaxWidth().height(35.dp).padding(horizontal = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box {
                Text("Properties  ▾", color = if (propertiesExpanded) BlenderOrange else foreground,
                    fontSize = 10.sp, modifier = Modifier.clickable { propertiesExpanded = true }.padding(7.dp))
                DropdownMenu(expanded = propertiesExpanded, onDismissRequest = { propertiesExpanded = false }) {
                    listOf("Object Properties", "Transform", "Modifiers", "Material", "Mesh Data", "World").forEach { item ->
                        DropdownMenuItem(text = { Text(item) }, onClick = {
                            selectedModelTool = item
                            propertiesExpanded = false
                        })
                    }
                }
            }
            Box {
                Text("Explorer  ▾", color = if (explorerExpanded) BlenderOrange else foreground,
                    fontSize = 10.sp, modifier = Modifier.clickable { explorerExpanded = true }.padding(7.dp))
                DropdownMenu(expanded = explorerExpanded, onDismissRequest = { explorerExpanded = false }) {
                    listOf("Cube", "Camera", "Light").forEach { item ->
                        DropdownMenuItem(text = { Text(item) }, onClick = {
                            selectedObject = item
                            explorerExpanded = false
                        })
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Text(editMode, color = BlenderOrange, fontSize = 9.sp,
                modifier = Modifier.clickable { editMode = if (editMode == "Object Mode") "Edit Mode" else "Object Mode" }.padding(7.dp))
        }
        Divider(color = line, thickness = 1.dp)

        Row(Modifier.weight(1f).fillMaxWidth().padding(top = 5.dp)) {
            // Transform toolbar follows Blender's vertical tool rail.
            Column(
                Modifier.width(42.dp).fillMaxHeight().background(panel),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                tools.forEach { tool ->
                    val selected = activeTool == tool
                    Column(
                        Modifier.fillMaxWidth()
                            .background(if (selected) BlenderOrange.copy(alpha = 0.20f) else Color.Transparent, RoundedCornerShape(4.dp))
                            .clickable { activeTool = tool }.padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        ZeiIcon(when (tool) { "Select" -> "cursor"; "Move" -> "move"; "Scale" -> "scale"; else -> "rotate" },
                            tint = if (selected) BlenderOrange else foreground, size = 19.dp)
                        Text(tool, color = if (selected) BlenderOrange else muted, fontSize = 7.sp)
                    }
                }
            }

            Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 5.dp)) {
                AndroidView(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    factory = { context -> ZeiViewport(context) },
                    update = { }
                )
                Spacer(Modifier.height(5.dp))
                // Modeling shelf is a real dropdown; current selection is reflected in the shelf label.
                Box(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(4.dp))) {
                    Row(
                        Modifier.fillMaxWidth().clickable { modelingExpanded = true }.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ZeiIcon("grid", tint = BlenderOrange, size = 15.dp)
                        Text("  $selectedModelTool", color = foreground, fontSize = 10.sp)
                        Spacer(Modifier.weight(1f))
                        Text("Modeling Tools  ▾", color = muted, fontSize = 9.sp)
                    }
                    DropdownMenu(expanded = modelingExpanded, onDismissRequest = { modelingExpanded = false }) {
                        modelingTools.forEach { item ->
                            DropdownMenuItem(text = { Text(item) }, onClick = {
                                selectedModelTool = item
                                modelingExpanded = false
                                if (item.startsWith("Add ")) selectedObject = item.removePrefix("Add ")
                            })
                        }
                    }
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().height(22.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Selected: $selectedObject  ·  Tool: $activeTool", color = muted, fontSize = 8.sp)
            Spacer(Modifier.weight(1f))
            Text(nativeMeshStatus, color = muted, fontSize = 8.sp, maxLines = 1)
        }
    }
}
