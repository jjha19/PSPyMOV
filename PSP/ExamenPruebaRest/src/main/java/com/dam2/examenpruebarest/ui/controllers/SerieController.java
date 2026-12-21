package com.dam2.examenpruebarest.ui.controllers;

import com.dam2.examenpruebarest.domain.modelo.Serie;
import com.dam2.examenpruebarest.domain.useCases.SerieServicios;
import com.dam2.examenpruebarest.ui.dto.SerieDTO;
import com.dam2.examenpruebarest.ui.interceptor.RequiresAuth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 *  GET    /rest/series        -> 200 + lista
 *  GET    /rest/series/{id}   -> 200 + serie | 404
 *  POST   /rest/series        -> 201 + serie creada
 *  PUT    /rest/series/{id}   -> 200 + serie actualizada | 404
 *  DELETE /rest/series/{id}   -> 204 | 404
 *
 *  Sin sesión iniciada, TODAS devuelven 401 (lo hace AuthInterceptor).
 *
 *  @RequiresAuth puesto en la CLASE protege todos sus métodos.
 *  Si solo quisieras proteger algunos (p. ej. POST/PUT/DELETE y dejar
 *  los GET libres), quítalo de aquí y ponlo encima de cada método.
 */
@RestController
@RequestMapping("/rest/series")
public class SerieController {

    private final SerieServicios serieServicios;

    public SerieController(SerieServicios serieServicios) {
        this.serieServicios = serieServicios;
    }

    @GetMapping
    public List<Serie> getSeries() {
        return serieServicios.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Serie> getSerie(@PathVariable Long id) {

        Optional<Serie> serie = serieServicios.findById(id);

        if (serie.isPresent()) {
            return ResponseEntity.ok(serie.get());
        }

        return ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Serie> crearSerie(@RequestBody SerieDTO dto) {

        Serie serie = serieServicios.save(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(serie);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Serie> actualizarSerie(
            @PathVariable Long id,
            @RequestBody SerieDTO dto) {

        Optional<Serie> serie = serieServicios.update(id, dto);

        if (serie.isPresent()) {
            return ResponseEntity.ok(serie.get());
        }

        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarSerie(@PathVariable Long id) {

        boolean eliminada = serieServicios.delete(id);

        if (eliminada) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
