API de Gestión de Franquicias

API REST reactiva para administrar franquicias, sus sucursales y los productos ofertados en cada una.

Prueba técnica de desarrollador backend, construida con arquitectura hexagonal y programación funcional reactiva de extremo a extremo: ningún hilo se bloquea esperando a la base de datos.

Arranque
Requisitos

Solo Docker Desktop instalado y en ejecución. Nada más: Java, Maven y PostgreSQL viven dentro de los contenedores.

Pasos

1. Clonar el repositorio y entrar en la carpeta

bash
git clone https://github.com/santiago5020gg/franquicias-api.git
cd franquicias-api

2. Levantar la aplicación y la base de datos

bash
docker compose up --build -d

La primera vez tarda unos minutos: descarga las dependencias de Maven y compila el proyecto. Las siguientes veces es cuestión de segundos.

3. Confirmar que ambos contenedores estén arriba

bash
docker compose ps

Deben aparecer franquicias-api y franquicias-db, este último con estado healthy.

4. Importar la colección de Postman

En Postman: Import → seleccionar postman/franquicias-api.postman_collection.json → Import

5. Ejecutar la colección

Clic derecho sobre la colección Franquicias API → Run collection → Run Franquicias API

Las 18 peticiones se ejecutan en orden y deben pasar todas en verde. Con eso queda verificado el funcionamiento completo de la API.

Detener
bash
docker compose down        # detiene los contenedores
docker compose down -v     # además borra los datos
Alternativa: aplicación fuera de Docker

Útil solo para desarrollo, por el recargado automático de DevTools. Requiere Java 21 instalado.

bash
docker compose up -d postgres
./mvnw spring-boot:run          # en Windows: .\mvnw.cmd spring-boot:run

Flyway crea las tablas automáticamente al arrancar, en cualquiera de las dos modalidades.

Stack
Componente	Tecnología
Lenguaje	Java 21 (LTS)
Framework	Spring Boot 4.1.1
Capa web	Spring WebFlux sobre Netty
Persistencia	Spring Data R2DBC
Base de datos	PostgreSQL 17
Migraciones	Flyway
Empaquetado	Docker multi-etapa
Arquitectura

Arquitectura hexagonal con una sola regla: las dependencias apuntan hacia adentro. El núcleo de negocio no conoce Spring, ni HTTP, ni PostgreSQL.

src/main/java/com/accenture/franquicias
│
├── application/config          Ensamblado del hexágono (registro de beans)
│
├── core                        NÚCLEO — sin dependencias de framework
│   ├── domain                  Modelos de negocio inmutables (record)
│   ├── dto                     Contrato público de la API
│   ├── exception               Excepciones de negocio
│   ├── mapper                  Traducción dominio → DTO
│   ├── ports/in                Lo que la aplicación ofrece
│   ├── ports/out               Lo que la aplicación necesita
│   └── usecase                 Lógica de negocio
│
└── infrastructure/adapter      ADAPTADORES — aquí sí vive el framework
    ├── in                      Controladores WebFlux, manejo de errores
    └── out/persistence         Entidades R2DBC, repositorios, adaptadores

Sustituir PostgreSQL por MongoDB implicaría reescribir únicamente infrastructure/adapter/out/persistence. El paquete core no cambiaría una línea.

Modelo de dominio: Franquicia (1) ──< Sucursal (1) ──< Producto

Los tres son record inmutables. Toda modificación produce una instancia nueva, lo que hace imposible construir un objeto en estado inválido.

Endpoints

Prefijo común: /api/v1

#	Método	Ruta	Descripción
2	POST	/franquicias	Crear franquicia
3	POST	/franquicias/{franquiciaId}/sucursales	Agregar sucursal a una franquicia
4	POST	/sucursales/{sucursalId}/productos	Agregar producto a una sucursal
5	DELETE	/productos/{productoId}	Eliminar producto
6	PATCH	/productos/{productoId}/stock	Modificar stock
7	GET	/franquicias/{franquiciaId}/productos-mayor-stock	Producto con mayor stock por sucursal
★	PATCH	/franquicias/{franquiciaId}/nombre	Renombrar franquicia
★	PATCH	/sucursales/{sucursalId}/nombre	Renombrar sucursal
★	PATCH	/productos/{productoId}/nombre	Renombrar producto

La columna # corresponde al criterio de aceptación de la prueba. ★ marca los puntos extra.

Respuesta del criterio #7:

json
[
  {
    "sucursalId": 1,
    "sucursalNombre": "Sucursal Norte",
    "productoId": 2,
    "productoNombre": "Azúcar",
    "stock": 340
  },
  {
    "sucursalId": 2,
    "sucursalNombre": "Sucursal Sur",
    "productoId": 3,
    "productoNombre": "Café",
    "stock": 90
  }
]
Colección de Postman

