package com.prueba.polizas.service;

import com.prueba.polizas.dto.CrearRiesgoRequest;
import com.prueba.polizas.entity.Poliza;
import com.prueba.polizas.entity.Riesgo;
import com.prueba.polizas.enums.EstadoPoliza;
import com.prueba.polizas.enums.EstadoRiesgo;
import com.prueba.polizas.enums.TipoPoliza;
import com.prueba.polizas.exception.BusinessException;
import com.prueba.polizas.exception.ResourceNotFoundException;
import com.prueba.polizas.repository.PolizaRepository;
import com.prueba.polizas.repository.RiesgoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RiesgoService {

    private final PolizaRepository polizaRepository;
    private final RiesgoRepository riesgoRepository;
    private final CoreClientService coreClientService;

    public RiesgoService(PolizaRepository polizaRepository,
                         RiesgoRepository riesgoRepository,
                         CoreClientService coreClientService) {
        this.polizaRepository = polizaRepository;
        this.riesgoRepository = riesgoRepository;
        this.coreClientService = coreClientService;
    }

    @Transactional(readOnly = true)
    public List<Riesgo> listarPorPoliza(Long polizaId) {
        if (!polizaRepository.existsById(polizaId)) {
            throw new ResourceNotFoundException("Poliza no encontrada: " + polizaId);
        }
        return riesgoRepository.findByPolizaId(polizaId);
    }

    @Transactional
    public Riesgo agregar(Long polizaId, CrearRiesgoRequest request) {
        Poliza poliza = polizaRepository.findById(polizaId)
                .orElseThrow(() -> new ResourceNotFoundException("Poliza no encontrada: " + polizaId));

        if (poliza.getEstado() == EstadoPoliza.CANCELADA) {
            throw new BusinessException("No se pueden agregar riesgos a una poliza cancelada");
        }

        if (poliza.getTipo() != TipoPoliza.COLECTIVA) {
            throw new BusinessException("Solo las polizas colectivas permiten agregar riesgos");
        }

        Riesgo riesgo = new Riesgo();
        riesgo.setPoliza(poliza);
        riesgo.setDireccionInmueble(request.getDireccionInmueble());
        riesgo.setArrendatario(request.getArrendatario());
        riesgo.setArrendador(request.getArrendador());
        riesgo.setCanonMensual(request.getCanonMensual());
        riesgo.setEstado(EstadoRiesgo.ACTIVO);

        Riesgo guardado = riesgoRepository.save(riesgo);
        coreClientService.enviarEventoActualizacion(polizaId);
        return guardado;
    }

    @Transactional
    public Riesgo cancelar(Long id) {
        Riesgo riesgo = riesgoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Riesgo no encontrado: " + id));

        riesgo.setEstado(EstadoRiesgo.CANCELADO);
        Riesgo guardado = riesgoRepository.save(riesgo);
        coreClientService.enviarEventoActualizacion(riesgo.getPoliza().getId());
        return guardado;
    }
}
