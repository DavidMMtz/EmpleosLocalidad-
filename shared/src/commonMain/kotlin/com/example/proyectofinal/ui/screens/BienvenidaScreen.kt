package com.example.proyectofinal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectofinal.ui.components.Icono
import com.example.proyectofinal.ui.theme.Blanco
import com.example.proyectofinal.ui.theme.Neutro
import com.example.proyectofinal.ui.theme.degradadoCalido
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import proyectofinal.shared.generated.resources.*

private class Diapositiva(val icono: DrawableResource, val etiqueta: String, val titulo: String, val texto: String)

// shortcut: sin fotos reales, el fondo es el degradado con un icono grande; cuando haya fotos, cambiar `icono` por un recurso de imagen
private val diapositivas = listOf(
    Diapositiva(Res.drawable.ic_cat_plomeria, "ENCUENTRA TU OFICIO", "OFICIOS\nDE CONFIANZA",
        "Plomeros, electricistas, carpinteros y más, recomendados por tus vecinos de Jiquilpan."),
    Diapositiva(Res.drawable.ic_mensaje, "TRATO DIRECTO", "SIN\nINTERMEDIARIOS",
        "Llama o escribe por WhatsApp, pide tu cotización y paga sin comisiones."),
    Diapositiva(Res.drawable.ic_cat_carpinteria, "PARA NEGOCIOS", "HAZ CRECER\nTU OFICIO",
        "Publica tus servicios, recibe reseñas y consigue clientes en tu colonia.")
)

/** Bienvenida a pantalla completa: diapositivas deslizables, "Omitir" arriba y botón "Continuar" abajo. */
@Composable
fun BienvenidaScreen(onTerminar: () -> Unit) {
    val pager = rememberPagerState { diapositivas.size }
    val scope = rememberCoroutineScope()
    val ultima = pager.currentPage == diapositivas.lastIndex

    Box(Modifier.fillMaxSize().degradadoCalido()) {
        HorizontalPager(pager, Modifier.fillMaxSize()) { i ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Icono(diapositivas[i].icono, null, Blanco.copy(alpha = 0.22f), Modifier.padding(top = 140.dp).size(260.dp))
            }
        }
        // Velo oscuro abajo para que el texto blanco se lea sobre cualquier fondo
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(0.35f to Color.Transparent, 1f to Neutro.t900.copy(alpha = 0.75f))
            )
        )
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp, vertical = 16.dp)) {
            Text(
                "Omitir", style = MaterialTheme.typography.labelLarge, color = Blanco.copy(alpha = 0.85f),
                modifier = Modifier.align(Alignment.End).clip(CircleShape).clickable(onClick = onTerminar).padding(8.dp)
            )
            Spacer(Modifier.weight(1f))
            val d = diapositivas[pager.currentPage]
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    d.etiqueta, style = MaterialTheme.typography.labelSmall, color = Blanco,
                    modifier = Modifier.clip(CircleShape).background(Blanco.copy(alpha = 0.22f)).padding(horizontal = 12.dp, vertical = 6.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    d.titulo, color = Blanco, textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold)
                )
                Spacer(Modifier.height(14.dp))
                Text(d.texto, style = MaterialTheme.typography.bodyLarge, color = Blanco.copy(alpha = 0.8f), textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    diapositivas.indices.forEach { i ->
                        Box(
                            Modifier.height(4.dp).width(if (i == pager.currentPage) 28.dp else 18.dp).clip(CircleShape)
                                .background(Blanco.copy(alpha = if (i == pager.currentPage) 1f else 0.4f))
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Box(
                    Modifier.fillMaxWidth().height(56.dp).clip(CircleShape).background(Blanco)
                        .clickable { if (ultima) onTerminar() else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
                    contentAlignment = Alignment.Center
                ) { Text(if (ultima) "Comenzar" else "Continuar", style = MaterialTheme.typography.labelLarge, color = Neutro.t500) }
            }
        }
    }
}
