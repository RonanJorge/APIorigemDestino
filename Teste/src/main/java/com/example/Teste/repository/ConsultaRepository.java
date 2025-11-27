package com.example.Teste.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Teste.model.Consulta;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
}

