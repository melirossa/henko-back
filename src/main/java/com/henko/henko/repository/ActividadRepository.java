package com.henko.henko.repository;

import com.henko.henko.domain.Actividad;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ActividadRepository extends JpaRepository<Actividad, Integer> {

    Optional<Actividad> findByNombre(String nombre);

    boolean existsByNombre(String nombre);
}
