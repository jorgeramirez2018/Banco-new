# Sistema de Gestión de Pólizas — BancoNew

Prototipo funcional de un sistema de pólizas de seguros para la banca seguros de **BancoNew**, construido con **Java 21 + Spring Boot 3.3** bajo **arquitectura hexagonal** (puertos y adaptadores) y preparado para ejecutarse en la nube.

Actividad 2 — *Orquestando Códigos: La Sinfonía de los Sistemas* — Arquitectura de Software.

---

## 1. Qué resuelve

BancoNew comercializa seguros a través de su banca digital, pero la lógica de pólizas está incrustada en el core bancario: cada cambio tarifario exige un despliegue del core y una caída del core deja sin servicio la venta de seguros. El sistema extrae ese dominio a un servicio autónomo que:

- publica un catálogo de productos de seguros por ramo,
- tarifica y emite pólizas con reglas actuariales propias de cada ramo,
- cobra las primas contra el core bancario mediante débito automático idempotente,
- suspende y rehabilita la cobertura según el estado de cartera,
- gestiona el ciclo completo de siniestros hasta el pago de la indemnización,
- renueva pólizas recalculando la prima.

## 2. Arquitectura

La regla de dependencia apunta siempre hacia adentro: el dominio no conoce Spring, ni JPA, ni HTTP.

```
polizas-banconew
├── polizas-domain          Java puro. Agregados, objetos de valor, reglas y eventos.
├── polizas-application     Casos de uso y puertos (in/out). Solo depende del dominio.
├── polizas-infrastructure  Adaptadores REST, JPA, core bancario, eventos, configuración.
└── polizas-bootstrap       Ensamblado ejecutable de Spring Boot.
```

La separación está **forzada por Maven**: `polizas-domain` no declara ninguna dependencia, por lo que es imposible importar Spring desde el dominio aunque se quiera. Esto convierte la disciplina arquitectónica en una restricción del compilador y no en un acuerdo verbal.

![Arquitectura hexagonal](docs/uml/06-arquitectura-hexagonal.png)

### Puertos principales

| Puerto | Tipo | Adaptador |
|---|---|---|
| `CotizarPolizaUseCase`, `EmitirPolizaUseCase`, `DebitarPrimaUseCase`, `ReportarSiniestroUseCase` | Entrada | Controladores REST |
| `PolizaRepositoryPort`, `ClienteRepositoryPort`, `PagoPrimaRepositoryPort`, `SiniestroRepositoryPort` | Salida | JPA sobre PostgreSQL / H2 |
| `ProductoSeguroRepositoryPort` | Salida | JPA + caché (Cache-Aside) |
| `CoreBancarioPort` | Salida | REST con Circuit Breaker, Retry y Timeout, o simulador |
| `NotificacionPort` | Salida | Log en el prototipo, proveedor real en producción |
| `PublicadorEventosPort` | Salida | Eventos de Spring, sustituible por Kafka |
| `GestorTransaccional` | Salida | `TransactionTemplate` |

## 3. Patrones de diseño aplicados

| Patrón | Dónde | Por qué |
|---|---|---|
| Puertos y Adaptadores | Todo el sistema | Aísla el negocio de la tecnología |
| Strategy | `CalculadoraPrima*` | Un algoritmo de tarifa por ramo, sin condicionales |
| Template Method | `CalculadoraPrimaBase` | Fija el esqueleto del cálculo y delega el factor de riesgo |
| Factory | `PolizaFactory` | Ensambla pólizas y planes de cuotas consistentes |
| Repository | `*RepositoryPort` | Persistencia como detalle sustituible |
| Adapter | `CoreBancarioRestAdapter`, `CoreBancarioSimuladorAdapter` | Dos implementaciones del mismo contrato |
| DTO + Mapper | `application/dto`, `PersistenceMapper` | El modelo de dominio no viaja por la red ni por el ORM |
| Observer / eventos de dominio | `EventoDominio`, `AuditoriaEventosListener` | Auditoría y notificaciones desacopladas |
| Circuit Breaker, Retry, Timeout | Adaptador del core bancario | Un core caído no tumba el servicio de pólizas |
| Cache-Aside | `ProductoPersistenceAdapter` | El catálogo se lee en cada cotización y cambia poco |
| Idempotencia | `DebitarPrimaUseCase` | Un reintento nunca genera un segundo débito |
| External Configuration Store | `CoreBancarioProperties`, ConfigMap y Secret | La configuración viaja fuera del artefacto |
| Health Endpoint Monitoring | Actuator + probes de Kubernetes | El orquestador sabe cuándo un pod sirve tráfico |

## 4. Cómo ejecutarlo

### Opción A — local con H2 en memoria

```bash
mvn clean verify
mvn -pl polizas-bootstrap spring-boot:run
```

- API: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Consola H2: `http://localhost:8080/h2-console`
- Salud: `http://localhost:8080/actuator/health`

### Opción B — Docker Compose con PostgreSQL

```bash
docker compose up --build
```

### Opción C — Kubernetes

```bash
kubectl apply -f k8s/
kubectl -n banconew rollout status deploy/polizas-api
```

Los manifiestos incluyen ConfigMap, Secret, probes de arranque, vida y disponibilidad, HPA de 3 a 12 réplicas por CPU y PodDisruptionBudget.

## 5. Recorrido de demostración

