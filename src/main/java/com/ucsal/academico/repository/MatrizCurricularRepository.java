package com.ucsal.academico.repository;

import com.ucsal.academico.entity.MatrizCurricular;
import com.ucsal.academico.entity.StatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatrizCurricularRepository extends JpaRepository<MatrizCurricular, Long> {

    List<MatrizCurricular> findByCursoId(Long cursoId);

    Optional<MatrizCurricular> findByCursoIdAndStatus(Long cursoId, StatusEnum status);
}
