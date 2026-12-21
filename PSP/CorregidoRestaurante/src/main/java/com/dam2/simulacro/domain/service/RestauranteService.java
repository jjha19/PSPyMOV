package com.dam2.simulacro.domain.service;

import com.dam2.simulacro.data.RestauranteRepository;
import com.dam2.simulacro.data.mappers.RestauranteMapper;
import com.dam2.simulacro.data.modelo.MenuEntity;
import com.dam2.simulacro.data.modelo.PlatoEntity;
import com.dam2.simulacro.data.modelo.RestauranteEntity;
import com.dam2.simulacro.domain.modelo.Plato;
import com.dam2.simulacro.domain.modelo.Restaurante;
import com.dam2.simulacro.ui.dto.MenuDTO;
import com.dam2.simulacro.ui.dto.PlatoDTO;
import com.dam2.simulacro.ui.dto.RestauranteDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class RestauranteService {

    private static final Set<String> CATEGORIAS = Set.of("ENTRANTE", "PRINCIPAL", "POSTRE");

    private final RestauranteRepository restauranteRepository;
    private final RestauranteMapper restauranteMapper;

    public RestauranteService(RestauranteRepository restauranteRepository, RestauranteMapper restauranteMapper) {
        this.restauranteRepository = restauranteRepository;
        this.restauranteMapper = restauranteMapper;
    }

    public List<Restaurante> findAll() {
        return restauranteRepository.findAll().stream()
                .map(restauranteMapper::toRestaurante)
                .toList();
    }

    public List<Restaurante> findByCiudad(String ciudad) {
        return restauranteRepository.findByCiudadIgnoreCase(ciudad).stream()
                .map(restauranteMapper::toRestaurante)
                .toList();
    }

    public Optional<Restaurante> findById(Long id) {
        return restauranteRepository.findById(id).map(restauranteMapper::toRestaurante);
    }

    // CORREGIDO: antes guardaba lo que devolvía el mapper tal cual, sin validar
    // y sin enlazar los hijos con su padre (500 por menu.restaurante = null).
    public Restaurante save(RestauranteDTO dto) {
        validar(dto);

        // 409 si ya existe un restaurante con ese nombre (sin distinguir mayúsculas)
        if (restauranteRepository.existsByNombreIgnoreCase(dto.nombre())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un restaurante con ese nombre");
        }

        RestauranteEntity restaurante = new RestauranteEntity();
        restaurante.setNombre(dto.nombre());
        restaurante.setCiudad(dto.ciudad());
        anadirMenus(restaurante, dto.menus());

        return restauranteMapper.toRestaurante(restauranteRepository.save(restaurante));
    }

    // CORREGIDO:
    //  - un solo findById (antes había tres);
    //  - menus null o [] ya no son error;
    //  - 409 (no 400) si el nombre lo usa OTRO restaurante;
    //  - getMenus().clear() + addMenu() en vez de setMenus(lista): así orphanRemoval
    //    borra los menús viejos y no salta UnsupportedOperationException por .toList().
    public Optional<Restaurante> update(Long id, RestauranteDTO dto) {
        validar(dto);

        Optional<RestauranteEntity> encontrado = restauranteRepository.findById(id);
        if (encontrado.isEmpty()) {
            return Optional.empty();
        }
        RestauranteEntity restaurante = encontrado.get();

        boolean cambiaNombre = !restaurante.getNombre().equalsIgnoreCase(dto.nombre());
        if (cambiaNombre && restauranteRepository.existsByNombreIgnoreCase(dto.nombre())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ese nombre lo usa otro restaurante");
        }

        restaurante.setNombre(dto.nombre());
        restaurante.setCiudad(dto.ciudad());
        restaurante.getMenus().clear();          // orphanRemoval borra los menús viejos y sus platos
        anadirMenus(restaurante, dto.menus());   // y aquí entran los nuevos, ya enlazados

        return Optional.of(restauranteMapper.toRestaurante(restauranteRepository.save(restaurante)));
    }

    // CORREGIDO: ResponseStatusException en vez de IllegalArgumentException,
    // así el controller no necesita try/catch.
    public void delete(Long id) {
        if (!restauranteRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El restaurante con id " + id + " no existe");
        }
        restauranteRepository.deleteById(id);
    }

    // CORREGIDO: 404 de verdad (antes RuntimeException -> 500) y ordenado por precio.
    public List<Plato> getPlatosVeg(Long id) {
        RestauranteEntity restaurante = restauranteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante no encontrado"));

        return restaurante.getMenus().stream()
                .filter(MenuEntity::isDisponible)
                .flatMap(menu -> menu.getPlatos().stream())
                .filter(PlatoEntity::isVegetariano)
                .map(restauranteMapper::toPlato)
                .sorted(Comparator.comparing(Plato::precio))
                .toList();
    }


    // ---------- Ayudantes privados (los usan save y update) ----------

    // NUEVO: todas las reglas del 400 en un solo sitio. Antes el POST no validaba nada.
    private void validar(RestauranteDTO dto) {
        if (vacio(dto.nombre()) || vacio(dto.ciudad())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre y ciudad son obligatorios");
        }
        if (dto.menus() == null) {
            return; // sin menús no es error
        }
        for (MenuDTO menu : dto.menus()) {
            if (vacio(menu.nombre())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada menú necesita nombre");
            }
            if (menu.platos() == null) {
                continue;
            }
            for (PlatoDTO plato : menu.platos()) {
                if (vacio(plato.nombre())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cada plato necesita nombre");
                }
                if (plato.precio() == null || plato.precio() <= 0) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El precio debe ser mayor que 0");
                }
                if (plato.categoria() == null || !CATEGORIAS.contains(plato.categoria())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoría no válida");
                }
            }
        }
    }

    // NUEVO: convierte los menús y platos del DTO y los ENLAZA con su padre.
    // addMenu() hace menu.setRestaurante(restaurante) y addPlato() hace plato.setMenu(menu).
    // Esto es lo que faltaba y provocaba el 500 "not-null property ... restaurante".
    private void anadirMenus(RestauranteEntity restaurante, List<MenuDTO> menus) {
        if (menus == null) {
            return;
        }
        for (MenuDTO menuDto : menus) {
            MenuEntity menu = new MenuEntity();
            menu.setNombre(menuDto.nombre());
            menu.setDisponible(menuDto.disponible());
            if (menuDto.platos() != null) {
                for (PlatoDTO platoDto : menuDto.platos()) {
                    menu.addPlato(restauranteMapper.toEntity(platoDto));
                }
            }
            restaurante.addMenu(menu);
        }
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}
