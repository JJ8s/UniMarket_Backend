# UniMarket – Backend (Spring Boot)

API REST del marketplace estudiantil **UniMarket** (DSY1104 – Evaluación 3).
Spring Boot 3 · Spring Data JPA · **MySQL 8** · Spring Security + JWT · Swagger (springdoc).

```text
React (fetch + JWT)  ──HTTP──▶  Spring Boot /api/v1  ──JDBC──▶  MySQL (base unimarket)
```

## Requisitos

- Java 25 (LTS)
- Maven 3.9+ (o el que trae IntelliJ / VS Code)
- MySQL 8 (MySQL Server, XAMPP/Laragon o Docker) corriendo en `localhost:3306`

## Cómo ejecutarlo (Windows cmd)

Con MySQL encendido y usuario `root` **sin clave** (lo típico en XAMPP/Laragon) basta con:

```cmd
cd unimarket-backend
mvn spring-boot:run
```

Si tu usuario `root` tiene clave (MySQL Server / Workbench), defínela antes:

```cmd
cd unimarket-backend
set DB_USER=root
set DB_PASSWORD=tu_clave_de_mysql
mvn spring-boot:run
```

(Si usas IntelliJ, pon las variables en Run → Edit Configurations → Environment variables.
También puedes crear un archivo `.env` en `unimarket-backend` con líneas `DB_PASSWORD=tu_clave`; está en `.gitignore`.)

¿Sin MySQL instalado? Con Docker:

```cmd
docker run -d --name unimarket-mysql -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root mysql:8
set DB_PASSWORD=root
mvn spring-boot:run
```

- La base **`unimarket`** se crea sola la primera vez (`createDatabaseIfNotExist=true` en la URL) y
  Hibernate crea/actualiza sus tablas a partir de las entidades (`ddl-auto=update`).
  Si prefieres crearla a mano, está el script `bd/crear_bd_unimarket.sql`.
- Las tablas se ven en MySQL Workbench / phpMyAdmin → base `unimarket`.
- La primera vez se cargan datos de ejemplo (ver `DatosIniciales.java`).

| Rol      | Correo                | Contraseña |
| -------- | --------------------- | ----------- |
| admin    | admin@unimarket.cl    | admin123    |
| vendedor | vendedor@unimarket.cl | vendedor123 |
| cliente  | cliente@unimarket.cl  | cliente123  |

Swagger: **http://localhost:8080/swagger-ui.html** → `POST /api/v1/auth/login`, copia el `token`,
botón **Authorize** y pégalo. Desde ahí se prueban todos los endpoints protegidos.

Pruebas unitarias (lógica de negocio, sin base de datos):

```cmd
mvn test
```

## Estructura

```text
src/main/java/cl/duoc/unimarket/
  config/       SecurityConfig (JWT, CORS, rutas públicas), OpenApiConfig (Swagger), DatosIniciales
  security/     JwtService, JwtFiltro, UsuarioPrincipal, UsuarioDetallesService, SesionActual
  model/        Entidades JPA: Usuario, Categoria, Producto, Boleta, DetalleBoleta, Calificacion
  repository/   Repositorios Spring Data
  dto/          Objetos de entrada/salida (nunca se expone la contraseña)
  service/      Lógica de negocio (stock, folios, permisos de dueño, último admin...)
  controller/   Controladores REST versionados en /api/v1
  exception/    ApiException + ManejadorErrores (respuestas { "mensaje": "..." })
```

## Modelo de datos

```mermaid
erDiagram
    USUARIO ||--o{ BOLETA : "compra"
    BOLETA ||--|{ DETALLE_BOLETA : "contiene"
    PRODUCTO ||--o{ DETALLE_BOLETA : "se vende en"
    CATEGORIA ||--o{ PRODUCTO : "agrupa"
    USUARIO ||--o{ PRODUCTO : "publica (vendedor_id)"
    USUARIO ||--o{ CALIFICACION : "califica"
    PRODUCTO ||--o{ CALIFICACION : "recibe"
```

Tablas: `usuario`, `boleta`, `detalle_boleta`, `producto`, `categoria` (propuesta del enunciado) +
`calificacion`, `producto_foto` y `producto_universidad_venta`.

`detalle_boleta` guarda una copia del nombre, categoría, vendedor y precio al momento de la compra,
para que una boleta no cambie si después se edita o elimina el producto.

## Roles y permisos

| Rol      | Puede                                                                                               |
| -------- | --------------------------------------------------------------------------------------------------- |
| admin    | Todo: usuarios, categorías, productos, órdenes (cambiar estado), reportes                         |
| vendedor | Ver lista y detalle de productos y de órdenes (solo lectura)                                       |
| cliente  | Tienda: comprar, ver sus compras, publicar/editar **sus** productos, calificar lo que compró |

## Endpoints (`/api/v1`)

| Método             | Ruta                                                                      | Acceso                   |
| ------------------- | ------------------------------------------------------------------------- | ------------------------ |
| POST                | `/auth/login`                                                           | Público                 |
| POST                | `/auth/registro`                                                        | Público (crea cliente)  |
| GET                 | `/auth/yo`                                                              | Con sesión              |
| GET                 | `/categorias`, `/categorias/{valor}`                                  | Público                 |
| POST / PUT / DELETE | `/categorias`, `/categorias/{valor}`                                  | admin                    |
| GET                 | `/productos` (`?vendedorId=`, `?stockMaximo=`), `/productos/{id}` | Público                 |
| POST                | `/productos`                                                            | Con sesión              |
| PUT / DELETE        | `/productos/{id}`                                                       | Dueño o admin           |
| GET                 | `/boletas`                                                              | admin, vendedor          |
| GET                 | `/boletas/{folio}`                                                      | admin, vendedor o dueño |
| GET                 | `/boletas/usuario?correo=`                                              | admin o el mismo usuario |
| POST                | `/boletas`                                                              | Con sesión (compra)     |
| PATCH               | `/boletas/{folio}/estado`                                               | admin                    |
| GET                 | `/usuarios`, `/usuarios/{id}`, `/usuarios/buscar?correo=`           | admin                    |
| POST / PUT / DELETE | `/usuarios`, `/usuarios/{id}`                                         | admin                    |
| PUT                 | `/usuarios/yo`, `/usuarios/yo/foto` · DELETE `/usuarios/yo/foto`   | Con sesión              |
| GET / PUT           | `/calificaciones/{productoId}`                                          | Con sesión              |

Códigos usados: `200`, `201`, `204`, `400` (datos inválidos), `401` (sin token / token inválido),
`403` (rol sin permiso), `404`, `409` (conflicto de negocio: stock, correo repetido, último admin...).

## Configuración (`application.properties`)

| Propiedad          | Variable de entorno           | Por defecto                                                                |
| ------------------ | ----------------------------- | -------------------------------------------------------------------------- |
| URL JDBC de MySQL  | `DB_URL`                    | `jdbc:mysql://localhost:3306/unimarket?createDatabaseIfNotExist=true...` |
| Usuario / clave    | `DB_USER` / `DB_PASSWORD` | `root` / vacío                                                          |
| Clave JWT (Base64) | `JWT_SECRET`                | Obligatoria; configura una clave aleatoria de al menos 256 bits fuera del repositorio |
| Orígenes CORS     | `CORS_ORIGENES`             | `http://localhost:5173`                                                  |
