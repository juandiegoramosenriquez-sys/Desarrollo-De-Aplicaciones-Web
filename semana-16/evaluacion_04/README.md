# Evaluación 04 - Sistema de Gimnasio con Microservicios

**Estudiante:** Juan Diego Ramos Enriquez · **Sección:** C
**Curso:** Desarrollo de Aplicaciones Web · Evaluación 04 · Proyecto N.° 14 (Socio, Plan, Membresía)

Continuación de la Evaluación 03 (semana 12). Los 3 microservicios del gimnasio ahora se registran en **Eureka**, se acceden por un **API Gateway**, se comunican con **OpenFeign** y toleran fallos con **Resilience4j**.

## 1. Arquitectura

```
                    Postman / Cliente
                           |
                  api-gateway (8080)
                           |  lb://nombre-en-eureka
        +------------------+------------------+
        |                  |                  |
 socio-service       plan-service      membresia-service
     (8081)             (8082)              (8083)
   bd_socio            bd_plan          bd_membresia
        ^                  ^                  |
        +------ OpenFeign + Circuit Breaker --+

           eureka-server (8761) registra a todos
```

| Proyecto | Puerto | Base de datos | Responsabilidad |
|---|---|---|---|
| `eureka-server` | 8761 | — | Registro y descubrimiento de servicios |
| `api-gateway` | 8080 | — | Única puerta de entrada, enruta por nombre de Eureka |
| `socio-service` | 8081 | `bd_socio` | CRUD de socios |
| `plan-service` | 8082 | `bd_plan` | CRUD de planes |
| `membresia-service` | 8083 | `bd_membresia` | CRUD de membresías, consulta a socio y plan con OpenFeign |

## 2. Tecnologías

| Herramienta | Versión |
|---|---|
| Java | 17 |
| Spring Boot | 3.5.3 |
| Spring Cloud | 2025.0.0 (Eureka, Gateway, OpenFeign, LoadBalancer) |
| Resilience4j | resilience4j-spring-boot3 (Circuit Breaker) |
| Persistencia | Spring Data JPA + Hibernate + MySQL (XAMPP) |
| Validación | Jakarta Validation (`@Valid`, `@NotBlank`, `@DecimalMin`…) |
| Pruebas | Postman |

## 3. Cómo ejecutar

1. Encender **MySQL en XAMPP** (puerto 3306, usuario `root` sin contraseña). Las bases se crean solas (`createDatabaseIfNotExist=true`), o se puede ejecutar `crear_bases_datos.sql`.
2. Ejecutar en este orden (IntelliJ o `mvnw.cmd spring-boot:run` dentro de cada carpeta):

| Orden | Proyecto | Mensaje esperado |
|---|---|---|
| 1 | `eureka-server` | `Started Eureka Server` · puerto 8761 |
| 2 | `socio-service` | `Tomcat started on port 8081` |
| 3 | `plan-service` | `Tomcat started on port 8082` |
| 4 | `membresia-service` | `Tomcat started on port 8083` |
| 5 | `api-gateway` | `Netty started on port 8080` |

3. Abrir **http://localhost:8761** y comprobar que aparecen `SOCIO-SERVICE`, `PLAN-SERVICE`, `MEMBRESIA-SERVICE` y `API-GATEWAY`.
4. Importar en Postman `postman/evaluacion_04.postman_collection.json` y probar **siempre por el puerto 8080**.

También se puede usar `iniciar_servicios.bat`, que abre cada servicio en su propia consola.

**Si aparece "Unable to establish loopback connection":** agregar el VM option `-Djdk.net.unixdomain.tmpdir=C:/Users/Public/jtmp` (crear antes esa carpeta).

## 4. Perfiles dev y prod

| Valor | dev (por defecto) | prod |
|---|---|---|
| Base de datos | `jdbc:mysql://localhost:3306/bd_xxx` | variable `DB_URL` |
| Usuario / clave | `root` / vacío | `DB_USER` / `DB_PASSWORD` |
| `ddl-auto` | `update` | `update` |
| `show-sql` | `true` | `false` |
| Log | DEBUG | WARN |
| Puerto | fijo | variable `PORT` |
| Eureka | `http://localhost:8761/eureka` | variable `EUREKA_URL` |

Cambiar de perfil: `spring.profiles.active` en `application.yml` o `-Dspring.profiles.active=prod`.

## 5. Rutas del Gateway

```yaml
routes:
  - id: socio-service
    uri: lb://socio-service
    predicates:
      - Path=/api/socios/**
  - id: plan-service
    uri: lb://plan-service
    predicates:
      - Path=/api/planes/**
  - id: membresia-service
    uri: lb://membresia-service
    predicates:
      - Path=/api/membresias/**
```

`lb://` hace que el Gateway pregunte a Eureka dónde está el servicio, así que no se escribe ningún puerto interno.

## 6. Endpoints (por el Gateway, http://localhost:8080)

