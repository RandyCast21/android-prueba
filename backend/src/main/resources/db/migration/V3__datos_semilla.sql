-- =====================================================================
-- V3: Datos de ejemplo (semilla) para tener catalogo desde el arranque
-- =====================================================================

INSERT INTO generos (nombre) VALUES ('Ciencia Ficcion');
INSERT INTO generos (nombre) VALUES ('Drama');
INSERT INTO generos (nombre) VALUES ('Accion');
INSERT INTO generos (nombre) VALUES ('Animacion');
INSERT INTO generos (nombre) VALUES ('Suspenso');

INSERT INTO peliculas (titulo, director, anio, genero_id, sinopsis, rating, poster_url, duracion_min)
VALUES ('Interestelar', 'Christopher Nolan', 2014,
        (SELECT id FROM generos WHERE nombre = 'Ciencia Ficcion'),
        'Un grupo de exploradores usa un agujero de gusano para asegurar la supervivencia de la humanidad.',
        8.7, 'https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg', 169);

INSERT INTO peliculas (titulo, director, anio, genero_id, sinopsis, rating, poster_url, duracion_min)
VALUES ('Blade Runner 2049', 'Denis Villeneuve', 2017,
        (SELECT id FROM generos WHERE nombre = 'Ciencia Ficcion'),
        'Un nuevo blade runner descubre un secreto capaz de sumir a la sociedad en el caos.',
        8.0, 'https://image.tmdb.org/t/p/w500/gajva2L0rPYkEWjzgFlBXCAVBE5.jpg', 164);

INSERT INTO peliculas (titulo, director, anio, genero_id, sinopsis, rating, poster_url, duracion_min)
VALUES ('El Padrino', 'Francis Ford Coppola', 1972,
        (SELECT id FROM generos WHERE nombre = 'Drama'),
        'El patriarca de una dinastia del crimen organizado transfiere el control a su hijo reticente.',
        9.2, 'https://image.tmdb.org/t/p/w500/3bhkrj58Vtu7enYsRolD1fZdja1.jpg', 175);

INSERT INTO peliculas (titulo, director, anio, genero_id, sinopsis, rating, poster_url, duracion_min)
VALUES ('Parasitos', 'Bong Joon-ho', 2019,
        (SELECT id FROM generos WHERE nombre = 'Drama'),
        'La codicia y la discriminacion de clases amenazan la relacion entre dos familias.',
        8.5, 'https://image.tmdb.org/t/p/w500/7IiTTgloJzvGI1TAYymCfbfl3vT.jpg', 132);

INSERT INTO peliculas (titulo, director, anio, genero_id, sinopsis, rating, poster_url, duracion_min)
VALUES ('Mad Max: Furia en la Carretera', 'George Miller', 2015,
        (SELECT id FROM generos WHERE nombre = 'Accion'),
        'En un desierto post-apocaliptico, dos rebeldes escapan de un tirano.',
        8.1, 'https://image.tmdb.org/t/p/w500/hA2ple9q4qnwxp3hKVNhroipsir.jpg', 120);

INSERT INTO peliculas (titulo, director, anio, genero_id, sinopsis, rating, poster_url, duracion_min)
VALUES ('El Viaje de Chihiro', 'Hayao Miyazaki', 2001,
        (SELECT id FROM generos WHERE nombre = 'Animacion'),
        'Una nina entra en un mundo de espiritus y debe trabajar para liberar a sus padres.',
        8.6, 'https://image.tmdb.org/t/p/w500/39wmItIWsg5sZMyRUHLkWBcuVCM.jpg', 125);

INSERT INTO peliculas (titulo, director, anio, genero_id, sinopsis, rating, poster_url, duracion_min)
VALUES ('El Origen', 'Christopher Nolan', 2010,
        (SELECT id FROM generos WHERE nombre = 'Suspenso'),
        'Un ladron que roba secretos del subconsciente recibe la tarea inversa: implantar una idea.',
        8.4, 'https://image.tmdb.org/t/p/w500/9gk7adHYeDvHkCSEqAvQNLV5Uge.jpg', 148);

COMMIT;
