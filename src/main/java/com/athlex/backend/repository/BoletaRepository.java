package com.athlex.backend.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.athlex.backend.model.Boleta;
import com.athlex.backend.model.EstadoBoleta;

public interface BoletaRepository extends JpaRepository<Boleta, Long> {

    List<Boleta> findByUsuarioId(Long usuarioId);

    List<Boleta> findByEstado(EstadoBoleta estado);
}
