package com.example.proyectofinal.ui.components

import androidx.compose.ui.semantics.Role
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import com.example.proyectofinal.ui.theme.Error
import com.example.proyectofinal.ui.theme.degradadoCalido
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.proyectofinal.domain.model.Categoria
import com.example.proyectofinal.ui.theme.Ambar
import com.example.proyectofinal.ui.theme.Blanco
import com.example.proyectofinal.ui.theme.Borde
import com.example.proyectofinal.ui.theme.Neutro
import com.example.proyectofinal.ui.theme.Oliva
import com.example.proyectofinal.ui.theme.Pizarra
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import proyectofinal.shared.generated.resources.*

/** Icono de los recursos del proyecto, con el color que se le pida. */
@Composable
fun Icono(recurso: DrawableResource, descripcion: String?, tinte: Color, modifier: Modifier = Modifier.size(20.dp)) {
    Icon(painterResource(recurso), contentDescription = descripcion, tint = tinte, modifier = modifier)
}

/** Botón principal (píldora slate, texto blanco) de ancho completo ("Iniciar sesión", "Ver resultados"). */
@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    iconoFinal: DrawableResource? = null
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        modifier = modifier.fillMaxWidth().height(54.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Pizarra.t500, contentColor = Blanco,
            disabledContainerColor = Neutro.t100, disabledContentColor = Neutro.t300
        )
    ) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
        if (iconoFinal != null) {
            Spacer(Modifier.width(8.dp))
            Icono(iconoFinal, null, Blanco, Modifier.size(18.dp))
        }
    }
}

/** Alto único de botones y chips de acción: así ninguno cambia de tamaño según su texto. */
private val ALTO_BOTON = 44.dp
private val ALTO_CHIP = 40.dp

/** Botón de las tarjetas: "Llamar" (relleno primario) o "Mensaje" (tonal). */
@Composable
fun BotonContacto(texto: String, icono: DrawableResource, principal: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val fondo = if (principal) Pizarra.t500 else Pizarra.t100
    val tinta = if (principal) Blanco else Pizarra.t500
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .background(fondo)
            .clickable(role = Role.Button, onClick = onClick)
            .height(ALTO_BOTON)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icono(icono, null, tinta, Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(texto, style = MaterialTheme.typography.labelLarge, color = tinta, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/** Etiqueta redondeada pequeña: "Abierto ahora", "Verificado", "3 aplicados". */
@Composable
fun Etiqueta(texto: String, fondo: Color, tinta: Color, icono: DrawableResource? = null, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.clip(CircleShape).background(fondo).padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icono != null) {
            Icono(icono, null, tinta, Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(texto, style = MaterialTheme.typography.labelSmall, color = tinta)
    }
}

/** Chip de categoría de la fila horizontal de Explorar. */
@Composable
fun ChipCategoria(texto: String, icono: DrawableResource?, seleccionado: Boolean, onClick: () -> Unit) {
    val fondo = if (seleccionado) Pizarra.t500 else Blanco
    val tinta = if (seleccionado) Blanco else Neutro.t500
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .shadow(if (seleccionado) 0.dp else 3.dp, CircleShape)
            .clip(CircleShape)
            .background(fondo)
            .clickable(role = Role.Button, onClick = onClick)
            .height(ALTO_CHIP)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icono != null) {
            Icono(icono, null, tinta, Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(texto, style = MaterialTheme.typography.labelMedium, color = tinta)
    }
}

/** ★ 4.9 (48 reseñas). Sin reseñas muestra "Nuevo". */
@Composable
fun Estrellas(promedio: Double, total: Int, conTexto: Boolean = true, completo: Boolean = true) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icono(Res.drawable.ic_estrella, null, Ambar.t500, Modifier.size(15.dp))
        Spacer(Modifier.width(3.dp))
        if (total == 0) {
            Text("Nuevo", style = MaterialTheme.typography.labelMedium, color = Neutro.t400)
        } else {
            Text(promedio.toString(), style = MaterialTheme.typography.titleSmall, color = Neutro.t500)
            if (conTexto) {
                Spacer(Modifier.width(4.dp))
                Text(if (completo) "($total ${if (total == 1) "reseña" else "reseñas"})" else "($total)", style = MaterialTheme.typography.bodySmall, color = Neutro.t300)
            }
        }
    }
}

/**
 * Lugar de la foto del negocio. Mientras no haya fotos reales en composeResources,
 * muestra el icono de su categoría sobre el tono claro de la paleta.
 */
@Composable
fun FotoNegocio(categoria: Categoria, modifier: Modifier, tamanoIcono: Int = 34) {
    Box(
        modifier = modifier.degradadoCalido(),
        contentAlignment = Alignment.Center
    ) {
        Icono(categoria.icono(), categoria.nombreVisible, Blanco.copy(alpha = 0.9f), Modifier.size(tamanoIcono.dp))
    }
}

/** Barra de búsqueda con botón de filtros y contador de filtros activos. */
@Composable
fun BarraBusqueda(valor: String, onCambio: (String) -> Unit, filtrosActivos: Int, onFiltros: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            modifier = Modifier.weight(1f).shadow(6.dp, CircleShape),
            singleLine = true,
            placeholder = { Placeholder("Buscar oficios o negocios") },
            leadingIcon = { Icono(Res.drawable.ic_buscar, null, Neutro.t300) },
            trailingIcon = if (valor.isNotEmpty()) {
                { IconButton(onClick = { onCambio("") }) { Icono(Res.drawable.ic_cerrar, "Borrar búsqueda", Neutro.t300, Modifier.size(18.dp)) } }
            } else null,
            shape = CircleShape,
            textStyle = MaterialTheme.typography.bodyMedium,
            colors = coloresCampo(borde = Color.Transparent)
        )
        Spacer(Modifier.width(10.dp))
        Box {
            Surface(
                onClick = onFiltros,
                shape = CircleShape,
                color = if (filtrosActivos > 0) Pizarra.t500 else Blanco,
                shadowElevation = 6.dp,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icono(Res.drawable.ic_filtros, "Filtros", if (filtrosActivos > 0) Blanco else Neutro.t500, Modifier.size(22.dp))
                }
            }
            if (filtrosActivos > 0) {
                Box(
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 4.dp, end = 4.dp).size(16.dp)
                        .clip(CircleShape).background(Ambar.t500),
                    contentAlignment = Alignment.Center
                ) {
                    Text(filtrosActivos.toString(), style = MaterialTheme.typography.labelSmall, color = Neutro.t500)
                }
            }
        }
    }
}

