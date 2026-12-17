# Kata 6: persistencia de libros con SQLite

Autora: Sofía Rivero Perea

## 1. Objetivo de la entrega

En esta kata he desarrollado una aplicación que consulta libros desde una base de datos SQLite y muestra un resumen con sus títulos, el número total de libros y la media de páginas.

El objetivo es separar la lógica de la aplicación del almacenamiento de los datos mediante un puerto común y dos adaptadores: uno de SQLite y otro en memoria. Esto permite cambiar el origen de los datos sin modificar el caso de uso.

## 2. Cómo compilar y ejecutar

1. Clonar o descargar el repositorio y abrirlo en IntelliJ IDEA como proyecto Maven.
2. Configurar un JDK 21 o superior y cargar las dependencias con Load Maven Changes.
3. En el panel Maven, ejecutar Lifecycle → compile.
4. Ejecutar `CreateDatabase.java` para generar la base de datos `data/books.db` a partir del script `books.sql`.
5. Ejecutar `Main.java` mediante el triángulo verde.

Sin argumentos, la versión final consulta los libros que tienen al menos 300 páginas.

Para cambiar el origen de los datos o el filtro, utilizo Run → Edit Configurations → Main → Program arguments.

| Argumentos | Consulta |
| --- | --- |
| `sqlite 0` | Todos los libros desde SQLite. |
| `sqlite 200` | Libros de al menos 200 páginas. |
| `sqlite 300` | Libros de al menos 300 páginas. |
| `memory 300` | La misma consulta utilizando memoria. |

La base de datos se genera localmente y está excluida del repositorio mediante `.gitignore`. El script SQL necesario para crearla está incluido.

## 3. Dependencias y versión de JDK

| Tecnología | Versión | Uso |
| --- | --- | --- |
| Java | 21 o superior | Compilación y ejecución. |
| Maven | 3.9 o superior | Gestión del proyecto y las dependencias. |
| SQLite JDBC | 3.54.1.0 | Conexión y consultas a SQLite. |
| JUnit Jupiter | 5.11.4 | Pruebas automatizadas. |
| IntelliJ IDEA | - | Entorno de desarrollo. |

## 4. Estructura de la entrega y clases principales

El código fuente se encuentra en `src/main/java`, bajo el paquete `software.ulpgc.katas`.

| Clase o archivo | Responsabilidad |
| --- | --- |
| `architecture.Book` | Representa un libro mediante su identificador, título y número de páginas. |
| `architecture.BookRepository` | Puerto de salida que define la consulta de libros. |
| `architecture.BookSummary` | Obtiene los libros y calcula el resumen. |
| `infrastructure.SqliteBookRepository` | Consulta SQLite y transforma las filas en objetos Book. |
| `infrastructure.InMemoryBookRepository` | Obtiene los mismos datos desde una lista en memoria. |
| `CreateDatabase` | Crea e inicializa la base de datos. |
| `Main` | Selecciona el adaptador y muestra el resultado. |
| `books.sql` | Define la tabla y los datos iniciales. |
| `BookRepositoryTest` | Contiene las pruebas automatizadas. |

### Separación de responsabilidades

He utilizado `BookRepository` como interfaz común para los dos adaptadores. `BookSummary` recibe esta interfaz mediante su constructor, por lo que desconoce de dónde proceden los datos.

En `SqliteBookRepository` utilizo `PreparedStatement` para introducir el filtro en la consulta y transformo cada fila del `ResultSet` en un objeto `Book`. Gestiono los errores mediante `SQLException` y cierro los recursos con try-with-resources.

Para sustituir SQLite por otro almacenamiento, basta con implementar el mismo puerto y seleccionar el adaptador correspondiente en `Main`.

## 5. Vídeo explicativo

[https://youtu.be/DGU2o-zCmO0](https://youtu.be/DGU2o-zCmO0)

## 6. Repeticiones de la kata

He reconstruido la kata tres veces manteniendo la misma estructura, las clases y los datos. La variación consiste en cambiar el número mínimo de páginas de la consulta predeterminada.

| Repetición | Rama de consulta | Variación |
| --- | --- | --- |
| R1 | [develop_one](https://github.com/SofiaRivero333/kata6/tree/develop_one) | Consulta todos los libros. |
| R2 | [develop_two](https://github.com/SofiaRivero333/kata6/tree/develop_two) | Consulta libros de al menos 200 páginas. |
| R3 | [develop_third](https://github.com/SofiaRivero333/kata6/tree/develop_third) | Consulta libros de al menos 300 páginas. |

La rama `master` contiene la versión final correspondiente a R3.

## 7. Evidencias de verificación y pruebas realizadas

Las tres repeticiones compilan con Java 21 y superan las ocho pruebas de `BookRepositoryTest`.

| Repetición | Total de libros | Media de páginas | Pruebas superadas |
| --- | --- | --- | --- |
| R1 | 4 | 280.00 | 8/8 |
| R2 | 3 | 313.33 | 8/8 |
| R3 | 2 | 360.00 | 8/8 |

### 7.1. Consulta correcta

Al ejecutar la versión final sin argumentos se obtiene:

```text
Libros con al menos 300 páginas:
3. Arquitectura de software — 320 páginas
4. Algoritmos — 400 páginas
Total de libros: 2
Media de páginas: 360.00
```

### 7.2. Cambio de origen de datos

Al ejecutar `Main` con los argumentos `sqlite 300` y `memory 300`, ambos adaptadores producen el mismo resumen.

### 7.3. Fallo de acceso a la base de datos

Para comprobar la gestión de errores, utilizo los argumentos:

```text
sqlite 0 data/inexistente.db
```

El programa muestra:

```text
Error: No existe la base de datos: data/inexistente.db
```

### 7.4. Pruebas automatizadas

Ejecuto `BookRepositoryTest` desde IntelliJ o mediante Maven → Lifecycle → test.

Las pruebas comprueban la consulta de libros, la equivalencia entre los dos adaptadores, el cálculo de las medias, los errores de acceso a SQLite, una tabla vacía, la inicialización sin duplicados y los filtros negativos.

Resultado:

```text
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
