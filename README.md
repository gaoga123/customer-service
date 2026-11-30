# Customer Service - Plataforma de Productos Fintech

Microservicio REST responsable de la gestión de clientes y sus cuentas bancarias dentro de una plataforma fintech basada en una arquitectura de microservicios independientes.

## 1. Descripción general

**Customer Service** es uno de los microservicios que conforman la Plataforma de Productos Fintech. Su responsabilidad principal es administrar la información de los clientes y las cuentas bancarias asociadas.

La aplicación permite registrar, consultar, actualizar y administrar clientes, así como gestionar sus cuentas bancarias. Además, se comunica con Product Service para consultar los productos financieros contratados por cada cliente.

El microservicio utiliza Spring Boot, Java 21 y MySQL. Su configuración se obtiene centralizadamente mediante Config Server y su registro y descubrimiento dentro de la arquitectura se realiza mediante Eureka Server.

Cada microservicio se desarrolla y despliega de manera independiente, manteniendo responsabilidades claramente diferenciadas.

## 2. Objetivos

- Implementar una API REST para administrar clientes.
- Desarrollar operaciones CRUD para clientes y cuentas bancarias.
- Validar los datos recibidos y aplicar reglas de negocio.
- Mantener la persistencia de información mediante MySQL y Spring Data JPA.
- Centralizar la configuración mediante Spring Cloud Config.
- Registrar y descubrir servicios mediante Netflix Eureka.
- Establecer comunicación entre microservicios mediante OpenFeign.
- Consultar los productos financieros contratados por cada cliente.
- Documentar los endpoints mediante OpenAPI y Swagger UI.
- Implementar pruebas automatizadas para verificar la lógica de negocio y la inicialización de la aplicación.

## 3. Tecnologías utilizadas

| Tecnología | Utilización |
|---|---|
| Java 21 | Lenguaje de programación |
| Spring Boot 4.2.0 | Framework principal |
| Spring Web MVC | Desarrollo de la API REST |
| Spring Data JPA | Persistencia y acceso a datos |
| Hibernate | ORM |
| MySQL 8.4 | Base de datos relacional |
| Jakarta Validation | Validación de datos |
| Spring Cloud Config | Configuración centralizada |
| Netflix Eureka Client | Registro y descubrimiento de servicios |
| Spring Cloud OpenFeign | Comunicación entre microservicios |
| Spring Boot Actuator | Monitoreo y estado de la aplicación |
| Springdoc OpenAPI | Documentación de la API |
| Swagger UI | Interfaz interactiva para probar endpoints |
| JUnit 5 | Pruebas automatizadas |
| Mockito | Simulación de dependencias en pruebas |
| Maven | Gestión de dependencias y construcción |

## 4. Arquitectura y funcionamiento

Customer Service forma parte de una arquitectura distribuida compuesta por cuatro aplicaciones Spring Boot independientes y un repositorio remoto de configuración.

### Componentes de la plataforma

| Componente | Puerto | Responsabilidad |
|---|---:|---|
| Config Server | 8888 | Proporciona la configuración centralizada |
| Eureka Server | 8761 | Registro y descubrimiento de microservicios |
| Product Service | 8082 | Gestión del catálogo de productos y contratos |
| Customer Service | 8081 | Gestión de clientes y cuentas bancarias |
| Config Repo | — | Almacena la configuración centralizada en GitHub |

### Funcionamiento

1. Customer Service inicia su configuración mediante Config Server.
2. Se registra en Eureka Server para que otros microservicios puedan descubrirlo.
3. Expone endpoints REST para administrar clientes y cuentas bancarias.
4. Cuando se solicita consultar los productos contratados por un cliente, utiliza OpenFeign para comunicarse con Product Service.
5. Product Service devuelve los contratos asociados al identificador del cliente.
6. Customer Service entrega la información obtenida al consumidor de su API.

