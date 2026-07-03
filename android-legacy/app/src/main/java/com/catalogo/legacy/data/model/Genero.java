package com.catalogo.legacy.data.model;

import androidx.annotation.NonNull;

public class Genero {
    public long id;
    public String nombre;

    public Genero() {
    }

    public Genero(long id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    /** Texto mostrado en el dropdown de géneros. */
    @NonNull
    @Override
    public String toString() {
        return nombre != null ? nombre : "";
    }
}
