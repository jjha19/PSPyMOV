package com.dam2.examenpruebarest.data.mappers;

import com.dam2.examenpruebarest.data.modelo.*;
import com.dam2.examenpruebarest.domain.modelo.*;
import com.dam2.examenpruebarest.ui.dto.*;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

/**
 * MapStruct genera la implementación en tiempo de compilación
 * (target/generated-sources/annotations/.../SerieMapperImpl.java).
 * Los campos con el MISMO NOMBRE se copian solos. Las listas también:
 * para mapear List<TemporadaEntity> -> List<Temporada> usa el método
 * toTemporada(...) que encuentra en esta misma interfaz.
 */
@Mapper(componentModel = "spring")
public interface SerieMapper {

    // ---------- Entity -> Modelo (para DEVOLVER datos) ----------

    Serie toSerie(SerieEntity entity);

    Temporada toTemporada(TemporadaEntity entity);

    Episodio toEpisodio(EpisodioEntity entity);

    List<Serie> toSeries(List<SerieEntity> entities);


    // ---------- DTO -> Entity (para GUARDAR datos) ----------
    // Hay que ignorar los campos que el DTO no tiene:
    //  - id: lo genera la base de datos
    //  - la referencia al padre (serie / temporada): el DTO no la trae,
    //    se rellena después en el servicio (o con addTemporada/addEpisodio).

    @Mapping(target = "id", ignore = true)
    SerieEntity toEntity(SerieDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "serie", ignore = true)
    TemporadaEntity toEntity(TemporadaDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "temporada", ignore = true)
    EpisodioEntity toEntity(EpisodioDTO dto);
}
