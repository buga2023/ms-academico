package com.ucsal.academico.repository;

import com.ucsal.academico.entity.MatrizDisciplina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface MatrizDisciplinaRepository extends JpaRepository<MatrizDisciplina, Long> {

    List<MatrizDisciplina> findByMatrizId(Long matrizId);

    @Transactional
    void deleteByMatrizIdAndDisciplinaId(Long matrizId, Long disciplinaId);
}