La comunicación entre microservicios se realiza mediante HTTP y descubrimiento de servicios, evitando establecer direcciones físicas fijas para las llamadas entre aplicaciones.

### Diagrama general

```text
                    GitHub
                  Config Repo
                      |
                      v
                Config Server
                   :8888
                      |
          +-----------+-----------+
          |                       |
          v                       v
   Customer Service        Product Service
       :8081                    :8082
          |                       |
          |                       |
          +----------+------------+
                     |
                     v
                Eureka Server
                   :8761

Customer Service:
    |
    +---- MySQL: tp_fintech_jwt_dev

Product Service:
    |
    +---- MySQL: fintech_products
```

Cada microservicio mantiene su propia base de datos y su propio modelo de dominio. La relación entre clientes y contratos se establece mediante identificadores, sin compartir entidades JPA entre aplicaciones.

## 5. Estructura del proyecto

```text
customer-service/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/tpfintech/tpcuentas/
│   │   │       │
│   │   │       ├── client/
│   │   │       │   └── ProductServiceClient.java
│   │   │       │
│   │   │       ├── config/
│   │   │       │   ├── JwtConfig.java
│   │   │       │   ├── OpenApiConfig.java
│   │   │       │   ├── PasswordConfig.java
│   │   │       │   └── SecurityConfig.java
│   │   │       │
│   │   │       ├── controller/
│   │   │       │   ├── AuthController.java
│   │   │       │   ├── CuentaController.java
│   │   │       │   └── UsuarioController.java
│   │   │       │
│   │   │       ├── dto/
│   │   │       │   ├── CuentaRequest.java
│   │   │       │   ├── CuentaResponse.java
│   │   │       │   ├── LoginRequest.java
│   │   │       │   ├── ProductContractResponse.java
│   │   │       │   ├── RegistroRequest.java
│   │   │       │   ├── TokenResponse.java
│   │   │       │   ├── UsuarioRequest.java
│   │   │       │   └── UsuarioResponse.java
│   │   │       │
│   │   │       ├── exception/
│   │   │       │   ├── CredencialesInvalidasException.java
│   │   │       │   ├── GlobalExceptionHandler.java
│   │   │       │   ├── RecursoNoEncontradoException.java
│   │   │       │   ├── ReglaNegocioException.java
│   │   │       │   └── UsuarioInactivoException.java
│   │   │       │
│   │   │       ├── model/
│   │   │       │   ├── Activable.java
│   │   │       │   ├── Cuenta.java
│   │   │       │   ├── EstadoCuenta.java
│   │   │       │   ├── Persona.java
│   │   │       │   ├── RolUsuario.java
│   │   │       │   ├── TipoCuenta.java
│   │   │       │   └── Usuario.java
│   │   │       │
│   │   │       ├── repository/
│   │   │       │   ├── CuentaRepository.java
│   │   │       │   └── UsuarioRepository.java
│   │   │       │
│   │   │       ├── service/
│   │   │       │   ├── AuthService.java
│   │   │       │   ├── CuentaService.java
│   │   │       │   ├── JwtService.java
│   │   │       │   └── UsuarioService.java
│   │   │       │
│   │   │       └── TpApiCuentasApplication.java
│   │   │
│   │   └── resources/
│   │       ├── db/
│   │       │   └── migration/
│   │       │       ├── V1__crear_esquema_inicial.sql
│   │       │       └── V2__agregar_autenticacion_usuarios.sql
│   │       └── application.yml
│   │
│   └── test/
│       └── java/
│           └── com/tpfintech/tpcuentas/
│               ├── service/
│               │   ├── AuthServiceTest.java
│               │   ├── CuentaServiceTest.java
│               │   └── UsuarioServiceTest.java
│               └── TpApiCuentasApplicationTests.java
│
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

### Responsabilidad de las capas

- **client:** contiene los clientes utilizados para comunicarse con otros microservicios mediante OpenFeign.
- **config:** centraliza la configuración de seguridad, JWT, contraseñas y documentación OpenAPI.
- **controller:** expone los endpoints REST y recibe las solicitudes.
- **dto:** define los objetos utilizados para recibir y devolver información.
- **exception:** contiene las excepciones propias y el tratamiento centralizado de errores.
- **model:** contiene las entidades y enumeraciones del dominio.
- **repository:** proporciona el acceso a los datos mediante Spring Data JPA.
- **service:** implementa las reglas de negocio y coordina las operaciones.

## 6. Configuración

La aplicación utiliza Spring Cloud Config para obtener su configuración desde un repositorio Git remoto.

El archivo local `application.yml` contiene la identificación del microservicio y la dirección del servidor de configuración:

```yaml
spring:
  application:
    name: customer-service

  config:
    import: "optional:configserver:http://localhost:8888"
