# Banco

API REST en Spring Boot para gestionar clientes, cuentas y movimientos, y generar el estado de cuenta de un cliente.

## Alcance

Perfil **Junior**: F1, F2 y F3 obligatorias. También incluye F4, F5 y F6.

| | Funcionalidad |
|---|---|
| F1 | CRUD de `/clientes`, `/cuentas` y `/movimientos` |
| F2 | Los movimientos actualizan el saldo y quedan registrados |
| F3 | Un retiro sin saldo responde `400` con `"Saldo no disponible"` |
| F4 | Estado de cuenta: `/reportes?clienteId=&fecha=inicio,fin` |
| F5 | Prueba unitaria de la entidad `Cliente` |
| F6 | Prueba de integración del flujo completo |

## Ejecutar

Requiere Java 21+. Maven no es necesario: el proyecto incluye `mvnw`.

```bash
# Local con base en memoria H2
./mvnw spring-boot:run -Dspring-boot.run.profiles=local

# Pruebas
./mvnw test
```

En Windows usar `mvnw.cmd`.

- API: `http://localhost:8080/api`
- Swagger: `http://localhost:8080/api/swagger-ui.html`

Para usar PostgreSQL: ejecutar `BaseDatos.sql` sobre una base `banco` y arrancar sin perfil. La conexión se configura con `DB_URL`, `DB_USERNAME` y `DB_PASSWORD`.

### Con Docker

`docker-compose.yml` levanta la API y PostgreSQL. La base se inicializa con `BaseDatos.sql`.

```bash
docker compose up --build    # iniciar
docker compose down -v       # detener y borrar los datos
```

## Endpoints

| Recurso | Operaciones |
|---|---|
| `/clientes` | `POST`, `GET`, `GET /{clienteId}`, `PUT`, `PATCH`, `DELETE` |
| `/cuentas` | `POST`, `GET [?clienteId=]`, `GET /{numeroCuenta}`, `PUT`, `PATCH`, `DELETE` |
| `/movimientos` | `POST`, `GET [?numeroCuenta=]`, `GET /{id}`, `PUT`, `DELETE` |
| `/reportes` | `GET ?clienteId=mmontalvo&fecha=2022-02-01,2022-02-28` |

En los movimientos, un valor positivo es un depósito y uno negativo es un retiro.

## Verificación con Postman

Importar `postman/Banco.postman_collection.json` y ejecutar la colección en orden sobre una base vacía. Reproduce los casos de uso del enunciado y valida cada respuesta.

## Decisiones de diseño

- **Reglas de saldo en la entidad `Cuenta`.** Así ningún servicio puede alterar el saldo sin validarlo. El tipo de movimiento se deriva del signo del valor.
- **Saldo inicial y saldo disponible por separado.** El estado de cuenta necesita ambos, y cada movimiento guarda el saldo resultante como historial.
- **Bloqueo pesimista al registrar movimientos.** Evita que dos retiros simultáneos lean el mismo saldo.
- **Solo se corrige o reversa el último movimiento.** Modificar uno intermedio rompería los saldos de los siguientes.
- **Errores con un formato único.** `400` para validación y negocio, `404` para recursos inexistentes, `409` para duplicados.
- **Contraseñas con BCrypt.** Nunca se devuelven en las respuestas.
- **`BaseDatos.sql` como fuente del esquema.** Hibernate solo lo valida, y una prueba garantiza que coincide con las entidades.
