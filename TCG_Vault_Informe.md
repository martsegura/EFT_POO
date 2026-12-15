# TCG Vault

## Sistema de gestión de cartas coleccionables

**Caso de negocio y planificación del proyecto — versión corregida**

| Campo | Detalle |
| --- | --- |
| Asignatura | DSY1102, Programación Orientada a Objetos |
| Evaluación | Evaluación Final Transversal (EFT) |
| Integrantes | Martín Segura y Víctor Núñez |
| Docente | José Luis Greau Arias |
| Sección | 004D |
| Sede | Valparaíso, Chile |
| Fecha | Diciembre de 2026 |
| Variante sorteada | **R2 e I4** |
| Límite R2 | **3 cartas por coleccionista** |

---

## Resumen ejecutivo

TCG Vault es una tienda de cartas coleccionables que recibe ejemplares en consignación y los comercializa en tres juegos: Pokémon, Magic: The Gathering y Mitos y Leyendas. Hoy el registro se lleva en planillas y cuadernos, lo que dificulta separar las cartas por juego, mantener un identificador único y calcular un precio de venta que guarde relación con el tipo de carta y con su estado.

Este informe describe el caso de negocio y la planificación de una aplicación de escritorio desarrollada en JavaFX, con persistencia en MySQL, destinada a registrar cartas, vincularlas a un coleccionista, controlar su estado y obtener un precio de venta sugerido. El caso se acota a **tres juegos** para poder desarrollarlo, probarlo y defenderlo dentro del plazo de la evaluación.

La propuesta cubre las condiciones C1 a C8: clase abstracta y herencia, cálculo polimórfico, interfaz común, relación uno a muchos, identificador con formato, estados ordenados, validaciones y datos ficticios. La variante sorteada es **R2 (límite de 3 cartas por coleccionista) e I4 (indicadores permanentes de cantidad y suma del precio calculado)**. No se implementan R1, R3, R4, I1, I2 ni I3.

El modelo de datos fue corregido: ya no se limita artificialmente a dos tablas. Se compone de **cinco tablas normalizadas hasta tercera forma normal (3FN)**: `coleccionista`, `carta`, `carta_pokemon`, `carta_magic` y `carta_mitos`. La tabla `carta` contiene solo los datos comunes y cada juego tiene su propia tabla de detalle. El MER se presenta en la sección 4.

**Palabras clave:** JavaFX; MySQL; programación orientada a objetos; normalización; cartas coleccionables; consignación.

---

## 1. Introducción

### 1.1 Contexto del negocio

El comercio de cartas coleccionables gira en torno a juegos que tienen reglas, expansiones y colecciones propias. Una tienda que trabaja con varias franquicias necesita distinguir con claridad a qué juego pertenece cada carta, quién la entregó, en qué etapa del proceso se encuentra y cuál es su valor estimado de venta. Cuando esa información se mantiene en cuadernos o en planillas separadas, es habitual que aparezcan códigos repetidos, cartas traspapeladas y precios calculados con criterios distintos.

TCG Vault atiende a coleccionistas que dejan sus cartas en consignación. El proceso comienza con la recepción del ejemplar, sigue con una revisión de su estado y termina, si la carta se vende, con el pago del monto acordado al dueño. Entre la recepción y la venta hay decisiones que conviene dejar registradas: qué carta se recibió, en qué condición llegó y a qué precio se exhibirá. La tienda necesita una herramienta que ordene ese flujo sin incorporar funciones que escapen al plazo de la evaluación.

### 1.2 Objetivo general

Diseñar y construir una aplicación de escritorio en JavaFX que permita gestionar cartas coleccionables de Pokémon, Magic y Mitos y Leyendas, asociarlas a un coleccionista y calcular un precio de venta sugerido según las reglas de cada tipo, utilizando una base de datos MySQL normalizada y el patrón DAO.

### 1.3 Objetivos específicos

- Modelar una clase abstracta `Carta` y tres subclases: `CartaPokemon`, `CartaMagic` y `CartaMitos`.
- Implementar la interfaz común `Etiquetable` para generar una etiqueta descriptiva y utilizarla en la vista principal.
- Registrar, editar, buscar y eliminar cartas, con validaciones de formato, rango y listas cerradas.
- Persistir la información en MySQL mediante el patrón DAO, sin archivos de texto ni JSON.
- Diseñar el esquema sin límite de tablas, normalizado hasta 3FN, y documentar su MER.
- Implementar la regla R2 con un límite de 3 cartas por coleccionista y el requisito I4 con indicadores permanentes.
- Mantener fuera del alcance las variantes no sorteadas y el filtro por juego.

### 1.4 Justificación

El caso permite aplicar los contenidos de las tres experiencias del módulo en un dominio acotado. La herencia se justifica porque las cartas comparten datos comunes y, al mismo tiempo, cada juego tiene atributos que le son propios. El polimorfismo aparece al calcular el precio de venta con una regla distinta por juego. La interfaz `Etiquetable` responde a una necesidad transversal de la tienda: mostrar un resumen legible de cada carta en la tabla.

El esquema de cinco tablas reemplaza la tabla única con columnas nulas. Cada dato específico de un juego queda en una tabla cuya clave es también clave foránea de `carta`, lo que elimina la mezcla de atributos de tipos distintos y facilita agregar un juego futuro sin modificar las columnas de `carta`.

Desde el punto de vista académico, el caso es original, utiliza datos ficticios y no depende de servicios externos. Desde el punto de vista práctico, resuelve un problema de orden y trazabilidad en una tienda pequeña, sin pretender convertirse en un sistema comercial completo.

---

## 2. Descripción del negocio

### 2.1 Situación actual

TCG Vault recibe cartas de distintos coleccionistas y las mantiene en consignación hasta su venta. En la actualidad el registro se hace en una planilla por juego y en notas de papel para los acuerdos con cada persona. Esa separación produce tres problemas frecuentes. El primero es que una misma carta puede quedar anotada dos veces o con un código distinto en cada planilla. El segundo es que no existe una vista única para saber cuántas cartas tiene un coleccionista ni en qué estado se encuentran. El tercero es que el precio de venta se calcula de memoria o con factores improvisados, lo que dificulta explicar el monto al cliente.

La tienda no necesita un sistema de facturación ni una tienda en línea. Su necesidad inmediata es ordenar el registro, separar las cartas por juego y disponer de un precio sugerido que pueda revisarse antes de exhibir el ejemplar. Esa delimitación guía el alcance del proyecto.

### 2.2 Solución propuesta

La aplicación de escritorio permitirá registrar una carta desde un formulario, seleccionar su juego y completar solo los datos propios de ese juego. Cada carta quedará asociada a un coleccionista existente o a uno nuevo que se registre en el mismo momento. La vista principal mostrará la colección completa en una tabla con el código, el juego, el coleccionista, el estado, el precio calculado y la etiqueta descriptiva. Sobre esa tabla se podrá buscar por código, nombre o datos del coleccionista, editar o eliminar el registro seleccionado.

