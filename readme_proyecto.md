# Sistema de Gestión de Inventario - BIKES DERSA

Sistema desarrollado en Java con MySQL siguiendo el patrón de diseño **MVC (Modelo-Vista-Controlador)** para la gestión de inventario de repuestos y materiales.

## 📋 Estructura del Proyecto

```
bikes-dersa/
│
├── src/
│   ├── config/
│   │   └── Conexion.java          # Configuración de conexión a BD
│   │
│   ├── modelo/
│   │   ├── Material.java          # Entidad Material
│   │   ├── EntradaMaterial.java   # Entidad Entrada de Material
│   │   ├── SalidaMaterial.java    # Entidad Salida de Material
│   │   └── Proveedor.java         # Entidad Proveedor
│   │
│   ├── dao/
│   │   ├── MaterialDAO.java       # Acceso a datos de Material
│   │   ├── EntradaMaterialDAO.java # Acceso a datos de Entrada
│   │   ├── SalidaMaterialDAO.java  # Acceso a datos de Salida
│   │   └── ProveedorDAO.java       # Acceso a datos de Proveedor
│   │
│   ├── controlador/
│   │   └── InventarioController.java # Lógica de negocio
│   │
│   ├── vista/
│   │   ├── MenuPrincipal.java     # Menú principal del sistema
│   │   ├── VistaMateriales.java   # Gestión de materiales
│   │   ├── VistaEntradas.java     # Gestión de entradas
│   │   ├── VistaSalidas.java      # Gestión de salidas
│   │   ├── VistaProveedores.java  # Gestión de proveedores
│   │   └── VistaReportes.java     # Generación de reportes
│   │
│   ├── util/
│   │   └── ReporteGenerator.java  # Generador de PDFs
│   │
│   └── Main.java                  # Clase principal de prueba
│
└── database/
    └── bikes_dersa.sql            # Script de creación de BD
```

## 🚀 Requisitos Previos

### Software Necesario
- **Java JDK 8 o superior**
- **MySQL 5.7 o superior** (o XAMPP con MySQL)
- **NetBeans IDE** (o cualquier IDE de Java)
- **MySQL Connector/J** (Driver JDBC para MySQL)

### Dependencias
- `mysql-connector-java-8.0.x.jar` (agregar al proyecto)
- `itextpdf-5.5.13.jar` (para generación de reportes PDF)
- `jcalendar-1.4.jar` (para selector de fechas en reportes)

## ⚙️ Configuración e Instalación

### 1. Configurar Base de Datos

1. Inicia MySQL (si usas XAMPP, inicia Apache y MySQL)
2. Abre phpMyAdmin o MySQL Workbench
3. Ejecuta el script `bikes_dersa.sql` para crear:
   - Base de datos `bikes_dersa`
   - Tablas necesarias
   - Triggers automáticos para actualizar stock
   - Datos de ejemplo

```sql
-- Desde MySQL Workbench o línea de comandos:
source /ruta/a/bikes_dersa.sql;
```

### 2. Configurar NetBeans

1. Abre NetBeans IDE
2. Crea un nuevo proyecto Java: `File → New Project → Java Application`
3. Nombra el proyecto: `BikesDersa`
4. Copia los archivos fuente en sus respectivos paquetes

### 3. Agregar MySQL Connector

**Opción A: Usando NetBeans**
1. Click derecho en el proyecto → `Properties`
2. Ve a `Libraries → Add JAR/Folder`
3. Selecciona `mysql-connector-java-8.0.x.jar`

**Opción B: Maven (pom.xml)**
```xml
<dependencies>
    <!-- MySQL Connector -->
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.33</version>
    </dependency>
    
    <!-- iText PDF -->
    <dependency>
        <groupId>com.itextpdf</groupId>
        <artifactId>itextpdf</artifactId>
        <version>5.5.13.3</version>
    </dependency>
    
    <!-- JCalendar -->
    <dependency>
        <groupId>com.toedter</groupId>
        <artifactId>jcalendar</artifactId>
        <version>1.4</version>
    </dependency>
</dependencies>
```

### 4. Descargar Librerías Adicionales

