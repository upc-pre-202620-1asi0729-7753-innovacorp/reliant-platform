# Architecture Decision Records (ADRs)

## ADR-0009: Entidades hijas persistidas con su propia PersistenceEntity y mapeadas por el assembler del agregado

**Estado:** Aceptado

### Contexto
El agregado HvofSystem contiene entidades hijas como HvofSubsystem y Controller.
Estas entidades tienen información propia y necesitan persistirse en tablas independientes,
pero su ciclo de vida depende del agregado HvofSystem.

### Decisión
Cada entidad hija tendrá su propia clase PersistenceEntity en infraestructura,
dentro de `infrastructure.persistence.jpa.entities`.

La relación con HvofSystem se representa mediante una relación JPA ManyToOne,
mientras que HvofSystem mantiene las colecciones de sus entidades hijas.

El assembler de persistencia del agregado será responsable de convertir
las entidades del dominio y sus entidades de persistencia.

La persistencia de las entidades hijas se realizará mediante cascada desde
el agregado HvofSystem.

### Consecuencias
- Se mantiene la separación entre dominio e infraestructura.
- Las entidades del dominio no dependen de anotaciones JPA.
- Las entidades hijas se guardan junto con el agregado.
- El agregado conserva el control de las operaciones sobre sus entidades hijas.

---

## ADR-0010: Reglas de bandas en el Value Object ParameterBands compartido vía ACL con Process Monitoring

**Estado:** Aceptado

### Contexto
Los parámetros de una receta contienen valores que representan límites de seguridad,
advertencia y operación nominal.

Process Monitoring necesita interpretar estas bandas para supervisar
los valores del proceso.

Duplicar las reglas de validación en diferentes contextos puede generar
inconsistencias.

### Decisión
Las reglas de orden y consistencia de las bandas se encapsulan en el
Value Object `ParameterBands`.

El contexto Equipment mantiene la responsabilidad sobre la definición
y validación de las bandas de los parámetros de las recetas.

Cuando Process Monitoring necesite utilizar esta información,
la comunicación entre ambos contextos se realizará mediante una
Anti-Corruption Layer (ACL).

La ACL adapta la información entre los modelos de ambos contextos,
evitando que uno dependa directamente del modelo interno del otro.

### Consecuencias
- Las reglas de las bandas se mantienen centralizadas en el Value Object.
- Se evita duplicar las reglas de validación.
- Process Monitoring utiliza la información mediante una adaptación explícita.
- Se conserva la independencia de los modelos de ambos bounded contexts.

---

## ADR-0011: Transiciones como sub-recursos (/publication) con 422 para violaciones de regla

**Estado:** Aceptado

### Contexto
Una receta tiene un ciclo de vida con estados DRAFT, ACTIVE y RETIRED.
La publicación de una receta representa una transición de estado
que debe respetar reglas de negocio.

Modificar directamente el atributo status desde un endpoint genérico
no expresa claramente la operación de negocio.

### Decisión
La publicación de una receta se expone como un sub-recurso:

`PATCH /api/v1/recipes/{id}/publication`

La operación no necesita un body: el endpoint representa explícitamente
la intención de publicar la receta.

Cuando una transición no cumple las reglas de negocio,
la API responde con HTTP 422 (Unprocessable Entity).

Los errores de validación de datos y los recursos inexistentes
mantienen sus códigos HTTP correspondientes.

### Consecuencias
- Las operaciones de negocio se expresan mediante endpoints específicos.
- Se evita modificar directamente el estado desde el cliente.
- Las violaciones de reglas de negocio se diferencian de los errores de validación.
- La API comunica claramente las transiciones permitidas.

- La API comunica claramente las transiciones permitidas.
---

## ADR-0012: Eventos de integración como lenguaje publicado entre bounded contexts; las fachadas ACL solo consultan

**Estado:** Aceptado

### Contexto
Varios hechos de un contexto interesan a otro: una organización proveedora que se registra
necesita sus reglas de diagnóstico y una suscripción de prueba; una sesión de spray que inicia
debe quedar enlazada a su orden de recuperación; una minera que se registra como Asset Owner
debe ver los clientes que sus proveedores ya registraron con su RUC.

Hasta la release 1.0.0 estos efectos se resolvían de dos formas poco explícitas: llamadas de
escritura a través de la fachada ACL (`linkSessionToRecuperation`) y sembrado perezoso dentro de
consultas (`GET /fault-rules` sembraba las reglas por defecto).

