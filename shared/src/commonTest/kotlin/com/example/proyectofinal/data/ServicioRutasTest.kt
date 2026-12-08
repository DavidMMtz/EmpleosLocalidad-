package com.example.proyectofinal.data

import com.example.proyectofinal.domain.model.Punto
import com.example.proyectofinal.domain.model.cercaDeJiquilpan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ServicioRutasTest {
    private val respuesta = """{"code":"Ok","routes":[{"distance":1025.7,"duration":151.1,
        "geometry":{"type":"LineString","coordinates":[[-102.7164,19.9889],[-102.7120,19.9935]]}}]}"""

    @Test fun leeLaRutaDeOsrm() {
        val r = parsearRutaOsrm(respuesta)!!
        assertEquals(2, r.puntos.size)
        assertEquals(Punto(19.9889, -102.7164), r.puntos.first()) // OSRM manda [lon, lat]
        assertEquals(1025.7, r.metros)
        assertEquals(151.1, r.segundos)
    }

    @Test fun sinRutaOFormatoRaroDevuelveNull() {
        assertNull(parsearRutaOsrm("""{"code":"NoRoute","routes":[]}"""))
        assertNull(parsearRutaOsrm("no es json"))
    }

    @Test fun elGpsLejanoNoSirveDeOrigen() {
        assertTrue(Punto(19.99, -102.72).cercaDeJiquilpan())
        assertFalse(Punto(37.42, -122.08).cercaDeJiquilpan()) // Mountain View, el GPS por defecto del emulador
    }
}
