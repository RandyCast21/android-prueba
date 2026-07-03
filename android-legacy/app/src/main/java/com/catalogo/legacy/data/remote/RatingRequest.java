package com.catalogo.legacy.data.remote;

/** Cuerpo del PATCH de rating (invoca el procedimiento PL/SQL en el backend). */
public class RatingRequest {
    public double rating;

    public RatingRequest(double rating) {
        this.rating = rating;
    }
}
