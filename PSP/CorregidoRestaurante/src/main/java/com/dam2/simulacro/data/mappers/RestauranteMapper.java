package com.dam2.simulacro.data.mappers;

import com.dam2.simulacro.data.modelo.MenuEntity;
import com.dam2.simulacro.data.modelo.PlatoEntity;
import com.dam2.simulacro.data.modelo.RestauranteEntity;
import com.dam2.simulacro.domain.modelo.Menu;
import com.dam2.simulacro.domain.modelo.Plato;
import com.dam2.simulacro.domain.modelo.Restaurante;
import com.dam2.simulacro.ui.dto.MenuDTO;
import com.dam2.simulacro.ui.dto.PlatoDTO;
import com.dam2.simulacro.ui.dto.RestauranteDTO;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * [DADO]
 * IMPORTANTE: toEntity(...) crea las entidades pero deja a null la referencia
 * al padre (menu.restaurante y plato.menu). Enlazarlas es cosa tuya.
 */
@Mapper(componentModel = "spring")
public interface RestauranteMapper {

    // ---------- Entity -> Modelo ----------

    Restaurante toRestaurante(RestauranteEntity entity);

    Menu toMenu(MenuEntity entity);

    Plato toPlato(PlatoEntity entity);

    List<Restaurante> toRestaurantes(List<RestauranteEntity> entities);

    List<Plato> toPlatos(List<PlatoEntity> entities);


    // ---------- DTO -> Entity ----------

    @Mapping(target = "id", ignore = true)
    RestauranteEntity toEntity(RestauranteDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "restaurante", ignore = true)
    MenuEntity toEntity(MenuDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "menu", ignore = true)
    PlatoEntity toEntity(PlatoDTO dto);
}