```

El resto de las propiedades se administra centralizadamente desde `customer-service.yml`, ubicado en el repositorio `config-repo`.

Entre las propiedades configuradas se encuentran:

- Puerto de ejecución: `8081`.
- Conexión a MySQL.
- Nombre de la base de datos: `tp_fintech_jwt_dev`.
- Configuración de Hibernate.
- Registro y descubrimiento mediante Eureka.
- Dirección del servidor Eureka.

La base de datos se crea automáticamente cuando corresponde mediante la propiedad `createDatabaseIfNotExist` de la conexión JDBC.

## 7. Requisitos previos

Para ejecutar el proyecto se necesita:

- Java JDK 21.
- MySQL Server 8.4.
- Git.
- Acceso al repositorio remoto `config-repo`.
- Config Server en funcionamiento.
- Eureka Server en funcionamiento.
- Product Service en funcionamiento para utilizar la consulta de productos contratados.

Se recomienda utilizar el Maven Wrapper incluido en el proyecto, por lo que no es necesario instalar Maven globalmente.

## 8. Instalación y ejecución

### 8.1. Clonar el repositorio

```bash
git clone https://github.com/gaoga123/customer-service.git
cd customer-service
```

### 8.2. Iniciar los microservicios

Antes de iniciar Customer Service, deben estar disponibles los servicios de configuración y descubrimiento.

El orden recomendado de ejecución es:

1. Config Server.
2. Eureka Server.
3. Product Service.
4. Customer Service.

Cada aplicación se ejecuta desde su propio repositorio.

### 8.3. Ejecutar Customer Service

En Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Para construir el proyecto:

```powershell
.\mvnw.cmd clean package
```

La aplicación estará disponible en:

```text
http://localhost:8081
```

### 8.4. Verificar el estado

Endpoint de salud:

```http
GET http://localhost:8081/actuator/health
```

Si la aplicación se inició correctamente, el resultado indicará el estado `UP`.

## 9. Endpoints

La API expone operaciones para administrar usuarios y cuentas bancarias.

Todas las respuestas se generan en formato JSON.

### 9.1. Autenticación

Estos endpoints son públicos y no requieren un token JWT.

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/auth/registro` | Registrar un nuevo usuario con rol `USER` |
| POST | `/auth/login` | Autenticar un usuario y obtener un token JWT |

### 9.2. Usuarios

Los endpoints administrativos requieren el rol `ADMIN`. Las operaciones sobre un usuario específico permiten el acceso al propio usuario autenticado o a un administrador.

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/usuarios` | Crear un usuario (ADMIN) |
| GET | `/usuarios` | Listar todos los usuarios (ADMIN) |
| GET | `/usuarios/{id}` | Consultar un usuario |
| PUT | `/usuarios/{id}` | Actualizar un usuario |
| PATCH | `/usuarios/{id}/activar` | Activar un usuario (ADMIN) |
| PATCH | `/usuarios/{id}/desactivar` | Desactivar un usuario (ADMIN) |
| GET | `/usuarios/{id}/productos` | Consultar productos contratados |

### 9.3. Cuentas bancarias

Las operaciones están protegidas mediante JWT. Los permisos dependen del rol y de la titularidad de la cuenta.

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/cuentas` | Crear una cuenta bancaria |
| GET | `/cuentas` | Listar todas las cuentas (ADMIN) |
| GET | `/cuentas/{id}` | Consultar una cuenta propia o cualquier cuenta (ADMIN) |
| GET | `/cuentas/usuario/{usuarioId}` | Listar cuentas de un usuario |
| PUT | `/cuentas/{id}` | Actualizar una cuenta propia o cualquier cuenta (ADMIN) |
| DELETE | `/cuentas/{id}` | Eliminar una cuenta (ADMIN) |

