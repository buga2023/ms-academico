package com.ucsal.academico.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ies")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ies {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nome;

    private String endereco;

    private String telefone;
}