/** Texto de ayuda dentro de un campo vacío: más chico, más claro que lo escrito y en una sola línea. */
@Composable
fun Placeholder(texto: String) =
    Text(texto, style = MaterialTheme.typography.bodyMedium, color = Neutro.t300, maxLines = 1, overflow = TextOverflow.Ellipsis)

@Composable
fun coloresCampo(borde: Color = Borde, fondo: Color = Blanco) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Pizarra.t500,
    unfocusedBorderColor = borde,
    focusedContainerColor = fondo,
    unfocusedContainerColor = fondo,
    cursorColor = Pizarra.t500,
    focusedLabelColor = Pizarra.t500,
    unfocusedLabelColor = Neutro.t400,
    errorLabelColor = Error,
    errorBorderColor = Error
)

/** Campo de formulario: la etiqueta vive dentro del campo y sube al borde al tocarlo o escribir; el error va debajo. */
@Composable
fun CampoTexto(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    icono: DrawableResource,
    error: String?,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    esContrasena: Boolean = false,
    ayuda: String? = null
) {
    var visible by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = error != null,
            label = { Text(etiqueta, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icono(icono, null, Neutro.t300) },
            trailingIcon = if (esContrasena) {
                {
                    IconButton(onClick = { visible = !visible }) {
                        Icono(Res.drawable.ic_ojo, if (visible) "Ocultar contraseña" else "Mostrar contraseña",
                            if (visible) Pizarra.t500 else Neutro.t300)
                    }
                }
            } else null,
            visualTransformation = if (esContrasena && !visible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = if (esContrasena) KeyboardType.Password else tipoTeclado),
            shape = CircleShape,
            textStyle = MaterialTheme.typography.bodyLarge,
            colors = coloresCampo()
        )
        if (error != null) {
            Spacer(Modifier.height(4.dp))
            Text(error, style = MaterialTheme.typography.bodySmall, color = Error)
        } else if (ayuda != null) {
            Spacer(Modifier.height(4.dp))
            Text(ayuda, style = MaterialTheme.typography.bodySmall, color = Neutro.t400, modifier = Modifier.padding(start = 16.dp))
        }
    }
}

