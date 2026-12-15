# TCG Vault

Aplicación de escritorio para registrar y organizar cartas coleccionables que una tienda recibe en consignación. Proyecto de la Evaluación Final Transversal de DSY1102, Programación Orientada a Objetos.

- **Integrantes:** Martín Segura y Víctor Núñez
- **Docente:** José Luis Greau Arias
- **Sección:** 004D
- **Sede:** Valparaíso, Chile

El informe corregido con el caso de negocio, el MER y la planificación está en [`TCG_Vault_Informe.md`](TCG_Vault_Informe.md). La misma versión en LaTeX está en `TCG_Vault_Informe.tex`.

## Descripción

La aplicación permite registrar cartas de tres juegos (Pokémon, Magic y Mitos y Leyendas), asociarlas a un coleccionista, controlar su estado y obtener un precio de venta sugerido. La información se guarda en MySQL mediante el patrón DAO.

La variante sorteada es **R2 e I4**:

- **R2:** un coleccionista puede tener como máximo **3 cartas**. Un intento de superar el límite se rechaza con un mensaje que indica el motivo.
- **I4:** la vista principal muestra en todo momento la cantidad de cartas registradas y la suma de su precio calculado, actualizadas después de cada alta, edición o eliminación.

Las variantes R1, R3, R4, I1, I2 e I3 no se implementan. La búsqueda de RF3 se mantiene y no se ofrece filtro por juego.

## Tecnologías

- Java 21
- JavaFX 21.0.5 con FXML
- MySQL 8 (el script también funciona en MariaDB reciente)
- Maven (incluye Maven Wrapper)
- JDBC con `mysql-connector-j`
- JUnit 5 para pruebas unitarias

## Estructura del proyecto

```
EFT_POO/
├── pom.xml
├── mvnw / mvnw.cmd
├── README.md
├── TCG_Vault_Informe.md
├── TCG_Vault_Informe.tex
├── docs/
│   ├── mer.mmd
│   └── mer.png
├── scripts/
│   └── tcgvault_mysql.sql
└── src/
    ├── main/
    │   ├── java/cl/duoc/tcgvault/
    │   │   ├── App.java
    │   │   ├── Launcher.java
    │   │   ├── conexion/ConexionBD.java
    │   │   ├── controller/MainController.java
    │   │   ├── dao/                 (contratos, implementaciones JDBC y PersistenciaException)
    │   │   └── model/               (Carta, CartaPokemon, CartaMagic, CartaMitos,
    │   │                             Etiquetable, IndicadoresCarta, ReglaLimiteColeccionista,
    │   │                             limites, enums y Coleccionista)
    │   └── resources/cl/duoc/tcgvault/view/
    │       ├── main-view.fxml
    │       └── styles.css
    └── test/java/cl/duoc/tcgvault/model/
        ├── IndicadoresCartaTest.java
        └── ReglaLimiteColeccionistaTest.java
```

## Base de datos

El esquema está normalizado hasta tercera forma normal y usa **cinco tablas**:

| Tabla | Contenido |
| --- | --- |
| `coleccionista` | Entidad relacionada; una fila por coleccionista |
| `carta` | Datos comunes de todas las cartas; no tiene columnas propias de un juego |
| `carta_pokemon` | Tipo y etapa de las cartas Pokémon; PK y FK `carta_id` |
| `carta_magic` | Color y tipo de carta de las cartas Magic; PK y FK `carta_id` |
| `carta_mitos` | Raza y tipo de carta de las cartas de Mitos y Leyendas; PK y FK `carta_id` |

Las tres tablas de detalle se relacionan 1:1 con `carta` y usan `ON DELETE CASCADE`. El MER editable está en `docs/mer.mmd` y su imagen en `docs/mer.png`.

1. Abre MySQL Workbench o la consola de MySQL.
2. Ejecuta el script completo `scripts/tcgvault_mysql.sql`. Crea la base `tcgvault`, las cinco tablas y carga los datos ficticios de la demostración. El script elimina y vuelve a crear la base `tcgvault`, así que no lo ejecutes si tienes datos que quieras conservar.
3. Revisa las credenciales en `src/main/java/cl/duoc/tcgvault/conexion/ConexionBD.java`. Por defecto la aplicación usa:

```java
URL     = jdbc:mysql://localhost:3306/tcgvault
USUARIO = root
CLAVE   = "toor"
```

Si tu usuario o clave son distintos, cámbialos solo en esa clase.

## Ejecución

Con el Maven Wrapper incluido (no hace falta Maven instalado):

