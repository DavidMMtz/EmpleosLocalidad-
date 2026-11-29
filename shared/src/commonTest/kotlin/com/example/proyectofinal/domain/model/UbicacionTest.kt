package com.example.proyectofinal.domain.model

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class UbicacionTest {
    private fun negocio(id: String, colonia: String, lat: Double? = null, lng: Double? = null) = Negocio(
        id, "N", "Oficio", Categoria.PLOMERIA, "", "Calle 1", "", "", emptyList(), emptyList(), "d", colonia, lat, lng
    )

    @Test fun usaLasCoordenadasPropiasSiExisten() =
        assertEquals(Punto(1.0, 2.0), Jiquilpan.posicion(negocio("a", "Col. Centro", 1.0, 2.0)))

    @Test fun sinCoordenadasQuedaCercaDeSuColoniaYSiempreIgual() {
        val n = negocio("n03", "Col. San Rafael")
        assertEquals(Jiquilpan.posicion(n), Jiquilpan.posicion(n))
        assertTrue(abs(Jiquilpan.posicion(n).latitud - 19.9930) < 0.003)
    }

    @Test fun coloniaDesconocidaCaeEnElCentro() =
        assertTrue(abs(Jiquilpan.posicion(negocio("x", "Otra")).longitud - Jiquilpan.centro.longitud) < 0.003)

    @Test fun negociosDeLaMismaColoniaNoSeEncimanSiempre() =
        assertNotEquals(Jiquilpan.posicion(negocio("n01", "Col. Centro")), Jiquilpan.posicion(negocio("n02", "Col. Centro")))
}
