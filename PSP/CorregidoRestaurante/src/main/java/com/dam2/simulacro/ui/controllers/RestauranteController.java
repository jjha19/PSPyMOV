package com.dam2.simulacro.ui.controllers;

import com.dam2.simulacro.domain.modelo.Plato;
import com.dam2.simulacro.domain.modelo.Restaurante;
import com.dam2.simulacro.domain.service.RestauranteService;
import com.dam2.simulacro.ui.dto.RestauranteDTO;
import com.dam2.simulacro.ui.interceptor.RequiresAuth;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/rest/restaurantes")
public class RestauranteController {
    private final RestauranteService restauranteService;

    public RestauranteController(RestauranteService restauranteService) {
        this.restauranteService = restauranteService;
    }

    @GetMapping
    public ResponseEntity<List<Restaurante>> getRestaurantes(@RequestParam(required = false) String ciudad) {
        if (ciudad != null) {
            return ResponseEntity.ok(restauranteService.findByCiudad(ciudad));
        } else {
            return ResponseEntity.ok(restauranteService.findAll());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Restaurante> getRestauranteById(@PathVariable Long id) {
        Optional<Restaurante> restaurante = restauranteService.findById(id);
        if (restaurante.isPresent()) {
            return new ResponseEntity<>(restaurante.get(), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    // CORREGIDO: sobraba @ResponseStatus(CREATED); con ResponseEntity basta.
    // Los 400 y 409 los lanza el servicio con ResponseStatusException.
    @RequiresAuth
    @PostMapping
    public ResponseEntity<Restaurante> createRestaurante(@RequestBody RestauranteDTO restauranteDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(restauranteService.save(restauranteDto));
    }

    // CORREGIDO: sin try/catch. Antes todo IllegalArgumentException acababa en 400,
    // también el conflicto de nombre (que es 409). Ahora el servicio lanza el código correcto.
    @RequiresAuth
    @PutMapping("/{id}")
    public ResponseEntity<Restaurante> updateRestaurante(@PathVariable Long id,
                                                         @RequestBody RestauranteDTO restaurante) {
        Optional<Restaurante> updatedRestaurante = restauranteService.update(id, restaurante);
        if (updatedRestaurante.isPresent()) {
            return ResponseEntity.ok(updatedRestaurante.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // CORREGIDO: el 404 lo lanza el servicio, sin try/catch.
    @RequiresAuth
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurante(@PathVariable Long id) {
        restauranteService.delete(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // CORREGIDO: antes era "@PathVariable @RequestParam int id". Ganaba @RequestParam,
    // así que Spring pedía ?id= en la URL y sin él daba 400. Solo va @PathVariable.
    @GetMapping("/{id}/platos/vegetarianos")
    public ResponseEntity<List<Plato>> getPlatosVegetarianos(@PathVariable Long id) {
        return ResponseEntity.ok(restauranteService.getPlatosVeg(id));
    }
}
