package com.zei3d.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Violet = Color(0xFF8D72C7)
private val DarkBg = Color(0xFF15131B)
private val DarkPanel = Color(0xFF211E29)
private val LightBg = Color(0xFFF3F1F7)
private val LightPanel = Color(0xFFFFFFFF)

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

    // Verify that the C++ mesh library and JNI bridge are callable on-device.
    val nativeMeshStatus = remember {
        runCatching {
            val vertices = NativeBridge.getCubeVertices(2.0f)
            val indices = NativeBridge.getCubeTriangleIndices()
            "Connected · ${vertices.size / 3} vertices · ${indices.size / 3} triangles"
        }.getOrElse { "Unavailable · ${it.javaClass.simpleName}" }
    }

    val background = if (darkMode) DarkBg else LightBg
    val panel = if (darkMode) DarkPanel else LightPanel
    val foreground = if (darkMode) Color(0xFFF4F0FA) else Color(0xFF211D2A)
    val muted = if (darkMode) Color(0xFFAAA3B6) else Color(0xFF716B7B)

    MaterialTheme(
        colorScheme = if (darkMode) darkColorScheme(
            primary = Violet, background = background, surface = panel,
            onBackground = foreground, onSurface = foreground
        ) else lightColorScheme(
            primary = Violet, background = background, surface = panel,
            onBackground = foreground, onSurface = foreground
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = background) {
            if (inWorkspace) {
                WorkspaceScreen(
                    projectName = projectName,
                    darkMode = darkMode,
                    onBack = { inWorkspace = false },
                    foreground = foreground,
                    muted = muted,
                    panel = panel,
                    nativeMeshStatus = nativeMeshStatus
                )
            } else {
                HomeScreen(
                    darkMode = darkMode,
                    onThemeToggle = { darkMode = !darkMode },
                    onNewProject = {
                        projectName = "Untitled Project"
                        inWorkspace = true
                    },
                    foreground = foreground,
                    muted = muted,
                    panel = panel
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    darkMode: Boolean,
    onThemeToggle: () -> Unit,
    onNewProject: () -> Unit,
    foreground: Color,
    muted: Color,
    panel: Color
) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Zei3D", color = Violet, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                Text("ANDROID 3D CREATION SUITE  ·  0.1.0", color = muted, fontSize = 10.sp, letterSpacing = 1.sp)
            }
            Text(
                if (darkMode) "☀" else "☾",
                color = foreground,
                fontSize = 24.sp,
                modifier = Modifier.clickable { onThemeToggle() }.padding(10.dp)
            )
        }

        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Create something.", color = foreground, fontSize = 27.sp, fontWeight = FontWeight.SemiBold)
            Text("Your 3D workspace starts here.", color = muted, fontSize = 14.sp)
        }

        ActionCard("＋", "New Project", "Start with an empty 3D scene", panel, foreground, onNewProject)
        ActionCard("▱", "Open Project", "Project loading arrives in M4", panel, foreground) { }
        Spacer(Modifier.height(8.dp))
        Text("RECENT PROJECTS", color = muted, fontSize = 11.sp, letterSpacing = 1.2.sp)
        Surface(color = panel, shape = RoundedCornerShape(14.dp)) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("◇", color = Violet, fontSize = 25.sp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("No projects yet", color = foreground, fontWeight = FontWeight.Medium)
                    Text("Your saved projects will appear here.", color = muted, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Text("Modeling engine first. Built for touch.", color = muted, fontSize = 11.sp)
    }
}

@Composable
private fun ActionCard(
    icon: String,
    title: String,
    subtitle: String,
    panel: Color,
    foreground: Color,
    onClick: () -> Unit
) {
    Surface(
        color = panel,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, color = Violet, fontSize = 25.sp)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, color = foreground, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(subtitle, color = foreground.copy(alpha = 0.62f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun WorkspaceScreen(
    projectName: String,
    darkMode: Boolean,
    onBack: () -> Unit,
    foreground: Color,
    muted: Color,
    panel: Color,
    nativeMeshStatus: String
) {
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().background(panel).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("‹", color = foreground, fontSize = 28.sp, modifier = Modifier.clickable { onBack() })
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(projectName, color = foreground, fontWeight = FontWeight.SemiBold)
                Text("Object Mode  ·  Scene", color = muted, fontSize = 11.sp)
            }
            Text("⋮", color = foreground, fontSize = 23.sp)
        }
        Box(
            Modifier.weight(1f).fillMaxWidth().padding(12.dp)
                .background(if (darkMode) Color(0xFF191720) else Color(0xFFE5E2EB), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("3D VIEWPORT", color = muted, fontSize = 11.sp, letterSpacing = 1.5.sp)
                Text("Viewport integration in progress", color = foreground, fontSize = 15.sp)
                Text("Native mesh core is connected separately.", color = muted, fontSize = 11.sp)
            }
        }
        Row(
            Modifier.fillMaxWidth().background(panel).padding(10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Select", "Move", "Rotate", "Scale").forEach {
                Text(it, color = foreground, fontSize = 11.sp, modifier = Modifier.padding(8.dp))
            }
        }
        Text("OUTLINER  ·  Camera  ·  Light  ·  Cube", color = muted, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp))
        Text("NATIVE MESH  ·  $nativeMeshStatus", color = muted, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
    }
}
