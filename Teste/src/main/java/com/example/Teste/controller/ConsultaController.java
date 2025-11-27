package com.example.Teste.controller;

import com.example.Teste.model.Consulta;
import com.example.Teste.repository.ConsultaRepository;
import com.example.Teste.service.DistanciaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class ConsultaController {

    private final DistanciaService distanciaService;
    private final ConsultaRepository repository;

    @GetMapping("/")
    public String form(Model model) {
        model.addAttribute("consulta", new Consulta());
        return "form";
    }

    @PostMapping("/calcular")
    public String calcular(@ModelAttribute Consulta consulta, Model model) {

        double distancia = distanciaService.calcularDistanciaKm(consulta.getOrigem(), consulta.getDestino());
        consulta.setDistanciaKm(distancia);

        repository.save(consulta);

        model.addAttribute("resultado", consulta);
        return "resultado";
    }
}
