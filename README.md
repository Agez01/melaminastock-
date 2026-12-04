# MelaminaStock

Sistema web para la gestión y control de inventarios de materias primas y productos
terminados de una carpintería de muebles de melamina.

Proyecto del curso **Marcos de Desarrollo Web – Sección 20799** (Avance de Proyecto Final N.° 3).

## Tecnologías

| Capa | Tecnología |
|---|---|
| Backend | Java 21, Spring Boot 4.1.1, Spring MVC, Spring Data JPA |
| Frontend | Thymeleaf, Bootstrap 5, Bootstrap Icons |
| Base de datos | MySQL / MariaDB (XAMPP), MySQL Connector/J |
| Validación | Jakarta Bean Validation |
| Pruebas | JUnit 5, Mockito, MockMvc, H2 en modo MySQL |
| Construcción | Maven Wrapper |

## Requisitos

- JDK 21
- MySQL o MariaDB iniciado (por ejemplo, desde XAMPP)
- Puerto 3306 disponible

## Base de datos

La configuración está en `src/main/resources/application.properties`
(usuario `root`, sin contraseña por defecto en XAMPP).

### Instalación nueva

Ejecutar `database/melaminastock_script.sql` en phpMyAdmin o desde la consola:

```bash
mysql -u root --default-character-set=utf8mb4 < database/melaminastock_script.sql
```

> El script **reinicia** el esquema: elimina las tablas de `melaminastock_db` y las
> vuelve a crear con los datos de demostración.

### Base de datos existente de una entrega anterior

Ejecutar una sola vez `database/melaminastock_migracion_apf3.sql`. Corrige la columna
obsoleta `orden_trabajo.numero_ot`, los códigos de OT vacíos, las tildes corruptas, la
clave foránea de retazos y el stock de los movimientos de demostración.

```bash
mysql -u root --default-character-set=utf8mb4 < database/melaminastock_migracion_apf3.sql
```

## Ejecución

```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

La aplicación queda disponible en <http://localhost:8080>.

## Rutas principales

| Ruta | Descripción |
|---|---|
| `/` | Panel general con indicadores y alertas |
| `/materiales` | Catálogo, búsqueda y CRUD de materiales |
| `/movimientos` | Historial y registro de entradas/salidas |
| `/mermas` | Registro y eliminación de retazos |
| `/alertas` | Materiales en o bajo el stock mínimo |

## Reglas de negocio

- El **stock actual** de un material existente solo se modifica desde `/movimientos`
  (entradas y salidas). El formulario de edición actualiza datos descriptivos y stock
  mínimo, pero ignora cualquier cambio manual del stock. El stock inicial se captura
  al crear el material.
- Los **movimientos son un registro de auditoría**: no se editan ni eliminan desde la
  interfaz. Los materiales y los retazos sí tienen operaciones de creación, consulta,
  edición (materiales) y eliminación.
- Una salida mayor al stock disponible se rechaza con `StockInsuficienteException` y
  no descuenta existencias.
- El stock y su movimiento se guardan en la misma transacción.
- Un material se considera bajo mínimo cuando `stock_actual <= stock_minimo`.
- Los retazos deben medir entre 0,05 y 3,00 metros por lado y pertenecer a un tablero
  (`unidad_medida = plancha` o nombre con "tablero").
- Los códigos de material y de orden de trabajo son únicos; el formulario muestra un
  error amigable en lugar de una página 500.
- Las medidas de los retazos se almacenan en milímetros y se muestran en metros.

## Pruebas

```bash
.\mvnw.cmd test
```

Las pruebas usan H2 en memoria y no requieren MySQL. Cubren:

- `MaterialServiceTest`: filtros, normalización, actualización sin tocar stock y alertas.
- `MovimientoServiceTest`: entradas, salidas válidas, stock insuficiente y parámetros inválidos.
- `RetazoServiceTest`: validación de medidas/tablero, guardado, eliminación y filtros.
- `MaterialControllerTest`: listado, alta, duplicados, validaciones, edición y eliminación.
- `MovimientoControllerTest`: entrada, salida, error de stock y advertencia de mínimo.

## Estructura

```
src/main/java/com/proyectomobiliario/melaminastock/
├── controller/       Controladores MVC y manejo global de errores
├── interfaceService/ Contrato del servicio de materiales
├── interfaces/       Repositorios Spring Data JPA
├── model/            Entidades JPA, enums y converter de medidas
└── service/          Lógica de negocio y excepciones

src/main/resources/
├── templates/        Vistas Thymeleaf
└── application.properties

database/
├── melaminastock_script.sql          Esquema completo + datos iniciales
└── melaminastock_migracion_apf3.sql  Migración para bases anteriores
```

## Datos de demostración

Al arrancar, la aplicación carga materiales, órdenes de trabajo, movimientos y retazos
solo si las tablas correspondientes están vacías. Los movimientos de demostración se
registran con la misma lógica que la interfaz, por lo que el historial y las existencias
quedan cuadrados.