El precio de venta sugerido se obtendrá a partir del precio base acordado con el coleccionista y de una regla distinta por juego. El cálculo se actualizará cada vez que se consulte la carta, de modo que la tabla siempre muestre el valor vigente. El estado permitirá saber si la carta está recibida, en vitrina o vendida; una carta nueva siempre parte en Recibida.

La vista principal mostrará de forma permanente dos indicadores (I4): la cantidad de cartas registradas y la suma de su precio calculado. Además, la aplicación aplicará R2: un coleccionista no podrá superar las 3 cartas registradas.

### 2.3 Alcance y límites

El proyecto se concentra en el registro y la organización de cartas. Incluye la gestión de coleccionistas, el cálculo del precio sugerido, la búsqueda, la edición, la eliminación con confirmación, el límite R2 y los indicadores I4. La persistencia se resuelve con MySQL y el acceso a datos se separa de la interfaz mediante DAO.

Quedan fuera del alcance la venta con medios de pago, la emisión de boletas, la impresión de etiquetas, la carga de imágenes, el reconocimiento automático de cartas, la integración con APIs de precios y la administración de múltiples sucursales. Tampoco se implementan las variantes no sorteadas: R1 (avance obligatorio de estado), R3 (capacidad por juego), R4 (descuento por cantidad), I1 (tema), I2 (colores por estado) e I3 (filtro por juego). El filtro por juego se retiró de la interfaz para no ampliar el alcance.

Los datos de la demostración serán ficticios. No se emplearán nombres, RUT ni direcciones de personas reales, y no se consultarán servicios externos para obtener precios o imágenes.

---

## 3. Ficha de propuesta

La ficha siguiente resume las decisiones que permiten verificar las condiciones C1 a C8 y las variantes sorteadas.

| Campo | Definición |
| --- | --- |
| Nombre del negocio | TCG Vault |
| Rubro | Tienda de cartas coleccionables en consignación |
| Juegos atendidos | Pokémon, Magic: The Gathering y Mitos y Leyendas |
| Elemento principal | Carta coleccionable |
| Tipos del elemento principal | Carta Pokémon, Carta Magic y Carta Mitos y Leyendas |
| Entidad relacionada | Coleccionista |
| Valor calculado | Precio de venta sugerido |
| Comportamiento común | `Etiquetable.generarEtiqueta()` |
| Identificador único | Código con prefijo de juego, guion y cuatro dígitos |
| Estados, en orden | Recibida, En vitrina, Vendida |
| Variante sorteada | **R2 e I4** |
| Límite R2 | **3 cartas por coleccionista** |
| Indicadores I4 | Cantidad de cartas registradas y suma de su precio calculado |
| Variantes excluidas | R1, R3, R4, I1, I2 e I3 |
| Persistencia | MySQL, cinco tablas normalizadas a 3FN, acceso mediante DAO |
| Interfaz | JavaFX con FXML y hoja de estilos propia |
| Datos | Ficticios, sin servicios externos |

### 3.1 Elemento principal y tipos (C1)

El elemento principal es la carta coleccionable. Los tres tipos comparten código, nombre, juego, rareza, condición, precio base, fecha de ingreso, estado y coleccionista. Cada juego agrega dos datos propios, que se almacenan en su propia tabla de detalle y no como columnas opcionales de `carta`.

| Tipo | Datos propios | Valores permitidos |
| --- | --- | --- |
| Carta Pokémon | Tipo Pokémon y etapa | Fuego, Agua, Planta, Eléctrico, Psíquico, Lucha, Oscuro, Metal, Dragón o Incoloro; Básica o Evolución |
| Carta Magic | Color y tipo de carta | Blanco, Azul, Negro, Rojo, Verde o Incoloro; Criatura, Instantáneo, Conjuro, Encantamiento, Artefacto o Tierra |
| Carta Mitos y Leyendas | Raza y tipo de carta | Humano, Elfo, Orco, Dragón, Bestia u Otro; Aliado, Tótem, Talismán o Arma |

### 3.2 Valor calculado (C2)

Cada tipo calcula el mismo valor, el precio de venta sugerido, con una regla propia. El resultado se redondea al peso entero y se muestra en la tabla principal. La regla usa el precio base acordado con el coleccionista y uno o dos atributos del tipo, para que el cálculo resulte fácil de explicar y de probar.

| Tipo | Regla de cálculo |
| --- | --- |
| Pokémon | Precio base × 1,35. Si la rareza es Ultra rara o Secreta, se suma 10 % del precio base. |
| Magic | Precio base × 1,30. Si el tipo de carta es Criatura, se suman $3.000. |
| Mitos y Leyendas | Precio base × 1,25. Si la raza es Dragón, se suman $2.000. |

### 3.3 Comportamiento común (C3)

Los tres tipos implementan la interfaz `Etiquetable`, cuyo método `generarEtiqueta()` devuelve un resumen breve de la carta. La etiqueta combina el juego con los datos propios del tipo; por ejemplo, «Pokémon · Fuego · Evolución», «Magic · Azul · Criatura» o «Mitos y Leyendas · Dragón · Aliado». La vista principal utiliza ese texto en la columna Detalle y el formulario lo usa como vista previa, de modo que el contrato común tiene un uso visible.

### 3.4 Entidad relacionada (C4)

La entidad relacionada es el coleccionista. Cada carta pertenece a un coleccionista y un coleccionista puede tener muchas cartas. La relación se representa con la clave foránea `coleccionista_id` en la tabla `carta`. El formulario permite elegir un coleccionista existente o registrar uno nuevo sin abandonar la pantalla de la carta.

### 3.5 Identificador único (C5)

El código de la carta se compone de un prefijo de tres letras según el juego, un guion y cuatro dígitos: `PKM` para Pokémon, `MTG` para Magic y `MYL` para Mitos y Leyendas. Son válidos, por ejemplo, `PKM-0001`, `MTG-0042` y `MYL-0007`. El código se valida al crear la carta, no se repite y queda bloqueado durante la edición. El juego también se bloquea en edición para evitar que el prefijo deje de corresponder al tipo.

### 3.6 Estado (C6)

Los estados son Recibida, En vitrina y Vendida, en ese orden. Toda carta nueva se registra en Recibida. La lista es cerrada y se valida en el modelo, en la interfaz y en la base de datos. La variante sorteada no es R1, por lo que no se restringe el paso de un estado a otro ni se impide editar o eliminar una carta vendida.

### 3.7 Validaciones (C7)

Las validaciones se aplican en el modelo, en el formulario y, cuando corresponde, en la base de datos. El modelo rechaza los datos inválidos con `IllegalArgumentException`; la interfaz muestra el mensaje en el área de estado. Las reglas principales son las siguientes:

