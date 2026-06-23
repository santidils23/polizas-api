package com.prueba.polizas.service;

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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Period;
import java.util.List;

@Service
public class PolizaService {

    private final PolizaRepository polizaRepository;
    private final RiesgoRepository riesgoRepository;
    private final CoreClientService coreClientService;

    public PolizaService(PolizaRepository polizaRepository,
                         RiesgoRepository riesgoRepository,
                         CoreClientService coreClientService) {
        this.polizaRepository = polizaRepository;
        this.riesgoRepository = riesgoRepository;
        this.coreClientService = coreClientService;
    }

    @Transactional(readOnly = true)
    public List<Poliza> listar(TipoPoliza tipo, EstadoPoliza estado) {
        if (tipo != null && estado != null) {
            return polizaRepository.findByTipoAndEstado(tipo, estado);
        }
        if (tipo != null) {
            return polizaRepository.findByTipo(tipo);
        }
        if (estado != null) {
            return polizaRepository.findByEstado(estado);
        }
        return polizaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Poliza buscarPorId(Long id) {
        return polizaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Poliza no encontrada: " + id));
    }

    @Transactional
    public Poliza renovar(Long id, BigDecimal ipc) {
        Poliza poliza = buscarPorId(id);
        if (poliza.getEstado() == EstadoPoliza.CANCELADA) {
            throw new BusinessException("No se puede renovar una poliza cancelada");
        }

        int mesesVigencia = mesesVigencia(poliza);
        BigDecimal factor = BigDecimal.ONE.add(ipc.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP));
        poliza.setCanonMensual(poliza.getCanonMensual().multiply(factor).setScale(2, RoundingMode.HALF_UP));
        poliza.setPrima(poliza.getCanonMensual().multiply(BigDecimal.valueOf(mesesVigencia)).setScale(2, RoundingMode.HALF_UP));
        poliza.setFechaInicioVigencia(poliza.getFechaFinVigencia().plusDays(1));
        poliza.setFechaFinVigencia(poliza.getFechaInicioVigencia().plusMonths(mesesVigencia));
        poliza.setEstado(EstadoPoliza.RENOVADA);

        Poliza guardada = polizaRepository.save(poliza);
        coreClientService.enviarEventoActualizacion(guardada.getId());
        return guardada;
    }

    @Transactional
    public Poliza cancelar(Long id) {
        Poliza poliza = buscarPorId(id);
        poliza.setEstado(EstadoPoliza.CANCELADA);

        List<Riesgo> riesgos = riesgoRepository.findByPolizaId(id);
        for (Riesgo riesgo : riesgos) {
            riesgo.setEstado(EstadoRiesgo.CANCELADO);
        }
        riesgoRepository.saveAll(riesgos);

        Poliza guardada = polizaRepository.save(poliza);
        coreClientService.enviarEventoActualizacion(guardada.getId());
        return guardada;
    }

    private int mesesVigencia(Poliza poliza) {
        Period periodo = Period.between(poliza.getFechaInicioVigencia(), poliza.getFechaFinVigencia());
        int meses = periodo.getYears() * 12 + periodo.getMonths();
        return Math.max(meses, 1);
    }
}
