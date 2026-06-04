package com.ucsal.academico.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "escolas")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Escola {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private String coordenadorResponsavel;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private StatusEnum status = StatusEnum.ATIVO;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ies_id", nullable = false)
    private Ies ies;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime dataCadastro;
}
