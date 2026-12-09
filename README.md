# BiciLog - Sistema de Gestión de Transporte en Bicicleta

Aplicación de escritorio desarrollada en **Java 21**, **JavaFX 21** y **MySQL** bajo arquitectura **MVC + DAO/Repository** para la Evaluación Final Transversal (EFT) de **DSY1102 - Desarrollo Orientado a Objetos**.

## Equipo de Desarrollo
- **Integrante 1:** Angelo Herrera
- **Integrante 2:** Amaro Escobar
- **Sección:** 005D | **Docente:** Arturo Alex Vargas Reyes
- **Variantes asignadas:** R3 (Tope de solicitudes activas por tipo) / I1 (Identidad visual ecológica BiciLog)

## Características principales
- **Modelo POO (EA1):** Jerarquía con clase abstracta `OrdenEnvio`, subclases `EnvioDocumentos` y `EnvioPaquete`, interfaz de negocio `Resumible`, relación `1:N` con `Remitente`, encapsulamiento, sobrecarga y excepciones personalizadas (`ValidacionException`, `PersistenciaException`).
- **Interfaz JavaFX (EA2):** Vista principal con `TableView` observable, búsqueda dinámica en tiempo real sin botón de confirmación, ventana secundaria modal para registro/edición con habilitación dinámica según tipo de envío, y tema CSS propio (**Variante I1**).
- **Persistencia Relacional (EA3):** Esquema MySQL normalizado en 3FN, clase `ConexionBD` centralizada, implementaciones DAO con `PreparedStatement` y capa `BiciLogRepository` que valida la regla de negocio **Variante R3** (máximo 10 `EnvioDocumentos` y 8 `EnvioPaquete` activas, excluyendo `Finalizada`).

## Estructura del Proyecto
- `src/main/java/cl/duoc/bicilog/app`: Clases de arranque (`App`, `Launcher`).
- `src/main/java/cl/duoc/bicilog/model`: Entidades del dominio y reglas de cálculo.
- `src/main/java/cl/duoc/bicilog/exception`: Excepciones específicas de validación y persistencia.
- `src/main/java/cl/duoc/bicilog/conexion`: Gestión centralizada de conexión JDBC.
- `src/main/java/cl/duoc/bicilog/dao`: Contratos DAO e implementaciones MySQL parametrizadas.
- `src/main/java/cl/duoc/bicilog/repository`: Centralización de operaciones y reglas de negocio (R3).
- `src/main/java/cl/duoc/bicilog/controller`: Controladores JavaFX (`MainController`, `FormController`).
- `src/main/resources/cl/duoc/bicilog/view`: Vistas FXML (`main-view.fxml`, `form-view.fxml`) y hoja de estilos (`bicilog.css`).
- `database/`: Script SQL (`bicilog_mysql.sql`) y Modelo Entidad-Relación (`MER_BiciLog.md`).

## Ejecución
1. Ejecutar el script `database/bicilog_mysql.sql` en MySQL Workbench.
2. Configurar credenciales en `ConexionBD.java` si difieren de `root` / clave vacía.
3. Ejecutar con Maven: `mvn clean javafx:run`.
