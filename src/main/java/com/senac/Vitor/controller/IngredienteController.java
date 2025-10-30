package com.senac.Vitor.controller;

import com.senac.Vitor.entity.Ingrediente;
import com.senac.Vitor.service.IngredienteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ingrediente")
public class IngredienteController {
    private final IngredienteService ingredienteService;

    public IngredienteController(IngredienteService ingredienteService){
        this.ingredienteService = ingredienteService;
    }

    @GetMapping("/listar")
    public ResponseEntity<List<Ingrediente>> listarTodosIngredientes(){
        return  ResponseEntity.ok(ingredienteService.listarIngredientes());
    }

}
