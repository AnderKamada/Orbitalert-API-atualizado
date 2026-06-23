package com.orbitalert.api.service;

import com.orbitalert.api.dto.RiscoRequestDTO;
import com.orbitalert.api.dto.RiscoResponseDTO;
import com.orbitalert.api.model.Alerta;
import com.orbitalert.api.model.HistoricoClimatico;
import com.orbitalert.api.model.Regiao;
import com.orbitalert.api.repository.AlertaRepository;
import com.orbitalert.api.repository.HistoricoClimaticoRepository;
import com.orbitalert.api.repository.RegiaoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RiscoService {

    private final HistoricoClimaticoRepository repository;
    private final AlertaRepository alertaRepository;
    private final RegiaoRepository regiaoRepository;
    private final AlertaProducer alertaProducer;
    private final IAClientService iaClientService;

    public RiscoService(
            HistoricoClimaticoRepository repository,
            AlertaRepository alertaRepository,
            RegiaoRepository regiaoRepository,
            AlertaProducer alertaProducer,
            IAClientService iaClientService
    ) {
        this.repository = repository;
        this.alertaRepository = alertaRepository;
        this.regiaoRepository = regiaoRepository;
        this.alertaProducer = alertaProducer;
        this.iaClientService = iaClientService;
    }

    public RiscoResponseDTO analisar(RiscoRequestDTO request) {

        List<HistoricoClimatico> historicos = repository.findAll();

        boolean possuiHistoricoAlagamento = historicos.stream()
                .anyMatch(h ->
                        h.getRegiao().getId().equals(request.getRegiaoId())
                                && Boolean.TRUE.equals(h.getHouveAlagamento())
                );

        if (request.getChuva() >= 80
                && request.getUmidade() >= 85
                && possuiHistoricoAlagamento) {

            Regiao regiao = regiaoRepository
                    .findById(request.getRegiaoId())
                    .orElseThrow();

            Alerta alerta = new Alerta();

            alerta.setMensagem(
                    "Possível enchente na região nas próximas horas."
            );

            alerta.setNivel("ALTO");

            alerta.setDataCriacao(LocalDateTime.now());

            alerta.setRegiao(regiao);

            alertaRepository.save(alerta);

            alertaProducer.enviarMensagem(
                    "ALERTA ALTO: Possível enchente na região "
                            + regiao.getNome()
            );

            String analiseIA =
                    iaClientService.analisar(
                            "Chuva de " + request.getChuva()
                                    + "%, umidade de "
                                    + request.getUmidade()
                                    + "%, histórico de alagamento na região "
                                    + regiao.getNome()
                    );

            return new RiscoResponseDTO(
                    "ALTO",
                    analiseIA
            );
        }

        String analiseIA =
                iaClientService.analisar(
                        "Chuva de " + request.getChuva()
                                + "%, umidade de "
                                + request.getUmidade()
                                + "%, sem histórico relevante de enchentes."
                );

        return new RiscoResponseDTO(
                "BAIXO",
                analiseIA
        );
    }
}