package com.senac.Vitor.controller;

import com.senac.Vitor.entity.Bolo;
import com.senac.Vitor.service.BoloService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bolo")
public class BoloController {
    private final BoloService boloService;

    public BoloController(BoloService boloService){
        this.boloService = boloService;
    }

    @GetMapping("/listar")
    public ResponseEntity<List<Bolo>> listarTodos(){
        return ResponseEntity.ok(boloService.listarBolos());
    }
}
