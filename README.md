# API de Gestion de Polizas

Proyecto Spring Boot para la prueba tecnica de Desarrollador TI/Senior.

## Stack

- Java 11
- Spring Boot 2.7.18
- Spring Web
- Spring Data JPA
- H2 en memoria
- Maven
- OpenAPI/Swagger

## Reglas implementadas

- `GET /polizas`: lista polizas por `tipo` y `estado`.
- `GET /polizas/{id}/riesgos`: lista riesgos de una poliza.
- `POST /polizas/{id}/renovar`: incrementa canon por IPC, recalcula prima y cambia estado a `RENOVADA`.
- `POST /polizas/{id}/cancelar`: cancela la poliza y todos sus riesgos.
- `POST /polizas/{id}/riesgos`: agrega riesgos solo a polizas `COLECTIVA`.
- `POST /riesgos/{id}/cancelar`: cancela un riesgo.
- `POST /core-mock/evento`: registra en logs el intento de envio al CORE.
- Todas las peticiones requieren header `x-api-key: 123456`.

## Ejecutar

```bash
mvn spring-boot:run
```

La API queda disponible en:

```text
http://localhost:8080
```

Swagger:

```text
http://localhost:8080/swagger-ui/index.html
```

Consola H2:

```text
http://localhost:8080/h2-console
```

Datos H2:

```text
JDBC URL: jdbc:h2:mem:polizasdb
User: sa
Password: <vacio>
```

## Ejecutar pruebas

```bash
mvn test
```

## Ejemplos curl

Listar polizas:

```bash
curl -H "x-api-key: 123456" "http://localhost:8080/polizas"
```

Filtrar colectivas activas:

```bash
curl -H "x-api-key: 123456" "http://localhost:8080/polizas?tipo=COLECTIVA&estado=ACTIVA"
```

Listar riesgos:

```bash
curl -H "x-api-key: 123456" "http://localhost:8080/polizas/2/riesgos"
```

Renovar poliza con IPC de 9.28%:

```bash
curl -X POST -H "x-api-key: 123456" -H "Content-Type: application/json" \
  -d "{\"ipc\":9.28}" \
  "http://localhost:8080/polizas/1/renovar"
```

Cancelar poliza:

```bash
curl -X POST -H "x-api-key: 123456" "http://localhost:8080/polizas/2/cancelar"
```

Agregar riesgo a poliza colectiva:

```bash
curl -X POST -H "x-api-key: 123456" -H "Content-Type: application/json" \
  -d "{\"direccionInmueble\":\"Calle 50 #20-10\",\"arrendatario\":\"Sofia Mora\",\"arrendador\":\"Andres Gil\",\"canonMensual\":1300000}" \
  "http://localhost:8080/polizas/2/riesgos"
```

Cancelar riesgo:

```bash
curl -X POST -H "x-api-key: 123456" "http://localhost:8080/riesgos/1/cancelar"
```

CORE mock:

```bash
curl -X POST -H "x-api-key: 123456" -H "Content-Type: application/json" \
  -d "{\"evento\":\"ACTUALIZACION\",\"polizaId\":555}" \
  "http://localhost:8080/core-mock/evento"
```

## Estructura

```text
src/main/java/com/prueba/polizas
  config
  controller
  dto
  entity
  enums
  exception
  repository
  service
```

## Postman

Se incluye una coleccion de Postman para probar los endpoints principales:

```text
postman/Polizas_API_Prueba_Tecnica.postman_collection.json
postman/Polizas_API_Local.postman_environment.json
```

Pasos:

1. Importar ambos archivos en Postman.
2. Seleccionar el environment `Polizas API Local`.
3. Ejecutar la aplicacion con `mvn spring-boot:run`.
4. Probar los requests de la coleccion.

Variables incluidas:

```text
baseUrl=http://localhost:8080
apiKey=123456
polizaIndividualId=1
polizaColectivaId=2
riesgoId=1
```
