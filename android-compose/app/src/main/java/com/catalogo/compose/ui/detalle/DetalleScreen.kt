package com.catalogo.compose.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.catalogo.compose.data.model.Pelicula
import com.catalogo.compose.ui.common.CargandoIndicador
import com.catalogo.compose.ui.common.InsigniaRating
import com.catalogo.compose.ui.common.UiState
import com.catalogo.compose.ui.common.VistaError

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleScreen(
    viewModel: DetalleViewModel,
    onEditar: () -> Unit,
    onVolver: () -> Unit
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val eliminada by viewModel.eliminada.collectAsStateWithLifecycle()
    var mostrarDialogo by remember { mutableStateOf(false) }

    if (eliminada) {
        androidx.compose.runtime.LaunchedEffect(Unit) { onVolver() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = onEditar) {
                        Icon(Icons.Filled.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = { mostrarDialogo = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
                    }
                }
            )
        }
    ) { padding ->
        when (val e = estado) {
            is UiState.Loading -> CargandoIndicador(Modifier.padding(padding))
            is UiState.Error -> VistaError(e.mensaje, onReintentar = viewModel::cargar, Modifier.padding(padding))
            is UiState.Success -> DetalleContenido(e.data, Modifier.padding(padding))
        }
    }

    if (mostrarDialogo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogo = false },
            title = { Text("Eliminar película") },
            text = { Text("¿Seguro que deseas eliminar esta película?") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarDialogo = false
                    viewModel.eliminar()
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun DetalleContenido(pelicula: Pelicula, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = pelicula.posterUrl,
            contentDescription = pelicula.titulo,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(280.dp)
        )
        Text(pelicula.titulo, style = MaterialTheme.typography.headlineSmall)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pelicula.genero?.let { AssistChip(onClick = {}, label = { Text(it) }) }
            InsigniaRating(pelicula.rating)
        }

        val meta = listOfNotNull(
            pelicula.director?.let { "Dirigida por $it" },
            pelicula.anio?.let { "Año $it" },
            pelicula.duracionMin?.let { "$it min" }
        ).joinToString("  ·  ")
        if (meta.isNotBlank()) {
            Text(meta, style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(4.dp))
        pelicula.sinopsis?.let {
            Text("Sinopsis", style = MaterialTheme.typography.titleMedium)
            Text(it, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
