package com.aithergroup.aither

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

val Bg = Color(0xFF090A0D)
val Surface = Color(0xFF101115)
val Surface2 = Color(0xFF17191F)
val Border = Color.White.copy(alpha = 0.085f)
val TextMain = Color(0xFFF5F5F7)
val TextSecond = Color(0xFFA4A6AE)
val TextMuted = Color(0xFF727580)
val Accent = Color(0xFF8B83FF)
val AccentSoft = Accent.copy(alpha = 0.13f)
val LogoColor = Color(0xFFA69EFF)

@Composable
fun AitherLogo(modifier: Modifier = Modifier, color: Color = LogoColor) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        val path = Path().apply {
            moveTo(w * 0.50f, h * 0.075f)
            lineTo(w * 0.925f, h * 0.85f)
            lineTo(w * 0.725f, h * 0.85f)
            lineTo(w * 0.50f, h * 0.425f)
            lineTo(w * 0.275f, h * 0.85f)
            lineTo(w * 0.075f, h * 0.85f)
            close()
        }
        drawPath(path, color)
        drawLine(Bg, Offset(w * 0.35f, h * 0.675f), Offset(w * 0.65f, h * 0.675f),
            strokeWidth = h * 0.075f, cap = StrokeCap.Round)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AitherApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AitherApp() {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("") }

    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Bg, surface = Surface)) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    modifier = Modifier.width(280.dp),
                    drawerContainerColor = Surface
                ) { SidebarContent() }
            }
        ) {
            Column(
                Modifier.fillMaxSize().background(Bg).statusBarsPadding()
            ) {
                // Topbar 68px
                Row(
                    Modifier.fillMaxWidth().height(68.dp).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { scope.launch { drawerState.open() } }) {
                        Text("☰", color = TextMain, fontSize = 20.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Row(
                        Modifier.clip(RoundedCornerShape(12.dp))
                            .border(1.dp, Border, RoundedCornerShape(12.dp))
                            .background(Surface2)
                            .clickable { }
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(7.dp).clip(CircleShape).background(Color(0xFF48C99A)))
                        Spacer(Modifier.width(8.dp))
                        Text("NEXORA ONE", color = TextMain, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(6.dp))
                        Text("⌄", color = TextSecond, fontSize = 14.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { input = "" }) {
                        Text("✎", color = TextMain, fontSize = 19.sp)
                    }
                }

                // Welcome
                Column(
                    Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AitherLogo(Modifier.size(63.dp))
                    Spacer(Modifier.height(28.dp))
                    Text("AITHER INTELLIGENCE", color = Accent, fontSize = 10.sp,
                        fontWeight = FontWeight.Bold, letterSpacing = 2.5.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("Bonjour.", color = TextMain, fontSize = 38.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Text("Que souhaitez-vous explorer aujourd'hui ?",
                        color = TextMain, fontSize = 18.sp, fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center)
                    Spacer(Modifier.height(15.dp))
                    Text(
                        "Je suis AITHER, votre assistant IA. NEXORA ONE est le modèle qui vous accompagne pour réfléchir, apprendre, créer et avancer.",
                        color = TextMuted, fontSize = 13.sp, lineHeight = 23.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 440.dp)
                    )
                    Spacer(Modifier.height(42.dp))
                    val suggestions = listOf(
                        Triple("◎", "Apprendre", "Comprendre de nouvelles idées"),
                        Triple("✧", "Créer", "Donner vie à vos idées"),
                        Triple("⌕", "Explorer", "Analyser de nouvelles possibilités"),
                        Triple("✎", "Écrire", "Rédiger et perfectionner")
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        suggestions.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                                row.forEach { (icon, title, sub) ->
                                    Row(
                                        Modifier.weight(1f).heightIn(min = 77.dp)
                                            .clip(RoundedCornerShape(15.dp))
                                            .background(Color.White.copy(alpha = 0.025f))
                                            .border(1.dp, Border, RoundedCornerShape(15.dp))
                                            .clickable { }
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(icon, color = Accent, fontSize = 19.sp)
                                        Spacer(Modifier.width(13.dp))
                                        Column {
                                            Text(title, color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                            Text(sub, color = TextMuted, fontSize = 11.sp, lineHeight = 15.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Composer
                Column(Modifier.padding(horizontal = 16.dp).navigationBarsPadding()) {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(23.dp))
                            .background(Color(0xFF17191E))
                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(23.dp))
                            .padding(horizontal = 15.dp, vertical = 11.dp)
                    ) {
                        TextField(
                            value = input,
                            onValueChange = { if (it.length <= 12000) input = it },
                            placeholder = { Text("Écrivez votre message...", color = TextMuted) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 36.dp, max = 180.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedTextColor = TextMain, unfocusedTextColor = TextMain,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = Accent
                            )
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { }) { Text("+", color = TextSecond, fontSize = 22.sp) }
                            Row(
                                Modifier.clip(RoundedCornerShape(20.dp))
                                    .border(1.dp, Border, RoundedCornerShape(20.dp))
                                    .clickable { }
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("◎", color = TextSecond, fontSize = 13.sp)
                                Spacer(Modifier.width(6.dp))
                                Text("Rechercher", color = TextSecond, fontSize = 12.sp)
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { }) { Text("🎙", fontSize = 16.sp) }
                            val canSend = input.isNotBlank()
                            Box(
                                Modifier.size(38.dp).clip(CircleShape)
                                    .background(if (canSend) Accent else Surface2)
                                    .clickable(enabled = canSend) { },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("↑", color = if (canSend) Color.White else TextMuted,
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(
                        "Les réponses de l'IA peuvent contenir des erreurs. Vérifiez les informations importantes.",
                        color = TextMuted, fontSize = 10.sp, textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SidebarContent() {
    Column(Modifier.fillMaxHeight().padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AitherLogo(Modifier.size(28.dp))
            Spacer(Modifier.width(11.dp))
            Text("AITHER", color = TextMain, fontSize = 17.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
        }
        Spacer(Modifier.height(28.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(AccentSoft)
                .border(1.dp, Accent.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .clickable { }.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("+", color = Accent, fontSize = 18.sp)
            Spacer(Modifier.width(10.dp))
            Text("Nouvelle conversation", color = TextMain, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Text("+", color = TextMuted, fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .clickable { }.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("⌕", color = TextSecond, fontSize = 17.sp)
            Spacer(Modifier.width(10.dp))
            Text("Rechercher", color = TextSecond, fontSize = 14.sp)
        }
        Spacer(Modifier.height(26.dp))
        Text("Récents", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Spacer(Modifier.height(18.dp))
        Text("Vos conversations apparaîtront ici.", color = TextMuted, fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(AccentSoft),
                contentAlignment = Alignment.Center
            ) { Text("A", color = Accent, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(11.dp))
            Column {
                Text("Utilisateur", color = TextMain, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Compte AITHER", color = TextMuted, fontSize = 11.sp)
            }
        }
    }
}
