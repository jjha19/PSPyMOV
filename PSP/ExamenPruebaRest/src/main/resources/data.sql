-- ORDEN IMPORTANTE: primero los padres y luego los hijos,
-- porque cada hijo necesita que exista la fila a la que apunta su FK.
--   series  <-  temporadas.serie_id  <-  episodios.temporada_id

-- SERIES
INSERT INTO series (id, titulo, plataforma) VALUES
    (1, 'Breaking Bad', 'Netflix'),
    (2, 'Dark', 'Netflix'),
    (3, 'The Office', 'Prime Video');

-- TEMPORADAS (serie_id indica a qué serie pertenecen)
INSERT INTO temporadas (id, numero, anio_estreno, serie_id) VALUES
    (1, 1, 2008, 1),
    (2, 2, 2009, 1),
    (3, 1, 2017, 2),
    (4, 1, 2005, 3);

-- EPISODIOS (temporada_id indica a qué temporada pertenecen)
INSERT INTO episodios (id, numero, titulo, duracion_minutos, valoracion, temporada_id) VALUES
    (1, 1, 'Piloto', 58, 9.0, 1),
    (2, 2, 'El gato está en la bolsa', 48, 8.6, 1),
    (3, 1, 'Siete treinta y siete', 47, 8.7, 2),
    (4, 1, 'Secretos', 51, 8.5, 3),
    (5, 2, 'Mentiras', 44, 8.3, 3),
    (6, 1, 'Piloto', 23, 7.5, 4),
    (7, 2, 'Día de la diversidad', 22, 8.2, 4);

-- Como insertamos ids a mano, reiniciamos los contadores para que
-- el siguiente POST no choque con un id ya usado.
ALTER TABLE series     ALTER COLUMN id RESTART WITH 4;
ALTER TABLE temporadas ALTER COLUMN id RESTART WITH 5;
ALTER TABLE episodios  ALTER COLUMN id RESTART WITH 8;
