package com.example.proyectofinal.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val esquemaOficios = lightColorScheme(
    primary = Pizarra.t500,
    onPrimary = Blanco,
    primaryContainer = Pizarra.t100,
    onPrimaryContainer = Pizarra.t700,
    secondary = Pizarra.t400,
    onSecondary = Blanco,
    secondaryContainer = Pizarra.t100,
    onSecondaryContainer = Pizarra.t600,
    tertiary = Ambar.t600,
    onTertiary = Neutro.t500,
    tertiaryContainer = Ambar.t100,
    onTertiaryContainer = Ambar.t800,
    background = Crema,
    onBackground = Neutro.t500,
    surface = Blanco,
    onSurface = Neutro.t500,
    surfaceVariant = Pizarra.t100,
    onSurfaceVariant = Neutro.t400,
    surfaceContainerLowest = Blanco,
    surfaceContainerLow = Crema,
    surfaceContainer = Blanco,
    surfaceContainerHigh = Blanco,
    outline = Neutro.t200,
    outlineVariant = Borde,
    error = Error,
    onError = Blanco
)

/** Tarjetas 16 dp, campos y botones 12 dp, chips totalmente redondos (se piden con CircleShape). */
private val formasOficios = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(24.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun OficiosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = esquemaOficios,
        typography = tipografiaOficios(),
        shapes = formasOficios,
        content = content
    )
}