### Decisión
Cada contexto publica sus hechos como **eventos de integración** en `<contexto>.interfaces.events`
(`OrganizationRegisteredIntegrationEvent`, `SpraySessionStartedIntegrationEvent`,
`OutOfBandReadingIntegrationEvent`), con campos planos y sin tipos del dominio emisor.

El flujo es siempre el mismo:
1. El agregado registra un evento de dominio interno (`OrganizationRegisteredEvent`).
2. El adaptador de repositorio lo publica tras persistir (`DomainEventPublisher`).
3. Un handler de aplicación del mismo contexto lo traduce al evento de integración y lo republica.
4. Los handlers de otros contextos (`application.internal.eventhandlers`) reaccionan con un comando
   idempotente y nunca lanzan: un fallo se registra en el log, no deshace la operación que lo originó.
   `OrganizationRegisteredIntegrationEvent` tiene hoy tres consumidores: Fault Diagnosis (reglas FESA),
   Traceability (vínculo de clientes por RUC) y Billing (suscripción de prueba de 30 días).

Las **fachadas ACL** (`<contexto>.interfaces.acl.*ContextFacade`) quedan reservadas a consultas
síncronas con primitivos y centinelas (`0L`, `""`); el consumidor las envuelve en un
`application.internal.outboundservices.acl.External*Service` que convierte los centinelas en `Optional`.
`IamContextFacade` se añade para resolver la organización Asset Owner por RUC.

### Consecuencias
- Ningún contexto importa `*.domain` de otro: solo `interfaces.events` e `interfaces.acl`.
- Los handlers con el mismo nombre simple en distintos contextos llevan nombre de bean explícito.
- La entrega es síncrona y en el mismo proceso (bus de eventos de Spring); no hay broker ni outbox.
- Las consultas dejan de tener efectos secundarios: la restauración de reglas por defecto es un
  comando explícito (`POST /api/v1/fault-rules/defaults`).

---

## ADR-0013: Las guardas de validación del dominio lanzan claves de mensaje localizables

**Estado:** Aceptado

### Contexto
Los value objects, entidades y agregados validan sus invariantes lanzando `IllegalArgumentException`.
Hasta la release 1.0.0 el mensaje era una frase en inglés que llegaba tal cual al cliente dentro del
`ProblemDetail`, aunque la API ya localizaba los demás mensajes por `Accept-Language`.

### Decisión
Las guardas lanzan una **clave del bundle** `messages` (`validation.<concepto>.<regla>`, por ejemplo
`validation.ruc.format`) en lugar de una frase. `ProblemDetailFromApplicationErrorAssembler` y
`GlobalExceptionHandler` resuelven la clave con el locale de la petición (inglés por defecto, español
soportado) y, si el texto no es una clave conocida, lo dejan tal cual. El `detail` de los errores de
validación y de regla de negocio incorpora ese texto (`Validation failed: <detalle localizado>`).

### Consecuencias
- El dominio no contiene texto de presentación y sigue sin depender de Spring.
- Añadir un idioma es añadir un `messages_<lang>.properties`.
- Las pruebas unitarias del dominio comparan claves, no frases.

---

## ADR-0014: Billing como bounded context propio, con catálogo sembrado y una sola suscripción activa

**Estado:** Aceptado

### Contexto
La web application ya ofrecía *Plans* y *Subscription* contra un API simulado; el platform no tenía el
contexto. Los planes (Operator para proveedores, Asset Owner para mineras) son parte de la propuesta
de valor publicada en la landing page.

### Decisión
Se añade el contexto `billing` con dos agregados: `Plan` (catálogo sembrado en `ApplicationReadyEvent`,
un plan por segmento, idempotente) y `Subscription` (una organización tiene como máximo una suscripción
`ACTIVE`; suscribirse a otro plan cancela la vigente). El plan debe servir al segmento de la organización
(`PlanType.forOrganizationType`), que se toma del usuario autenticado; ningún endpoint recibe el id de
organización por parámetro. Al registrarse una organización, Billing reacciona al
`OrganizationRegisteredIntegrationEvent` creando una suscripción de prueba de 30 días.

### Consecuencias
- `GET /api/v1/plans`, `GET /api/v1/plans/{id}`, `GET/POST /api/v1/subscriptions`, `GET /api/v1/subscriptions/{id}`.
- No hay pasarela de pago: la suscripción registra el contrato, no el cobro.
- La expiración por fecha queda como regla de lectura (`endDate`); un proceso programado podrá marcar `EXPIRED` más adelante.
