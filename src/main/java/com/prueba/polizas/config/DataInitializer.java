package com.prueba.polizas.config;

import com.prueba.polizas.entity.Poliza;
import com.prueba.polizas.entity.Riesgo;
import com.prueba.polizas.enums.EstadoPoliza;
import com.prueba.polizas.enums.EstadoRiesgo;
import com.prueba.polizas.enums.TipoPoliza;
import com.prueba.polizas.repository.PolizaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(PolizaRepository polizaRepository) {
        return args -> {
            Poliza individual = crearPoliza(
                    "IND-1001",
                    TipoPoliza.INDIVIDUAL,
                    "Carlos Perez",
                    "Carlos Perez",
                    "Maria Gomez",
                    new BigDecimal("1200000.00")
            );
            individual.agregarRiesgo(crearRiesgo(
                    "Carrera 10 #20-30, Bogota",
                    "Carlos Perez",
                    "Maria Gomez",
                    new BigDecimal("1200000.00")
            ));

            Poliza colectiva = crearPoliza(
                    "COL-2001",
                    TipoPoliza.COLECTIVA,
                    "Inmobiliaria Central",
                    "Arrendatarios Inmobiliaria Central",
                    "Propietarios vinculados",
                    new BigDecimal("2500000.00")
            );
            colectiva.agregarRiesgo(crearRiesgo(
                    "Calle 80 #15-22, Bogota",
                    "Ana Ruiz",
                    "Pedro Rojas",
                    new BigDecimal("1400000.00")
            ));
            colectiva.agregarRiesgo(crearRiesgo(
                    "Avenida 5 #45-11, Medellin",
                    "Luis Torres",
                    "Laura Diaz",
                    new BigDecimal("1100000.00")
            ));

            polizaRepository.save(individual);
            polizaRepository.save(colectiva);
        };
    }

    private Poliza crearPoliza(String numero,
                               TipoPoliza tipo,
                               String tomador,
                               String asegurado,
                               String beneficiario,
                               BigDecimal canonMensual) {
        Poliza poliza = new Poliza();
        poliza.setNumeroPoliza(numero);
        poliza.setTipo(tipo);
        poliza.setEstado(EstadoPoliza.ACTIVA);
        poliza.setFechaInicioVigencia(LocalDate.now());
        poliza.setFechaFinVigencia(LocalDate.now().plusMonths(12));
        poliza.setCanonMensual(canonMensual);
        poliza.setPrima(canonMensual.multiply(BigDecimal.valueOf(12)));
        poliza.setTomador(tomador);
        poliza.setAsegurado(asegurado);
        poliza.setBeneficiario(beneficiario);
        return poliza;
    }

    private Riesgo crearRiesgo(String direccion, String arrendatario, String arrendador, BigDecimal canonMensual) {
        Riesgo riesgo = new Riesgo();
        riesgo.setDireccionInmueble(direccion);
        riesgo.setArrendatario(arrendatario);
        riesgo.setArrendador(arrendador);
        riesgo.setCanonMensual(canonMensual);
        riesgo.setEstado(EstadoRiesgo.ACTIVO);
        return riesgo;
    }
}
