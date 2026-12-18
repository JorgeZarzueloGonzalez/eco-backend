# 🎵 Eco Backend

**Eco Backend** es una aplicación Spring Boot que permite descargar música desde YouTube y procesarla automáticamente. La aplicación extrae el audio en formato MP3, gestiona metadatos y almacena las canciones en una base de datos PostgreSQL.

## 📋 Descripción

Eco Backend proporciona una API REST para:

- **Descargar música** desde YouTube usando URL
- **Procesar archivos de audio** (conversión a MP3, extracción de metadatos)
- **Gestionar una biblioteca musical** con metadatos
- **Gestionar álbumes** y sus portadas
- **Procesar listas de reproducción** de YouTube
- **Consultar artistas** y sus canciones

La aplicación utiliza herramientas como **yt-dlp** para descargar contenido y **ffmpeg** para el procesamiento de audio.

## 🛠️ Tecnologías

- **Java 25**
- **Spring Boot 4.2** (Web MVC + Data JPA + Validation)
- **Base de datos**: PostgreSQL
- **Procesamiento de audio**: ffmpeg, yt-dlp
- **Lectura de metadatos MP3**: mp3agic
- **Logs**: SLF4J + Logback
- **Tests**: JUnit 5, MockMvc y Testcontainers
- **Construcción**: Maven (incluye el wrapper `./mvnw`)

## 🚀 Desarrollo local

### Requisitos

- **JDK 25**
- **Docker** (para la base de datos y para los tests)
- **yt-dlp** y **ffmpeg** en el `PATH` (solo hacen falta para descargar música)

### 1. Arrancar PostgreSQL en el puerto 5432

```bash
docker run -d --name eco-db \
  -e POSTGRES_USER=eco \
  -e POSTGRES_PASSWORD=eco \
  -e POSTGRES_DB=eco \
  -p 5432:5432 \
  postgres:16-alpine
```

Si ya tienes un Postgres en el 5432 con usuario, contraseña y base de datos `eco`, sirve ese.

### 2. Arrancar la aplicación

```bash
./mvnw spring-boot:run
```

La API queda en `http://localhost:8080`. Hibernate crea las tablas al arrancar.

Por defecto los ficheros se guardan en `./music/raw/`, `./music/library/` y `./music/covers/`, relativos al directorio desde el que arrancas. **Por ahora esas carpetas hay que crearlas a mano:**

```bash
mkdir -p music/raw music/library music/covers
```

### Tests

```bash
./mvnw test
```

Los tests **no usan tu base de datos**: Testcontainers arranca un PostgreSQL temporal en Docker y lo borra al terminar. Solo necesitas tener Docker funcionando (`docker ps` sin `sudo`).

### Construir el `.jar` y la imagen Docker

```bash
./mvnw clean package
docker build -t eco-backend:latest .
```

## ⚙️ Configuración

Toda la configuración propia de la app está bajo el prefijo `eco` (clase `EcoProperties`) y **se valida al arrancar**: si falta una ruta, la aplicación no arranca.

Cualquier propiedad se puede sobrescribir con una variable de entorno. Spring relaciona `eco.storage.raw` con `ECO_STORAGE_RAW` automáticamente (*relaxed binding*).

| Variable | Descripción | Valor por defecto |
|----------|-------------|-------------------|
| `ECO_STORAGE_RAW` | Carpeta donde se descargan las canciones sin procesar | `./music/raw/` |
| `ECO_STORAGE_LIBRARY` | Carpeta donde se guardan las canciones procesadas | `./music/library/` |
| `ECO_STORAGE_COVERS` | Carpeta donde se guardan las portadas de los álbumes | `./music/covers/` |
| `DB_URL` | URL JDBC de PostgreSQL | `jdbc:postgresql://localhost:5432/eco` |
| `DB_USER` | Usuario de la base de datos | `eco` |
| `DB_PASS` | Contraseña de la base de datos | `eco` |

En la imagen Docker el directorio de trabajo es `/app`, así que las rutas por defecto quedan en `/app/music/...` (el `Dockerfile` ya crea esas carpetas).

### Ejemplo: ejecutar el contenedor

```bash
docker run -d \
  -e DB_URL=jdbc:postgresql://db-host:5432/eco \
  -e DB_USER=eco \
  -e DB_PASS=securepassword \
  -p 8080:8080 \
  -v /data/music/library:/app/music/library \
  -v /data/music/raw:/app/music/raw \
  -v /data/music/covers:/app/music/covers \
  jorgezarzuelo/eco-backend:latest
```

### Ejemplo: Docker Compose (PostgreSQL + backend)

```yaml
services:
  db:
    image: postgres:16-alpine
    restart: unless-stopped
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U eco -d eco"]
      interval: 5s
      timeout: 5s
      retries: 5
    environment:
      POSTGRES_USER: eco
      POSTGRES_PASSWORD: eco
      POSTGRES_DB: eco
    ports:
      - "5432:5432"
    volumes:
      - D:/docker/eco/data/postgres:/var/lib/postgresql/data

  eco-backend:
    image: jorgezarzuelo/eco-backend:latest
    restart: unless-stopped
    environment:
      DB_URL: jdbc:postgresql://db:5432/eco
      DB_USER: eco
      DB_PASS: eco
    ports:
      - "8080:8080"
    depends_on:
      db:
        condition: service_healthy
    volumes:
      - D:/docker/eco/data/music/library:/app/music/library
      - D:/docker/eco/data/music/raw:/app/music/raw
      - D:/docker/eco/data/music/covers:/app/music/covers
```

