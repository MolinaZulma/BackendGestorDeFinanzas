# Gestor de Finanzas - Backend

Este es el backend para la aplicación de gestión de finanzas personales. Proporciona una API RESTful para manejar usuarios, categorías y transacciones, 
con un sistema de autenticación seguro basado en JSON Web Tokens (JWT).

## ✨ Características Principales

- **Autenticación y Seguridad**: Registro e inicio de sesión de usuarios con contraseñas cifradas y autenticación mediante JWT.
- **Gestión de Transacciones**: Operaciones CRUD (Crear, Leer, Actualizar, Eliminar) para ingresos y egresos.
- **Gestión de Categorías**: Operaciones CRUD para que los usuarios personalicen sus categorías de gastos e ingresos.
- **Reportes Financieros**:
  - Cálculo del balance neto (ingresos - egresos).
  - Distribución de gastos/ingresos por categoría.
  - Filtrado de transacciones por rango de fechas.
- **Paginación**: Soporte para paginación en listados de transacciones para un rendimiento óptimo.
- **Documentación de API**: Documentación interactiva de la API generada con Swagger (OpenAPI).

## 🛠️ Tecnologías Utilizadas

- **Lenguaje**: Java 17+
- **Framework**: Spring Boot 3
- **Seguridad**: Spring Security 6
- **Base de Datos**: Spring Data JPA (Hibernate) con MySQL
- **Autenticación**: JSON Web Tokens (JWT)
- **Build Tool**: Maven
- **Librerías**:
  - `jjwt`: Para la creación y validación de tokens JWT.
  - `Lombok`: Para reducir el código boilerplate en las entidades y DTOs.
  - `springdoc-openapi`: Para la generación automática de la documentación de la API.

---

## 🚀 Cómo Empezar

Sigue estos pasos para configurar y ejecutar el proyecto en tu entorno local.

### Prerrequisitos

- **Java Development Kit (JDK)**: Versión 17 o superior.
- **Maven**: Versión 3.6 o superior.
- **MySQL**: Un servidor de base de datos MySQL en ejecución.

### 1. Clonar el Repositorio

```bash
git clone https://github.com/tu-usuario/gestor-finanzas-backend.git
cd gestor-finanzas-backend/demo
```

### 2. Configurar la Base de Datos

Asegúrate de que tu servidor MySQL esté activo. La aplicación creará automáticamente la base de datos `gestor_finanzas_db` si no existe, 
gracias a la configuración en la URL de conexión.

### 3. Configurar las Variables de Entorno

1.  Crea una copia del archivo de ejemplo:
    ```bash
    # En la carpeta src/main/resources/
    cp application.properties.example application.properties
    ```
2.  Abre el nuevo archivo `application.properties` y modifica los siguientes valores:
    ```properties
    # Cambia 'root' y 'Allende1977*' por tus credenciales de MySQL
    spring.datasource.username=tu_usuario_mysql
    spring.datasource.password=tu_contraseña_mysql

    # ¡MUY IMPORTANTE! Cambia la clave secreta por una cadena larga y aleatoria.
    # Puedes generar una aquí: https://www.lastpass.com/features/password-generator
    jwt.secret=UNA_CLAVE_SECRETA_NUEVA_MUY_LARGA_Y_SEGURA
    ```

### 4. Compilar y Ejecutar la Aplicación

Puedes ejecutar la aplicación usando el plugin de Maven para Spring Boot:

```bash
mvn spring-boot:run
```

La aplicación se iniciará y estará disponible en `http://localhost:8080`.

## 📖 Documentación de la API (Swagger)

Una vez que la aplicación esté en ejecución, puedes acceder a la documentación interactiva de la API a través de Swagger UI en la siguiente URL:

**http://localhost:8080/swagger-ui.html**

Desde aquí, puedes explorar todos los endpoints, ver los modelos de datos y probar la API directamente 
(recuerda obtener un token JWT desde el endpoint `/api/auth/login` y usarlo en el botón "Authorize").
