# java-api

API HTTP mínima en Java 21, sin framework web. Es un piloto del [DevOps Framework](https://github.com/solutionserj-tech/devops-framework): comprueba el CI centralizado con Maven, pruebas de integración y cobertura.

## Endpoints

| Método y ruta | Descripción |
|---|---|
| `GET /health` | Estado del servicio |
| `GET /tasks` | Lista las tareas |
| `POST /tasks` | Crea una tarea: `{"title": "..."}` |
| `POST /tasks/{id}/complete` | Marca una tarea como completada |

Las tareas se guardan en memoria y se pierden al reiniciar.

## Desarrollo

Requiere Java 21. Maven se descarga solo con el wrapper (`mvnw.cmd` en Windows).

```bash
./mvnw compile exec:java   # puerto 8080, o el de la variable PORT
```

| Comando | Qué hace |
|---|---|
| `./mvnw checkstyle:check` | Lint, con las reglas de `checkstyle.xml` |
| `./mvnw test` | Pruebas unitarias (`*Test`) |
| `./mvnw verify` | Además, pruebas contra el servidor HTTP (`*IT`) |

## CI

`.github/workflows/ci.yml` solo llama al workflow central, y `.devops/config.yml` lo configura. La cobertura mínima (80 %) la fija el framework y se mide con las pruebas unitarias. `ApiServer`, que solo conecta la API con el servidor HTTP, queda fuera: la cubren las pruebas de integración.

El workflow usa la versión exacta `@v0.4.0` del framework. El tag `@v1` llegará con `v1.0.0`.
