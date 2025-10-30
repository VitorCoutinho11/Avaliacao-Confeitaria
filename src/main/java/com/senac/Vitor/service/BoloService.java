package com.senac.Vitor.service;

import com.senac.Vitor.entity.Bolo;
import com.senac.Vitor.repository.BoloRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BoloService {
    private final BoloRepository boloRepository;

    public BoloService(BoloRepository boloRepository){
        this.boloRepository = boloRepository;
    }

    public List<Bolo> listarBolos(){
        return boloRepository.findAll();
    }
}