- El código, el nombre, el juego, la rareza, la condición, el precio base, la fecha y el coleccionista son obligatorios.
- El precio base debe estar entre $1.000 y $10.000.000.
- La fecha de ingreso no puede ser futura.
- El juego, la rareza, la condición y el estado pertenecen a listas cerradas.
- El código respeta el formato de prefijo y cuatro dígitos, no puede repetirse y queda bloqueado en edición.
- Los campos propios del juego seleccionado son obligatorios; los campos de los otros juegos quedan deshabilitados y se limpian.
- El coleccionista debe existir antes de guardar la carta.
- Un coleccionista no puede superar las 3 cartas registradas (R2). El intento se rechaza con un mensaje que indica el motivo.
- Los mensajes indican el dato que debe corregirse y no se limitan a informar que ocurrió un error.

### 3.8 Originalidad y datos (C8)

El caso es propio y no reproduce el taller mecánico del documento de referencia ni la academia de música del proyecto SonoRitmo. Los nombres de los coleccionistas, las cartas y los precios de la demostración son inventados. La aplicación no utiliza servicios externos, imágenes de terceros ni datos personales reales.

---

## 4. Modelo de datos

### 4.1 Criterio de diseño y normalización

El esquema se diseñó **sin un límite artificial de tablas**. La versión anterior justificaba el uso de dos tablas con una condición del enunciado que no existe; esa restricción se elimina. El criterio actual es la normalización hasta tercera forma normal y la separación de los datos que dependen de cada tipo de carta.

El modelo queda compuesto por **cinco tablas**:

1. `coleccionista`: entidad relacionada.
2. `carta`: datos comunes de todas las cartas y código del juego.
3. `carta_pokemon`: atributos propios de las cartas Pokémon.
4. `carta_magic`: atributos propios de las cartas Magic.
5. `carta_mitos`: atributos propios de las cartas de Mitos y Leyendas.

La estrategia corresponde a **tabla por tipo** para los atributos específicos. La tabla `carta` ya no contiene `tipo_pokemon`, `etapa_pokemon`, `color_magic`, `tipo_magic`, `raza_mitos`, `tipo_mitos` ni columnas equivalentes de otros juegos. Cada una de esas columnas vive en la tabla del tipo al que pertenece.

**Justificación de 3FN:**

- En `coleccionista`, todos los atributos no clave dependen completa y directamente de `id`; `rut` es clave candidata por su unicidad.
- En `carta`, todos los atributos no clave dependen de `id` (y de `codigo`, que también es clave candidata). No hay atributos que dependan de otro atributo no clave. El juego se guarda como código de una lista cerrada, no como un nombre descriptivo replicado.
- En `carta_pokemon`, `carta_magic` y `carta_mitos`, la clave es `carta_id`. Los dos atributos propios de cada tabla dependen directamente de esa clave; no existen dependencias parciales porque la clave es simple y no hay dependencias transitivas entre los atributos.
- Al separar los atributos por tipo se eliminan las columnas que quedaban nulas según el juego y se evita mezclar en una misma relación datos que pertenecen a tipos distintos.
- La relación entre `carta` y cada tabla de detalle es 1:1. La aplicación garantiza que una carta tenga exactamente la fila de detalle que corresponde a su juego y ninguna de las otras.

No se agrega una tabla de catálogo para los juegos porque el juego solo se almacena como código cerrado (`PKM`, `MTG`, `MYL`) y su nombre es una etiqueta de presentación del enum `Juego`; no hay atributos descriptivos del juego que justifiquen otra relación. Si en el futuro se agregara un cuarto juego, se crearían su subclase y su tabla de detalle, sin agregar columnas opcionales a `carta`.

### 4.2 Modelo entidad-relación (MER)

![Modelo entidad-relación de TCG Vault](docs/mer.png)

El archivo editable del MER está en [`docs/mer.mmd`](docs/mer.mmd) y su imagen en [`docs/mer.png`](docs/mer.png). El mismo diagrama en Mermaid es el siguiente:

```mermaid
erDiagram
    COLECCIONISTA ||--o{ CARTA : "posee"
    CARTA ||--o| CARTA_POKEMON : "se detalla si PKM"
    CARTA ||--o| CARTA_MAGIC : "se detalla si MTG"
    CARTA ||--o| CARTA_MITOS : "se detalla si MYL"

    COLECCIONISTA {
        INT id PK
        VARCHAR rut UK
        VARCHAR nombre
        VARCHAR telefono
        VARCHAR correo "opcional"
    }
    CARTA {
        INT id PK
        VARCHAR codigo UK
        VARCHAR nombre
        VARCHAR juego "PKM, MTG o MYL"
        VARCHAR rareza
        VARCHAR condicion
        INT precio_base
        DATE fecha_ingreso
        VARCHAR estado "RECIBIDA, EN_VITRINA o VENDIDA"
        INT coleccionista_id FK
    }
    CARTA_POKEMON {
        INT carta_id PK, FK
        VARCHAR tipo_pokemon
        VARCHAR etapa_pokemon
    }
    CARTA_MAGIC {
        INT carta_id PK, FK
        VARCHAR color_magic
        VARCHAR tipo_magic
    }
    CARTA_MITOS {
        INT carta_id PK, FK
        VARCHAR raza_mitos
        VARCHAR tipo_mitos
    }
```

**Lectura de las relaciones:**

- `COLECCIONISTA` 1:N `CARTA`: un coleccionista puede poseer cero o muchas cartas; cada carta pertenece a exactamente un coleccionista.
- `CARTA` 1:0..1 `CARTA_POKEMON`: una carta Pokémon tiene exactamente una fila de detalle Pokémon; una carta que no es Pokémon no tiene fila en esa tabla.
- `CARTA` 1:0..1 `CARTA_MAGIC`: la misma lógica para Magic.
- `CARTA` 1:0..1 `CARTA_MITOS`: la misma lógica para Mitos y Leyendas.
- La exclusividad entre las tres tablas de detalle se controla en la aplicación: el DAO escribe solo la tabla que corresponde al juego de la carta.

### 4.3 Diccionario de datos

#### Tabla `coleccionista`

| Campo | Tipo | Regla |
| --- | --- | --- |
| `id` | INT | Clave primaria, autoincremental |
| `rut` | VARCHAR(12) | Obligatorio, único, formato simple de RUT |
| `nombre` | VARCHAR(60) | Obligatorio, entre 3 y 60 caracteres |
| `telefono` | VARCHAR(9) | Obligatorio, 9 dígitos |
| `correo` | VARCHAR(80) | Opcional, formato básico de correo |

#### Tabla `carta`