```bash
# 1. Registrar el cliente
curl -X POST http://localhost:8080/api/v1/clientes -H "Content-Type: application/json" -d '{
  "tipoDocumento": "CEDULA_CIUDADANIA", "numeroDocumento": "1020304050",
  "nombreCompleto": "Ana Maria Gomez", "correo": "ana.gomez@banconew.com",
  "fechaNacimiento": "1990-05-20", "cuentaBancaria": "1234567890", "segmento": "PREFERENTE" }'

# 2. Consultar el catálogo
curl http://localhost:8080/api/v1/productos

# 3. Cotizar
curl -X POST http://localhost:8080/api/v1/polizas/cotizaciones -H "Content-Type: application/json" -d '{
  "clienteId": "<ID_CLIENTE>", "codigoProducto": "VID-001", "sumaAsegurada": 100000000,
  "formaPago": "DEBITO_AUTOMATICO", "periodicidad": "MENSUAL", "factores": {"fumador": "false"} }'

# 4. Emitir
curl -X POST http://localhost:8080/api/v1/polizas/<ID_POLIZA>/emision

# 5. Cobrar la primera cuota de forma idempotente (repetir el mismo comando no duplica el débito)
curl -X POST http://localhost:8080/api/v1/polizas/<ID_POLIZA>/pagos \
  -H "Idempotency-Key: cobro-001" -H "Content-Type: application/json" -d '{"numeroCuota": 1}'

# 6. Reportar un siniestro
curl -X POST http://localhost:8080/api/v1/siniestros -H "Content-Type: application/json" -d '{
  "polizaId": "<ID_POLIZA>", "fechaOcurrencia": "2026-08-17",
  "descripcion": "Incapacidad total y permanente", "montoReclamado": 40000000 }'
```

## 6. API

| Método | Ruta | Descripción |
|---|---|---|
| POST | `/api/v1/clientes` | Registra el tomador y valida su cuenta en el core |
| GET | `/api/v1/clientes/{id}` | Consulta un cliente |
| GET | `/api/v1/productos` | Catálogo de productos activos |
| POST | `/api/v1/polizas/cotizaciones` | Tarifica y crea la póliza en estado COTIZADA |
| POST | `/api/v1/polizas/{id}/emision` | Emite y genera el plan de cuotas |
| GET | `/api/v1/polizas/{id}` | Consulta una póliza |
| GET | `/api/v1/polizas?clienteId=&numero=` | Busca pólizas |
| POST | `/api/v1/polizas/{id}/cancelacion` | Cancela con motivo |
| POST | `/api/v1/polizas/{id}/renovacion` | Genera la póliza sucesora |
| POST | `/api/v1/polizas/{id}/pagos` | Debita una cuota. Exige `Idempotency-Key` |
| GET | `/api/v1/polizas/{id}/pagos` | Plan de cuotas |
| POST | `/api/v1/siniestros` | Radica el aviso de siniestro |
| GET | `/api/v1/siniestros/{id}` | Consulta el caso |
| POST | `/api/v1/siniestros/{id}/analisis` | Envía a análisis |
| POST | `/api/v1/siniestros/{id}/decision` | Aprueba o rechaza |
| POST | `/api/v1/siniestros/{id}/pago` | Abona la indemnización |

Códigos de error: `400` validación, `404` recurso inexistente, `409` transición de estado inválida, `422` regla de negocio.

## 7. Pruebas

```bash
mvn verify          # unitarias + integración + reporte JaCoCo
```

- **Dominio**: reglas de `Poliza`, aritmética de `Dinero`, estrategias de prima.
- **Aplicación**: caso de uso de débito con dobles de prueba, incluida la idempotencia y la suspensión por mora.
- **Integración**: flujo extremo a extremo sobre H2 con `MockMvc`.

## 8. Diagramas

| Diagrama | Archivo |
|---|---|
| Casos de uso | `docs/uml/01-casos-de-uso.png` |
| Clases | `docs/uml/02-clases.png` |
| Secuencia — emisión | `docs/uml/03-secuencia-emision.png` |
| Secuencia — siniestro | `docs/uml/04-secuencia-siniestro.png` |
| Despliegue | `docs/uml/05-despliegue.png` |
| Vista hexagonal | `docs/uml/06-arquitectura-hexagonal.png` |

Las fuentes `.mmd` son editables y se regeneran con `mmdc -i archivo.mmd -o archivo.png`.

## 9. Modo del core bancario

| Valor de `CORE_BANCARIO_MODO` | Adaptador activo |
|---|---|
| `simulado` (por defecto) | `CoreBancarioSimuladorAdapter`, sin dependencias externas |
| `rest` | `CoreBancarioRestAdapter` con Circuit Breaker y Retry contra `CORE_BANCARIO_URL` |

Reglas del simulador: las cuentas terminadas en `0000` figuran inactivas y el saldo se deriva de los últimos cuatro dígitos, de modo que las demostraciones son reproducibles.

## 10. Deuda técnica reconocida

- El esquema se genera con `ddl-auto: update`. En producción debe migrarse a Flyway o Liquibase con versionado de scripts.
- La autenticación se delega al API Gateway. El prototipo no implementa OAuth2 a nivel de servicio.
- La caché es local al pod. En el clúster debe apuntar a Redis para ser coherente entre réplicas.
- Los eventos se publican en memoria. La salida a Kafka exige el patrón Outbox para garantizar la entrega.
