package com.example.proyectofinal.ui.screens

import androidx.compose.ui.semantics.Role
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.draw.shadow
import com.example.proyectofinal.ui.components.CabeceraPantalla
import com.example.proyectofinal.ui.components.CategoriaCircular
import com.example.proyectofinal.ui.components.TarjetaPopular
import com.example.proyectofinal.ui.theme.Ambar
import com.example.proyectofinal.ui.theme.solapar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.proyectofinal.data.AppContainer
import com.example.proyectofinal.domain.model.Categoria
import com.example.proyectofinal.domain.model.Negocio
import com.example.proyectofinal.domain.model.NegocioResumen
import com.example.proyectofinal.domain.model.Usuario
import com.example.proyectofinal.domain.usecase.Orden
import com.example.proyectofinal.ui.components.BarraBusqueda
import com.example.proyectofinal.ui.components.BarraInferior
import com.example.proyectofinal.ui.components.BotonPrincipal
import com.example.proyectofinal.ui.components.ChipCategoria
import com.example.proyectofinal.ui.components.EstadoVacio
import com.example.proyectofinal.ui.components.Icono
import com.example.proyectofinal.ui.components.PestanaCliente
import com.example.proyectofinal.ui.components.TarjetaNegocio
import com.example.proyectofinal.ui.components.icono
import com.example.proyectofinal.ui.components.rememberContacto
import com.example.proyectofinal.ui.navigation.Sesion
import com.example.proyectofinal.ui.theme.Blanco
import com.example.proyectofinal.ui.theme.Crema
import com.example.proyectofinal.ui.theme.Neutro
import com.example.proyectofinal.ui.theme.Oliva
import com.example.proyectofinal.ui.theme.Pizarra
import com.example.proyectofinal.ui.theme.degradadoCalido
import kotlinx.coroutines.launch
import proyectofinal.shared.generated.resources.*

/**
 * Pantalla principal del cliente: barra inferior con Explorar, Mapa, Favoritos y Ajustes.
 * [pestana] vive fuera para conservarse al volver del detalle.
 */
@Composable
fun PrincipalScreen(
    container: AppContainer,
    sesion: Sesion,
    explorar: ExplorarEstado,
    pestana: PestanaCliente,
    onPestana: (PestanaCliente) -> Unit,
    onAbrirNegocio: (String) -> Unit,
    onIniciarSesion: () -> Unit,
    onOfrecerServicio: () -> Unit,
    onCerrarSesion: () -> Unit,
    onElegirColonia: () -> Unit,
    rutaA: String?,
    onRutaConsumida: () -> Unit,
    ajustes: @Composable () -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val contacto = rememberContacto()
    val avisar: (String?) -> Unit = { msg -> if (msg != null) scope.launch { snackbar.showSnackbar(msg) } }
    var mostrarFiltros by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Crema,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { BarraInferior(pestana, onPestana) },
    ) { relleno ->
        Box(Modifier.fillMaxSize().padding(relleno)) {
            when (pestana) {
                PestanaCliente.EXPLORAR -> ExplorarContenido(
                    estado = explorar,
                    usuario = sesion.usuario,
                    favoritos = sesion.favoritos,
                    onAbrir = onAbrirNegocio,
                    onFavorito = { avisar(sesion.alternarFavorito(it)) },
                    onLlamar = { avisar(contacto.llamar(it)) },
                    onFiltros = { mostrarFiltros = true },
                    onAvatar = { if (sesion.usuario == null) onIniciarSesion() },
                    onOfrecerServicio = onOfrecerServicio
                )
                PestanaCliente.MAPA -> ConCabecera("Oficios por colonia") { MapaColoniasContenido(
                    negocios = remember { container.obtenerNegocios() },
                    coloniaPreferida = explorar.coloniaPreferida,
                    onAbrir = onAbrirNegocio,
                    onComoLlegar = { avisar(contacto.comoLlegar(it)) },
                    onElegirColonia = onElegirColonia,
                    rutaA = rutaA,
                    onRutaConsumida = onRutaConsumida
                ) }
                PestanaCliente.FAVORITOS -> ConCabecera("Mis favoritos") { FavoritosContenido(
                    container, sesion,
                    onAbrir = onAbrirNegocio,
                    onIniciarSesion = onIniciarSesion,
                    onExplorar = { onPestana(PestanaCliente.EXPLORAR) },
                    onFavorito = { avisar(sesion.alternarFavorito(it)) },
                    onLlamar = { avisar(contacto.llamar(it)) },
                    abierto = explorar::abierto
                ) }
                PestanaCliente.AJUSTES -> ajustes()
            }
        }
    }

    if (mostrarFiltros) {
        FiltrosSheet(
            iniciales = explorar.filtros,
            contar = explorar::contar,
            onAplicar = { explorar.filtros = it; mostrarFiltros = false },
            onCerrar = { mostrarFiltros = false }
        )
    }
}

