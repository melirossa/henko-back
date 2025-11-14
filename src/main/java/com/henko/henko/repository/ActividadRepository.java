package com.henko.henko.repository;

import com.henko.henko.domain.Actividad;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActividadRepository extends CrudRepository<Actividad, Integer>  {

    List<Actividad> findAll();

}
