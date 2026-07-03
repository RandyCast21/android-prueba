package com.catalogo.compose.di

import com.catalogo.compose.BuildConfig
import com.catalogo.compose.data.PeliculaRepository
import com.catalogo.compose.data.remote.CatalogoApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Inyección de dependencias manual y sencilla (Service Locator).
 * En una app de mayor escala se usaría Hilt/Dagger; aquí se prioriza
 * la transparencia y un grafo de dependencias explícito.
 */
class AppContainer {

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api: CatalogoApi = retrofit.create(CatalogoApi::class.java)

    val peliculaRepository: PeliculaRepository = PeliculaRepository(api)
}
