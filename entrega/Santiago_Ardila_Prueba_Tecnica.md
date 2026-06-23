# Santiago Ardila - Prueba Tecnica Desarrollador TI

**Proceso:** Desarrollador TI - Seguros Bolivar  
**Candidato:** Santiago Ardila  
**Entrega:** Documento unico con respuestas escritas y referencia al repositorio del modulo practico.

## Link de GitHub - Modulo 2

https://github.com/santidils23/polizas-api

Nota: el correo solicita que la prueba practica sea enviada mediante link de GitHub, no por Drive ni carpetas con codigo. El proyecto local generado se encuentra en `polizas-api` y debe subirse a GitHub antes del envio final.

# Respuestas - Prueba Desarrollador TI/Senior

## Modulo 1 - Diseno de Sistema

### 1. Arquitectura de alto nivel

Propondria una arquitectura orientada a servicios, con separacion clara entre la API publica, la logica de negocio, la persistencia, la mensajeria de eventos y la integracion con el CORE legado.

Componentes principales:

- API Gateway: punto unico de entrada para clientes web/mobile, autenticacion, rate limiting, versionamiento y trazabilidad.
- Servicio de Polizas: administra creacion, consulta, modificacion, cancelacion y renovacion de polizas individuales y colectivas.
- Servicio de Riesgos: administra los riesgos asociados a las polizas, especialmente en polizas colectivas.
- Servicio de Notificaciones: envia correos/SMS ante eventos de creacion, renovacion, cancelacion o cambios relevantes.
- Adapter de integracion con CORE: encapsula la comunicacion con la capa media en WebLogic y desacopla el dominio del sistema legado.
- Base de datos transaccional: almacena polizas, riesgos, participantes, renovaciones, auditoria y estados.
- Broker de eventos: publica eventos de dominio para notificaciones, auditoria e integraciones asincronas.
- Observabilidad: logs centralizados, metricas, trazas distribuidas y alertas.

Flujo general:

1. El cliente consume la API a traves del API Gateway.
2. El Gateway enruta al Servicio de Polizas o Riesgos.
3. El servicio valida reglas de negocio y persiste los cambios.
4. Si hay cambio de estado, invoca el Adapter CORE para sincronizar el sistema legado.
5. Se publica un evento de dominio.
6. El Servicio de Notificaciones consume el evento y envia correo/SMS.

### 2. Patrones de arquitectura

#### Arquitectura hexagonal

Permite aislar el dominio de polizas y riesgos de detalles externos como base de datos, WebLogic, correo, SMS o frameworks. El dominio queda expresado mediante casos de uso, puertos y adaptadores. Esto facilita pruebas unitarias, reduce acoplamiento con el CORE legado y permite cambiar mecanismos externos sin reescribir reglas de negocio.

#### Event-driven architecture

Es conveniente porque la creacion, renovacion y cancelacion de polizas disparan efectos secundarios como notificaciones, auditoria y sincronizacion. Usar eventos permite desacoplar esos procesos, mejorar resiliencia y evitar que una falla en correo/SMS afecte la operacion principal.

#### API Gateway

Centraliza autenticacion, autorizacion, rate limiting, versionamiento, logs de entrada, correlacion de requests y enrutamiento. Tambien evita exponer directamente los servicios internos y simplifica la evolucion de APIs.

### 3. Modelo de datos principal

Entidades principales:

- Poliza:
  - id
  - numeroPoliza
  - tipo: INDIVIDUAL o COLECTIVA
  - estado: ACTIVA, RENOVADA, CANCELADA, VENCIDA
  - fechaInicioVigencia
  - fechaFinVigencia
  - canonMensual
  - prima
  - tomadorId
  - aseguradoId
  - beneficiarioId
  - fechaCreacion
  - fechaActualizacion

- Riesgo:
  - id
  - polizaId
  - descripcion
  - direccionInmueble
  - arrendatarioId
  - arrendadorId
  - canonMensual
  - estado: ACTIVO o CANCELADO
  - fechaInicio
  - fechaFin

- Persona/Tercero:
  - id
  - tipoDocumento
  - numeroDocumento
  - nombre
  - email
  - telefono
  - rol: TOMADOR, ASEGURADO, BENEFICIARIO, ARRENDADOR, ARRENDATARIO

- Renovacion:
  - id
  - polizaId
  - fechaRenovacion
  - ipcAplicado
  - canonAnterior
  - canonNuevo
  - primaAnterior
  - primaNueva
  - estado

