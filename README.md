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
    +---- MySQL: tp_fintech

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
│   │   │       │   └── OpenApiConfig.java
│   │   │       │
│   │   │       ├── controller/
│   │   │       │   ├── CuentaController.java
│   │   │       │   └── UsuarioController.java
│   │   │       │
│   │   │       ├── dto/
│   │   │       │   ├── CuentaRequest.java
│   │   │       │   ├── CuentaResponse.java
│   │   │       │   ├── ProductContractResponse.java
│   │   │       │   ├── UsuarioRequest.java
│   │   │       │   └── UsuarioResponse.java
│   │   │       │
│   │   │       ├── exception/
│   │   │       │   ├── GlobalExceptionHandler.java
│   │   │       │   ├── RecursoNoEncontradoException.java
│   │   │       │   └── ReglaNegocioException.java
│   │   │       │
│   │   │       ├── model/
│   │   │       │   ├── Activable.java
│   │   │       │   ├── Cuenta.java
│   │   │       │   ├── EstadoCuenta.java
│   │   │       │   ├── Persona.java
│   │   │       │   ├── TipoCuenta.java
│   │   │       │   └── Usuario.java
│   │   │       │
│   │   │       ├── repository/
│   │   │       │   ├── CuentaRepository.java
│   │   │       │   └── UsuarioRepository.java
│   │   │       │
│   │   │       ├── service/
│   │   │       │   ├── CuentaService.java
│   │   │       │   └── UsuarioService.java
│   │   │       │
│   │   │       └── TpApiCuentasApplication.java
│   │   │
│   │   └── resources/
│   │       └── application.yml
│   │
│   └── test/
│       └── java/
│           └── com/tpfintech/tpcuentas/
│               ├── service/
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

- **client:** contiene los clientes HTTP utilizados para comunicarse con otros microservicios.
- **config:** centraliza configuraciones específicas de la aplicación.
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
- Nombre de la base de datos: `tp_fintech`.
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

### 9.1. Usuarios

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/usuarios` | Registrar un usuario |
| GET | `/usuarios` | Listar todos los usuarios |
| GET | `/usuarios/{id}` | Consultar un usuario |
| PUT | `/usuarios/{id}` | Actualizar un usuario |
| PATCH | `/usuarios/{id}/activar` | Activar un usuario |
| PATCH | `/usuarios/{id}/desactivar` | Desactivar un usuario |
| GET | `/usuarios/{id}/productos` | Consultar productos contratados |

### 9.2. Cuentas bancarias

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/cuentas` | Crear una cuenta bancaria |
| GET | `/cuentas` | Listar todas las cuentas |
| GET | `/cuentas/{id}` | Consultar una cuenta |
| GET | `/cuentas/usuario/{usuarioId}` | Listar cuentas de un usuario |
| PUT | `/cuentas/{id}` | Actualizar una cuenta |
| DELETE | `/cuentas/{id}` | Eliminar una cuenta |

### 9.3. Ejemplos de solicitudes

**Registrar un usuario**

```http
POST /usuarios
Content-Type: application/json
```

```json
{
  "nombre": "Juan",
  "apellido": "Perez",
  "email": "juan.perez@example.com",
  "telefono": "1112345678"
}
```

**Crear una cuenta bancaria**

```http
POST /cuentas
Content-Type: application/json
```

```json
{
  "numeroCuenta": "CTA-000001",
  "tipo": "CAJA_AHORRO",
  "saldo": 15000.00,
  "moneda": "ARS",
  "usuarioId": 1
}
```

**Consultar los productos contratados por un usuario**

```http
GET /usuarios/1/productos
```

Este endpoint consulta los contratos del cliente en Product Service mediante OpenFeign.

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

El proyecto utiliza JUnit 5 y Mockito para verificar el comportamiento de la aplicación.

Las pruebas se encuentran organizadas en:

- `CuentaServiceTest`: verifica las reglas de negocio relacionadas con la creación y consulta de cuentas bancarias.
- `UsuarioServiceTest`: verifica la creación, validación, consulta y administración de usuarios, además de la interacción con Product Service.
- `TpApiCuentasApplicationTests`: comprueba la inicialización del contexto de Spring.

### Ejecutar las pruebas

En Windows:

```powershell
.\mvnw.cmd clean test
```

### Resultado de la última ejecución

```text
Tests run: 13, Failures: 0, Errors: 0, Skipped: 0

BUILD SUCCESS
```

Las 13 pruebas automatizadas finalizaron correctamente.

## 12. Seguridad y manejo de errores

La aplicación incorpora mecanismos para mantener la integridad de los datos y controlar las operaciones.

Entre ellos:

- Validación de datos mediante Jakarta Validation.
- Restricciones de unicidad para email, teléfono y número de cuenta.
- Verificación de existencia y estado del usuario antes de crear cuentas.
- Validación de saldos y monedas.
- Manejo centralizado de excepciones mediante `GlobalExceptionHandler`.
- Respuestas HTTP diferenciadas según el tipo de error.
- Comunicación entre microservicios mediante clientes registrados en Eureka.

Las excepciones de negocio se traducen en respuestas HTTP `409 Conflict`, mientras que los recursos inexistentes generan respuestas `404 Not Found`.

Los errores de validación producen respuestas `400 Bad Request`. Los problemas de comunicación con Product Service se manejan mediante respuestas `503 Service Unavailable`.

## 13. Autor

Proyecto académico desarrollado como parte del trabajo práctico final de la asignatura.

**Plataforma de Productos Fintech**

Repositorio:

https://github.com/gaoga123/customer-service