| Campo | Tipo | Regla |
| --- | --- | --- |
| `id` | INT | Clave primaria, autoincremental |
| `codigo` | VARCHAR(8) | Obligatorio, único e inmutable; formato según el juego |
| `nombre` | VARCHAR(80) | Obligatorio, entre 2 y 80 caracteres |
| `juego` | VARCHAR(3) | `PKM`, `MTG` o `MYL` |
| `rareza` | VARCHAR(20) | Común, Poco común, Rara, Ultra rara o Secreta |
| `condicion` | VARCHAR(20) | Mint, Near Mint, Excelente, Buena o Jugada |
| `precio_base` | INT | Entre $1.000 y $10.000.000 |
| `fecha_ingreso` | DATE | Obligatoria, no futura |
| `estado` | VARCHAR(12) | `RECIBIDA`, `EN_VITRINA` o `VENDIDA` |
| `coleccionista_id` | INT | Clave foránea a `coleccionista(id)` |

#### Tabla `carta_pokemon`

| Campo | Tipo | Regla |
| --- | --- | --- |
| `carta_id` | INT | Clave primaria y clave foránea a `carta(id)` con `ON DELETE CASCADE` |
| `tipo_pokemon` | VARCHAR(20) | Fuego, Agua, Planta, Eléctrico, Psíquico, Lucha, Oscuro, Metal, Dragón o Incoloro |
| `etapa_pokemon` | VARCHAR(12) | Básica o Evolución |

#### Tabla `carta_magic`

| Campo | Tipo | Regla |
| --- | --- | --- |
| `carta_id` | INT | Clave primaria y clave foránea a `carta(id)` con `ON DELETE CASCADE` |
| `color_magic` | VARCHAR(12) | Blanco, Azul, Negro, Rojo, Verde o Incoloro |
| `tipo_magic` | VARCHAR(20) | Criatura, Instantáneo, Conjuro, Encantamiento, Artefacto o Tierra |

#### Tabla `carta_mitos`

| Campo | Tipo | Regla |
| --- | --- | --- |
| `carta_id` | INT | Clave primaria y clave foránea a `carta(id)` con `ON DELETE CASCADE` |
| `raza_mitos` | VARCHAR(12) | Humano, Elfo, Orco, Dragón, Bestia u Otro |
| `tipo_mitos` | VARCHAR(12) | Aliado, Tótem, Talismán o Arma |

### 4.4 Relaciones y restricciones de integridad

- La relación principal es `coleccionista` 1:N `carta`. La clave foránea `coleccionista_id` es obligatoria y usa `ON DELETE RESTRICT`: un coleccionista con cartas no se elimina.
- Cada tabla de detalle tiene `carta_id` como clave primaria y clave foránea con `ON DELETE CASCADE`. Al eliminar una carta se elimina también su fila de detalle, sin dejar registros huérfanos.
- `carta.codigo` es único. `carta.juego` y el prefijo del código deben corresponder.
- Las listas cerradas se validan en la aplicación y se refuerzan con restricciones `CHECK` en la base de datos.
- `carta` no contiene columnas propias de un juego; los datos específicos solo pueden llegar a la tabla que corresponde.
- La aplicación escribe `carta` y su tabla de detalle dentro de una misma transacción, de modo que no puede quedar una carta sin detalle ni un detalle sin carta.
- R2 se aplica en la misma transacción de escritura: se bloquea la fila del coleccionista, se cuentan sus cartas y se rechaza la operación si superaría el límite de 3.

### 4.5 Persistencia

La persistencia se implementa con MySQL y el controlador JDBC. La aplicación no utiliza archivos de texto, JSON ni hojas de cálculo para almacenar los datos. La conexión se centraliza en `ConexionBD`; las operaciones de lectura y escritura se agrupan en DAO y cada recurso JDBC se cierra al finalizar la operación.

El script `scripts/tcgvault_mysql.sql` crea la base `tcgvault`, las cinco tablas, sus restricciones y los datos ficticios para la demostración. La base usa codificación UTF-8.

---

## 5. Diseño orientado a objetos

### 5.1 Clase abstracta `Carta`

La clase `Carta` reúne los datos comunes y declara los comportamientos que dependen del tipo. Sus atributos son `id`, `codigo`, `nombre`, `juego`, `rareza`, `condicion`, `precioBase`, `fechaIngreso`, `estado` y `coleccionista`. El constructor y los métodos `set` validan los datos y rechazan los valores inválidos con `IllegalArgumentException`. El método `calcularPrecioVenta()` es abstracto, al igual que `getTipo()`, que devuelve el nombre legible del juego.

La clase también implementa la interfaz `Etiquetable`. El método `generarEtiqueta()` se declara abstracto en `Carta` y se concreta en cada subclase, porque la etiqueta debe incluir los datos propios del juego.

### 5.2 Subclases

- `CartaPokemon` agrega `tipoPokemon` y `etapa`. Su cálculo aplica el factor 1,35 y suma un 10 % del precio base cuando la rareza es Ultra rara o Secreta.
- `CartaMagic` agrega `colorMagic` y `tipoMagic`. Su cálculo aplica 1,30 y suma $3.000 cuando la carta es Criatura.
- `CartaMitos` agrega `razaMitos` y `tipoMitos`. Su cálculo aplica 1,25 y suma $2.000 cuando la raza es Dragón.

Cada subclase valida sus propios campos en los métodos `set` y en el constructor. También implementa `generarEtiqueta()` con un texto breve que combina el juego y los datos propios. El polimorfismo se observa cuando la tabla, el formulario, los indicadores I4 y el cálculo del precio trabajan con una referencia `Carta` y obtienen el resultado correcto sin preguntar de forma explícita por la clase.

### 5.3 Interfaz `Etiquetable`

La interfaz `Etiquetable` declara el método `generarEtiqueta()`. Su propósito es ofrecer un contrato común para todos los tipos y evitar que la vista principal construya textos condicionales con `instanceof`. La tabla usa el método en la columna Detalle y el formulario lo utiliza para mostrar una vista previa mientras se completa.

### 5.4 `Coleccionista`

`Coleccionista` es una clase con `id`, `rut`, `nombre`, `telefono` y `correo`. Valida que el RUT tenga formato, que el nombre tenga un largo razonable y que el teléfono tenga nueve dígitos. La relación con `Carta` se representa con el atributo `coleccionista` y con la clave foránea correspondiente en la base de datos.

### 5.5 Regla R2 e indicadores I4

