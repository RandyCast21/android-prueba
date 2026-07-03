package com.catalogo.legacy.data.remote;

import com.catalogo.legacy.data.model.Genero;
import com.catalogo.legacy.data.model.Pelicula;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/** Contrato Retrofit contra la API REST del backend (estilo clásico con Call<T>). */
public interface CatalogoApi {

    @GET("api/peliculas")
    Call<List<Pelicula>> listarPeliculas(@Query("generoId") Long generoId,
                                         @Query("buscar") String buscar);

    @GET("api/peliculas/{id}")
    Call<Pelicula> obtenerPelicula(@Path("id") long id);

    @POST("api/peliculas")
    Call<Pelicula> crearPelicula(@Body PeliculaRequest body);

    @PUT("api/peliculas/{id}")
    Call<Pelicula> actualizarPelicula(@Path("id") long id, @Body PeliculaRequest body);

    @PATCH("api/peliculas/{id}/rating")
    Call<Void> actualizarRating(@Path("id") long id, @Body RatingRequest body);

    @DELETE("api/peliculas/{id}")
    Call<Void> eliminarPelicula(@Path("id") long id);

    @GET("api/generos")
    Call<List<Genero>> listarGeneros();
}
