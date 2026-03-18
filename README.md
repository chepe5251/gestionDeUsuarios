# 📦 Sistema de Gestión de Productos

> Proyecto académico universitario desarrollado en Java puro.
> Implementa un CRUD completo con persistencia en archivos de texto y arquitectura por capas.

---

## Tabla de contenidos

- [Descripción](#descripción)
- [Arquitectura](#arquitectura)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Tecnologías](#tecnologías)
- [Requisitos previos](#requisitos-previos)
- [Instalación y ejecución](#instalación-y-ejecución)
- [Modos de uso](#modos-de-uso)
- [Operaciones CRUD](#operaciones-crud)
- [Persistencia en archivo](#persistencia-en-archivo)
- [Validaciones](#validaciones)
- [Flujo de datos entre capas](#flujo-de-datos-entre-capas)

---

## Descripción

Sistema de gestión de inventario de productos desarrollado en Java sin frameworks ni bases de datos. Toda la información se persiste en un archivo de texto plano (`productos.txt`) usando el separador `|`.

El sistema cuenta con **dos modos de uso**:

| Modo | Clase | Descripción |
|------|-------|-------------|
| Consola | `Main.java` | Menú interactivo en terminal |
| Interfaz gráfica | `MainGUI.java` | Ventana con tabla y botones (Java Swing) |

---

## Arquitectura

El proyecto sigue una **arquitectura por capas** estricta. Cada capa tiene una única responsabilidad y solo se comunica con la capa inmediatamente inferior.

```
┌─────────────────────────────────────────────┐
│            CAPA DE PRESENTACIÓN             │
│   Main.java / MainGUI.java                  │
│   → Muestra menú, captura datos, muestra    │
│     resultados. No toca archivos.           │
└────────────────────┬────────────────────────┘
                     │ llama a
┌────────────────────▼────────────────────────┐
│           CAPA DE NEGOCIO                   │
│   ProductoService.java                      │
│   → Valida datos, aplica reglas del         │
│     sistema. No toca archivos.              │
└────────────────────┬────────────────────────┘
                     │ llama a
┌────────────────────▼────────────────────────┐
│           CAPA DE DATOS (DAO)               │
│   ProductoDAO.java                          │
│   → Lee y escribe en productos.txt.         │
│     No interactúa con el usuario.           │
└────────────────────┬────────────────────────┘
                     │ lee/escribe
┌────────────────────▼────────────────────────┐
│           PERSISTENCIA                      │
│   productos.txt                             │
│   Formato: id|nombre|precio|cantidad        │
└─────────────────────────────────────────────┘

         ┌──────────────────────┐
         │  CAPA DE ENTIDADES   │
         │  Producto.java       │
         │  → Objeto de datos   │
         │    puro (POJO)       │
         └──────────────────────┘
              ▲ usada por todas las capas
```

---

## Estructura del proyecto

```
quiz/
│
├── src/
│   ├── entidades/
│   │   └── Producto.java          # Entidad: atributos, getters, setters
│   │
│   ├── datos/
│   │   └── ProductoDAO.java       # Acceso a datos: lectura/escritura del .txt
│   │
│   ├── negocio/
│   │   └── ProductoService.java   # Lógica de negocio: validaciones y reglas
│   │
│   └── presentacion/
│       ├── Main.java              # Interfaz de consola (Scanner)
│       └── MainGUI.java           # Interfaz gráfica (Java Swing)
│
├── out/                           # Clases compiladas (generado automáticamente)
├── productos.txt                  # Datos persistidos (generado en ejecución)
├── .gitignore
├── LICENSE
└── README.md
```

---

## Tecnologías

| Tecnología | Uso |
|------------|-----|
| Java 17+ | Lenguaje principal |
| Java Swing | Interfaz gráfica |
| `BufferedReader` / `BufferedWriter` | Lectura y escritura de archivos |
| `Scanner` | Entrada de datos en consola |
| `try-with-resources` | Manejo seguro de archivos |

> No se usan frameworks, bases de datos ni librerías externas.

---

## Requisitos previos

- **JDK 17 o superior** instalado
- Variable de entorno `JAVA_HOME` configurada (opcional pero recomendada)

Verificar instalación:

```bash
java -version
javac -version
```

---

## Instalación y ejecución

### 1. Clonar el repositorio

```bash
git clone https://github.com/tu-usuario/quiz.git
cd quiz
```

### 2. Compilar el proyecto

```bash
javac -sourcepath src -d out src/presentacion/Main.java
```

> Solo se necesita compilar una vez. Si modificas algún archivo, vuelve a ejecutar este comando.

### 3. Ejecutar

**Modo consola:**
```bash
java -cp out presentacion.Main
```

**Modo interfaz gráfica:**
```bash
java -cp out presentacion.MainGUI
```

---

## Modos de uso

### Consola

```
===========================================
   SISTEMA DE GESTIÓN DE PRODUCTOS
===========================================

-------------------------------------------
  MENÚ PRINCIPAL
-------------------------------------------
  1. Agregar producto
  2. Listar todos los productos
  3. Buscar producto por ID
  4. Modificar producto
  5. Eliminar producto
  6. Salir
-------------------------------------------
Seleccione una opción:
```

### Interfaz gráfica (Swing)

La ventana principal muestra:

- **Encabezado** con gradiente azul oscuro
- **Tabla** con todos los productos cargados del archivo
- **Barra de botones**: Agregar, Modificar, Eliminar, Buscar, Refrescar
- **Barra de estado** inferior con el resultado de la última operación

Para **Modificar** o **Eliminar**, primero haz clic en una fila de la tabla para seleccionarla.

---

## Operaciones CRUD

| Operación | Descripción | Método en DAO | Método en Service |
|-----------|-------------|---------------|-------------------|
| **Create** | Agrega un nuevo producto al archivo | `guardar()` | `agregarProducto()` |
| **Read** | Lista todos los productos o busca por ID | `listar()` / `buscarPorId()` | `listarProductos()` / `buscarPorId()` |
| **Update** | Reescribe el archivo con los datos modificados | `actualizar()` | `modificarProducto()` |
| **Delete** | Reescribe el archivo sin el producto eliminado | `eliminar()` | `eliminarProducto()` |

### Detalle de implementación

**Agregar** — usa modo `append` (no borra el archivo):
```java
new FileWriter(RUTA_ARCHIVO, true)  // true = agregar al final
```

**Modificar / Eliminar** — reescribe el archivo completo:
```java
// 1. Leer todos los productos en memoria
List<Producto> productos = listar();
// 2. Aplicar el cambio en la lista
productos.set(i, productoActualizado);  // o: productos.remove(i)
// 3. Reescribir el archivo desde cero
new FileWriter(RUTA_ARCHIVO, false)  // false = sobreescribir
```

---

## Persistencia en archivo

Toda la información se guarda en `productos.txt`, en la raíz del proyecto.

### Formato de cada línea

```
id|nombre|precio|cantidad
```

### Ejemplo del archivo

```
1|Laptop|1500000.0|3
2|Mouse|35000.0|15
3|Teclado Mecánico|120000.0|8
4|Monitor|850000.0|5
5|Auriculares|75000.0|12
```

### Conversión objeto ↔ texto

| Dirección | Método | Ejemplo |
|-----------|--------|---------|
| Objeto → texto | `convertirALinea(Producto)` | `1\|Laptop\|1500000.0\|3` |
| Texto → objeto | `convertirAProducto(String)` | `new Producto(1, "Laptop", 1500000.0, 3)` |

El delimitador `|` requiere escapado con `\\|` en `split()` porque es un carácter especial en expresiones regulares de Java.

---

## Validaciones

Todas las validaciones se aplican en `ProductoService.java` antes de llamar al DAO.

| Campo | Regla |
|-------|-------|
| `id` | Debe ser mayor que 0 |
| `id` | No puede estar duplicado |
| `nombre` | No puede estar vacío ni ser solo espacios |
| `precio` | Debe ser mayor que 0 |
| `cantidad` | No puede ser negativa |

Casos especiales manejados:

- Archivo `productos.txt` inexistente → se crea automáticamente al agregar el primer producto
- Archivo vacío → se retorna lista vacía sin error
- Líneas con formato incorrecto → se ignoran con advertencia en consola
- Entrada de datos incorrecta en consola → el `Scanner` repite la solicitud hasta recibir un valor válido

---

## Flujo de datos entre capas

Ejemplo completo al **agregar un producto**:

```
Usuario ingresa datos
        │
        ▼
[Presentación] Main.java / MainGUI.java
  → Captura: id=1, nombre="Laptop", precio=1500000, cantidad=3
  → Llama: servicio.agregarProducto(1, "Laptop", 1500000, 3)
        │
        ▼
[Negocio] ProductoService.java
  → Valida que id > 0 ✓
  → Valida que nombre no esté vacío ✓
  → Valida que precio > 0 ✓
  → Valida que cantidad >= 0 ✓
  → Consulta: ¿ya existe un producto con id=1? → No ✓
  → Crea: new Producto(1, "Laptop", 1500000, 3)
  → Llama: dao.guardar(producto)
        │
        ▼
[Datos] ProductoDAO.java
  → Convierte: "1|Laptop|1500000.0|3"
  → Escribe al final de productos.txt
        │
        ▼
[Archivo] productos.txt
  1|Laptop|1500000.0|3   ← línea agregada
```
