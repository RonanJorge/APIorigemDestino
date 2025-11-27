package com.example.Teste.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Consulta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String origem;
    private String destino;

    private Double distanciaKm;
}
