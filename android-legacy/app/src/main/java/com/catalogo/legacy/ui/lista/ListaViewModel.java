package com.catalogo.legacy.ui.lista;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.catalogo.legacy.data.ApiCallback;
import com.catalogo.legacy.data.PeliculaRepository;
import com.catalogo.legacy.data.model.Pelicula;

import java.util.List;

public class ListaViewModel extends ViewModel {

    private final PeliculaRepository repositorio = new PeliculaRepository();

    private final MutableLiveData<List<Pelicula>> peliculas = new MutableLiveData<>();
    private final MutableLiveData<Boolean> cargando = new MutableLiveData<>(false);
    private final MutableLiveData<String> error = new MutableLiveData<>();

    public LiveData<List<Pelicula>> getPeliculas() {
        return peliculas;
    }

    public LiveData<Boolean> getCargando() {
        return cargando;
    }

    public LiveData<String> getError() {
        return error;
    }

    public void cargar(String buscar) {
        cargando.setValue(true);
        String filtro = (buscar == null || buscar.trim().isEmpty()) ? null : buscar.trim();
        repositorio.listar(filtro, new ApiCallback<List<Pelicula>>() {
            @Override
            public void onSuccess(List<Pelicula> data) {
                cargando.setValue(false);
                peliculas.setValue(data);
            }

            @Override
            public void onError(String mensaje) {
                cargando.setValue(false);
                error.setValue(mensaje);
            }
        });
    }
}
