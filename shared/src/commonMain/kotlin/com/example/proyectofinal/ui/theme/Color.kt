package com.example.proyectofinal.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Paleta "Oficios Jiquilpan": base slate neutra; el primario (t500) es el único tono de acción.
 * Jerarquía: primario = relleno t500 con texto blanco; secundario = tonal (t100) con texto t500;
 * terciario = solo texto. Acento/texto secundario = t400 (Neutro.t400).
 */
object Pizarra {            // Primary · #334155 (t400 = acento #64748B)
    val t50 = Color(0xFFF8FAFC); val t100 = Color(0xFFEEF2F6); val t200 = Color(0xFFD9E0E8)
    val t300 = Color(0xFFB6C0CE); val t400 = Color(0xFF64748B); val t500 = Color(0xFF334155)
    val t600 = Color(0xFF2A3547); val t700 = Color(0xFF1E293B); val t800 = Color(0xFF162032)
    val t900 = Color(0xFF0F172A)
}

object Oliva {              // Éxito · #16A34A (abierto, verificado)
    val t50 = Color(0xFFF0FDF4); val t100 = Color(0xFFDCFCE7); val t200 = Color(0xFFBBF7D0)
    val t300 = Color(0xFF86EFAC); val t400 = Color(0xFF4ADE80); val t500 = Color(0xFF16A34A)
    val t600 = Color(0xFF15803D); val t700 = Color(0xFF166534); val t800 = Color(0xFF14532D)
    val t900 = Color(0xFF052E16)
}

object Ambar {              // Aviso · #D97706 = t600 (estrellas usan t500)
    val t50 = Color(0xFFFFFBEB); val t100 = Color(0xFFFEF3C7); val t200 = Color(0xFFFDE68A)
    val t300 = Color(0xFFFCD34D); val t400 = Color(0xFFFBBF24); val t500 = Color(0xFFF59E0B)
    val t600 = Color(0xFFD97706); val t700 = Color(0xFFB45309); val t800 = Color(0xFF92400E)
    val t900 = Color(0xFF78350F)
}

object Neutro {             // Texto · t500 #0F172A; t400 #64748B = texto secundario
    val t50 = Color(0xFFEEF2F6); val t100 = Color(0xFFD9E0E8); val t200 = Color(0xFFB6C0CE)
    val t300 = Color(0xFF8493A8); val t400 = Color(0xFF64748B); val t500 = Color(0xFF0F172A)
    val t600 = Color(0xFF0B1120); val t700 = Color(0xFF080D18); val t800 = Color(0xFF050913)
    val t900 = Color(0xFF03060E)
}

val Error = Color(0xFFDC2626)
val Info = Color(0xFF2563EB)

/** Fondo de todas las pantallas y superficie blanca de las tarjetas. */
val Crema = Color(0xFFF8FAFC)
val Blanco = Color(0xFFFFFFFF)
val Borde = Color(0xFFE2E8F0)