- `ReglaLimiteColeccionista` contiene el límite `3` y la validación `validar(cartasActuales, nombreColeccionista)`. Si la cantidad alcanza el límite, lanza `LimiteColeccionistaException` con un mensaje que explica el motivo. Es una clase sin estado, fácil de probar.
- `LimiteColeccionistaException` es una excepción de negocio distinta de `PersistenciaException`, para que el controlador muestre el rechazo de R2 como una regla y no como una falla de conexión.
- `IndicadoresCarta` calcula la cantidad de cartas y la suma de `calcularPrecioVenta()` sobre una colección completa. El controlador lo invoca cada vez que la lista de cartas cambia y escribe el resultado en las etiquetas permanentes de la vista principal.
- `CartaJdbcDAO` aplica R2 en una transacción: bloquea la fila del coleccionista con `SELECT ... FOR UPDATE`, cuenta sus cartas excluyendo la carta que se edita y llama a `ReglaLimiteColeccionista.validar`. Si la validación falla, hace rollback y no inserta ni actualiza nada.

### 5.6 DAO y acceso a datos

El acceso a datos se organiza con dos contratos: `CartaDAO` y `ColeccionistaDAO`. Cada contrato declara las operaciones de listado, inserción, actualización y eliminación que necesita la vista. Las implementaciones `CartaJdbcDAO` y `ColeccionistaJdbcDAO` contienen el SQL y la conversión entre `ResultSet` y objetos del modelo. La interfaz de usuario no conoce tablas ni sentencias SQL.

`PersistenciaException` envuelve los errores de JDBC y entrega un mensaje comprensible para el usuario. El controlador captura esa excepción, `IllegalArgumentException` y `LimiteColeccionistaException` por separado, para que el usuario distinga un dato mal ingresado, un límite de negocio y un problema de conexión.

### 5.7 Responsabilidades de las clases

| Clase o interfaz | Responsabilidad |
| --- | --- |
| `Carta` | Datos comunes, validaciones y contrato de cálculo y etiqueta |
| `CartaPokemon` | Atributos y regla de precio de Pokémon |
| `CartaMagic` | Atributos y regla de precio de Magic |
| `CartaMitos` | Atributos y regla de precio de Mitos y Leyendas |
| `Etiquetable` | Contrato común para generar la etiqueta descriptiva |
| `Coleccionista` | Datos y validaciones del propietario de las cartas |
| `ReglaLimiteColeccionista` | Límite R2 de 3 cartas y validación con mensaje |
| `LimiteColeccionistaException` | Error de negocio cuando se supera R2 |
| `IndicadoresCarta` | Conteo y suma del precio calculado para I4 |
| `CartaDAO` | Contrato de persistencia de cartas |
| `ColeccionistaDAO` | Contrato de persistencia de coleccionistas |
| `CartaJdbcDAO` | Persistencia de `carta` + detalle por tipo y transacción R2 |
| `ColeccionistaJdbcDAO` | Implementación JDBC de las operaciones de coleccionista |
| `PersistenciaException` | Error controlado de acceso a datos |
| `MainController` | Formulario, tabla, búsqueda, indicadores y mensajes |

---

## 6. Arquitectura de la aplicación JavaFX

### 6.1 Estructura del proyecto

El proyecto se organiza como una aplicación Maven con Java 21 y JavaFX 21. La estructura sigue la separación de responsabilidades del proyecto SonoRitmo, utilizado como referencia de estilo y organización. Se mantienen las clases `App` y `Launcher`, la conexión centralizada, el modelo, los DAO, el controlador y las vistas FXML. Se agregó Maven Wrapper para compilar sin una instalación previa de Maven y JUnit 5 para las pruebas unitarias.

- Paquete `cl.duoc.tcgvault`: `App` y `Launcher`.
- Paquete `conexion`: `ConexionBD`.
- Paquete `model`: `Carta`, tres subclases, `Etiquetable`, `Coleccionista`, `IndicadoresCarta`, `ReglaLimiteColeccionista` y enums.
- Paquete `dao`: contratos, implementaciones JDBC y `PersistenciaException`.
- Paquete `controller`: `MainController`.
- Recursos: `main-view.fxml` y `styles.css`.
- Scripts: `tcgvault_mysql.sql`.
- Documentación: `TCG_Vault_Informe.md`, `TCG_Vault_Informe.tex`, `docs/mer.mmd` y `docs/mer.png`.

### 6.2 Vista principal

La vista principal se divide en dos zonas. A la izquierda se ubica el formulario de registro y edición. A la derecha, los indicadores permanentes I4, el buscador, la tabla de cartas y los botones de acción. En la parte inferior se muestra un área de mensajes con colores distintos para éxito, información y error.

La tabla muestra las columnas ID, Juego, Código, Nombre, Coleccionista, Estado, Precio calculado y Detalle. La columna Detalle utiliza la etiqueta generada por cada tipo. El precio se formatea en pesos chilenos. La tabla se actualiza después de cada operación y conserva el orden por identificador.

El buscador filtra en tiempo real por código, nombre de la carta o nombre y RUT del coleccionista. No existe filtro por juego: I3 no fue sorteada y se retiró para no ampliar el alcance.

### 6.3 Indicadores permanentes I4

En la parte superior de la zona derecha, siempre visible, hay dos indicadores:

- **Cartas registradas:** `IndicadoresCarta.contar(todas)`.
- **Valor total calculado:** `IndicadoresCarta.sumarPrecioCalculado(todas)`, formateado en pesos.

Ambos se calculan sobre la lista completa `todas`, no sobre la lista filtrada `filtradas`. Por eso, si el usuario escribe una búsqueda que no devuelve resultados, los indicadores siguen mostrando el total real de cartas registradas y su valor. Se actualizan al cargar la vista y después de cada alta, edición o eliminación.

### 6.4 Formulario de carta

El formulario contiene los datos comunes y una sección que cambia según el juego. Al seleccionar Pokémon se habilitan tipo y etapa; al seleccionar Magic, color y tipo de carta; al seleccionar Mitos y Leyendas, raza y tipo. Los campos de los otros juegos se deshabilitan y se limpian para evitar datos residuales.

El código se ingresa manualmente al crear la carta y se valida contra el prefijo del juego. En edición, el código y el juego se bloquean. El coleccionista se elige desde un `ComboBox` que se carga al iniciar la vista. El botón Nuevo coleccionista abre un diálogo modal con RUT, nombre, teléfono y correo; al guardar, el nuevo registro queda seleccionado en el formulario principal.

Al crear, el estado queda fijo en Recibida. Al editar, se ofrece la lista completa de estados, sin la restricción de avance de R1. El botón Registrar cambia a Guardar cambios durante la edición y el botón Cancelar restablece el formulario y limpia la selección de la tabla.

### 6.5 Flujo de edición, eliminación y R2

Al seleccionar una fila y presionar Editar, el formulario se completa con los datos de la carta. El controlador conserva una referencia al objeto en edición y, al guardar, actualiza el registro existente en lugar de insertar uno nuevo. Si el formulario se cancela, la referencia se descarta y la tabla no cambia.

La eliminación exige confirmación. El diálogo indica el código y el nombre de la carta, y advierte que la acción no se puede deshacer. Si el usuario cancela, no se ejecuta la operación. Cualquier carta puede editarse o eliminarse, independientemente de su estado.

