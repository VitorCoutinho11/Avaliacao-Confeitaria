package com.senac.Vitor.repository;

import com.senac.Vitor.entity.Bolo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BoloRepository extends JpaRepository<Bolo, Integer> {
}
