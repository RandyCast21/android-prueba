package com.catalogo.legacy.ui.formulario;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.catalogo.legacy.data.ApiCallback;
import com.catalogo.legacy.data.PeliculaRepository;
import com.catalogo.legacy.data.model.Genero;
import com.catalogo.legacy.data.model.Pelicula;
import com.catalogo.legacy.data.remote.PeliculaRequest;

import java.util.List;

public class FormularioViewModel extends ViewModel {

    private final PeliculaRepository repositorio = new PeliculaRepository();

    private final MutableLiveData<List<Genero>> generos = new MutableLiveData<>();
    private final MutableLiveData<Pelicula> peliculaExistente = new MutableLiveData<>();
    private final MutableLiveData<Boolean> guardando = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> guardado = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    private boolean inicializado = false;

    public LiveData<List<Genero>> getGeneros() {
        return generos;
    }

    public LiveData<Pelicula> getPeliculaExistente() {
        return peliculaExistente;
    }

    public LiveData<Boolean> getGuardando() {
        return guardando;
    }

    public LiveData<Boolean> getGuardado() {
        return guardado;
    }

    public LiveData<String> getError() {
        return error;
    }

    /** Carga los géneros y, si es edición (id > 0), la película a modificar. */
    public void cargarInicial(long id) {
        if (inicializado) {
            return;
        }
        inicializado = true;

        repositorio.listarGeneros(new ApiCallback<List<Genero>>() {
            @Override
            public void onSuccess(List<Genero> data) {
                generos.setValue(data);
            }

            @Override
            public void onError(String mensaje) {
                error.setValue(mensaje);
            }
        });

        if (id > 0) {
            repositorio.obtener(id, new ApiCallback<Pelicula>() {
                @Override
                public void onSuccess(Pelicula data) {
                    peliculaExistente.setValue(data);
                }

                @Override
                public void onError(String mensaje) {
                    error.setValue(mensaje);
                }
            });
        }
    }

    public void guardar(long id, PeliculaRequest body) {
        guardando.setValue(true);
        ApiCallback<Pelicula> cb = new ApiCallback<Pelicula>() {
            @Override
            public void onSuccess(Pelicula data) {
                guardando.setValue(false);
                guardado.setValue(true);
            }

            @Override
            public void onError(String mensaje) {
                guardando.setValue(false);
                error.setValue(mensaje);
            }
        };

        if (id > 0) {
            repositorio.actualizar(id, body, cb);
        } else {
            repositorio.crear(body, cb);
        }
    }
}