**Para generación de reportes PDF:**
- Descarga `itextpdf-5.5.13.jar` desde [Maven Central](https://mvnrepository.com/artifact/com.itextpdf/itextpdf/5.5.13.3)
- Agrega el JAR al proyecto

**Para selector de fechas:**
- Descarga `jcalendar-1.4.jar` desde [JCalendar](https://toedter.com/jcalendar/)
- Agrega el JAR al proyecto

### 5. Configurar Conexión

Edita `config/Conexion.java` con tus credenciales:

```java
private static final String URL = "jdbc:mysql://localhost:3306/bikes_dersa";
private static final String USER = "root";
private static final String PASSWORD = "tu_contraseña"; // Cambia esto
```

## 🎯 Uso del Sistema

### Iniciar el Sistema

**Opción 1: Ejecutar el Menú Principal (Recomendado)**
```bash
# Ejecuta la clase MenuPrincipal.java
java vista.MenuPrincipal
```

El menú principal ofrece acceso a:
- 📦 Gestión de Materiales
- 📥 Registro de Entradas
- 📤 Registro de Salidas
- 👥 Gestión de Proveedores
- 📊 Generación de Reportes
- ℹ️ Resumen del Sistema

**Opción 2: Ejecutar Módulos Individuales**
```bash
# Vista de materiales
java vista.VistaMateriales

# Vista de proveedores
java vista.VistaProveedores

# Vista de reportes
java vista.VistaReportes
```

### Gestión de Proveedores

#### Registrar Proveedor
```java
InventarioController controller = new InventarioController();

controller.registrarProveedor(
    "Repuestos Lima SAC",  // nombre
    "20456789012",         // RUC (11 dígitos)
    "987654321",           // teléfono
    "ventas@lima.com",     // email
    "Av. Principal 123"    // dirección
);
```

#### Consultar Proveedores
```java
// Listar todos
List<Proveedor> proveedores = controller.listarProveedores();

// Buscar por nombre
List<Proveedor> resultado = controller.buscarProveedores("Repuestos");

// Buscar por RUC
Proveedor proveedor = controller.buscarProveedorPorRuc("20456789012");

// Top proveedores
List<Proveedor> top = controller.obtenerProveedoresFrecuentes(5);
```

### Generar Reportes

#### Desde la Interfaz Gráfica
1. Abrir `VistaReportes.java`
2. Seleccionar el tipo de reporte
3. Configurar fechas (si aplica)
4. Hacer clic en el botón correspondiente
5. Elegir ubicación para guardar el PDF

#### Programáticamente
```java
ReporteGenerator generador = new ReporteGenerator();

// Reporte de inventario
generador.generarReporteInventario("reportes/inventario.pdf");

// Reporte de entradas
Date inicio = Date.valueOf("2025-01-01");
Date fin = Date.valueOf("2025-01-31");
generador.generarReporteEntradas("reportes/entradas.pdf", inicio, fin);

// Reporte de salidas
generador.generarReporteSalidas("reportes/salidas.pdf", inicio, fin);

// Reporte de proveedores
generador.generarReporteProveedores("reportes/proveedores.pdf");

// Alerta de stock bajo
generador.generarReporteStockBajo("reportes/stock_bajo.pdf");
```

### Operaciones Básicas

#### Registrar Material
```java
InventarioController controller = new InventarioController();

controller.registrarMaterial(
    "Aceite Motor 20W-50",  // nombre
    "Lubricante",           // tipo
    10,                     // cantidad inicial
    25.50,                  // precio
    5                       // stock mínimo
);
```

#### Registrar Entrada
```java
controller.registrarEntrada(
    1,                      // id del material
    1,                      // id del proveedor
    20,                     // cantidad
    24.00,                  // precio de compra
    Date.valueOf("2025-01-15"),
    "FAC-001",             // número factura
    "Compra mensual"       // observaciones
);
```

#### Registrar Salida
```java
controller.registrarSalida(
    1,                      // id del material
    5,                      // cantidad
    Date.valueOf("2025-01-16"),
    "Servicio mantenimiento", // motivo
    null,                   // id servicio (opcional)
    "Cliente: Juan Pérez"  // observaciones
);
```

#### Consultar Stock
```java
// Listar todos los materiales
List<Material> materiales = controller.listarMateriales();

// Buscar por nombre
List<Material> resultado = controller.buscarMateriales("Aceite");

// Materiales con stock bajo
List<Material> stockBajo = controller.obtenerMaterialesStockBajo();
```

## 🏗️ Patrón de Diseño MVC

### Modelo (Model)
Representa los datos y la lógica de negocio:
- `Material.java`
- `EntradaMaterial.java`
- `SalidaMaterial.java`

### Vista (View)
Interfaz de usuario (por implementar con Swing/JavaFX):
- Formularios de registro
- Tablas de visualización
- Reportes

### Controlador (Controller)
Gestiona la comunicación entre Modelo y Vista:
- `InventarioController.java` - Lógica de negocio
- Validaciones
- Coordinación de operaciones

### DAO (Data Access Object)
Capa de acceso a datos:
- `MaterialDAO.java`
- `EntradaMaterialDAO.java`
- `SalidaMaterialDAO.java`

## 📊 Funcionalidades Implementadas

### Gestión de Inventario
✅ CRUD completo de materiales  
✅ Registro de entradas con actualización automática de stock  
✅ Registro de salidas con validación de stock disponible  
✅ Consulta de inventario en tiempo real  
✅ Alertas de stock bajo  
✅ Historial de movimientos (entradas/salidas)  
✅ Búsqueda y filtrado de materiales  

### Gestión de Proveedores
✅ CRUD completo de proveedores  
✅ Validación de RUC (11 dígitos)  
✅ Historial de compras por proveedor  
✅ Ranking de proveedores más frecuentes  
✅ Cálculo de inversión total por proveedor  

### Sistema de Reportes PDF
✅ **Reporte de Inventario Completo**
   - Listado de todos los materiales
   - Stock actual y valores
   - Identificación de stock bajo

✅ **Reporte de Entradas**
   - Compras por período
   - Detalle de proveedores
   - Total invertido

✅ **Reporte de Salidas**
   - Salidas por período
   - Motivos de salida
   - Materiales más utilizados

✅ **Reporte de Proveedores**
   - Listado completo
   - Total de compras por proveedor
   - Datos de contacto

✅ **Alerta de Stock Bajo**
   - Materiales críticos
   - Diferencia con stock mínimo
   - Recomendaciones

### Interfaz Gráfica
✅ Menú principal integrado con diseño moderno  
✅ Vista de gestión de materiales (CRUD completo)  
✅ Vista de gestión de entradas con filtros y búsqueda  
✅ Vista de gestión de salidas con validación de stock  
✅ Vista de gestión de proveedores  
✅ Vista de generación de reportes con selectores de fecha  
✅ Validaciones en tiempo real  
✅ Mensajes de confirmación y error  
✅ Actualizaciones automáticas de stock  
✅ Alertas visuales de stock bajo  

### Base de Datos
✅ Triggers automáticos en base de datos  
✅ Relaciones entre tablas  
✅ Integridad referencial  

## 🔐 Características de Seguridad

- Uso de PreparedStatement para prevenir SQL Injection
- Validaciones en el controlador antes de operaciones
- Manejo de excepciones SQL
- Verificación de stock antes de salidas
- Transacciones automáticas con triggers

## 📈 Próximas Implementaciones

- [ ] Módulo de clientes completo
- [ ] Módulo de servicios con seguimiento
- [ ] Gráficos estadísticos con JFreeChart
- [ ] Sistema de usuarios y permisos
- [ ] Backup automático de base de datos
- [ ] Exportación a Excel
- [ ] Notificaciones por email de stock bajo
- [ ] Dashboard con métricas en tiempo real
- [ ] Impresión de facturas y recibos

## 🐛 Solución de Problemas Comunes

### Error: "No suitable driver found"
**Solución:** Asegúrate de tener el MySQL Connector agregado al proyecto

### Error: "Access denied for user"
**Solución:** Verifica usuario y contraseña en `Conexion.java`

### Error: "Unknown database 'bikes_dersa'"
**Solución:** Ejecuta el script SQL para crear la base de datos

### Stock no se actualiza
**Solución:** Verifica que los triggers estén creados correctamente

## 👨‍💻 Autor

**Renzo Felipe Prada Martos**  
Universidad Tecnológica del Perú  
Código: U20207041

## 📄 Licencia

Este proyecto es parte del curso de Análisis y Diseño de Sistemas de Información.

---

**Fecha de Creación:** Diciembre 2025  
**Última Actualización:** Diciembre 2025