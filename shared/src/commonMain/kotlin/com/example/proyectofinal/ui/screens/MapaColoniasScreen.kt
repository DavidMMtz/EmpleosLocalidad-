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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.proyectofinal.ui.theme.Pizarra
import com.example.proyectofinal.data.ServicioRutas
import com.example.proyectofinal.domain.model.Punto
import com.example.proyectofinal.domain.model.Ruta
import com.example.proyectofinal.domain.model.cercaDeJiquilpan
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.jsonPrimitive
import org.maplibre.compose.layers.LineLayer
import org.maplibre.compose.location.LocationEvent
import org.maplibre.compose.location.LocationPermission
import org.maplibre.compose.location.rememberDefaultLocationProvider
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

private const val VACIO = """{"type":"FeatureCollection","features":[]}"""

private fun geoJsonRuta(r: Ruta?): String = r?.let {
    """{"type":"Feature","properties":{},"geometry":{"type":"LineString","coordinates":[${it.puntos.joinToString(",") { p -> "[${p.longitud},${p.latitud}]" }}]}}"""
} ?: VACIO

private fun geoJsonPunto(p: Punto?): String = p?.let {
    """{"type":"Feature","properties":{},"geometry":{"type":"Point","coordinates":[${it.longitud},${it.latitud}]}}"""
} ?: VACIO

