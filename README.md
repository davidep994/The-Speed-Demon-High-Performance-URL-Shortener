# 🏎️ The Speed Demon | High-Performance URL Shortener
📖 Descripción

The Speed Demon es un microservicio de acortamiento de URLs diseñado bajo el principio de "Performance First". No es solo una base de datos guardando enlaces; es un sistema que implementa una arquitectura de Caché Distribuida para soportar ráfagas de tráfico masivo (como el efecto de un tuit viral) sin degradar el tiempo de respuesta.

---

🛠️ Arquitectura y Patrones
1. Estrategia Cache-Aside (Lazy Loading)
   El sistema utiliza Redis como una capa de memoria ultrarrápida frente a PostgreSQL.

   - Cache Miss: Si la URL no está en Redis, se busca en Postgres y se "espeja" en Redis con un TTL (Time To Live) de 24h.

   - Cache Hit: Las peticiones subsiguientes se sirven en < 2ms directamente desde la RAM, liberando a la base de datos de operaciones de lectura costosas.


2. Algoritmo de Codificación Base62
   En lugar de UUIDs largos o strings aleatorios que ocupan mucho espacio en índices, utilizamos un algoritmo de conversión de Base10 (ID Autoincremental) a Base62.

Ejemplo: El ID de base de datos 125,000 se convierte en el código corto 8M2, optimizando el almacenamiento y la estética de la URL.

---

🚀 Stack Tecnológico
- Backend: Java 21 & Spring Boot 3.4.

- Persistencia: PostgreSQL 16 (Almacenamiento de larga duración).

- Aceleración: Redis 7 (Caché de alto rendimiento).

- Infraestructura: Docker & Docker Compose para un despliegue reproducible.

---

🚦 Guía de Uso Rápido

Requisitos Previos
- Docker & Docker Compose instalado.

- JDK 21.

Instalación
1. Clonar el repositorio y levantar los contenedores:

```
Bash

docker-compose up -d
```
2. Ejecutar la aplicación:

```
Bash

./mvnw spring-boot:run
```

---

Endpoints Principales:

| Método | Endpoint | Descripción | Body (JSON) |
| :--- | :--- | :--- | :--- |
| **POST** | `/api/v1/shorten` | Crea una URL corta | `{"url": "https://google.com"}` |
| **GET** | `/api/v1/{code}` | Redirección instantánea | *(Parámetro en URL)* |

---

📊 Benchmarking (Resultados Esperados)

| Fuente de Datos | Latencia Media | Carga de CPU |
| :--- | :--- | :--- |
| **PostgreSQL Only** | `~45ms` | Media / Alta |
| **Redis Cache** | `< 1.5ms` | Mínima |

---

🧑‍💻 Autor
Davide - Backend Engineer especializado en sistemas escalables.
"Construyendo el futuro, un milisegundo a la vez."