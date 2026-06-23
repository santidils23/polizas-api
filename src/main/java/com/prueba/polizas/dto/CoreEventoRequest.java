package com.prueba.polizas.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class CoreEventoRequest {

    @NotBlank
    private String evento;

    @NotNull
    private Long polizaId;

    public CoreEventoRequest() {
    }

    public CoreEventoRequest(String evento, Long polizaId) {
        this.evento = evento;
        this.polizaId = polizaId;
    }

    public String getEvento() {
        return evento;
    }

    public void setEvento(String evento) {
        this.evento = evento;
    }

    public Long getPolizaId() {
        return polizaId;
    }

    public void setPolizaId(Long polizaId) {
        this.polizaId = polizaId;
    }
}
