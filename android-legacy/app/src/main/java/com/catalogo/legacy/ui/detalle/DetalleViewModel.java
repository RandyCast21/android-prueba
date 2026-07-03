package com.catalogo.legacy.ui.detalle;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.catalogo.legacy.data.ApiCallback;
import com.catalogo.legacy.data.PeliculaRepository;
import com.catalogo.legacy.data.model.Pelicula;

public class DetalleViewModel extends ViewModel {

    private final PeliculaRepository repositorio = new PeliculaRepository();

    private final MutableLiveData<Pelicula> pelicula = new MutableLiveData<>();
    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();
    private final MutableLiveData<Boolean> eliminada = new MutableLiveData<>(false);

    public LiveData<Pelicula> getPelicula() {
        return pelicula;
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<String> getError() {
        return error;
    }

    public LiveData<Boolean> getEliminada() {
        return eliminada;
    }

    public void cargar(long id) {
        cargando.setValue(true);
        repositorio.obtener(id, new ApiCallback<Pelicula>() {
            @Override
            public void onSuccess(Pelicula data) {
                cargando.setValue(false);
                pelicula.setValue(data);
            }

            @Override
            public void onError(String mensaje) {
                cargando.setValue(false);
                error.setValue(mensaje);
            }
        });
    }

    public void eliminar(long id) {
        repositorio.eliminar(id, new ApiCallback<Void>() {
            @Override
            public void onSuccess(Void data) {
                eliminada.setValue(true);
            }

            @Override
            public void onError(String mensaje) {
                error.setValue(mensaje);
            }
        });
    }
}