### Ejemplos de solicitudes

**Registrar un usuario**

```http
POST /auth/registro
Content-Type: application/json
```

```json
{
  "nombre": "Juan",
  "apellido": "Perez",
  "email": "juan.perez@example.com",
  "telefono": "1112345678",
  "password": "ClaveSegura2026!"
}
```

El registro asigna automáticamente el rol `USER`.

**Iniciar sesión**

```http
POST /auth/login
Content-Type: application/json
```

```json
{
  "email": "juan.perez@example.com",
  "password": "ClaveSegura2026!"
}
```

La respuesta contiene un token JWT que debe utilizarse en las solicitudes protegidas.

**Crear una cuenta bancaria**

```http
POST /cuentas
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "numeroCuenta": "CTA-000001",
  "tipo": "CAJA_AHORRO",
  "saldo": 15000.00,
  "moneda": "ARS"
}
```

Cuando la solicitud corresponde a un usuario `USER`, la cuenta se asocia automáticamente al usuario autenticado.

**Consultar los productos contratados**

```http
GET /usuarios/1/productos
Authorization: Bearer <token>
```

Este endpoint consulta los contratos del cliente en Product Service mediante OpenFeign. Un usuario `USER` solamente puede consultar sus propios productos; un `ADMIN` puede consultar los de cualquier usuario.

### 9.4. Códigos de respuesta

| Código HTTP | Descripción |
|---|---|
| 200 | Operación realizada correctamente |
| 201 | Recurso creado correctamente |
| 204 | Operación realizada sin contenido de respuesta |
| 400 | Solicitud inválida o datos que no cumplen las validaciones |
| 404 | Recurso inexistente |
| 409 | Conflicto con una regla de negocio o restricción de datos |
| 503 | Servicio externo no disponible |
| 500 | Error interno inesperado |

### 9.5. Documentación interactiva

La documentación de la API se encuentra disponible mediante Swagger UI:

```text
http://localhost:8081/swagger-ui/index.html
```

También se puede consultar el documento OpenAPI:

```text
http://localhost:8081/v3/api-docs
```

## 10. Integración con otros microservicios

### Config Server

Customer Service obtiene su configuración centralizada desde Config Server.

```text
http://localhost:8888/customer-service/default
```

### Eureka Server

La aplicación se registra automáticamente en Eureka con el nombre:

```text
CUSTOMER-SERVICE
```

Dashboard:

```text
http://localhost:8761
```

### Product Service

La comunicación con Product Service se implementa mediante Spring Cloud OpenFeign.

El cliente `ProductServiceClient` utiliza el nombre lógico `product-service` para localizar la aplicación mediante Eureka.

La operación disponible permite consultar los contratos de un cliente:

```http
GET /contracts/customer/{customerId}
```

Customer Service expone esa funcionalidad a través de:

```http
GET /usuarios/{id}/productos
```

De esta manera, el consumidor de Customer Service puede obtener los productos contratados sin acceder directamente a la base de datos de Product Service.

Si el servicio externo no puede responder, la aplicación contempla una respuesta HTTP `503 Service Unavailable`.

## 11. Pruebas

El proyecto utiliza JUnit 5 y Mockito para verificar el comportamiento de los servicios y la inicialización de la aplicación.