Ubicación: postman/franquicias-api.postman_collection.json

Las peticiones están numeradas como un flujo completo y los identificadores se capturan solos: al crear la franquicia, su id queda guardado en una variable que las peticiones siguientes reutilizan. No hay que copiar ids a mano.

Peticiones	Cubren
00	Health check
01 – 13	Los 6 criterios obligatorios y los 3 puntos extra
E1 – E4	Manejo de errores: 404, 409 y dos casos de 400

Las peticiones E son las que demuestran que la API responde con el código HTTP correcto ante entradas inválidas, en lugar de devolver un 500 genérico.

Variables: para apuntar a un despliegue distinto del local, basta con editar baseUrl en la pestaña Variables de la colección. El resto se rellena automáticamente durante la ejecución.

Configuración

Todos los parámetros se leen de variables de entorno, con valores por defecto aptos para desarrollo local (src/main/resources/application.yml).

Variable	Valor por defecto
R2DBC_URL	r2dbc:postgresql://localhost:5432/franquicias
JDBC_URL	jdbc:postgresql://localhost:5432/franquicias
DB_USERNAME	franquicias
DB_PASSWORD	franquicias
SERVER_PORT	8080

Sobre las dos URL: la aplicación opera exclusivamente sobre R2DBC. Flyway no tiene versión reactiva, así que aplica las migraciones vía JDBC durante el arranque y luego queda fuera del camino. Ambas apuntan a la misma base de datos.

Manejo de errores

Todas las respuestas de error comparten el mismo formato:

json
{
  "momento": "2026-08-27T19:05:06.826986100Z",
  "estado": 404,
  "error": "Not Found",
  "mensaje": "Franquicia con id 999 no existe.",
  "ruta": "/api/v1/franquicias/999/productos-mayor-stock"
}
Código	Situación
400	Validación fallida, regla de negocio violada o JSON mal formado
404	El recurso referenciado no existe
409	Nombre duplicado o violación de integridad
500	Error inesperado (queda registrado con traza completa)

La traducción de excepción a código HTTP ocurre en un único punto: ManejadorGlobalErrores. Los casos de uso no contienen un solo try/catch.

Base de datos

Esquema en src/main/resources/db/migration/V1__crear_esquema_franquicias.sql.

Tabla	Restricciones
franquicia	nombre único
sucursal	FK a franquicia con ON DELETE CASCADE; nombre único dentro de su franquicia
producto	FK a sucursal con ON DELETE CASCADE; nombre único dentro de su sucursal; CHECK (stock >= 0)

El índice idx_producto_sucursal_stock (sucursal_id, stock DESC) existe específicamente para el criterio #7, de modo que PostgreSQL resuelva el máximo sin recorrer la tabla completa.

Decisiones de diseño

Reactivo de punta a punta. WebFlux sobre Netty y R2DBC. Unos pocos hilos atienden miles de peticiones concurrentes porque ninguno queda bloqueado esperando I/O. Toda la API devuelve Mono<T> o Flux<T>.

El criterio #7 en una sola consulta. La solución ingenua —traer las sucursales y consultar los productos de cada una— produce el problema N+1: con 50 sucursales serían 51 viajes a la base de datos. Aquí se resuelve con DISTINCT ON de PostgreSQL:

sql
SELECT DISTINCT ON (s.id)
       s.id, s.nombre, p.id, p.nombre, p.stock
  FROM sucursal s
  JOIN producto p ON p.sucursal_id = s.id
 WHERE s.franquicia_id = :franquiciaId
 ORDER BY s.id, p.stock DESC, p.id ASC

DISTINCT ON (s.id) conserva la primera fila de cada sucursal según el ORDER BY; al ordenar por p.stock DESC, esa primera fila es la de mayor stock. El desempate por p.id ASC hace el resultado determinista ante stocks iguales.

Validación en tres niveles. jakarta.validation rechaza entradas mal formadas en el borde HTTP; el dominio revalida sus propias invariantes; la base de datos aplica CHECK y UNIQUE como última defensa ante condiciones de carrera.

El núcleo sin framework. Las clases de core no llevan anotaciones de Spring: se registran como beans desde application/config/BeanConfiguration. Esto permite probar los casos de uso sin levantar el contexto de Spring.

Imagen Docker mínima. Construcción multi-etapa: se compila con Maven y JDK, pero la imagen final solo lleva el JRE y el .jar. De ~800 MB a ~200 MB, sin código fuente ni herramientas de build.