Al registrar o editar, el DAO aplica R2. Si el coleccionista ya tiene 3 cartas, la operación se rechaza, se hace rollback y el controlador muestra el mensaje de `LimiteColeccionistaException` en el área de estado. La carta no se guarda y los indicadores no cambian.

### 6.6 Estilos y tema visual

La aplicación utiliza una hoja de estilos propia, `styles.css`. El tema se inspira en el material de las cartas coleccionables: azul oscuro para los encabezados, dorado para los acentos y gris claro para los fondos. La tabla usa filas alternas. Los indicadores I4 usan un panel claro para la cantidad y un panel azul oscuro con texto dorado para el valor total. Los mensajes de éxito, información y error conservan una paleta coherente y un contraste suficiente para la lectura.

---

## 7. Requisitos funcionales

| Requisito | Solución prevista | Evidencia |
| --- | --- | --- |
| RF1. Registrar desde formulario | Formulario con selección de coleccionista y botón para registrar uno nuevo | Demostración de alta de carta y coleccionista |
| RF2. Tabla con datos | Tabla principal con ID, juego, código, nombre, coleccionista, estado, precio calculado y detalle | Vista principal con datos de prueba |
| RF3. Búsqueda en tiempo real | Buscador por código, nombre o datos del coleccionista | Filtrado mientras se escribe, sin alterar I4 |
| RF4. Editar seleccionada | Formulario cargado, código y juego bloqueados, tabla actualizada | Edición de una carta existente |
| RF5. Eliminar con confirmación | Diálogo de confirmación antes de borrar | Cancelar y confirmar eliminación |
| RF6. Campos por tipo | Se habilitan solo los campos del juego seleccionado | Cambio entre los tres juegos |
| RF7. Hoja de estilos | `styles.css` aplicada a toda la aplicación | Revisión visual y código fuente |
| RF8. Persistencia MySQL | DAO JDBC sobre cinco tablas normalizadas; sin archivos de datos | Cerrar y abrir la aplicación |
| R2. Límite por coleccionista | Límite de 3 cartas validado en transacción | Rechazo de la cuarta carta con mensaje |
| I4. Indicadores permanentes | Cantidad y suma del precio calculado siempre visibles | Totales actualizados tras alta, edición y eliminación |

La búsqueda no altera los datos ni los indicadores, solo modifica las filas visibles. La edición y la eliminación se confirman antes de ejecutarse, y la persistencia se comprueba reiniciando la aplicación.

---

## 8. Reglas de negocio y validaciones

Las reglas se concentran en el modelo, el DAO y el controlador. El modelo protege la integridad de cada objeto, el DAO aplica R2 dentro de la transacción y el controlador traduce los errores a mensajes comprensibles. La base de datos refuerza las restricciones críticas, en especial la unicidad del código, las listas cerradas y la relación con el coleccionista.

| Dato o situación | Regla | Mensaje de ejemplo |
| --- | --- | --- |
| Código vacío | No se permite | El código de la carta es obligatorio. |
| Formato de código | Prefijo del juego, guion y cuatro dígitos | El código debe tener el formato PKM-0001. |
| Código repetido | Unicidad en la base de datos | El código PKM-0001 ya está registrado. |
| Nombre | Entre 2 y 80 caracteres | El nombre debe tener entre 2 y 80 caracteres. |
| Precio base | Entre $1.000 y $10.000.000 | El precio base debe estar entre $1.000 y $10.000.000. |
| Fecha de ingreso | No puede ser futura | La fecha de ingreso no puede ser posterior a hoy. |
| Juego | Lista cerrada de tres valores | Selecciona un juego válido. |
| Rareza y condición | Listas cerradas | Selecciona una rareza y una condición válidas. |
| Campos del tipo | Obligatorios según el juego | Para Pokémon debes indicar tipo y etapa. |
| Coleccionista | Debe existir | Selecciona o registra un coleccionista. |
| RUT del coleccionista | Único y con formato | El RUT ya está registrado. |
| Teléfono | Nueve dígitos | El teléfono debe tener 9 dígitos. |
| Estado inicial | Toda carta nueva parte en Recibida | Una carta nueva debe quedar en estado Recibida. |
| Límite R2 | Máximo 3 cartas por coleccionista | No se puede guardar la carta: Camila Rojas ya tiene 3 cartas registradas y el límite es de 3 cartas por coleccionista (R2). |

---

## 9. Variantes

### 9.1 Variante sorteada: R2 e I4

| Variante | Implementación |
| --- | --- |
| **R2. Límite por entidad relacionada** | Un coleccionista puede tener como máximo **3 cartas**. Al registrar una carta o reasignarla a otro coleccionista, el DAO bloquea la fila del coleccionista, cuenta sus cartas (excluyendo la propia carta si se edita) y rechaza la operación si superaría el límite. La transacción hace rollback y se muestra un mensaje con el nombre del coleccionista, el límite y el motivo. |
| **I4. Indicadores permanentes** | La vista principal muestra en todo momento la cantidad de cartas registradas y la suma de su precio calculado. Los valores se calculan sobre todas las cartas, no sobre la tabla filtrada, y se actualizan después de cada alta, edición o eliminación. |

### 9.2 Variantes excluidas

Las siguientes variantes no fueron sorteadas y no se implementan: R1 (avance de estado), R3 (capacidad por juego), R4 (descuento por cantidad), I1 (tema), I2 (estado visible con colores por fila) e I3 (filtro por juego). En particular, R3 e I3 no son obligatorias; el filtro por juego se retiró de la interfaz y R1 se retiró del controlador, del modelo y de la documentación. La versión anterior de la ficha indicaba «variante considerada R1 e I3»; esa indicación fue eliminada y reemplazada por la variante sorteada R2 e I4.

El equipo no debe implementar todas las variantes: hacerlo amplía el alcance y resta tiempo a las pruebas de los requisitos obligatorios.

---

## 10. Planificación

### 10.1 Enfoque de trabajo

El trabajo se reorganizó en **seis días**, desde el viernes 11 hasta el miércoles 16 de diciembre, porque la presentación es el miércoles 16 y el cronograma anterior de ocho jornadas ya no cabía en el plazo. La prioridad es completar primero el modelo, la persistencia, R2 y CRUD; los indicadores I4 y los estilos se integran sobre una base que ya funciona. El domingo 13 se reserva como margen para atrasos.

La pareja trabaja con ramas cortas y revisiones cruzadas. Cada integrante prueba el trabajo del otro antes de integrarlo a la rama principal. Las decisiones de diseño se registran en el README para que la defensa no dependa de la memoria.

### 10.2 Cronograma ajustado