/** "12 min · 3.4 km" */
private fun resumenRuta(r: Ruta): String =
    "${max(1, (r.segundos / 60).roundToInt())} min · ${(r.metros / 100).roundToInt() / 10.0} km"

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
    onElegirColonia: () -> Unit,
    /** Id de un negocio al que trazar la ruta apenas se muestre el mapa (viene del botón del detalle). */
    rutaA: String? = null,
    onRutaConsumida: () -> Unit = {}
) {
    var categoria by remember { mutableStateOf<Categoria?>(null) }
    var seleccionado by remember { mutableStateOf<String?>(null) }
    var ruta by remember { mutableStateOf<Ruta?>(null) }
    var origen by remember { mutableStateOf<Punto?>(null) }
    var estadoRuta by remember { mutableStateOf<String?>(null) }
    val servicioRutas = remember { ServicioRutas() }
    val proveedor = rememberDefaultLocationProvider()
    val scope = rememberCoroutineScope()
    val visibles = remember(negocios, categoria) { negocios.filter { categoria == null || it.negocio.categoria == categoria } }
    val elegido = visibles.firstOrNull { it.negocio.id == seleccionado }
    val otros = geoJson(visibles.filter { it.negocio.id != seleccionado })
    val activo = geoJson(listOfNotNull(elegido))
    val trazo = geoJsonRuta(ruta)
    val puntoOrigen = geoJsonPunto(origen)

    val estado = rememberMapState(
        baseStyle = BaseStyle.Uri(ESTILO_MAPA),
        initialCameraPosition = CameraPosition(center = Position(Jiquilpan.centro.longitud, Jiquilpan.centro.latitud), zoom = 14.0)
    ) {
        val fuenteRuta = rememberGeoJsonSource(GeoJsonData.JsonString(trazo))
        LineLayer(id = "ruta-borde", source = fuenteRuta, color = const(Blanco), width = const(9.dp))
        LineLayer(id = "ruta", source = fuenteRuta, color = const(Neutro.t500), width = const(5.dp))
        CircleLayer(
            id = "origen", source = rememberGeoJsonSource(GeoJsonData.JsonString(puntoOrigen)),
            color = const(Color(0xFF2F80ED)), radius = const(8.dp), strokeColor = const(Blanco), strokeWidth = const(3.dp)
        )
        CircleLayer(
            id = "pines", source = rememberGeoJsonSource(GeoJsonData.JsonString(otros)),
            color = const(Pizarra.t500), radius = const(9.dp), strokeColor = const(Blanco), strokeWidth = const(3.dp),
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

    /** GPS si hay permiso y está en Jiquilpan; si no, el centro de Jiquilpan (null en el segundo par = sin nota). */
    suspend fun buscarOrigen(): Pair<Punto, String?> {
        val centro = Jiquilpan.centro to "Ruta desde el centro de Jiquilpan"
        if (proveedor.backendAvailability != org.maplibre.compose.location.LocationBackendAvailability.Available) return centro
        if (proveedor.permission.value !is LocationPermission.Granted) {
            proveedor.requestPermission()
            withTimeoutOrNull(30_000) { proveedor.permission.first { it !is LocationPermission.NotDetermined } }
        }
        if (proveedor.permission.value !is LocationPermission.Granted) return centro
        val gps = withTimeoutOrNull(8_000) { proveedor.updates().filterIsInstance<LocationEvent.Update>().first() }
            ?.measurement?.position?.let { Punto(it.latitude, it.longitude) }
        return if (gps != null && gps.cercaDeJiquilpan()) gps to null else centro
    }

    fun trazar(n: Negocio) {
        scope.launch {
            estadoRuta = "Calculando ruta…"
            val (desde, nota) = buscarOrigen()
            val r = servicioRutas.calcular(desde, Jiquilpan.posicion(n))
            if (r == null) {
                estadoRuta = "No pudimos calcular la ruta. Revisa tu internet."
                return@launch
            }
            origen = desde
            ruta = r
            estadoRuta = nota
            val lats = r.puntos.map { it.latitud }; val lons = r.puntos.map { it.longitud }
            val extension = max(lats.max() - lats.min(), lons.max() - lons.min()).coerceAtLeast(0.002)
            // 289 ≈ grados visibles a zoom 0 en un teléfono típico; 1.9 deja margen para la tarjeta
            val zoom = (ln(289.0 / (extension * 1.9)) / ln(2.0)).coerceIn(10.0, 17.0)
            estado.animateCamera(CameraUpdate(center = Position((lons.min() + lons.max()) / 2, (lats.min() + lats.max()) / 2 - extension * 0.25), zoom = zoom))
        }
    }

    fun cerrarRuta() { ruta = null; origen = null; estadoRuta = null }

    LaunchedEffect(rutaA) {
        val n = negocios.firstOrNull { it.negocio.id == rutaA }?.negocio ?: return@LaunchedEffect
        categoria = null; seleccionado = n.id
        trazar(n)
        onRutaConsumida()
    }

    Box(Modifier.fillMaxSize()) {
        MaplibreMap(Modifier.fillMaxSize(), state = estado)
        LazyRow(
            Modifier.align(Alignment.TopStart).padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            item { ChipCategoria("Todos", null, categoria == null) { categoria = null; seleccionado = null; cerrarRuta() } }
            items(Categoria.entries) { c ->
                ChipCategoria(c.nombreVisible, c.icono(), categoria == c) { categoria = if (categoria == c) null else c; seleccionado = null; cerrarRuta() }
            }
        }
        if (elegido != null) {
            val modTarjeta = Modifier.align(Alignment.BottomCenter).padding(16.dp)
            if (ruta == null) TarjetaPin(elegido, modTarjeta, estadoRuta, { onAbrir(elegido.negocio.id) }, { trazar(elegido.negocio) })
            else TarjetaRuta(elegido, resumenRuta(ruta!!), estadoRuta, modTarjeta, { onComoLlegar(elegido.negocio) }, ::cerrarRuta)
        }
    }
}

@Composable
private fun TarjetaPin(r: NegocioResumen, modifier: Modifier, mensaje: String?, onAbrir: () -> Unit, onComoLlegar: () -> Unit) {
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
            if (mensaje != null) Text(mensaje, style = MaterialTheme.typography.bodySmall, color = Neutro.t400, modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonContacto("Ver perfil", Res.drawable.ic_adelante, principal = true, onClick = onAbrir, modifier = Modifier.weight(1f))
                BotonContacto("Cómo llegar", Res.drawable.ic_ruta, principal = false, onClick = onComoLlegar, modifier = Modifier.weight(1f))
            }
        }
    }
}

/** Tarjeta con la ruta ya trazada: tiempo, distancia, y salidas a Google Maps o cerrar. */
@Composable
private fun TarjetaRuta(r: NegocioResumen, resumen: String, nota: String?, modifier: Modifier, onGoogleMaps: () -> Unit, onCerrar: () -> Unit) {
    Surface(shape = RoundedCornerShape(28.dp), color = Blanco, shadowElevation = 12.dp, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(resumen, style = MaterialTheme.typography.headlineSmall, color = Neutro.t500)
            Text("hasta ${r.negocio.nombre}", style = MaterialTheme.typography.bodyMedium, color = Neutro.t400, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (nota != null) Text(nota, style = MaterialTheme.typography.bodySmall, color = Neutro.t300, modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BotonContacto("Cerrar ruta", Res.drawable.ic_cerrar, principal = true, onClick = onCerrar, modifier = Modifier.weight(1f))
                BotonContacto("Google Maps", Res.drawable.ic_ruta, principal = false, onClick = onGoogleMaps, modifier = Modifier.weight(1f))
            }
        }
    }
}
