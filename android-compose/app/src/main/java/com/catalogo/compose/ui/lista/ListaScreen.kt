package com.catalogo.compose.ui.lista

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import coil.compose.AsyncImage
import com.catalogo.compose.data.model.Pelicula
import com.catalogo.compose.ui.common.CargandoIndicador
import com.catalogo.compose.ui.common.InsigniaRating
import com.catalogo.compose.ui.common.VistaError
import com.catalogo.compose.ui.common.VistaVacia
import com.catalogo.compose.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(
    viewModel: ListaViewModel,
    onAbrirPelicula: (Long) -> Unit,
    onCrear: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val busqueda by viewModel.busqueda.collectAsStateWithLifecycle()

    // Recarga al volver a la pantalla (p. ej. tras crear/editar/eliminar).
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.cargar() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("🎬 Catálogo de Películas") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = onCrear) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar película")
            }
        }
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = {
                    viewModel.onBusquedaCambia(it)
                    viewModel.cargar()
                },
                label = { Text("Buscar por título") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            )

            when (val e = estado) {
                is UiState.Loading -> CargandoIndicador()
                is UiState.Error -> VistaError(e.mensaje, onReintentar = viewModel::cargar)
                is UiState.Success -> {
                    if (e.data.isEmpty()) {
                        VistaVacia("No hay películas que coincidan.")
                    } else {
                        LazyColumn(
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(e.data, key = { it.id }) { pelicula ->
                                PeliculaCard(pelicula, onClick = { onAbrirPelicula(pelicula.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PeliculaCard(pelicula: Pelicula, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = pelicula.posterUrl,
                contentDescription = pelicula.titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(width = 56.dp, height = 80.dp)
            )
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    pelicula.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    listOfNotNull(pelicula.director, pelicula.anio?.toString())
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                pelicula.genero?.let {
                    Text(it, style = MaterialTheme.typography.labelMedium)
                }
            }
            Spacer(Modifier.size(8.dp))
            InsigniaRating(pelicula.rating)
        }
    }
}
