package com.ucsal.academico.config;

import com.ucsal.academico.entity.Escola;
import com.ucsal.academico.entity.Ies;
import com.ucsal.academico.entity.StatusEnum;
import com.ucsal.academico.repository.EscolaRepository;
import com.ucsal.academico.repository.IesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final IesRepository iesRepository;
    private final EscolaRepository escolaRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (iesRepository.existsByNome("Universidade Católica do Salvador")) {
            log.info("Dados iniciais já existem. Nenhuma ação necessária.");
            return;
        }

        Ies ies = iesRepository.save(Ies.builder()
                .nome("Universidade Católica do Salvador")
                .endereco("Rua do Salete, 14 - Barbalho, Salvador - BA")
                .telefone("(71) 3205-8000")
                .build());

        log.info("IES criada: {}", ies.getNome());

        List<String> nomesEscolas = List.of(
                "Escola de Educação, Cultura e Humanidades",
                "Escola de Ciências Sociais e Aplicadas",
                "Escola de Engenharias e Ciências Tecnológicas",
                "Escola de Ciências Naturais e da Saúde"
        );

        for (String nomeEscola : nomesEscolas) {
            Escola escola = escolaRepository.save(Escola.builder()
                    .nome(nomeEscola)
                    .coordenadorResponsavel("A Definir")
                    .status(StatusEnum.ATIVO)
                    .ies(ies)
                    .build());
            log.info("Escola criada: {}", escola.getNome());
        }

        log.info("Dados iniciais carregados com sucesso.");
    }
}