@Composable
private fun ConCabecera(titulo: String, contenido: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        CabeceraPantalla(titulo)
        Box(Modifier.weight(1f)) { contenido() }
    }
}

@Composable
private fun ExplorarContenido(
    estado: ExplorarEstado,
    usuario: Usuario?,
    favoritos: Set<String>,
    onAbrir: (String) -> Unit,
    onFavorito: (String) -> Unit,
    onLlamar: (Negocio) -> Unit,
    onFiltros: () -> Unit,
    onAvatar: () -> Unit,
    onOfrecerServicio: () -> Unit
) {
    val resultados = estado.resultados
    val lado = Modifier.padding(horizontal = 20.dp)
    val sinFiltros = estado.texto.isBlank() && estado.filtrosActivos == 0 && estado.categoriaRapida == null
    val colores = listOf(Pizarra.t500, Ambar.t500, Oliva.t500, Neutro.t500)
    LazyColumn(
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .degradadoCalido().statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 56.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.minimumInteractiveComponentSize().size(44.dp).clip(CircleShape).background(Blanco.copy(alpha = 0.22f)).clickable(role = Role.Button, onClick = onAvatar),
                        contentAlignment = Alignment.Center
                    ) {
                        if (usuario != null) Text(usuario.nombre.take(1).uppercase(), style = MaterialTheme.typography.titleMedium, color = Blanco)
                        else Icono(Res.drawable.ic_usuario, "Iniciar sesión", Blanco, Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Bienvenido de vuelta", style = MaterialTheme.typography.bodySmall, color = Pizarra.t100)
                        Text(usuario?.nombre ?: "Invitado", style = MaterialTheme.typography.titleLarge, color = Blanco)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icono(Res.drawable.ic_ubicacion, null, Pizarra.t100, Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Jiquilpan de Juárez, Mich.", style = MaterialTheme.typography.labelMedium, color = Pizarra.t100)
                }
                Spacer(Modifier.height(16.dp))
                BarraBusqueda(estado.texto, { estado.texto = it }, estado.filtrosActivos, onFiltros)
            }
        }
        item {
            // Tarjeta que monta sobre la cabecera: invitación a publicar (invitado) o mensaje de confianza
            Row(
                lado.solapar(36.dp).fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp))
                    .background(Blanco).padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (usuario == null) "¿Tienes un oficio?" else "Trato directo",
                        style = MaterialTheme.typography.titleLarge, color = Neutro.t500
                    )
                    Text(
                        if (usuario == null) "Publica tus servicios gratis y consigue clientes en tu colonia."
                        else "Sin comisiones: hablas directo con cada negocio de Jiquilpan.",
                        style = MaterialTheme.typography.bodySmall, color = Neutro.t400
                    )
                    if (usuario == null) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            "Ofrecer servicio", style = MaterialTheme.typography.labelMedium, color = Blanco,
                            modifier = Modifier.clip(CircleShape).background(Pizarra.t500).clickable(role = Role.Button, onClick = onOfrecerServicio)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Box(Modifier.size(64.dp).clip(CircleShape).degradadoCalido(), contentAlignment = Alignment.Center) {
                    Icono(if (usuario == null) Res.drawable.ic_herramienta else Res.drawable.ic_verificado, null, Blanco, Modifier.size(30.dp))
                }
            }
        }
        item {
            Text("Categorías", style = MaterialTheme.typography.headlineSmall, color = Neutro.t500, modifier = lado)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp), contentPadding = PaddingValues(horizontal = 16.dp)) {
                item { CategoriaCircular("Todos", Res.drawable.ic_explorar, colores[0], estado.filtros.categorias.isEmpty()) { estado.elegirCategoria(null) } }
                itemsIndexed(Categoria.entries) { i, cat ->
                    CategoriaCircular(cat.nombreVisible, cat.icono(), colores[(i + 1) % colores.size], estado.categoriaRapida == cat) {
                        estado.elegirCategoria(if (estado.categoriaRapida == cat) null else cat)
                    }
                }
            }
        }
        if (sinFiltros && resultados.isNotEmpty()) {
            item {
                Text("Populares", style = MaterialTheme.typography.headlineSmall, color = Neutro.t500, modifier = lado)
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 2.dp, bottom = 8.dp)
                ) {
                    items(resultados.sortedByDescending { it.calificacion.promedio }.take(6), key = { it.negocio.id }) { r ->
                        TarjetaPopular(r) { onAbrir(r.negocio.id) }
                    }
                }
            }
        }
        item { Box(lado) { EncabezadoLista(estado, resultados.size) } }
        if (resultados.isEmpty()) {
            item {
                EstadoVacio(
                    Res.drawable.ic_buscar,
                    "Sin resultados",
                    "No encontramos oficios con esa búsqueda. Prueba con otra palabra o quita algunos filtros.",
                    accion = "Limpiar búsqueda y filtros",
                    onAccion = estado::limpiar
                )
            }
        } else {
            items(resultados, key = { it.negocio.id }) { r ->
                Box(lado) {
                    TarjetaNegocio(
                        resumen = r,
                        abierto = estado.abierto(r),
                        esFavorito = r.negocio.id in favoritos,
                        onAbrir = { onAbrir(r.negocio.id) },
                        onFavorito = { onFavorito(r.negocio.id) },
                        onLlamar = { onLlamar(r.negocio) }
                    )
                }
            }
        }
    }
}