```bash
./mvnw clean javafx:run
```

En Windows:

```bat
mvnw.cmd clean javafx:run
```

También puedes abrir el proyecto en IntelliJ IDEA, esperar la descarga de dependencias y ejecutar `cl.duoc.tcgvault.Launcher`.

Para compilar y ejecutar las pruebas unitarias:

```bash
./mvnw test
```

## Funcionalidades

- Registro de cartas con datos comunes y campos propios de Pokémon, Magic o Mitos y Leyendas.
- Selección de un coleccionista existente o creación de uno nuevo desde un diálogo.
- Tabla con ID, juego, código, nombre, coleccionista, estado, precio calculado y etiqueta.
- Búsqueda en tiempo real por código, nombre, nombre del coleccionista o RUT.
- Edición con código y juego bloqueados.
- Eliminación con confirmación.
- Validaciones de formato, rango, listas cerradas y fecha no futura.
- Límite R2 de 3 cartas por coleccionista, comprobado en una transacción.
- Indicadores permanentes I4: cantidad de cartas registradas y suma de su precio calculado.
- Persistencia en MySQL y mensajes de éxito, información y error.

## Reglas implementadas

### Cálculo del precio de venta

| Juego | Regla |
| --- | --- |
| Pokémon | Precio base × 1,35; si la rareza es Ultra rara o Secreta, se suma 10 % del precio base |
| Magic | Precio base × 1,30; si el tipo es Criatura, se suman $3.000 |
| Mitos y Leyendas | Precio base × 1,25; si la raza es Dragón, se suman $2.000 |

### Variante R2. Límite por entidad relacionada

Un coleccionista puede tener como máximo **3 cartas**. La regla se valida dentro de la transacción de alta o edición: se bloquea la fila del coleccionista, se cuentan sus cartas (excluyendo la propia carta cuando se edita) y, si ya tiene 3, se rechaza la operación con un mensaje como:

> No se puede guardar la carta: Camila Rojas ya tiene 3 cartas registradas y el límite es de 3 cartas por coleccionista (R2).

La regla también se aplica al reasignar una carta a otro coleccionista. Editar una carta sin cambiarla de dueño no cuenta como una carta adicional.

### Variante I4. Indicadores permanentes

La parte superior de la tabla muestra siempre:

- **Cartas registradas:** total de cartas de la base.
- **Valor total calculado:** suma de `calcularPrecioVenta()` de todas las cartas.

Los indicadores se recalculan al cargar la vista y después de registrar, editar o eliminar. La búsqueda solo filtra las filas visibles; no altera los totales.

### Estados

Los estados son Recibida, En vitrina y Vendida, en ese orden. Una carta nueva queda en Recibida. La lista es cerrada, pero no se aplica la regla R1: una carta puede editarse o eliminarse en cualquier estado.

## Datos de prueba

El script incluye tres coleccionistas y seis cartas:

| Coleccionista | Cartas |
| --- | --- |
| Camila Rojas | `PKM-0001`, `PKM-0002`, `MTG-0001` (3, en el límite R2) |
| Matías Herrera | `MTG-0002`, `MYL-0001` (2, puede recibir una más) |
| Fernanda Soto | `MYL-0002` (1) |

Los indicadores iniciales deben mostrar **6 cartas** y **$168.350**. Para probar R2, intenta registrar una cuarta carta para Camila Rojas: la operación debe rechazarse. Luego registra una tercera para Matías Herrera (se acepta) y una cuarta para él (se rechaza).

## Decisiones de diseño

- La jerarquía `Carta` + tres subclases permite compartir los datos comunes y aplicar una regla de precio distinta por juego.
- La interfaz `Etiquetable` se usa en la columna Detalle de la tabla y en la vista previa del formulario.
- El esquema usa una estrategia de tabla por tipo: `carta` contiene los datos comunes y cada juego tiene su propia tabla de detalle. Así se eliminan las columnas específicas con valores nulos y se cumple 3FN.
- La regla R2 vive en `ReglaLimiteColeccionista` y se aplica en `CartaJdbcDAO` dentro de una transacción con bloqueo, no en el controlador.
- Los indicadores I4 se calculan con `IndicadoresCarta` sobre la lista completa de cartas; nunca sobre la lista filtrada por la búsqueda.
- El acceso a datos se separa de la interfaz mediante `CartaDAO` y `ColeccionistaDAO`; el controlador no contiene SQL.
- Los errores de conexión se envuelven en `PersistenciaException`, los datos inválidos en `IllegalArgumentException` y el exceso de cartas en `LimiteColeccionistaException`.
