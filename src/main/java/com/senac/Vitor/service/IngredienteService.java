package com.senac.Vitor.service;

import com.senac.Vitor.entity.Ingrediente;
import com.senac.Vitor.repository.IngredienteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IngredienteService {
    public IngredienteRepository ingredienteRepository;

    public IngredienteService(IngredienteRepository ingredienteRepository){
        this.ingredienteRepository = ingredienteRepository;
    }

    public List<Ingrediente> listarIngredientes(){
        return ingredienteRepository.findAll();
    }
}
