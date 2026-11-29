package com.example.proyectofinal.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Fondo "malla" cálido de las cabeceras: base naranja-terracota, un destello ámbar
 * arriba a la derecha y una sombra rojiza abajo a la izquierda. Se dibuja sin imágenes.
 */
fun Modifier.degradadoCalido(): Modifier = drawBehind {
    drawRect(
        Brush.linearGradient(
            listOf(Color(0xFFE8663D), Terracota.t500, Terracota.t700),
            start = Offset.Zero, end = Offset(size.width, size.height)
        )
    )
    drawRect(
        Brush.radialGradient(
            listOf(Ambar.t300.copy(alpha = 0.55f), Color.Transparent),
            center = Offset(size.width * 0.85f, size.height * 0.1f), radius = size.width * 0.7f
        )
    )
    drawRect(
        Brush.radialGradient(
            listOf(Terracota.t900.copy(alpha = 0.45f), Color.Transparent),
            center = Offset(0f, size.height), radius = size.width * 0.6f
        )
    )
}