| Método | Ruta | Respuesta |
|---|---|---|
| GET / POST | `/api/socios` | 200 / 201, 400 |
| GET / PUT / DELETE | `/api/socios/{id}` | 200, 204, 400, 404 |
| GET / POST | `/api/planes` | 200 / 201, 400 |
| GET / PUT / DELETE | `/api/planes/{id}` | 200, 204, 400, 404 |
| GET / POST | `/api/membresias` | 200 / 201, 400, 404, 503 |
| GET / PUT / DELETE | `/api/membresias/{id}` | 200, 204, 400, 404 |
| GET | `/api/membresias/socio/{idSocio}` | 200, 404 |
| GET | `/api/membresias/{id}/detalle` | 200 (con datos de socio y plan, o fallback) |

## 7. OpenFeign

`membresia-service` tiene dos clientes que usan el **nombre registrado en Eureka**, no una URL:

```java
@FeignClient(name = "socio-service")
public interface SocioClient {
    @GetMapping("/api/socios/{id}")
    SocioDTO buscarSocio(@PathVariable("id") Long id);
}
```

Se usan al registrar o actualizar una membresía (para validar que el socio y el plan existan y estén ACTIVOS) y en `GET /api/membresias/{id}/detalle`, que devuelve la membresía con los datos completos del socio y del plan.

## 8. Resilience4j (Circuit Breaker + Fallback)

```java
@CircuitBreaker(name = "socioService", fallbackMethod = "socioFallback")
public SocioDTO buscarSocio(Long idSocio) { ... }

public SocioDTO socioFallback(Long idSocio, Throwable ex) {
    return new SocioDTO(idSocio, null, "Socio no disponible", "", null, "NO_DISPONIBLE");
}
```

| Configuración | Valor | Significado |
|---|---|---|
| `sliding-window-size` | 5 | Evalúa las últimas 5 llamadas |
| `minimum-number-of-calls` | 3 | Necesita al menos 3 llamadas para decidir |
| `failure-rate-threshold` | 50 | Con 50 % de fallas el circuito pasa a OPEN |
| `wait-duration-in-open-state` | 15s | Tiempo en OPEN antes de probar otra vez (HALF_OPEN) |
| `ignore-exceptions` | 404 | Un socio inexistente no cuenta como falla del servicio |

Comportamiento con `socio-service` apagado:
- `GET /api/membresias/{id}/detalle` → **200** con el socio "Socio no disponible" y el plan completo (la operación no se interrumpe).
- `POST /api/membresias` → **503** con mensaje claro (no se registra una membresía sin validar al socio).
- `GET http://localhost:8083/actuator/circuitbreakers` → `socioService` en **OPEN**.

Al volver a levantar `socio-service`, el circuito pasa a HALF_OPEN y luego a CLOSED, y el detalle vuelve a mostrar los datos reales.

## 9. Despliegue

Cada proyecto tiene un `Dockerfile` (compila con Maven y ejecuta con Java 17). Variables de entorno para producción:

| Servicio | Variables |
|---|---|
| eureka-server | `PORT` |
| api-gateway | `PORT`, `EUREKA_URL` |
| socio / plan / membresía | `PORT`, `EUREKA_URL`, `DB_URL`, `DB_USER`, `DB_PASSWORD` |

## 10. Entregables

| Entregable | Ubicación |
|---|---|
| Código de los 3 microservicios | `socio-service`, `plan-service`, `membresia-service` |
| Eureka Server | `eureka-server` |
| API Gateway | `api-gateway` |
| OpenFeign y Resilience4j | `membresia-service/client`, `services/*CircuitService.java`, `application.yml` |
| Script SQL | `crear_bases_datos.sql` |
| Colección Postman | `postman/evaluacion_04.postman_collection.json` |
| Capturas | `imagenes/` |

## 11. Conclusiones

1. Eureka elimina las direcciones fijas entre servicios. Cada microservicio se registra con su nombre al arrancar, y cuando uno se cae desaparece del panel, así se sabe en todo momento qué servicios están disponibles.
2. El API Gateway centraliza el acceso al sistema. Con lb:// y el nombre de Eureka, todas las peticiones entran por el puerto 8080 y el cliente no necesita conocer los puertos internos 8081, 8082 y 8083.
3. OpenFeign simplifica la comunicación entre microservicios. Basta con una interfaz con @FeignClient y @GetMapping para que membresia-service consulte a socio-service y plan-service, sin compartir tablas entre las bases de datos.
4. Resilience4j evita que la caída de un servicio tumbe todo el sistema. Con el Circuit Breaker y el fallback, el detalle de la membresía sigue respondiendo 200 aunque socio-service esté apagado, y el circuito se abre para no seguir llamando a un servicio caído.
5. Manejar bien las respuestas HTTP hace la API más clara. Los DTO con validaciones devuelven 400, los ID inexistentes 404 (aunque el 404 venga de otro servicio por Feign) y la falta de un servicio necesario 503, siempre con el mismo formato de error.
