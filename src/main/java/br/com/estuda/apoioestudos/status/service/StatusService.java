package br.com.estuda.apoioestudos.status.service;

import org.springframework.stereotype.Service;

import br.com.estuda.apoioestudos.status.dto.StatusResponse;

@Service
public class StatusService {

    public StatusResponse getStatus() {
        return new StatusResponse(
            "online",
            "API funcionando corretamente"
        );
    }
}