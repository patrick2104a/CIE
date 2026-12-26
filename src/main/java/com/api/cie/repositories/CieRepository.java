package com.api.cie.repositories;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.api.cie.model.Cie;

public interface  CieRepository extends JpaRepository<Cie,Long> {

    Page<Cie> findByDescripcionContainingIgnoreCaseOrClaveStartingWithIgnoreCase(
            String descripcion, String clave, Pageable pageable);

    Optional<Cie> findByClave(String clave);
    
}
