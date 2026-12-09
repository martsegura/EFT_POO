# TCG Vault

Aplicación de escritorio para registrar y organizar cartas coleccionables que una tienda recibe en consignación. Proyecto de la Evaluación Final Transversal de DSY1102, Programación Orientada a Objetos.

- **Integrantes:** Martín Segura y Víctor Núñez
- **Docente:** José Luis Greau Arias
- **Sección:** 004D
- **Sede:** Valparaíso, Chile

El informe con el caso de negocio y la planificación está en `TCG_Vault_Informe.tex`.

## Descripción

La aplicación permite registrar cartas de cuatro juegos (Pokémon, Magic, Mitos y Leyendas y One Piece), asociarlas a un coleccionista, controlar su estado y obtener un precio de venta sugerido. La información se guarda en MySQL mediante el patrón DAO y se muestra en una tabla con búsqueda y filtro por juego.

## Tecnologías

- Java 21
- JavaFX 21.0.5 con FXML
- MySQL 8 (el script también funciona en MariaDB reciente)
- Maven
- JDBC con `mysql-connector-j`

## Estructura del proyecto

```
EFT_POO/
├── pom.xml
├── README.md
├── TCG_Vault_Informe.tex
├── scripts/
│   └── tcgvault_mysql.sql
└── src/main/
    ├── java/cl/duoc/tcgvault/
    │   ├── App.java
    │   ├── Launcher.java
    │   ├── conexion/ConexionBD.java
    │   ├── controller/MainController.java
    │   ├── dao/                 (contratos, implementaciones JDBC y PersistenciaException)
    │   └── model/               (Carta, subclases, Etiquetable, enums y Coleccionista)
    └── resources/cl/duoc/tcgvault/view/
        ├── main-view.fxml
        └── styles.css
```

## Base de datos

1. Abre MySQL Workbench o la consola de MySQL.
2. Ejecuta el script completo `scripts/tcgvault_mysql.sql`. Crea la base `tcgvault`, las tablas `coleccionista` y `carta`, y carga los datos ficticios de la demostración. El script elimina y vuelve a crear la base `tcgvault`, así que no lo ejecutes si tienes datos que quieras conservar.
3. Revisa las credenciales en `src/main/java/cl/duoc/tcgvault/conexion/ConexionBD.java`. Por defecto la aplicación usa:

```java
URL     = jdbc:mysql://localhost:3306/tcgvault
USUARIO = root
CLAVE   = "toor"
```

Si tu usuario o clave son distintos, cámbialos solo en esa clase.

## Ejecución

Con Maven instalado:

```bash
mvn clean javafx:run
```

También puedes abrir el proyecto en IntelliJ IDEA, esperar la descarga de dependencias y ejecutar `cl.duoc.tcgvault.Launcher`.

## Funcionalidades

- Registro de cartas con datos comunes y campos propios de cada juego.
- Selección de un coleccionista existente o creación de uno nuevo desde un diálogo.
- Tabla con ID, juego, código, nombre, coleccionista, estado, precio calculado y etiqueta.
- Búsqueda en tiempo real por código, nombre, nombre del coleccionista o RUT.
- Filtro por juego combinado con la búsqueda.
- Edición con código y juego bloqueados.
- Eliminación con confirmación.
- Validaciones de formato, rango, listas cerradas y fecha no futura.
- Persistencia en MySQL y mensajes de éxito, información y error.

## Reglas implementadas

### Cálculo del precio de venta

| Juego | Regla |
| --- | --- |
| Pokémon | Precio base × 1,35; si la rareza es Ultra rara o Secreta, se suma 10 % del precio base |
| Magic | Precio base × 1,30; si el tipo es Criatura, se suman $3.000 |
| Mitos y Leyendas | Precio base × 1,25; si la raza es Dragón, se suman $2.000 |
| One Piece | Precio base × 1,40; si el tipo es Líder, se suman $4.000 |

### Variante R1

Los estados son Recibida, En vitrina y Vendida, en ese orden. Una carta nueva queda en Recibida. Al editar solo se puede mantener el estado actual o avanzar al siguiente. Una carta Vendida no se puede editar ni eliminar.

### Variante I3

El selector de la tabla permite ver Todos, Pokémon, Magic, Mitos y Leyendas u One Piece. El criterio se combina con el texto del buscador.

Las variantes R2, R3, R4, I2 e I4 quedan fuera de esta entrega para no ampliar el alcance del proyecto.

## Datos de prueba

El script incluye cuatro coleccionistas y ocho cartas. Algunos códigos útiles para la demostración son `PKM-0001`, `MTG-0001`, `MYL-0001` y `OPC-0001`. La carta `OPC-0002` está vendida y sirve para mostrar el bloqueo de edición y eliminación que exige R1.

## Decisiones de diseño

- La jerarquía `Carta` + cuatro subclases permite compartir los datos comunes y aplicar una regla de precio distinta por juego.
- La interfaz `Etiquetable` se usa en la columna Detalle de la tabla y en la vista previa del formulario.
- La base de datos mantiene solo dos tablas. La tabla `carta` usa una estrategia de tabla única: las columnas propias de cada juego aceptan valores nulos.
- El acceso a datos se separa de la interfaz mediante `CartaDAO` y `ColeccionistaDAO`; el controlador no contiene SQL.
- Los errores de conexión se envuelven en `PersistenciaException` y los datos inválidos en `IllegalArgumentException`, para que el usuario distinga ambos casos.