- EventoAuditoria:
  - id
  - entidad
  - entidadId
  - tipoEvento
  - payload
  - fecha
  - usuario
  - correlationId

Reglas importantes:

- Una poliza individual solo puede tener un riesgo.
- Una poliza colectiva puede tener uno o muchos riesgos.
- Al cancelar una poliza se cancelan sus riesgos.
- Una poliza cancelada no puede renovarse.
- La prima se calcula con base en canon mensual y meses de vigencia, aplicando IPC en renovacion.

### 4. Escalabilidad, observabilidad, tolerancia a fallos y versionamiento

Escalabilidad:

- Servicios stateless para escalar horizontalmente.
- Base de datos con indices por tipo, estado, numero de poliza y fechas de vigencia.
- Paginacion en consultas.
- Broker de eventos para procesos asincronos.
- Cache para datos de referencia como IPC, parametros y catalogos.
- Separacion entre comandos transaccionales y consultas de alto volumen si el crecimiento lo exige.

Logs y observabilidad:

- Logs estructurados en JSON.
- CorrelationId por request desde el API Gateway.
- Trazas distribuidas entre Gateway, servicios y Adapter CORE.
- Metricas de latencia, errores, throughput, reintentos, timeouts y operaciones por estado.
- Dashboards y alertas para errores 5xx, latencia alta, fallas del CORE y colas acumuladas.

Tolerancia a fallos:

- Timeouts y circuit breaker para WebLogic/CORE.
- Reintentos con backoff exponencial en operaciones idempotentes.
- Cola de eventos y dead-letter queue.
- Idempotencia en renovaciones y cancelaciones para evitar duplicados.
- Degradacion controlada: si falla notificacion, no bloquear la operacion principal.
- Auditoria de intentos de integracion con CORE.

Versionamiento de APIs:

- Versionar rutas: `/api/v1/polizas`.
- Mantener compatibilidad hacia atras.
- Usar contratos OpenAPI.
- Deprecar versiones con fechas claras.
- Pruebas de contrato para clientes internos y externos.

### 5. Diagrama simple

```text
Cliente Web/Mobile
       |
       v
 API Gateway
       |
       +--------------------+
       |                    |
       v                    v
Servicio Polizas      Servicio Riesgos
       |                    |
       +---------+----------+
                 |
                 v
        Base de Datos Transaccional
                 |
                 v
          Eventos de Dominio
                 |
       +---------+----------+
       |                    |
       v                    v
Servicio Notificaciones   Auditoria/Observabilidad

Servicio Polizas/Riesgos
       |
       v
Adapter Integracion CORE
       |
       v
Capa Media WebLogic
       |
       v
CORE Seguros Legado
```

## Modulo 2 - Prueba Tecnica Practica

### Enfoque de implementacion

Usaria Spring Boot con capas `controller`, `service` y `repository`, manteniendo las reglas de negocio en la capa de servicio.

Estructura propuesta:

```text
src/main/java/com/example/polizas
  controller/
    PolizaController.java
    RiesgoController.java
    CoreMockController.java
  service/
    PolizaService.java
    RiesgoService.java
    CoreClientService.java
  repository/
    PolizaRepository.java
    RiesgoRepository.java
  entity/
    Poliza.java
    Riesgo.java
  dto/
    CrearRiesgoRequest.java
    CoreEventoRequest.java
  config/
    ApiKeyFilter.java
  enums/
    TipoPoliza.java
    EstadoPoliza.java
    EstadoRiesgo.java
```

Endpoints:

- `GET /polizas?tipo=COLECTIVA&estado=ACTIVA`
- `GET /polizas/{id}/riesgos`
- `POST /polizas/{id}/renovar`
- `POST /polizas/{id}/cancelar`
- `POST /polizas/{id}/riesgos`
- `POST /riesgos/{id}/cancelar`
- `POST /core-mock/evento`

Reglas:

- Si la poliza es individual, no se permite agregar mas de un riesgo.
- Si la poliza esta cancelada, no se puede renovar.
- Al cancelar una poliza, todos sus riesgos pasan a CANCELADO.
- Solo las polizas colectivas pueden recibir riesgos desde `POST /polizas/{id}/riesgos`.
- Todas las operaciones que modifican estado llaman al mock del CORE y dejan log.
- Todas las peticiones exigen header `x-api-key: 123456`.

Ejemplo de logica de renovacion:

