package com.catalogo.compose.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.catalogo.compose.di.AppContainer
import com.catalogo.compose.ui.detalle.DetalleScreen
import com.catalogo.compose.ui.detalle.DetalleViewModel
import com.catalogo.compose.ui.formulario.FormularioScreen
import com.catalogo.compose.ui.formulario.FormularioViewModel
import com.catalogo.compose.ui.lista.ListaScreen
import com.catalogo.compose.ui.lista.ListaViewModel

/** Rutas de navegación de la app. */
object Rutas {
    const val LISTA = "lista"
    const val DETALLE = "detalle/{id}"
    const val FORMULARIO = "formulario?id={id}"

    fun detalle(id: Long) = "detalle/$id"
    fun crear() = "formulario"
    fun editar(id: Long) = "formulario?id=$id"
}

@Composable
fun CatalogoNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val repositorio = container.peliculaRepository

    NavHost(navController = navController, startDestination = Rutas.LISTA) {

        composable(Rutas.LISTA) {
            val vm: ListaViewModel = viewModel(
                factory = viewModelFactory { initializer { ListaViewModel(repositorio) } }
            )
            ListaScreen(
                viewModel = vm,
                onAbrirPelicula = { id -> navController.navigate(Rutas.detalle(id)) },
                onCrear = { navController.navigate(Rutas.crear()) }
            )
        }

        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: return@composable
            val vm: DetalleViewModel = viewModel(
                factory = viewModelFactory { initializer { DetalleViewModel(repositorio, id) } }
            )
            DetalleScreen(
                viewModel = vm,
                onEditar = { navController.navigate(Rutas.editar(id)) },
                onVolver = { navController.popBackStack() }
            )
        }

        composable(
            route = Rutas.FORMULARIO,
            arguments = listOf(navArgument("id") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { entry ->
            val id = entry.arguments?.getString("id")?.toLongOrNull()
            val vm: FormularioViewModel = viewModel(
                factory = viewModelFactory { initializer { FormularioViewModel(repositorio, id) } }
            )
            FormularioScreen(
                viewModel = vm,
                onGuardado = { navController.popBackStack() },
                onVolver = { navController.popBackStack() }
            )
        }
    }
}
