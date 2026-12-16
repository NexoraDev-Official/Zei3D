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

private val Teal = Color(0xFF32B8B0)
private val DarkBg = Color(0xFF17232D)
private val DarkPanel = Color(0xFF243541)
private val DarkPanelAlt = Color(0xFF344956)
private val LightBg = Color(0xFFEAF0F2)
private val LightPanel = Color(0xFFFFFFFF)
private val LightPanelAlt = Color(0xFFDCE5E8)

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
            Text(if (darkMode) "☀" else "☾", color = foreground, fontSize = 24.sp,
                modifier = Modifier.clickable { onThemeToggle() }.padding(10.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text("Create something.", color = foreground, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
        Text("A touch-first 3D modeling workspace.", color = muted, fontSize = 12.sp)
        ActionCard("＋", "New Project", "Start a new 3D scene", panel, foreground, onNewProject)
        ActionCard("▱", "Open Project", "Project loading will be added in a later milestone", panel, foreground) { }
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
            Text(icon, color = Teal, fontSize = 25.sp)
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
    val viewport = if (darkMode) Color(0xFF1B2A34) else Color(0xFFDCE5E8)

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(8.dp)
        .background(panel, RoundedCornerShape(6.dp)).padding(4.dp)) {
        Row(
            Modifier.fillMaxWidth().height(38.dp).background(panel).padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("‹", color = foreground, fontSize = 22.sp,
                modifier = Modifier.clickable { onBack() }.padding(end = 7.dp))
            Text("Zei3D", color = Teal, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.width(11.dp))
            Text(projectName, color = foreground, fontSize = 9.sp)
            Spacer(Modifier.weight(1f))
            listOf("File", "Edit", "Add", "View", "Mode", "Export").forEach { item ->
                Text(item, color = muted, fontSize = 9.sp,
                    modifier = Modifier.clickable {
                        if (item == "Mode") editMode = if (editMode == "Object Mode") "Edit Mode" else "Object Mode"
                    }.padding(horizontal = 5.dp, vertical = 6.dp))
            }
        }
        Row(Modifier.weight(1f).fillMaxWidth()) {
            Column(
                Modifier.width(44.dp).fillMaxHeight().background(panel).padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                listOf("Select", "Move", "Scale", "Rotate").forEach { tool ->
                    val selected = activeTool == tool
                    Surface(
                        color = if (selected) Teal.copy(alpha = 0.20f) else Color.Transparent,
                        shape = RoundedCornerShape(5.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp)
                            .clickable { activeTool = tool }
                    ) {
                        Column(Modifier.padding(vertical = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                when (tool) { "Select" -> "⌖"; "Move" -> "✥"; "Scale" -> "□"; else -> "⟳" },
                                color = if (selected) Teal else foreground, fontSize = 18.sp
                            )
                            Text(tool, color = if (selected) Teal else muted, fontSize = 7.sp)
                        }
                    }
                }
            }
            Box(
                Modifier.weight(1f).fillMaxHeight().padding(5.dp)
                    .background(viewport, RoundedCornerShape(4.dp))
            ) {
                Column(Modifier.align(Alignment.TopStart).padding(10.dp)) {
                    Text(editMode, color = foreground, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    Text("Scene View  ·  Perspective", color = muted, fontSize = 8.sp)
                }
                Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("3D VIEWPORT", color = muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Viewport engine integration", color = foreground, fontSize = 14.sp)
                    Text("Grid · XYZ axes · Transform gizmo", color = muted, fontSize = 10.sp)
                    Text("Active tool: $activeTool", color = Teal, fontSize = 10.sp)
                }
                Text("X  Y  Z", color = muted, fontSize = 9.sp,
                    modifier = Modifier.align(Alignment.BottomStart).padding(10.dp))
            }
            Column(
                Modifier.width(164.dp).fillMaxHeight().background(panel).verticalScroll(rememberScrollState())
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("SCENE HIERARCHY", color = muted, fontSize = 9.sp, letterSpacing = 1.sp)
                listOf("▾ Scene", "   ◇ Collection", "      ◻ Cube", "      ◉ Camera", "      ☼ Light").forEach {
                    Text(it, color = foreground, fontSize = 11.sp,
                        modifier = Modifier.fillMaxWidth().background(panelAlt.copy(alpha = 0.45f), RoundedCornerShape(3.dp)).padding(7.dp))
                }
                Divider(color = muted.copy(alpha = 0.25f))
                Text("PROPERTIES", color = muted, fontSize = 9.sp, letterSpacing = 1.sp)
                Text("Transform", color = foreground, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                listOf("Location", "Rotation", "Scale", "Dimensions").forEach {
                    Text("$it     X  0.00", color = muted, fontSize = 10.sp,
                        modifier = Modifier.fillMaxWidth().background(panelAlt.copy(alpha = 0.35f), RoundedCornerShape(3.dp)).padding(7.dp))
                }
                Divider(color = muted.copy(alpha = 0.25f))
                Text("NATIVE MESH", color = muted, fontSize = 9.sp)
                Text(nativeMeshStatus, color = Teal, fontSize = 9.sp)
            }
        }
        Row(
            Modifier.fillMaxWidth().background(panel).padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Ready", color = muted, fontSize = 9.sp)
            Spacer(Modifier.weight(1f))
            Text("Object Mode  ·  Zei3D 0.1.0", color = muted, fontSize = 9.sp)
        }
    }
}
