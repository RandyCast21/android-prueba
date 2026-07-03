package com.catalogo.legacy.data;

/** Callback sencillo para trasladar el resultado de la red a los ViewModels. */
public interface ApiCallback<T> {
    void onSuccess(T data);

    void onError(String mensaje);
}
