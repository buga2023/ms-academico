package com.ucsal.academico.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "matriz_disciplinas")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MatrizDisciplina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "matriz_id", nullable = false)
    private MatrizCurricular matriz;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "disciplina_id", nullable = false)
    private Disciplina disciplina;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pre_requisito_id", nullable = true)
    private Disciplina preRequisito;
}
