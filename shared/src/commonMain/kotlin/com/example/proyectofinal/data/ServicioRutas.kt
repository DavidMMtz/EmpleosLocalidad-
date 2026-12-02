package com.example.proyectofinal.data

import com.example.proyectofinal.domain.model.Punto
import com.example.proyectofinal.domain.model.Ruta
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/** Lee la respuesta de OSRM (geometría GeoJSON); null si no hay ruta o el formato no es el esperado. */
fun parsearRutaOsrm(json: String): Ruta? = try {
    val ruta = Json.parseToJsonElement(json).jsonObject["routes"]!!.jsonArray.first().jsonObject
    Ruta(
        puntos = ruta["geometry"]!!.jsonObject["coordinates"]!!.jsonArray.map {
            val c = it.jsonArray
            Punto(latitud = c[1].jsonPrimitive.doubleOrNull!!, longitud = c[0].jsonPrimitive.doubleOrNull!!)
        },
        metros = ruta["distance"]!!.jsonPrimitive.doubleOrNull!!,
        segundos = ruta["duration"]!!.jsonPrimitive.doubleOrNull!!
    )
} catch (e: Exception) { null }

/**
 * Calcula rutas en coche con el servidor público de OSRM (OpenStreetMap, sin llave).
 * shortcut: el servidor demo no tiene garantía de servicio ni es para uso intensivo; para producción alojar OSRM o usar un proveedor de pago.
 */
class ServicioRutas(private val cliente: HttpClient = HttpClient()) {
    /** Devuelve null si no hay internet, el servidor falla o no existe ruta. */
    suspend fun calcular(origen: Punto, destino: Punto): Ruta? = try {
        val url = "https://router.project-osrm.org/route/v1/driving/" +
            "${origen.longitud},${origen.latitud};${destino.longitud},${destino.latitud}?overview=full&geometries=geojson"
        parsearRutaOsrm(cliente.get(url).bodyAsText())
    } catch (e: Exception) { null }
}
