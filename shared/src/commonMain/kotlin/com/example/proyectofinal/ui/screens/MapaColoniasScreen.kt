package com.example.proyectofinal.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.proyectofinal.domain.model.Categoria
import com.example.proyectofinal.domain.model.Jiquilpan
import com.example.proyectofinal.domain.model.Negocio
import com.example.proyectofinal.domain.model.NegocioResumen
import com.example.proyectofinal.ui.components.BotonContacto
import com.example.proyectofinal.ui.components.ChipCategoria
import com.example.proyectofinal.ui.components.Estrellas
import com.example.proyectofinal.ui.components.FotoNegocio
import com.example.proyectofinal.ui.components.icono
import com.example.proyectofinal.ui.theme.Blanco
import com.example.proyectofinal.ui.theme.Neutro
import com.example.proyectofinal.ui.theme.Terracota
import kotlinx.serialization.json.jsonPrimitive
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.interaction.ClickResult
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position
import proyectofinal.shared.generated.resources.*

// shortcut: estilo gratuito de OpenFreeMap sin llave; para producción usar un proveedor con SLA o alojar los tiles
private const val ESTILO_MAPA = "https://tiles.openfreemap.org/styles/positron"

private fun geoJson(negocios: List<NegocioResumen>): String = negocios.joinToString(
    separator = ",", prefix = """{"type":"FeatureCollection","features":[""", postfix = "]}"
) {
    val p = Jiquilpan.posicion(it.negocio)
    """{"type":"Feature","properties":{"id":"${it.negocio.id}"},"geometry":{"type":"Point","coordinates":[${p.longitud},${p.latitud}]}}"""
}

/**
 * Pestaña Mapa: pines de los negocios sobre un mapa real (MapLibre + OpenStreetMap).
 * Los chips filtran por categoría; tocar un pin abre su tarjeta con perfil y "Cómo llegar".
 */
@Composable
fun MapaColoniasContenido(
    negocios: List<NegocioResumen>,
    coloniaPreferida: String?,
    onAbrir: (String) -> Unit,
    onComoLlegar: (Negocio) -> Unit,
    onElegirColonia: () -> Unit
) {
    var categoria by remember { mutableStateOf<Categoria?>(null) }
    var seleccionado by remember { mutableStateOf<String?>(null) }
    val visibles = remember(negocios, categoria) { negocios.filter { categoria == null || it.negocio.categoria == categoria } }
    val elegido = visibles.firstOrNull { it.negocio.id == seleccionado }
    val otros = geoJson(visibles.filter { it.negocio.id != seleccionado })
    val activo = geoJson(listOfNotNull(elegido))

    val estado = rememberMapState(
        baseStyle = BaseStyle.Uri(ESTILO_MAPA),
        initialCameraPosition = CameraPosition(center = Position(Jiquilpan.centro.longitud, Jiquilpan.centro.latitud), zoom = 14.0)
    ) {
        CircleLayer(
            id = "pines", source = rememberGeoJsonSource(GeoJsonData.JsonString(otros)),
            color = const(Terracota.t500), radius = const(9.dp), strokeColor = const(Blanco), strokeWidth = const(3.dp),
            hitPadding = 10.dp,
            onClick = { f -> seleccionado = f.firstOrNull()?.properties?.get("id")?.jsonPrimitive?.content; ClickResult.Consume }
        )
        CircleLayer(
            id = "pin-activo", source = rememberGeoJsonSource(GeoJsonData.JsonString(activo)),
            color = const(Neutro.t500), radius = const(13.dp), strokeColor = const(Blanco), strokeWidth = const(4.dp)
        )
    }

    // Al elegir un pin la cámara se centra en él
    LaunchedEffect(elegido?.negocio?.id) {
        elegido?.let {
            val p = Jiquilpan.posicion(it.negocio)
            estado.animateCamera(CameraUpdate(center = Position(p.longitud, p.latitud), zoom = 15.5))
        }
    }

    Box(Modifier.fillMaxSize()) {
        MaplibreMap(Modifier.fillMaxSize(), state = estado)
        LazyRow(
            Modifier.align(Alignment.TopStart).padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            item { ChipCategoria("Todos", null, categoria == null) { categoria = null; seleccionado = null } }
            items(Categoria.entries) { c ->
                ChipCategoria(c.nombreVisible, c.icono(), categoria == c) { categoria = if (categoria == c) null else c; seleccionado = null }
            }
        }
        if (elegido != null) TarjetaPin(elegido, Modifier.align(Alignment.BottomCenter).padding(16.dp), { onAbrir(elegido.negocio.id) }, { onComoLlegar(elegido.negocio) })
    }
}

@Composable
private fun TarjetaPin(r: NegocioResumen, modifier: Modifier, onAbrir: () -> Unit, onComoLlegar: () -> Unit) {
    Surface(shape = RoundedCornerShape(28.dp), color = Blanco, shadowElevation = 12.dp, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FotoNegocio(r.negocio.categoria, Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)), tamanoIcono = 26)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(r.negocio.nombre, style = MaterialTheme.typography.titleMedium, color = Neutro.t500, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${r.negocio.oficio} · ${r.negocio.colonia}", style = MaterialTheme.typography.bodySmall, color = Neutro.t400, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Estrellas(r.calificacion.promedio, r.calificacion.total, conTexto = false)
                }
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonContacto("Ver perfil", Res.drawable.ic_adelante, principal = true, onClick = onAbrir, modifier = Modifier.weight(1f))
                BotonContacto("Cómo llegar", Res.drawable.ic_ruta, principal = false, onClick = onComoLlegar, modifier = Modifier.weight(1f))
            }
        }
    }
}
