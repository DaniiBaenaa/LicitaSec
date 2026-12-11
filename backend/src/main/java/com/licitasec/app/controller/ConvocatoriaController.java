package com.licitasec.app.controller;

import com.licitasec.app.model.Convocatoria;
import com.licitasec.app.repository.ConvocatoriaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/convocatorias")
@CrossOrigin(origins = "http://localhost:5173")
public class ConvocatoriaController {

    private final ConvocatoriaRepository repository;

    public ConvocatoriaController(ConvocatoriaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Convocatoria> listarConvocatorias() {
        return repository.findAll();
    }
}