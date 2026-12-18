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

private val Teal = Color(0xFFF57900)
private val DarkBg = Color(0xFF1D1D1D)
private val DarkPanel = Color(0xFF282828)
private val DarkPanelAlt = Color(0xFF303030)
private val LightBg = Color(0xFFEAEAEA)
private val LightPanel = Color(0xFFFFFFFF)
private val LightPanelAlt = Color(0xFFE0E0E0)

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
            primary = Teal, background = background, surface = panel,
            onBackground = foreground, onSurface = foreground
        ) else lightColorScheme(
            primary = Teal, background = background, surface = panel,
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
                Text("Zei3D", color = Teal, fontSize = 29.sp, fontWeight = FontWeight.Bold)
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
            ZeiIcon(icon, tint = Teal, size = 25.dp)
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
    val viewport = if (darkMode) Color(0xFF202020) else Color(0xFFE4E4E4)
    val line = muted.copy(alpha = 0.28f)

    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 7.dp, vertical = 5.dp)
            .background(panel, RoundedCornerShape(5.dp)).padding(4.dp)
    ) {
        // Header: icon and project identity, like the supplied Zei3D sketch.
        Row(
            Modifier.fillMaxWidth().height(34.dp).padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ZeiIcon("arrow-left", tint = foreground,
                modifier = Modifier.clickable { onBack() }.padding(end = 8.dp), size = 20.dp)
            ZeiIcon("cube", tint = Teal, size = 17.dp)
            Text("  Zei3D", color = foreground, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("  :  $projectName", color = foreground, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text("0.1.0", color = muted, fontSize = 9.sp)
        }
        Divider(color = line, thickness = 1.dp)
        Row(
            Modifier.fillMaxWidth().height(29.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf("File", "Edit", "Add", "View", "Mode", "Export").forEach { item ->
                Text(item, color = foreground, fontSize = 10.sp,
                    modifier = Modifier.clickable {
                        if (item == "Mode") editMode = if (editMode == "Object Mode") "Edit Mode" else "Object Mode"
                    }.padding(horizontal = 7.dp, vertical = 5.dp))
            }
        }
        Divider(color = line, thickness = 1.dp)

        Row(Modifier.weight(1f).fillMaxWidth().padding(top = 5.dp)) {
            // Left zone: transform tools above, properties below.
            Column(Modifier.width(146.dp).fillMaxHeight().background(panel)) {
                Column(
                    Modifier.fillMaxWidth().weight(0.36f).padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf("Select", "Move", "Scale", "Rotate").forEach { tool ->
                        val selected = activeTool == tool
                        Row(
                            Modifier.fillMaxWidth()
                                .background(if (selected) Teal.copy(alpha = 0.16f) else Color.Transparent, RoundedCornerShape(4.dp))
                                .clickable { activeTool = tool }.padding(horizontal = 7.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ZeiIcon(when (tool) { "Select" -> "cursor"; "Move" -> "move"; "Scale" -> "scale"; else -> "rotate" },
                                tint = if (selected) Teal else foreground, size = 17.dp)
                            Text("  $tool", color = if (selected) Teal else foreground, fontSize = 9.sp)
                        }
                    }
                }
                Divider(color = line, thickness = 1.dp)
                Column(
                    Modifier.fillMaxWidth().weight(0.64f).verticalScroll(rememberScrollState()).padding(7.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("PROPERTIES", color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("Transform", color = foreground, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    listOf("Location", "Rotation", "Scale", "Dimensions").forEach { label ->
                        Column(Modifier.fillMaxWidth().background(panelAlt.copy(alpha = 0.42f), RoundedCornerShape(3.dp)).padding(6.dp)) {
                            Text(label, color = muted, fontSize = 9.sp)
                            Text("X  0.00     Y  0.00     Z  0.00", color = foreground, fontSize = 8.sp)
                        }
                    }
                    Text("Object", color = foreground, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Text("Mesh data", color = muted, fontSize = 9.sp)
                    Text(nativeMeshStatus, color = Teal, fontSize = 8.sp)
                }
            }

            // Center zone: large viewport, feature strip, and modeling tools at bottom.
            Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 5.dp)) {
                Box(
                    Modifier.weight(0.78f).fillMaxWidth()
                        .background(viewport, RoundedCornerShape(4.dp))
                ) {
                    Column(Modifier.align(Alignment.TopStart).padding(9.dp)) {
                        Text(editMode, color = foreground, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                        Text("Perspective  ·  Scene View", color = muted, fontSize = 8.sp)
                    }
                    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("VIEWPORT", color = foreground, fontSize = 27.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text("3D scene workspace", color = muted, fontSize = 9.sp)
                        Text("Active tool: $activeTool", color = Teal, fontSize = 9.sp)
                    }
                    Column(
                        Modifier.align(Alignment.TopEnd).padding(7.dp).widthIn(min = 120.dp)
                            .background(panel.copy(alpha = 0.94f), RoundedCornerShape(4.dp)).padding(7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("FITUR TAMBAHAN", color = foreground, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Divider(color = line, modifier = Modifier.padding(vertical = 4.dp))
                        Text("Blueprint   ·   MCP", color = muted, fontSize = 8.sp)
                    }
                    Text("X   Y   Z", color = muted, fontSize = 8.sp, modifier = Modifier.align(Alignment.BottomStart).padding(8.dp))
                }
                Spacer(Modifier.height(5.dp))
                Column(
                    Modifier.weight(0.22f).fillMaxWidth()
                        .background(panel, RoundedCornerShape(4.dp)).padding(7.dp)
                ) {
                    Text("MODELING TOOLS", color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Mesh", "Extrude", "Inset", "Bevel", "Loop Cut", "Knife", "Boolean").forEach { tool ->
                            Box(Modifier.weight(1f).background(panelAlt.copy(alpha = 0.55f), RoundedCornerShape(3.dp)).padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center) {
                                Text(tool, color = foreground, fontSize = 8.sp)
                            }
                        }
                    }
                }
            }

            // Right zone is dedicated to the scene explorer/outliner.
            Column(
                Modifier.width(150.dp).fillMaxHeight().background(panel).padding(7.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("EXPLORER / OUTLINER", color = muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Divider(color = line)
                listOf("▾ Scene", "   ▾ Collection", "      ◻ Cube", "      ◉ Camera", "      ☼ Light").forEach { entry ->
                    Text(entry, color = foreground, fontSize = 9.sp,
                        modifier = Modifier.fillMaxWidth().background(panelAlt.copy(alpha = 0.35f), RoundedCornerShape(3.dp)).padding(6.dp))
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().height(20.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ready", color = muted, fontSize = 8.sp)
            Spacer(Modifier.weight(1f))
            Text("Zei3D  ·  $editMode", color = muted, fontSize = 8.sp)
        }
    }
}
