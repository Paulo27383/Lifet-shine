package com.lifetshine.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF10131C)
private val Panel = Color(0xFF191E2A)
private val Accent = Color(0xFF8B7CFF)
private val Muted = Color(0xFF9AA3B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Accent,
                background = Ink,
                surface = Panel,
                onBackground = Color.White,
                onSurface = Color.White
            )) {
                LifeTShineApp()
            }
        }
    }
}

@Composable
private fun LifeTShineApp() {
    var selected by remember { mutableIntStateOf(0) }
    val items = listOf(
        Triple("Início", Icons.Default.Home, "O teu espaço começa aqui."),
        Triple("Descobrir", Icons.Default.Search, "Encontra pessoas e ideias."),
        Triple("Criar", Icons.Default.Add, "Partilha algo com a comunidade."),
        Triple("Alertas", Icons.Default.NotificationsNone, "As tuas notificações aparecerão aqui."),
        Triple("Perfil", Icons.Default.PersonOutline, "O teu perfil pessoal.")
    )

    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.weight(1f).padding(horizontal = 22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 28.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(42.dp).background(Accent, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("L", color = Color.White, fontWeight = FontWeight.Black, fontSize = 24.sp)
                    }
                    Column(modifier = Modifier.padding(start = 12.dp)) {
                        Text("LifeT Shine", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                        Text("CONECTA-TE AO QUE IMPORTA", fontSize = 9.sp, color = Muted, letterSpacing = 1.4.sp)
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Box(modifier = Modifier.size(10.dp).background(Color(0xFF4BD6A0), CircleShape))
                }

                Text("Olá, bem-vindo.", fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("Um novo espaço para partilhar a tua vida.", color = Muted, fontSize = 14.sp,
                    modifier = Modifier.padding(top = 7.dp, bottom = 24.dp))

                Surface(
                    color = Panel,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(items[selected].first.uppercase(), color = Accent, fontSize = 11.sp,
                            fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                        Text(items[selected].third, fontSize = 19.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 12.dp))
                        Text(
                            "Estamos a preparar esta área. As funcionalidades serão ligadas a serviços reais nas próximas etapas.",
                            color = Muted, fontSize = 13.sp, lineHeight = 19.sp,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.padding(top = 18.dp))
                Text("A tua comunidade. A tua história.", color = Muted, fontSize = 12.sp)
            }

            NavigationBar(containerColor = Panel) {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(item.second, contentDescription = item.first) },
                        label = { Text(item.first, fontSize = 10.sp) }
                    )
                }
            }
        }
    }
}
