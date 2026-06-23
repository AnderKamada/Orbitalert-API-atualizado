package com.orbitalert.api.service;

import com.orbitalert.api.dto.IARequestDTO;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class IAClientService {

    private final RestTemplate restTemplate = new RestTemplate();

    public String analisar(String descricao) {

        String url =
                "https://orbitalert-ai.mangograss-fd72401d.brazilsouth.azurecontainerapps.io/ia/analisar";

        IARequestDTO request =
                new IARequestDTO(descricao);

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<IARequestDTO> entity =
                new HttpEntity<>(request, headers);

        ResponseEntity<String> response =
                restTemplate.postForEntity(
                        url,
                        entity,
                        String.class
                );

        return response.getBody();
    }
}