package com.example.proyectofinal.ui.screens

import androidx.compose.ui.semantics.Role
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectofinal.ui.components.Icono
import com.example.proyectofinal.ui.theme.Blanco
import com.example.proyectofinal.ui.theme.Neutro
import com.example.proyectofinal.ui.theme.degradadoCalido
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import proyectofinal.shared.generated.resources.*

/** Pantalla de acceso: lema grande y dos botones blancos; invitado y negocio quedan como enlaces. */
@Composable
fun AccesoScreen(
    onIniciarSesion: () -> Unit,
    onCrearCuenta: () -> Unit,
    onNegocio: () -> Unit,
    onInvitado: () -> Unit
) {
    Box(Modifier.fillMaxSize().degradadoCalido()) {
        Image(painterResource(Res.drawable.inicio), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        // Máscara oscura pareja + degradado abajo para que el texto blanco resalte
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.35f), 0.4f to Color.Black.copy(alpha = 0.3f), 1f to Neutro.t900.copy(alpha = 0.85f))))
        Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(Blanco), contentAlignment = Alignment.Center) {
                    Icono(Res.drawable.ic_herramienta, null, Neutro.t500, Modifier.size(20.dp))
                }
                Spacer(Modifier.width(10.dp))
                Text("Oficios Jiquilpan", style = MaterialTheme.typography.titleMedium, color = Blanco)
            }
            Spacer(Modifier.weight(1f))
            Text(
                "ENCUENTRA.\nCONTACTA.\nCONTRATA.", color = Blanco, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.ExtraBold)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                "Entra para guardar tus favoritos, dejar reseñas y hablar directo con los oficios de tu colonia.",
                style = MaterialTheme.typography.bodyLarge, color = Blanco.copy(alpha = 0.8f),
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(24.dp))
            BotonBlanco("Iniciar sesión con correo", Res.drawable.ic_correo, onIniciarSesion)
            Spacer(Modifier.height(12.dp))
            BotonBlanco("Crear cuenta", Res.drawable.ic_usuario, onCrearCuenta)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Enlace("Tengo un negocio", onNegocio)
                Enlace("Explorar como invitado", onInvitado)
            }
        }
    }
}

@Composable
private fun BotonBlanco(texto: String, icono: DrawableResource, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).clip(CircleShape).background(Blanco).clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically
    ) {
        Icono(icono, null, Neutro.t500, Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Text(texto, style = MaterialTheme.typography.labelLarge, color = Neutro.t500)
    }
}

@Composable
private fun Enlace(texto: String, onClick: () -> Unit) {
    Text(
        texto, style = MaterialTheme.typography.labelMedium, color = Blanco,
        modifier = Modifier.minimumInteractiveComponentSize().clip(CircleShape).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp, vertical = 12.dp)
    )
}
