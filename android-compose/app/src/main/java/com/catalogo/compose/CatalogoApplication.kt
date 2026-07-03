package com.catalogo.compose

import android.app.Application
import com.catalogo.compose.di.AppContainer

/**
 * Punto de entrada de la app. Crea el contenedor de dependencias,
 * accesible desde las pantallas para construir sus ViewModels.
 */
class CatalogoApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer()
    }
}
