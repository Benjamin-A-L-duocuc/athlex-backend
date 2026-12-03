package com.athlex.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.athlex.backend.model.DetalleBoleta;

public interface DetalleBoletaRepository extends JpaRepository<DetalleBoleta, Long> {
}
