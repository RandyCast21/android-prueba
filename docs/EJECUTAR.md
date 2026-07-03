# Ejecutar el proyecto

## Requisitos

- **Docker** (para Oracle XE).
- **JDK 17+** (el backend usa Java 21; sirve el JBR que trae Android Studio).
- **Android Studio** (para los clientes; incluye Gradle y el SDK).

No hace falta instalar Maven ni Gradle aparte: ambos usan *wrapper* (`./mvnw`, `./gradlew`).

---

## 1. Base de datos (Oracle XE)

Desde la raíz del repo:
```bash
docker compose up -d
```
Espera a que el contenedor quede `healthy` (~1–2 min la primera vez):
```bash
docker ps            # STATUS debe decir "(healthy)"
```
Datos por defecto: usuario `catalogo`, password `catalogo`, servicio `XEPDB1`, puerto `1521`.

Para apagar (conservando los datos): `docker compose stop`.
Para borrar todo (incluyendo datos): `docker compose down -v`.

---

## 2. Backend (Spring Boot)

```bash
cd backend
./mvnw spring-boot:run
```
Al arrancar, **Flyway** crea el esquema, los procedimientos PL/SQL y los datos de ejemplo automáticamente.

Comprobaciones:
- API: http://localhost:8080/api/peliculas
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

Empaquetar un JAR ejecutable:
```bash
./mvnw clean package
java -jar target/backend-0.0.1-SNAPSHOT.jar
```

### Variables de entorno (para apuntar a otra base, p. ej. Oracle Cloud)
| Variable | Valor por defecto |
|----------|-------------------|
| `DB_URL` | `jdbc:oracle:thin:@localhost:1521/XEPDB1` |
| `DB_USER` | `catalogo` |
| `DB_PASSWORD` | `catalogo` |
| `SERVER_PORT` | `8080` |

---

## 3. Clientes Android

Abre **una** de las carpetas en Android Studio (`File > Open`):
- `android-compose/` — Kotlin + Jetpack Compose
- `android-legacy/` — Java + XML

Luego: espera el *Gradle sync*, elige un emulador (o dispositivo) y pulsa **Run ▶**.

O por línea de comandos (genera el APK de debug):
```bash
cd android-compose   # o android-legacy
./gradlew assembleDebug
# APK en app/build/outputs/apk/debug/app-debug.apk
```

### ⚠️ URL del backend desde el emulador
El emulador de Android **no** ve `localhost` como tu PC. Por eso ambos clientes usan
`http://10.0.2.2:8080/` (definido en `BASE_URL` en el `build.gradle.kts` de cada app),
que es el alias del `localhost` del host desde el emulador.

- **Dispositivo físico**: cambia `BASE_URL` por `http://<IP-de-tu-PC>:8080/` y asegúrate de estar en la misma red.
- El tráfico va por HTTP en claro; ya está habilitado con `usesCleartextTraffic="true"` (solo para desarrollo).

---

## 4. Orden recomendado para la demo

1. `docker compose up -d` y esperar `healthy`.
2. `cd backend && ./mvnw spring-boot:run`.
3. Abrir Swagger y mostrar los endpoints (incluidos los de PL/SQL).
4. Ejecutar `android-compose` en el emulador → recorrer Lista → Detalle → Crear/Editar.
5. Ejecutar `android-legacy` → **la misma app**, para contrastar XML vs Compose.

---

## 5. Despliegue gratis (opcional)

El proyecto corre 100% local sin costo. Para publicarlo con URL pública y coste ~0:

- **Base de datos**: [Oracle Cloud — Autonomous Database (Always Free)](https://www.oracle.com/cloud/free/). Descarga el *wallet* y ajusta `DB_URL`/credenciales.
- **Backend**: una VM **Ampere A1 (Always Free)** de Oracle Cloud, o el plan gratuito de **Render**/**Koyeb** (con arranque en frío). Empaqueta con `./mvnw clean package` y ejecuta el JAR, o dockeriza.
- **Clientes Android**: publica los APK en *GitHub Releases* y añade capturas/GIFs de ambas apps al README para la comparación XML vs Compose.

> Nota: los clientes Android no se "despliegan a web". Si se quisiera una demo web del UI moderno, Compose Multiplatform (Web/WASM) permitiría exportar la UI a un sitio estático gratuito (GitHub Pages), como extensión futura.