Las pruebas se encuentran organizadas en:

- `AuthServiceTest`: verifica el registro de usuarios, la autenticación, la validación de credenciales y el tratamiento de usuarios inactivos.
- `CuentaServiceTest`: verifica las reglas de negocio relacionadas con la creación, consulta y administración de cuentas bancarias.
- `UsuarioServiceTest`: verifica la creación, validación, consulta y administración de usuarios.
- `TpApiCuentasApplicationTests`: comprueba la inicialización del contexto de Spring.

### Ejecutar las pruebas

En Windows, desde el directorio del proyecto:

```powershell
.\mvnw.cmd clean test
```

### Resultado de la última ejecución

```text
Tests run: 28, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
```

Las 28 pruebas automatizadas finalizaron correctamente, sin fallos ni errores.

## 12. Seguridad y manejo de errores

La aplicación incorpora mecanismos de autenticación y autorización mediante Spring Security y JSON Web Tokens (JWT).

### Autenticación

El acceso se gestiona mediante los siguientes endpoints públicos:

- `POST /auth/registro`: registra un nuevo usuario. Recibe nombre, apellido, email, teléfono y contraseña. Los usuarios registrados reciben automáticamente el rol `USER`.
- `POST /auth/login`: valida las credenciales y devuelve un token JWT para acceder a los endpoints protegidos.

Las contraseñas se almacenan mediante hash utilizando BCrypt. Nunca se devuelven en las respuestas de la API.

### Autorización y roles

La aplicación utiliza dos roles:

- `USER`: puede consultar y modificar su propio perfil, consultar sus productos contratados y operar sobre sus propias cuentas según los permisos definidos.
- `ADMIN`: dispone de permisos administrativos para consultar y gestionar usuarios y cuentas.

Los permisos se verifican mediante Spring Security y las reglas de autorización implementadas en los controladores y servicios.

### Tokens JWT

Los tokens se firman mediante el algoritmo HS256 e incluyen el identificador del usuario, su email, sus roles y los datos de emisión y vencimiento.

La duración del token se configura mediante `app.security.jwt.expiration-minutes`, cuyo valor predeterminado es de 15 minutos.

Para firmar y validar los tokens, la aplicación requiere un secreto configurado mediante la variable de entorno `APP_SECURITY_JWT_SECRET`. El valor debe estar codificado en Base64 y representar al menos 32 bytes. No debe almacenarse directamente en el código fuente ni publicarse en el repositorio.

Los endpoints protegidos requieren enviar el token en el encabezado HTTP:

```http
Authorization: Bearer <token>
```

### Validaciones y manejo de errores

Además de los controles de seguridad, la aplicación implementa:

- Validación de datos mediante Jakarta Validation.
- Restricciones de unicidad para email, teléfono y número de cuenta.
- Verificación de existencia y estado del usuario antes de crear cuentas.
- Validación de saldos y monedas.
- Manejo centralizado de excepciones mediante `GlobalExceptionHandler`.
- Respuestas HTTP diferenciadas según el tipo de error.

Los principales códigos de respuesta son:

- `400 Bad Request`: datos inválidos o errores de validación.
- `401 Unauthorized`: ausencia de un token válido o credenciales incorrectas.
- `403 Forbidden`: usuario autenticado sin permisos suficientes.
- `404 Not Found`: recurso inexistente o recurso cuyo acceso no corresponde al usuario.
- `409 Conflict`: conflictos con las reglas de negocio o restricciones de unicidad.
- `503 Service Unavailable`: problemas de comunicación con Product Service.

La aplicación utiliza una política de seguridad sin sesiones de servidor, basada en autenticación mediante tokens JWT.

## 13. Autor

Proyecto académico desarrollado como parte del trabajo práctico final de la asignatura.

**Plataforma de Productos Fintech**

Repositorio:

https://github.com/gaoga123/customer-service