```java
public Poliza renovar(Long id, BigDecimal ipc) {
    Poliza poliza = buscarPoliza(id);

    if (poliza.getEstado() == EstadoPoliza.CANCELADA) {
        throw new BusinessException("No se puede renovar una poliza cancelada");
    }

    BigDecimal factor = BigDecimal.ONE.add(ipc.divide(BigDecimal.valueOf(100)));
    poliza.setCanonMensual(poliza.getCanonMensual().multiply(factor));
    poliza.setPrima(poliza.getPrima().multiply(factor));
    poliza.setEstado(EstadoPoliza.RENOVADA);

    Poliza guardada = polizaRepository.save(poliza);
    coreClientService.enviarEvento("ACTUALIZACION", guardada.getId());
    return guardada;
}
```

Ejemplo de cancelacion:

```java
public Poliza cancelar(Long id) {
    Poliza poliza = buscarPoliza(id);
    poliza.setEstado(EstadoPoliza.CANCELADA);

    List<Riesgo> riesgos = riesgoRepository.findByPolizaId(id);
    riesgos.forEach(riesgo -> riesgo.setEstado(EstadoRiesgo.CANCELADO));
    riesgoRepository.saveAll(riesgos);

    Poliza guardada = polizaRepository.save(poliza);
    coreClientService.enviarEvento("ACTUALIZACION", guardada.getId());
    return guardada;
}
```

## Modulo 3 - BBDD

Consulta:

```sql
SELECT
    o.order_id,
    o.order_date,
    c.customer_name,
    o.total_amount
FROM orders o
JOIN customers c ON o.customer_id = c.customer_id
WHERE c.country = 'Mexico';
```

Estrategias de optimizacion:

1. Crear indices adecuados

Crear un indice sobre `customers(country, customer_id)` permite filtrar rapidamente los clientes de Mexico y luego unirlos con `orders`. Tambien se debe tener indice en `orders(customer_id)`, porque es la columna usada en el `JOIN`.

Ejemplo:

```sql
CREATE INDEX idx_customers_country_id ON customers(country, customer_id);
CREATE INDEX idx_orders_customer_id ON orders(customer_id);
```

Si la consulta siempre devuelve las mismas columnas, podria evaluarse un indice compuesto o covering index, dependiendo del motor de base de datos.

2. Revisar el plan de ejecucion

Usaria `EXPLAIN PLAN` o la herramienta equivalente del motor para validar si la consulta esta haciendo full table scan, hash join, nested loop costoso o si esta usando indices. Con base en el plan se ajustan indices, estadisticas y estrategia de join.

3. Actualizar estadisticas

En tablas grandes, estadisticas desactualizadas pueden llevar al optimizador a escoger un mal plan. Se deben actualizar estadisticas de `orders` y `customers`, especialmente despues de cargas masivas.

4. Particionamiento

Si `orders` tiene 10 millones de registros y la consulta suele filtrar por fechas en escenarios reales, particionaria `orders` por `order_date`. Si el filtro por pais es muy frecuente y estable, tambien podria evaluarse particionamiento o materializacion por pais, aunque normalmente se empezaria por indices y plan de ejecucion.

5. Vista materializada o tabla agregada

Si la consulta es muy frecuente y el dato no necesita estar en tiempo real, crearia una vista materializada con pedidos de clientes por pais. Esto reduce el costo del join repetitivo, a cambio de administrar refrescos.

6. Evitar traer columnas innecesarias y paginar

Para pantallas o reportes, agregaria paginacion y filtros adicionales como rango de fechas. Aunque la consulta actual no usa `SELECT *`, sigue siendo importante limitar resultados cuando el volumen de pedidos de Mexico sea alto.

## Modulo 4 - Git y GitHub

Usaria `git cherry-pick`, porque necesito traer un commit especifico desde `main` hacia `feature/new-login` sin incorporar el resto de cambios de `main`.

Pasos:

```bash
git checkout feature/new-login
git fetch origin
git log origin/main --oneline
git cherry-pick <sha-del-commit-de-seguridad>
```

Si hay conflictos:

```bash
git status
# resolver conflictos
git add .
git cherry-pick --continue
```

Justificacion:

`cherry-pick` aplica en mi rama el cambio puntual identificado por su hash. Es mejor que hacer `merge main` o `rebase main` en este caso, porque esas estrategias traerian mas commits de `main`, y el requerimiento es incorporar solo el fix critico de seguridad.

Despues ejecutaria pruebas automatizadas y abriria/pusharia la rama actualizada:

