package com.ufcg.psoft.project.repository;

import com.ufcg.psoft.project.model.GrupoBolao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GrupoBolaoRepository extends JpaRepository<GrupoBolao, String> {
}