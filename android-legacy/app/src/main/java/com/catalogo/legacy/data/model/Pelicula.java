package com.catalogo.legacy.data.model;

/** Modelo de película. Los nombres de campo coinciden con el JSON del backend. */
public class Pelicula {
    public long id;
    public String titulo;
    public String director;
    public Integer anio;
    public long generoId;
    public String genero;
    public String sinopsis;
    public Double rating;
    public String posterUrl;
    public Integer duracionMin;
}