> ⚠️ Si usas **PostgreSQL 18** o superior, monta el volumen en `/var/lib/postgresql` (no en `/var/lib/postgresql/data`): desde la versión 18 la imagen guarda los datos en `/var/lib/postgresql/18/...`.

## 📁 Estructura del Proyecto

```
src/
├── main/
│   ├── java/es/jorgezarzuelo/eco_backend/
│   │   ├── album/               # Álbumes: entidad, repositorio, servicio, controlador y DTO
│   │   │   └── dto/
│   │   ├── artist/              # Artistas: entidad, repositorio, servicio, controlador y DTO
│   │   │   └── dto/
│   │   ├── track/               # Pistas (Track) y sus créditos de artista
│   │   │   ├── Track.java
│   │   │   ├── TrackArtist.java       # Artista de una pista con su rol y posición
│   │   │   ├── TrackArtistId.java     # Clave compuesta (track_id, artist_id)
│   │   │   ├── ArtistRole.java        # MAIN o FEATURED
│   │   │   ├── TrackRepository.java · TrackService.java · TrackController.java
│   │   │   └── dto/
│   │   ├── importer/            # Descarga desde YouTube y procesado de los MP3
│   │   ├── common/              # Auditable, EcoProperties, excepciones y GlobalExceptionHandler
│   │   └── EcoBackendApplication.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/es/jorgezarzuelo/eco_backend/
        ├── EcoBackendApplicationTests.java
        └── TestcontainersConfiguration.java   # PostgreSQL temporal para los tests
```

El código se organiza **por funcionalidad**: cada carpeta tiene todo lo de su parte del dominio (entidad, repositorio, servicio, controlador y DTO).

## 🔌 Endpoints Principales

- `GET /api/tracks` - Obtener lista de canciones
- `GET /api/tracks/{id}` - Obtener detalles de una canción
- `GET /api/tracks/{id}/stream` - Stream MP3 por rangos (HTTP Range)
- `GET /api/tracks/{id}/cover` - Obtener la portada del álbum de la canción
- `POST /api/download?url={youtube_url}` - Descargar canción/lista desde YouTube y procesar
- `GET /api/artists` - Obtener lista de artistas
- `GET /api/artists/{id}` - Obtener detalle de artista y canciones asociadas
- `GET /api/albums` - Obtener lista de álbumes
- `GET /api/albums/{id}` - Obtener detalle de álbum y canciones
- `GET /api/albums/{id}/cover` - Obtener portada de álbum

### DTOs principales de artistas y álbumes

- `ArtistListDto`: `id`, `name`
- `ArtistDetailDto`: `id`, `name`, `ownAlbums[]`, `collaborationTracks[]`
- `AlbumListDto`: `id`, `title`, `releaseYear`
- `AlbumDetailDto`: `id`, `title`, `releaseYear`, `artist`, `tracks[]`
- `AlbumSummaryDto`: `id`, `title`, `releaseYear`, `artist`

## ❗ Errores de la API

Los errores se devuelven con el formato estándar **Problem Details** ([RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)) y `Content-Type: application/problem+json`:

```bash
$ curl -i localhost:8080/api/tracks/999999
HTTP/1.1 404
Content-Type: application/problem+json

{"detail":"Track 999999 not found","status":404,"title":"Resource Not Found"}
```

| Situación | Código |
|-----------|--------|
| El recurso no existe (canción, álbum, artista, portada) | `404 Not Found` |
| Datos de entrada incorrectos | `400 Bad Request` |
| Errores del propio Spring (JSON mal formado, método no permitido…) | Su código correspondiente |
| Error inesperado | `500 Internal Server Error` con un mensaje genérico; el detalle completo va al log |

## 📝 Base de Datos

La aplicación usa **Hibernate** con `ddl-auto=update`, lo que significa que las tablas se crearán y actualizarán automáticamente basándose en las entidades JPA.

### Notas del modelo de artistas y canciones

- Relación entre canciones y artistas con la entidad `TrackArtist` (tabla `track_artist`), que guarda el rol (`MAIN` o `FEATURED`) y la posición de cada artista.
- El artista principal es el crédito con rol `MAIN`; se usa para detectar duplicados al importar.
- Cada canción pertenece a un álbum (`ManyToOne` con `album`).
- Cada álbum pertenece a un artista (`ManyToOne` con `artist`) y contiene canciones (`OneToMany`).
- Artistas, álbumes y pistas heredan de `Auditable`: guardan `created_at` y `updated_at` automáticamente.

## 🔧 Requisitos del Contenedor

El Dockerfile incluye las siguientes dependencias:

- **Java 25** (Eclipse Temurin)
- **ffmpeg** - Procesamiento de audio
- **yt-dlp** - Descarga de contenido de YouTube
- **Python 3** - Dependencia de yt-dlp
- **curl** - Descargas

## 🔐 Notas de Seguridad

- En producción, **nunca uses las contraseñas por defecto**
- Configura credenciales seguras a través de variables de entorno
- Considera usar secrets en Docker Swarm o Kubernetes
- Valida las URLs de YouTube antes de procesarlas

---

**Autor**: Jorge Zarzuelo González
