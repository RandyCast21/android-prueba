package com.catalogo.legacy.data;

import androidx.annotation.NonNull;

import com.catalogo.legacy.data.model.Genero;
import com.catalogo.legacy.data.model.Pelicula;
import com.catalogo.legacy.data.remote.CatalogoApi;
import com.catalogo.legacy.data.remote.PeliculaRequest;
import com.catalogo.legacy.data.remote.RetrofitClient;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Única fuente de datos para la UI. Encapsula Retrofit y traduce las llamadas
 * asíncronas (Call.enqueue) a un {@link ApiCallback} uniforme.
 */
public class PeliculaRepository {

    private final CatalogoApi api;

    public PeliculaRepository() {
        this.api = RetrofitClient.getApi();
    }

    public void listar(String buscar, ApiCallback<List<Pelicula>> cb) {
        api.listarPeliculas(null, buscar).enqueue(adaptar(cb));
    }

    public void obtener(long id, ApiCallback<Pelicula> cb) {
        api.obtenerPelicula(id).enqueue(adaptar(cb));
    }

    public void crear(PeliculaRequest body, ApiCallback<Pelicula> cb) {
        api.crearPelicula(body).enqueue(adaptar(cb));
    }

    public void actualizar(long id, PeliculaRequest body, ApiCallback<Pelicula> cb) {
        api.actualizarPelicula(id, body).enqueue(adaptar(cb));
    }

    public void eliminar(long id, ApiCallback<Void> cb) {
        api.eliminarPelicula(id).enqueue(adaptar(cb));
    }

    public void listarGeneros(ApiCallback<List<Genero>> cb) {
        api.listarGeneros().enqueue(adaptar(cb));
    }

    /** Convierte un Callback de Retrofit en nuestro ApiCallback, manejando errores HTTP. */
    private <T> Callback<T> adaptar(ApiCallback<T> cb) {
        return new Callback<T>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                if (response.isSuccessful()) {
                    cb.onSuccess(response.body());
                } else {
                    cb.onError("Error del servidor (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable t) {
                cb.onError(t.getMessage() != null ? t.getMessage() : "Error de conexión");
            }
        };
    }
}