```bash
git push origin feature/new-login
```

## Modulo 5 - Liderazgo Tecnico y Gestion

### 1. Cinco prioridades en las primeras 2 semanas

1. Estabilizar produccion e incidentes criticos

Revisaria los 10 incidentes del ultimo mes, clasificaria causas raiz, impacto y recurrencia. Priorizaria los defectos que afectan disponibilidad, seguridad, datos o procesos criticos del negocio.

2. Definir un plan de deuda tecnica enfocado

No intentaria resolver el 40% de deuda de una vez. Identificaria la deuda que mas contribuye a incidentes, lentitud de entrega o riesgo operativo. La convertiria en backlog tecnico priorizado.

3. Proteger la entrega de 3 semanas con alcance realista

Negociaria con negocio un MVP claro, criterios de aceptacion y riesgos. Separaria lo indispensable de lo deseable para entregar valor sin comprometer estabilidad.

4. Establecer estandares minimos de ingenieria

Definiria reglas obligatorias de code review, pruebas, ramas, calidad estatica, manejo de errores, logging y despliegue.

5. Acompanamiento tecnico a juniors

Asignaria mentores, pairing en tareas acotadas y plan de aprendizaje enfocado en las brechas mas urgentes. Evitaria asignarles tareas criticas sin soporte.

### 2. Organizacion del equipo

Dividiria el equipo en frentes de trabajo:

- Frente de estabilidad: 2 o 3 desarrolladores senior/mid enfocados en incidentes, bugs criticos y deuda que impacta produccion.
- Frente de funcionalidad: 3 o 4 desarrolladores enfocados en el MVP comprometido con negocio.
- Frente de calidad y habilitacion: rotativo, responsable de estandares, automatizacion, revisiones y soporte a juniors.

Tambien aplicaria:

- Code review obligatorio con al menos un aprobador.
- Pair programming para tareas complejas o para formar juniors.
- Refinamiento tecnico antes de implementar.
- Daily corta enfocada en bloqueos.
- Limite de trabajo en progreso para evitar muchas tareas abiertas.
- Definition of Done comun para todo el equipo.

### 3. Metricas para evaluar desempeno

Metricas tecnicas:

- Numero de incidentes por semana/mes.
- MTTR: tiempo medio de recuperacion.
- Tasa de errores en produccion.
- Cobertura de pruebas en servicios criticos.
- Defectos escapados a produccion.
- Tiempo de ciclo desde inicio de desarrollo hasta despliegue.
- Lead time de cambios.
- Frecuencia de despliegue.
- Porcentaje de PRs con review.
- Tiempo promedio de revision de PR.

Metricas de calidad:

- Deuda tecnica priorizada vs resuelta.
- Complejidad ciclomativa en componentes criticos.
- Vulnerabilidades abiertas por severidad.
- Cumplimiento de Definition of Done.

Metricas de producto/equipo:

- Cumplimiento de compromisos del sprint.
- Bloqueos recurrentes.
- Capacidad real del equipo.
- Satisfaccion del negocio con entregas.

### 4. Practicas tecnicas obligatorias

- Pull requests obligatorios.
- Code review con checklist.
- Pruebas unitarias para reglas de negocio.
- Pruebas de integracion para endpoints e integraciones criticas.
- Analisis estatico de codigo.
- Pipeline CI con build, tests y validaciones.
- Manejo estandar de errores y excepciones.
- Logs estructurados con correlationId.
- Documentacion minima de APIs con OpenAPI.
- Definition of Done.
- Convenciones de ramas y commits.
- Retrospectivas tecnicas sobre incidentes importantes.

### 5. Gestion de presion del negocio

Primero haria visible el riesgo con datos: incidentes recientes, deuda en servicios clave, capacidad real y consecuencias de entregar sin calidad. Luego propondria alternativas:

- Definir un MVP entregable en 3 semanas.
- Separar alcance critico de funcionalidades secundarias.
- Reservar capacidad fija para estabilidad y deuda tecnica.
- Acordar criterios de aceptacion y no negociables de calidad.
- Entregar incrementalmente con demos frecuentes.
- Comunicar avances, riesgos y bloqueos de forma transparente.

No presentaria calidad y velocidad como opuestos. La posicion seria: podemos entregar rapido si reducimos alcance, automatizamos validaciones y protegemos los componentes criticos. Lo que no es viable es aumentar alcance, ignorar incidentes y mantener la misma fecha sin incrementar el riesgo operativo.
