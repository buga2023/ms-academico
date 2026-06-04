package com.ucsal.academico.repository;

import com.ucsal.academico.entity.Ies;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IesRepository extends JpaRepository<Ies, Long> {

    boolean existsByNome(String nome);
}
