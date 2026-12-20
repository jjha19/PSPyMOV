package com.dam2.examenpruebarest.data;

import com.dam2.examenpruebarest.data.modelo.UserEntity;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends ListCrudRepository<UserEntity, Long> {

    Optional<UserEntity> findByUsername(String username);

    Optional<UserEntity> findByEmail(String email);

    Optional<UserEntity> findByCodigoActivacion(String codigoActivacion);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}