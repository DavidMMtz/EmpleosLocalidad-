package com.example.proyectofinal.ui.components

import androidx.compose.ui.semantics.Role
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.draw.shadow
import com.example.proyectofinal.ui.theme.Error
import com.example.proyectofinal.ui.theme.degradadoCalido
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.proyectofinal.ui.theme.Blanco
import com.example.proyectofinal.ui.theme.Borde
import com.example.proyectofinal.ui.theme.Neutro
import com.example.proyectofinal.ui.theme.Oliva
import com.example.proyectofinal.ui.theme.Pizarra
import org.jetbrains.compose.resources.DrawableResource
import proyectofinal.shared.generated.resources.*

/** Barra superior de formularios y pantallas internas: volver + título + acción opcional. */
@Composable
fun EncabezadoPantalla(titulo: String, onVolver: () -> Unit, accion: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onVolver) { Icono(Res.drawable.ic_atras, "Volver", Neutro.t500, Modifier.size(22.dp)) }
        Text(titulo, style = MaterialTheme.typography.titleLarge, color = Neutro.t500, modifier = Modifier.weight(1f))
        accion?.invoke()
    }
}

/** Pasos del registro de negocio: barra de progreso + "Paso 2 de 4 · Ubicación". */
@Composable
fun IndicadorPasos(actual: Int, total: Int, nombre: String) {
    Column(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(total) { i ->
                Box(
                    Modifier.weight(1f).height(6.dp).clip(CircleShape)
                        .background(if (i < actual) Pizarra.t500 else Pizarra.t100)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Paso $actual de $total · $nombre", style = MaterialTheme.typography.labelMedium, color = Pizarra.t600)
    }
}

/** Título de un grupo de campos, con ayuda opcional a la derecha. */
@Composable
fun TituloCampo(titulo: String, ayuda: String? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Text(titulo, style = MaterialTheme.typography.titleSmall, color = Neutro.t500, modifier = Modifier.weight(1f))
        if (ayuda != null) Text(ayuda, style = MaterialTheme.typography.bodySmall, color = Neutro.t300)
    }
    Spacer(Modifier.height(6.dp))
}

/** Área de texto de varias líneas con contador de caracteres y error. */
@Composable
fun CampoArea(
    etiqueta: String,
    valor: String,
    onCambio: (String) -> Unit,
    placeholder: String,
    maximo: Int,
    error: String? = null,
    ayuda: String? = null
) {
    Column(Modifier.fillMaxWidth()) {
        TituloCampo(etiqueta, "${valor.length}/$maximo")
        OutlinedTextField(
            value = valor,
            onValueChange = { if (it.length <= maximo) onCambio(it) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp),
            placeholder = { Placeholder(placeholder) },
            isError = error != null,
            shape = RoundedCornerShape(20.dp),
            textStyle = MaterialTheme.typography.bodyLarge,
            colors = coloresCampo()
        )
        val nota = error ?: ayuda
        if (nota != null) {
            Spacer(Modifier.height(4.dp))
            Text(nota, style = MaterialTheme.typography.bodySmall, color = if (error != null) Error else Neutro.t300)
        }
    }
}

/** Campo numérico de precio con prefijo "$" y sufijo "MXN". */
@Composable
fun CampoPrecio(etiqueta: String, valor: String, onCambio: (String) -> Unit, error: String?, placeholder: String = "0") {
    Column(Modifier.fillMaxWidth()) {
        TituloCampo(etiqueta)
        OutlinedTextField(
            value = valor,
            onValueChange = { nuevo -> if (nuevo.all { it.isDigit() || it == '.' } && nuevo.count { it == '.' } <= 1) onCambio(nuevo) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = error != null,
            placeholder = { Placeholder(placeholder) },
            prefix = { Text("$ ", color = Neutro.t400) },
            suffix = { Text("MXN", color = Neutro.t400) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = CircleShape,
            textStyle = MaterialTheme.typography.bodyLarge,
            colors = coloresCampo()
        )
        if (error != null) {
            Spacer(Modifier.height(4.dp))
            Text(error, style = MaterialTheme.typography.bodySmall, color = Error)
        }
    }
}

/** Pastilla seleccionable (categorías, colonias, horarios rápidos). */
@Composable
fun OpcionPastilla(texto: String, elegida: Boolean, icono: DrawableResource? = null, onClick: () -> Unit) {
    Row(
        Modifier.minimumInteractiveComponentSize().clip(CircleShape)
            .background(if (elegida) Pizarra.t500 else Blanco)
            .border(1.dp, if (elegida) Pizarra.t500 else Borde, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val ic = if (elegida) Res.drawable.ic_check else icono
        if (ic != null) {
            Icono(ic, null, if (elegida) Blanco else Neutro.t400, Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(texto, style = MaterialTheme.typography.labelMedium, color = if (elegida) Blanco else Neutro.t500)
    }
}

/** Fila con texto y switch ("Precio desde", "Sueldo a tratar", "Activo"). */
@Composable
fun FilaSwitch(titulo: String, descripcion: String?, activo: Boolean, onCambio: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().minimumInteractiveComponentSize().clip(RoundedCornerShape(14.dp)).background(Blanco)
            .border(1.dp, Borde, RoundedCornerShape(14.dp)).clickable(role = Role.Switch) { onCambio(!activo) }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.titleSmall, color = Neutro.t500)
            if (descripcion != null) Text(descripcion, style = MaterialTheme.typography.bodySmall, color = Neutro.t400)
        }
        Spacer(Modifier.width(10.dp))
        Switch(checked = activo, onCheckedChange = onCambio, colors = coloresSwitch())
    }
}

@Composable
fun coloresSwitch() = SwitchDefaults.colors(
    checkedThumbColor = Blanco,
    checkedTrackColor = Oliva.t500,
    uncheckedThumbColor = Neutro.t200,
    uncheckedTrackColor = Neutro.t50,
    uncheckedBorderColor = Neutro.t100
)

/** Aviso de color suave con icono (consejos, confianza, comisiones). */
@Composable
fun Aviso(icono: DrawableResource, titulo: String, texto: String, verde: Boolean = true) {
    val fondo = if (verde) Oliva.t50 else Pizarra.t50
    val tinta = if (verde) Oliva.t700 else Pizarra.t700
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(fondo).padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icono(icono, null, tinta, Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(titulo, style = MaterialTheme.typography.titleSmall, color = tinta)
            Text(texto, style = MaterialTheme.typography.bodySmall, color = tinta)
        }
    }
}

/** Pestañas de la barra inferior del dueño de negocio (boceto 04). */
enum class PestanaNegocio(val titulo: String, val icono: DrawableResource) {
    PANEL("Panel", Res.drawable.ic_panel),
    SERVICIOS("Servicios", Res.drawable.ic_lista),
    VACANTES("Vacantes", Res.drawable.ic_maletin),
    AJUSTES("Ajustes", Res.drawable.ic_ajustes)
}

@Composable
fun BarraInferiorNegocio(actual: PestanaNegocio, onSeleccion: (PestanaNegocio) -> Unit) =
    BarraFlotante(PestanaNegocio.entries, actual, { it.icono }, { it.titulo }, onSeleccion)

/** Cabecera de formularios de oferta: degradado, botón volver blanco y título con una línea de contexto. */
@Composable
fun CabeceraFormulario(titulo: String, subtitulo: String, onVolver: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .degradadoCalido().statusBarsPadding().padding(start = 12.dp, end = 20.dp, top = 8.dp, bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onVolver, modifier = Modifier.size(48.dp).clip(CircleShape).background(Blanco)) {
            Icono(Res.drawable.ic_atras, "Volver", Neutro.t500, Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(titulo, style = MaterialTheme.typography.headlineSmall, color = Blanco)
            Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = Pizarra.t100)
        }
    }
}

/** Tarjeta que agrupa los campos de un tema del formulario, con su título e icono. */
@Composable
fun SeccionFormulario(titulo: String, icono: DrawableResource, contenido: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().shadow(4.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Blanco).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(32.dp).clip(CircleShape).background(Pizarra.t50), contentAlignment = Alignment.Center) {
                Icono(icono, null, Pizarra.t600, Modifier.size(17.dp))
            }
            Spacer(Modifier.width(10.dp))
            Text(titulo, style = MaterialTheme.typography.titleLarge, color = Neutro.t500)
        }
        Spacer(Modifier.height(14.dp))
        contenido()
    }
}

/** Barra inferior fija con la acción principal del formulario. */
@Composable
fun BarraAccion(contenido: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().shadow(12.dp).background(Blanco).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp)) {
        contenido()
    }
}
