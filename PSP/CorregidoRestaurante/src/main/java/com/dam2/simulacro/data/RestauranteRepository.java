package com.dam2.simulacro.data;

import com.dam2.simulacro.data.modelo.RestauranteEntity;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * [DADO] Menús y platos se guardan/borran en cascada a través del restaurante.
 */
@Repository
public interface RestauranteRepository extends ListCrudRepository<RestauranteEntity, Long> {

    List<RestauranteEntity> findByCiudadIgnoreCase(String ciudad);

    boolean existsByNombreIgnoreCase(String nombre);
}
