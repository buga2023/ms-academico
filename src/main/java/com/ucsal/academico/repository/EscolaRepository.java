package com.ucsal.academico.repository;

import com.ucsal.academico.entity.Escola;
import com.ucsal.academico.entity.StatusEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EscolaRepository extends JpaRepository<Escola, Long> {

    List<Escola> findByStatus(StatusEnum status);

    boolean existsByNome(String nome);

    boolean existsByIesId(Long iesId);
}
