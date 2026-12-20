package com.dam2.examenpruebarest.data;

import com.dam2.examenpruebarest.data.modelo.SerieEntity;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Solo hace falta repositorio para la RAÍZ (Serie).
 * Temporadas y episodios se guardan/borran en cascada a través de la serie.
 */
@Repository
public interface SerieRepository extends ListCrudRepository<SerieEntity, Long> {

}
