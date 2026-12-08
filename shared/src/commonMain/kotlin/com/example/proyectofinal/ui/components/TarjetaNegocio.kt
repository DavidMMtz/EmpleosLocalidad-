package com.example.proyectofinal.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.proyectofinal.domain.model.NegocioResumen
import com.example.proyectofinal.ui.theme.Blanco
import com.example.proyectofinal.ui.theme.Borde
import com.example.proyectofinal.ui.theme.Neutro
import com.example.proyectofinal.ui.theme.Oliva
import com.example.proyectofinal.ui.theme.Pizarra
import proyectofinal.shared.generated.resources.*

/**
 * Tarjeta de la lista de Explorar (boceto "03 · Explorar y contactar"):
 * foto grande (estado y favorito encima), nombre, oficio y colonia, estrellas, píldora "Desde $X" y un solo botón de contacto (Mensaje vive en el detalle).
 */
@Composable
fun TarjetaNegocio(
    resumen: NegocioResumen,
    abierto: Boolean,
    esFavorito: Boolean,
    onAbrir: () -> Unit,
    onFavorito: () -> Unit,
    onLlamar: () -> Unit
) {
    val n = resumen.negocio
    // Estilo Uber Eats: foto grande sin marco de tarjeta, etiqueta y corazón sobre la foto, datos debajo.
    Column(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable(onClick = onAbrir)) {
        Box {
            FotoNegocio(n.categoria, Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(18.dp)))
            Etiqueta(
                if (abierto) "Abierto" else "Cerrado",
                if (abierto) Oliva.t100 else Pizarra.t100,
                if (abierto) Oliva.t700 else Neutro.t400,
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp)
            )
            IconButton(
                onClick = onFavorito,
                modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(36.dp).background(Blanco, CircleShape)
            ) {
                Icono(
                    if (esFavorito) Res.drawable.ic_corazon_lleno else Res.drawable.ic_corazon,
                    if (esFavorito) "Quitar de favoritos" else "Guardar en favoritos",
                    if (esFavorito) Pizarra.t500 else Neutro.t400,
                    Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(n.nombre, style = MaterialTheme.typography.titleMedium, color = Neutro.t500, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            "${n.oficio} · ${n.colonia}", style = MaterialTheme.typography.bodySmall, color = Neutro.t400,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Estrellas(resumen.calificacion.promedio, resumen.calificacion.total, completo = false)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) {
                Text(
                    resumen.precioDesde?.let { "Desde ${formatearPrecio(it)}" } ?: "Consultar precio",
                    style = MaterialTheme.typography.labelLarge, color = Pizarra.t600,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(Pizarra.t100).padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            BotonContacto("Llamar", Res.drawable.ic_telefono, principal = true, onClick = onLlamar)
        }
    }
}

/** Tarjeta vertical de la fila "Populares": foto, nombre, oficio, precio y estrellas. */
@Composable
fun TarjetaPopular(resumen: NegocioResumen, onAbrir: () -> Unit) {
    val n = resumen.negocio
    Surface(onClick = onAbrir, shape = MaterialTheme.shapes.medium, color = Blanco, shadowElevation = 4.dp, modifier = Modifier.width(200.dp)) {
        Column(Modifier.padding(10.dp)) {
            FotoNegocio(n.categoria, Modifier.fillMaxWidth().height(110.dp).clip(RoundedCornerShape(16.dp)))
            Spacer(Modifier.height(10.dp))
            Text(n.nombre, style = MaterialTheme.typography.titleMedium, color = Neutro.t500, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(n.oficio, style = MaterialTheme.typography.bodySmall, color = Neutro.t400, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    resumen.precioDesde?.let { formatearPrecio(it) } ?: "Consultar",
                    style = MaterialTheme.typography.titleSmall, color = Pizarra.t600, modifier = Modifier.weight(1f)
                )
                Estrellas(resumen.calificacion.promedio, resumen.calificacion.total, conTexto = false)
            }
        }
    }
}
