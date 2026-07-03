package com.catalogo.legacy.data.remote;

/** Cuerpo para crear/actualizar una película (coincide con PeliculaRequest del backend). */
public class PeliculaRequest {
    public String titulo;
    public String director;
    public Integer anio;
    public long generoId;
    public String sinopsis;
    public Double rating;
    public String posterUrl;
    public Integer duracionMin;
}
