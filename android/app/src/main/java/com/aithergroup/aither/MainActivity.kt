package com.aithergroup.aither

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Bg = Color(0xFF0B0B10)
val Card = Color(0xFF17171F)
val Violet = Color(0xFF8B5CF6)
val TextMain = Color(0xFFF5F3FF)
val TextSoft = Color(0xFFA7A3B8)

data class NexoraModel(val id: String, val name: String, val tagline: String, val plan: String)

val Models = listOf(
    NexoraModel("nexora-one", "NEXORA ONE", "Conversation, rédaction et code", "FREE"),
    NexoraModel("nexora-one-plus", "NEXORA ONE+", "Lit photos, PDF et voix · édite du code", "PRO"),
    NexoraModel("nexora-omni", "NEXORA OMNI V1", "Multimodal · recherche web · images", "PRO"),
    NexoraModel("nexora-omni-lite", "NEXORA OMNI V1.LITE", "Rapide et léger · génère des vidéos", "PRO")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AitherApp() }
    }
}

@Composable
fun AitherApp() {
    var selected by remember { mutableStateOf(Models[0]) }
    var input by remember { mutableStateOf("") }

    MaterialTheme(colorScheme = darkColorScheme(primary = Violet, background = Bg, surface = Card)) {
        Column(
            Modifier.fillMaxSize().background(Bg).padding(20.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(42.dp).clip(CircleShape).background(Violet),
                    contentAlignment = Alignment.Center
                ) { Text("A", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp) }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("AITHER", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Text(selected.name, color = TextSoft, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(36.dp))
            Text("Bonjour.", color = TextMain, fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Text("Que souhaitez-vous explorer aujourd'hui ?", color = TextSoft, fontSize = 17.sp)
            Spacer(Modifier.height(24.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                items(Models) { model ->
                    val active = model.id == selected.id
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                            .background(Card)
                            .border(1.dp, if (active) Violet else Color.Transparent, RoundedCornerShape(18.dp))
                            .clickable { selected = model }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(model.name, color = TextMain, fontWeight = FontWeight.Bold)
                            Text(model.tagline, color = TextSoft, fontSize = 13.sp)
                        }
                        Text(model.plan, color = Violet, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Écris à ${selected.name}...", color = TextSoft) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextMain, unfocusedTextColor = TextMain,
                        focusedBorderColor = Violet, unfocusedBorderColor = Color(0xFF2A2A36)
                    )
                )
                Spacer(Modifier.width(10.dp))
                Button(
                    onClick = { },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Violet),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(52.dp)
                ) { Text("↑", color = Color.White, fontSize = 20.sp) }
            }
        }
    }
}
