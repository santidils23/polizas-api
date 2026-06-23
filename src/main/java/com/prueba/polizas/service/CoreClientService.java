package com.prueba.polizas.service;

import com.prueba.polizas.dto.CoreEventoRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class CoreClientService {

    private static final Logger log = LoggerFactory.getLogger(CoreClientService.class);

    public void enviarEventoActualizacion(Long polizaId) {
        CoreEventoRequest evento = new CoreEventoRequest("ACTUALIZACION", polizaId);
        log.info("Intentando enviar evento al CORE: evento={}, polizaId={}",
                evento.getEvento(), evento.getPolizaId());
    }
}