@Composable
private fun EncabezadoLista(estado: ExplorarEstado, total: Int) {
    var menu by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(estado.tituloLista, style = MaterialTheme.typography.headlineSmall, color = Neutro.t500)
            Text(
                "$total ${if (total == 1) "profesional" else "profesionales"}",
                style = MaterialTheme.typography.bodySmall, color = Neutro.t400
            )
        }
        Box {
            Row(
                Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(10.dp)).background(Blanco).clickable(role = Role.Button) { menu = true }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(estado.orden.nombreVisible, style = MaterialTheme.typography.labelMedium, color = Neutro.t500)
                Spacer(Modifier.width(4.dp))
                Icono(Res.drawable.ic_filtros, "Cambiar orden", Neutro.t400, Modifier.size(14.dp))
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = Blanco) {
                Orden.entries.forEach { o ->
                    DropdownMenuItem(
                        text = { Text(o.nombreVisible, style = MaterialTheme.typography.bodyMedium) },
                        onClick = { estado.orden = o; menu = false },
                        trailingIcon = if (o == estado.orden) {
                            { Icono(Res.drawable.ic_check, null, Pizarra.t500, Modifier.size(16.dp)) }
                        } else null
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoritosContenido(
    container: AppContainer,
    sesion: Sesion,
    onAbrir: (String) -> Unit,
    onIniciarSesion: () -> Unit,
    onExplorar: () -> Unit,
    onFavorito: (String) -> Unit,
    onLlamar: (Negocio) -> Unit,
    abierto: (NegocioResumen) -> Boolean
) {
    val usuario = sesion.usuario
    if (usuario == null) {
        EstadoVacio(
            Res.drawable.ic_corazon, "Guarda tus oficios de confianza",
            "Inicia sesión para guardar negocios y encontrarlos rápido la próxima vez.",
            accion = "Iniciar sesión", onAccion = onIniciarSesion
        )
        return
    }
    val lista = remember(sesion.favoritos) {
        container.obtenerNegocios().filter { it.negocio.id in sesion.favoritos }
    }
    if (lista.isEmpty()) {
        EstadoVacio(
            Res.drawable.ic_corazon, "Aún no tienes favoritos",
            "Toca el corazón de cualquier negocio para guardarlo aquí.",
            accion = "Explorar oficios", onAccion = onExplorar
        )
        return
    }
    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("${lista.size} guardados", style = MaterialTheme.typography.bodySmall, color = Neutro.t400)
        }
        items(lista, key = { it.negocio.id }) { r ->
            TarjetaNegocio(
                resumen = r, abierto = abierto(r), esFavorito = true,
                onAbrir = { onAbrir(r.negocio.id) },
                onFavorito = { onFavorito(r.negocio.id) },
                onLlamar = { onLlamar(r.negocio) }
            )
        }
    }
}
