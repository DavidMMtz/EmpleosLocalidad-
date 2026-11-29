package com.example.proyectofinal.domain.model

import kotlin.math.abs

/** Punto en el mapa: [latitud] y [longitud] en grados. */
data class Punto(val latitud: Double, val longitud: Double)

object Jiquilpan {
    val centro = Punto(19.9889, -102.7164)

    // shortcut: centros aproximados de cada colonia, no medidos; cambiar por coordenadas reales (o el pin del dueño) antes de publicar
    private val colonias = mapOf(
        "Centro" to Punto(19.9889, -102.7164),
        "Centro Histórico" to Punto(19.9892, -102.7171),
        "Las Lomas" to Punto(19.9935, -102.7120),
        "Lázaro Cárdenas" to Punto(19.9840, -102.7215),
        "Revolución" to Punto(19.9850, -102.7105),
        "San Rafael" to Punto(19.9930, -102.7230)
    )

    /** Coordenadas propias del negocio; si no tiene, la colonia con un pequeño desvío fijo por id para que los pines no se encimen. */
    fun posicion(n: Negocio): Punto {
        if (n.latitud != null && n.longitud != null) return Punto(n.latitud, n.longitud)
        val base = colonias[n.colonia.removePrefix("Col. ").trim()] ?: centro
        val h = n.id.hashCode()
        return Punto(base.latitud + (abs(h % 15) - 7) * 0.0002, base.longitud + (abs((h / 15) % 15) - 7) * 0.0002)
    }
}

/** Ruta ya calculada: [puntos] en orden, [metros] y [segundos] totales. */
data class Ruta(val puntos: List<Punto>, val metros: Double, val segundos: Double)

/** True si el punto está a menos de ~50 km de Jiquilpan (un GPS lejano, como el de un emulador, no sirve de origen). */
fun Punto.cercaDeJiquilpan(): Boolean =
    abs(latitud - Jiquilpan.centro.latitud) < 0.45 && abs(longitud - Jiquilpan.centro.longitud) < 0.45
