package com.dam2.examenpruebarest.domain.useCases;

import com.dam2.examenpruebarest.data.SerieRepository;
import com.dam2.examenpruebarest.data.mappers.SerieMapper;
import com.dam2.examenpruebarest.data.modelo.EpisodioEntity;
import com.dam2.examenpruebarest.data.modelo.SerieEntity;
import com.dam2.examenpruebarest.data.modelo.TemporadaEntity;
import com.dam2.examenpruebarest.domain.modelo.Serie;
import com.dam2.examenpruebarest.ui.dto.SerieDTO;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Flujo general:
 *   GET : Repository -> Entity -> (mapper) -> Modelo -> JSON
 *   POST: JSON -> DTO -> (mapper) -> Entity -> enlazar padres -> Repository
 */
@Service
public class SerieServicios {

    private final SerieRepository serieRepository;
    private final SerieMapper serieMapper;

    public SerieServicios(SerieRepository serieRepository,
                          SerieMapper serieMapper) {
        this.serieRepository = serieRepository;
        this.serieMapper = serieMapper;
    }

    public List<Serie> findAll() {
        return serieMapper.toSeries(serieRepository.findAll());
    }

    public Optional<Serie> findById(Long id) {
        return serieRepository.findById(id)
                .map(serieMapper::toSerie);
    }

    public Serie save(SerieDTO dto) {

        // 1. El mapper crea Serie -> Temporadas -> Episodios,
        //    pero los hijos NO saben quién es su padre (serie/temporada = null).
        SerieEntity serie = serieMapper.toEntity(dto);

        // 2. Enlazamos cada hijo con su padre. Sin esto, al guardar,
        //    serie_id / temporada_id serían NULL y fallaría el INSERT.
        for (TemporadaEntity temporada : serie.getTemporadas()) {

            temporada.setSerie(serie);

            for (EpisodioEntity episodio : temporada.getEpisodios()) {
                episodio.setTemporada(temporada);
            }
        }

        // 3. Un solo save: la cascada guarda temporadas y episodios.
        SerieEntity guardada = serieRepository.save(serie);

        return serieMapper.toSerie(guardada);
    }

    public Optional<Serie> update(Long id, SerieDTO dto) {

        Optional<SerieEntity> serieOptional = serieRepository.findById(id);

        if (serieOptional.isEmpty()) {
            return Optional.empty();
        }

        SerieEntity serieExistente = serieOptional.get();

        SerieEntity datosNuevos = serieMapper.toEntity(dto);

        // Campos simples: se copian sin más
        serieExistente.setTitulo(datosNuevos.getTitulo());
        serieExistente.setPlataforma(datosNuevos.getPlataforma());

        // Hijos: vaciamos la lista. Con orphanRemoval = true, Hibernate
        // BORRA de la BD las temporadas (y en cascada sus episodios) antiguas.
        // Ojo: hay que usar clear() sobre la MISMA lista, no hacer setTemporadas(nueva).
        serieExistente.getTemporadas().clear();

        for (TemporadaEntity temporada : datosNuevos.getTemporadas()) {

            // addTemporada añade a la lista Y hace temporada.setSerie(serieExistente)
            serieExistente.addTemporada(temporada);

            for (EpisodioEntity episodio : temporada.getEpisodios()) {
                episodio.setTemporada(temporada);
            }
        }

        SerieEntity actualizada = serieRepository.save(serieExistente);

        return Optional.of(serieMapper.toSerie(actualizada));
    }

    // Borrar la serie borra también sus temporadas y episodios (cascade = ALL)
    public boolean delete(Long id) {

        if (!serieRepository.existsById(id)) {
            return false;
        }

        serieRepository.deleteById(id);

        return true;
    }
}