/** Pestañas de la barra inferior del cliente. */
enum class PestanaCliente(val titulo: String, val icono: DrawableResource) {
    EXPLORAR("Explorar", Res.drawable.ic_explorar),
    MAPA("Mapa", Res.drawable.ic_mapa),
    FAVORITOS("Favoritos", Res.drawable.ic_corazon),
    AJUSTES("Ajustes", Res.drawable.ic_ajustes)
}

/** Barra inferior flotante en píldora: la pestaña activa muestra su nombre sobre un tono terracota. */
@Composable
fun <T> BarraFlotante(
    pestanas: List<T>,
    actual: T,
    icono: (T) -> DrawableResource,
    titulo: (T) -> String,
    onSeleccion: (T) -> Unit
) {
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
        Row(
            Modifier.fillMaxWidth().shadow(12.dp, RoundedCornerShape(32.dp)).clip(RoundedCornerShape(32.dp))
                .background(Blanco).padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            pestanas.forEach { p ->
                val activa = p == actual
                Row(
                    Modifier.minimumInteractiveComponentSize().clip(CircleShape).background(if (activa) Pizarra.t50 else Color.Transparent)
                        .clickable(role = Role.Tab) { onSeleccion(p) }.padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icono(icono(p), if (activa) null else titulo(p), if (activa) Pizarra.t600 else Neutro.t300, Modifier.size(22.dp))
                    if (activa) {
                        Spacer(Modifier.width(6.dp))
                        Text(titulo(p), style = MaterialTheme.typography.labelMedium, color = Pizarra.t600, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun BarraInferior(actual: PestanaCliente, onSeleccion: (PestanaCliente) -> Unit) =
    BarraFlotante(PestanaCliente.entries, actual, { it.icono }, { it.titulo }, onSeleccion)

/** Estado vacío: dice qué pasó y qué hacer, con una acción opcional. */
@Composable
fun EstadoVacio(
    icono: DrawableResource,
    titulo: String,
    mensaje: String,
    accion: String? = null,
    onAccion: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(72.dp).clip(CircleShape).background(Pizarra.t50),
            contentAlignment = Alignment.Center
        ) { Icono(icono, null, Pizarra.t400, Modifier.size(32.dp)) }
        Spacer(Modifier.height(16.dp))
        Text(titulo, style = MaterialTheme.typography.titleLarge, color = Neutro.t500, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(mensaje, style = MaterialTheme.typography.bodyMedium, color = Neutro.t400, textAlign = TextAlign.Center)
        if (accion != null) {
            Spacer(Modifier.height(20.dp))
            Surface(
                onClick = onAccion,
                shape = MaterialTheme.shapes.small,
                color = Pizarra.t50,
                border = BorderStroke(1.dp, Pizarra.t200)
            ) {
                Text(accion, style = MaterialTheme.typography.labelLarge, color = Pizarra.t700,
                    modifier = Modifier.padding(PaddingValues(horizontal = 18.dp, vertical = 10.dp)))
            }
        }
    }
}

/** Separador vertical pequeño para filas de datos. */
@Composable
fun Punto() {
    Text(" · ", style = MaterialTheme.typography.bodySmall, color = Neutro.t200, fontWeight = FontWeight.Bold)
}

/** Fila de espaciado reutilizable para listas con Arrangement. */
val Espaciado8 = Arrangement.spacedBy(8.dp)

/** Cabecera de pestaña: degradado con título centrado, igual en Favoritos, Mapa y Ajustes. */
@Composable
fun CabeceraPantalla(titulo: String, subtitulo: String? = null) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .degradadoCalido().statusBarsPadding().padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(titulo, style = MaterialTheme.typography.headlineSmall, color = Blanco)
        if (subtitulo != null) Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = Pizarra.t100, textAlign = TextAlign.Center)
    }
}

/** Categoría como círculo de color con su icono y nombre debajo. */
@Composable
fun CategoriaCircular(texto: String, icono: DrawableResource, color: Color, seleccionada: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.width(72.dp).clip(RoundedCornerShape(16.dp)).clickable(role = Role.Button, onClick = onClick).padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(58.dp).clip(CircleShape).background(color)
                .then(if (seleccionada) Modifier.border(3.dp, Neutro.t500, CircleShape) else Modifier),
            contentAlignment = Alignment.Center
        ) { Icono(icono, null, Blanco, Modifier.size(26.dp)) }
        Spacer(Modifier.height(6.dp))
        Text(
            texto, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
            color = if (seleccionada) Neutro.t500 else Neutro.t400
        )
    }
}
