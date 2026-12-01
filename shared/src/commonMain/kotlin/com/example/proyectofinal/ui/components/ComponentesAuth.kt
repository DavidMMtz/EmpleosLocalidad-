package com.example.proyectofinal.ui.components

import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.proyectofinal.ui.theme.Blanco
import com.example.proyectofinal.ui.theme.Borde
import com.example.proyectofinal.ui.theme.Neutro
import com.example.proyectofinal.ui.theme.Pizarra
import com.example.proyectofinal.ui.theme.degradadoCalido
import proyectofinal.shared.generated.resources.*

/**
 * Marco de login y registro: cabecera con degradado y una hoja blanca. El [contenido] se desplaza y se disuelve en blanco
 * abajo mientras haya más por ver; el [pie] (botón de acción) queda fijo y siempre visible.
 */
@Composable
fun PantallaAuth(onVolver: () -> Unit, pie: @Composable ColumnScope.() -> Unit, contenido: @Composable ColumnScope.() -> Unit) {
    // Con el teclado abierto la cabecera se encoge para dejarle el espacio a los campos y al botón.
    val tecladoAbierto = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val altoCabecera by animateDpAsState(if (tecladoAbierto) 68.dp else 150.dp)
    val opacidadMarca by animateFloatAsState(if (tecladoAbierto) 0f else 1f)
    Column(Modifier.fillMaxSize().degradadoCalido().imePadding()) {
        Box(
            Modifier.fillMaxWidth().drawBehind {
                drawCircle(Blanco.copy(alpha = 0.12f), size.width * 0.38f, Offset(size.width * 0.78f, size.height * 0.35f))
                drawCircle(Blanco.copy(alpha = 0.08f), size.width * 0.3f, Offset(size.width * 0.2f, size.height * 0.85f))
            }.safeDrawingPadding().height(altoCabecera)
        ) {
            IconButton(
                onClick = onVolver,
                modifier = Modifier.padding(12.dp).size(44.dp).clip(CircleShape).background(Blanco)
            ) { Icono(Res.drawable.ic_atras, "Volver", Neutro.t500, Modifier.size(22.dp)) }
            Row(Modifier.align(Alignment.Center).alpha(opacidadMarca), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(Blanco), contentAlignment = Alignment.Center) {
                    Icono(Res.drawable.ic_herramienta, null, Pizarra.t500, Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text("Oficios Jiquilpan", style = MaterialTheme.typography.headlineSmall, color = Blanco)
            }
        }
        Column(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)).background(Blanco)) {
            val scroll = rememberScrollState()
            Box(Modifier.fillMaxWidth().weight(1f)) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(scroll).padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 28.dp),
                    content = contenido
                )
                val opacidad by animateFloatAsState(if (scroll.canScrollForward) 1f else 0f)
                Box(
                    Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(32.dp).alpha(opacidad)
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Blanco)))
                )
            }
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp), content = pie)
        }
    }
}

/** Interruptor "Iniciar sesión | Crear cuenta": el segmento activo lleva el degradado de la marca. */
@Composable
fun SelectorAuth(esLogin: Boolean, onLogin: () -> Unit, onRegistro: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(CircleShape).border(1.dp, Borde, CircleShape).padding(4.dp)) {
        listOf(true to "Iniciar sesión", false to "Crear cuenta").forEach { (login, texto) ->
            val activo = login == esLogin
            Box(
                Modifier.weight(1f).height(44.dp).clip(CircleShape)
                    .then(if (activo) Modifier.degradadoCalido() else Modifier)
                    .clickable(role = Role.Button) { if (!activo) (if (login) onLogin() else onRegistro()) },
                contentAlignment = Alignment.Center
            ) {
                Text(texto, style = MaterialTheme.typography.labelLarge, color = if (activo) Blanco else Neutro.t400, textAlign = TextAlign.Center)
            }
        }
    }
}
