package com.ucsal.academico.repository;

import com.ucsal.academico.entity.Curso;
import com.ucsal.academico.entity.StatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CursoRepository extends JpaRepository<Curso, Long> {

    List<Curso> findByEscolaId(Long escolaId);

    boolean existsByEscolaIdAndStatus(Long escolaId, StatusEnum status);
}