| Fecha | Actividad principal | Entregable |
| --- | --- | --- |
| Vie 11 | Corrección de la ficha, alcance de tres juegos, variante R2/I4, repositorio e invitación al docente | Ficha corregida y repositorio con commits iniciales |
| Sáb 12 | MER, script SQL de cinco tablas en 3FN, modelo y adaptación del DAO | Esquema y persistencia normalizados |
| Dom 13 | Reserva para atrasos o recuperación de alguna tarea pendiente | Margen de contingencia |
| Lun 14 | Implementación de R2 e I4, retiro de R1 e I3, pruebas funcionales y unitarias | R2 e I4 demostrables; suite de pruebas |
| Mar 15 | README, informe Markdown, informe LaTeX, compilación y ensayo de la defensa | Versión final y ensayo |
| Mié 16 | Presentación y defensa del caso | Exposición final |

### 10.3 Roles

| Integrante | Responsabilidad principal | Apoyo |
| --- | --- | --- |
| Integrante A | Modelo, validaciones, DAO, base de datos y regla R2 | Pruebas de interfaz y defensa |
| Integrante B | Vista FXML, controlador, estilos, indicadores I4 y experiencia de uso | Pruebas de persistencia y defensa |
| Ambos | Integración, revisión de código, datos de prueba, documentación y ensayo | Entrega y defensa |

### 10.4 Hitos

- **Hito 1:** ficha corregida con alcance de tres juegos y variante R2/I4 registrada; repositorio con el docente invitado.
- **Hito 2:** MER y base de datos de cinco tablas en 3FN; modelo orientado a objetos compilando.
- **Hito 3:** CRUD completo con persistencia y datos de prueba.
- **Hito 4:** R2 e I4 implementados y probados; R1 e I3 retirados.
- **Hito 5:** pruebas de aceptación, documentación Markdown y LaTeX, y defensa ensayada.

### 10.5 Git y entregables

El repositorio está en `https://github.com/martsegura/EFT_POO`. El docente debe figurar como colaborador y la URL debe enviarse por escrito. El historial se construye con commits frecuentes, separados por propósito y en español; la corrección se desarrolla en una rama que luego se integra a `main`.

- Commits separados para alcance, retiro de R1/I3, Maven Wrapper, esquema SQL, DAO, R2, pruebas de R2, I4, pruebas de I4, README, MER e informe.
- README con requisitos, instalación, base de datos, ejecución, variantes y datos de prueba.
- Script SQL y datos ficticios incluidos en el repositorio.
- Sin contraseñas reales ni archivos de configuración personal.
- Etiqueta final `v1.1-correccion` una vez verificada la entrega.

Los entregables son el repositorio, el script de base de datos, el README, el informe en Markdown y LaTeX, la aplicación ejecutable y la presentación de defensa.

---

## 11. Pruebas y criterios de aceptación

Las pruebas se ejecutan sobre una base recién creada con `scripts/tcgvault_mysql.sql` y datos ficticios. Cada caso funcional se repite después de reiniciar la aplicación para comprobar la persistencia. Las pruebas unitarias se ejecutan con `./mvnw test`.

### 11.1 Pruebas unitarias

- `ReglaLimiteColeccionistaTest`: permite 0 y 2 cartas previas, rechaza 3 con un mensaje que contiene el nombre, el límite y R2, y rechaza cantidades negativas.
- `IndicadoresCartaTest`: verifica los totales iniciales (6 cartas y $168.350), el efecto de agregar una carta, editar su precio base y eliminar una carta, y el caso de lista vacía.

### 11.2 Casos funcionales

| ID | Escenario | Resultado esperado |
| --- | --- | --- |
| P01 | Registrar una carta Pokémon con datos válidos | La carta aparece en la tabla con estado Recibida |
| P02 | Registrar una carta Magic con datos válidos | Se habilitan solo los campos de Magic y se guarda |
| P03 | Registrar una carta de Mitos y Leyendas | Se guarda con raza y tipo en `carta_mitos`; las otras tablas de detalle no reciben filas |
| P04 | Código con formato incorrecto | Se rechaza y se muestra el formato esperado |
| P05 | Código repetido | Se rechaza y se informa que ya existe |
| P06 | Precio base fuera de rango | Se rechaza con el rango permitido |
| P07 | Editar una carta existente | El código y el juego están bloqueados; la tabla y los indicadores se actualizan |
| P08 | Buscar por código o coleccionista | La tabla se filtra en tiempo real; los indicadores I4 no cambian |
| P09 | Eliminar una carta y cancelar | La carta permanece en la tabla y los indicadores no cambian |
| P10 | Eliminar una carta y confirmar | La carta y su fila de detalle desaparecen; los indicadores disminuyen |
| P11 | Editar o eliminar una carta vendida | La operación se permite porque R1 no está implementada |
| P12 | Registrar una carta para Camila Rojas, que ya tiene 3 | Se rechaza con el mensaje de R2 y no se inserta nada |
| P13 | Registrar una tercera carta para Matías Herrera | Se acepta; los indicadores pasan a 7 cartas y suman el precio de la nueva carta |
| P14 | Registrar una cuarta carta para Matías Herrera | Se rechaza con el mensaje de R2 |
| P15 | Reasignar una carta de Fernanda a Camila, que tiene 3 | Se rechaza con el mensaje de R2 y la carta conserva a su dueña |
| P16 | Editar una carta de Camila sin cambiar de coleccionista | Se acepta, porque la carta editada no cuenta como una adicional |
| P17 | Eliminar una carta de Camila y luego agregar una nueva | La eliminación libera el cupo y el alta se acepta |
| P18 | Cerrar y abrir la aplicación | Las cartas, los detalles por juego y los indicadores se mantienen |

### 11.3 Criterios de aceptación

- Existen las cinco tablas, con las claves y restricciones descritas, y `carta` no contiene columnas específicas de un juego.
- El MER coincide con el script SQL y con el informe.
- La aplicación compila con `./mvnw test` y se ejecuta con una base creada desde el script.
- Los tres tipos calculan precios distintos y la interfaz común se usa en la tabla.
- Las validaciones impiden datos inválidos y R2 rechaza la cuarta carta con un mensaje claro.
- I4 muestra siempre 6 cartas y $168.350 al iniciar con los datos de prueba, y actualiza ambos valores tras cada operación.
- La búsqueda no altera los indicadores y no existe filtro por juego.
- R1 e I3 no se presentan como funcionalidades implementadas.
- Los datos sobreviven al reinicio de la aplicación.

---

## 12. Riesgos y mitigación

