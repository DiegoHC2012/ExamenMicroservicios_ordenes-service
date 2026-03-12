package com.examen.ordenesservice.repository;

import com.examen.ordenesservice.model.Orden;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrdenRepository extends MongoRepository<Orden, String> {
    List<Orden> findByUserId(Long userId);
}