| Riesgo | Probabilidad | Impacto | Mitigación |
| --- | --- | --- | --- |
| Dos altas simultáneas superan R2 | Baja | Alto | Bloqueo de la fila del coleccionista y conteo dentro de la misma transacción |
| Carta sin fila de detalle o con una fila de otro juego | Baja | Alto | Inserción y actualización de `carta` y su detalle en una sola transacción; pruebas por los tres juegos |
| Indicadores calculados sobre la tabla filtrada | Media | Medio | Calcular I4 siempre sobre la lista completa `todas`, nunca sobre `filtradas` |
| Conexión MySQL no disponible | Media | Alto | Probar la conexión temprano y documentar la configuración |
| Alcance ampliado por variantes no sorteadas | Alta | Medio | Mantener solo R2 e I4; R1 e I3 fueron retirados del código |
| Plazo reducido por el cronograma de seis días | Alta | Alto | Reservar el domingo 13 y priorizar código, SQL y pruebas antes que el pulido visual |
| Estilos incompletos al final | Media | Bajo | Usar una hoja de estilos simple y reservar tiempo el lunes 14 |
| Pérdida de datos en la demostración | Baja | Alto | Usar datos ficticios, probar el reinicio antes de defender y conservar el script SQL |

El riesgo principal no es técnico, sino de alcance y de tiempo. La tabla por tipo exige disciplina para escribir siempre la fila de detalle correcta; el DAO lo resuelve con una transacción común y pruebas por cada juego. La revisión cruzada y los datos de prueba permiten defender el modelo sin recorrer una estructura innecesariamente grande.

---

## 13. Conclusiones

El caso de TCG Vault permite construir una solución acotada, pero suficientemente completa para evidenciar los contenidos del módulo. La clase abstracta `Carta` y sus tres subclases resuelven la diversidad de juegos sin duplicar la estructura común. El cálculo del precio de venta sugerido obliga a usar polimorfismo y a probar cada regla por separado. La interfaz `Etiquetable` aporta un contrato común que se utiliza en la tabla y el formulario.

El esquema de cinco tablas normalizado a 3FN reemplaza la decisión anterior de dos tablas, que se apoyaba en una condición inexistente del enunciado. La entidad relacionada sigue en `coleccionista`, los datos comunes en `carta` y los atributos propios de cada juego en `carta_pokemon`, `carta_magic` y `carta_mitos`. El MER y el script SQL reflejan la misma estructura, sin columnas específicas con nulos en la tabla común.

La variante sorteada R2 e I4 se implementa de forma verificable: R2 se aplica en una transacción con bloqueo y un mensaje que explica el motivo, y I4 mantiene visibles la cantidad y la suma del precio calculado sobre todas las cartas. R1 e I3 se retiraron para no ampliar el alcance, y el cronograma se ajustó al plazo real de seis días. La aplicación resultante no pretende reemplazar un sistema comercial completo; su valor está en ordenar el registro de cartas, conservar la relación con el coleccionista y ofrecer un precio de venta comprensible.

---

## 14. Referencias

- Duoc UC. (2026). *Evaluación Final Transversal DSY1102: Caso de negocio y pauta de evaluación*. Documento de asignatura.
- Gamma, E., Helm, R., Johnson, R., y Vlissides, J. (1994). *Design patterns: Elements of reusable object-oriented software*. Addison-Wesley.
- OpenJFX. (2025). *JavaFX documentation*. https://openjfx.io/
- Oracle. (2025). *MySQL 8.0 reference manual*. https://dev.mysql.com/doc/refman/8.0/en/

---

## Anexo A. Datos ficticios para la demostración

Los siguientes registros permiten probar la aplicación sin utilizar datos personales reales. Los RUT son inventados y las cartas no corresponden a ejemplares comerciales existentes.

### Coleccionistas ficticios

| RUT | Nombre | Teléfono | Correo |
| --- | --- | --- | --- |
| 12.345.678-9 | Camila Rojas | 912345678 | camila.rojas@correo.cl |
| 9.876.543-2 | Matías Herrera | 923456789 | matias.herrera@correo.cl |
| 15.432.109-8 | Fernanda Soto | 934567890 | fernanda.soto@correo.cl |

### Cartas ficticias

| Código | Nombre | Juego | Datos propios | Rareza | Condición | Precio base | Estado | Coleccionista | Precio calculado |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| PKM-0001 | Dragón de Ceniza | Pokémon | Dragón; Evolución | Ultra rara | Near Mint | $45.000 | Recibida | Camila Rojas | $65.250 |
| PKM-0002 | Semilla Solar | Pokémon | Planta; Básica | Rara | Excelente | $12.000 | En vitrina | Camila Rojas | $16.200 |
| MTG-0001 | Guardián del Alba | Magic | Blanco; Criatura | Rara | Near Mint | $30.000 | En vitrina | Camila Rojas | $42.000 |
| MTG-0002 | Ritual de Sombras | Magic | Negro; Conjuro | Poco común | Buena | $8.000 | Recibida | Matías Herrera | $10.400 |
| MYL-0001 | Wyrm de la Cordillera | Mitos y Leyendas | Dragón; Aliado | Ultra rara | Excelente | $22.000 | Recibida | Matías Herrera | $29.500 |
| MYL-0002 | Tótem del Valle | Mitos y Leyendas | Humano; Tótem | Común | Buena | $4.000 | Vendida | Fernanda Soto | $5.000 |

**Resumen para I4:** 6 cartas registradas; suma de precios calculados = $65.250 + $16.200 + $42.000 + $10.400 + $29.500 + $5.000 = **$168.350**.

**Conteo por coleccionista para R2:** Camila Rojas 3 (en el límite), Matías Herrera 2 (puede recibir una más), Fernanda Soto 1.

---

## Anexo B. Checklist de entrega

- [x] Caso de negocio corregido y acotado a tres juegos.
- [x] Ficha con la variante sorteada R2 e I4 y límite R2 de 3 cartas.
- [x] Ficha sin la indicación «variante considerada R1 e I3».
- [x] Esquema sin límite artificial de tablas, normalizado a 3FN y con MER.
- [x] Script SQL de cinco tablas y datos ficticios incluido.
- [x] Clase abstracta `Carta` y tres subclases implementadas.
- [x] Interfaz `Etiquetable` implementada por los tres tipos.
- [x] Cálculo de precio distinto por juego y probado.
- [x] Relación coleccionista 1:N carta funcionando.
- [x] Código único, con formato y bloqueado en edición.
- [x] Estados Recibida, En vitrina y Vendida en orden.
- [x] Validaciones y mensajes de error claros.
- [x] RF1 a RF8 demostrables.
- [x] R2 implementada y probada con la cuarta carta rechazada.
- [x] I4 implementado con cantidad y suma actualizadas después de cada operación.
- [x] R1 e I3 retirados de la aplicación y de la documentación.
- [x] Cronograma ajustado del 11 al 16 de diciembre.
- [x] README con instalación, base de datos, ejecución y datos de prueba.
- [x] Informe en Markdown y en LaTeX consistentes.
- [ ] Repositorio con el docente invitado como colaborador y URL enviada.
- [ ] Defensa ensayada con datos ficticios.
