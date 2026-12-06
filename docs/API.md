# Contrato de la API REST

Este documento es lo que necesita el repositorio del **frontend** para hablar con este backend. Si un
endpoint cambia, se cambia aquí primero.

- **URL base (local):** `http://localhost:8080`
- **Formato:** JSON en UTF-8. Los campos van en camelCase y en español.
- **CORS:** se permiten `GET`, `POST` y `PUT` desde cualquier puerto de `http://localhost` y
  `http://127.0.0.1` (propiedad `planta.cors.origenes`).
- **Enumerados:** viajan como texto, con su nombre: `"OPERANDO"`, `"P1"`, `"SEVERA"`.
- **Índices:** las compañías, las máquinas y los sensores se identifican por su **posición** (desde
  0), que es la misma en todas las respuestas. El id de una compañía es su índice en la organización.
  Nada se elimina, así que los ids no cambian.

> **Cambio del commit E3-12 (Entrega 3), incompatible:** se quitó `PUT .../maquinas/{indice}/carga`.
> Ahora la carga de cada máquina la pone la pieza que tiene adentro (0 si no tiene). En su lugar
> están `PUT .../pieza` y `POST .../materiales` (sección 4f). Ya no hay ingreso por tick: la plata
> entra al vender productos en la ensambladora (sección 4g).

> **Cambio del commit 19 (Entrega 2):** las rutas `/api/planta/...` pasaron a
> `/api/companias/{id}/...`, y `GET /api/planta` pasó a `GET /api/companias/{id}`. `/api/simulacion`
> se conserva: el reloj es uno solo para toda la organización. En las máquinas, `tipo` pasó a ser el
> **código** del catálogo (`"PRENSA"`), y la descripción viaja en el campo nuevo `tipoDescripcion`.

---

## 1. Cómo consultar el estado: sondeo

El backend no empuja cambios (no hay WebSockets). El frontend pide el estado periódicamente:

- `GET /api/companias/{id}` (la compañía que se está viendo) cada **500 a 1000 ms**. El reloj avanza
  un tick cada 800 ms por defecto (`planta.intervalo-ms`).
- Todas las acciones del operador **devuelven el estado completo**, así que después de una acción no
  hace falta pedirlo de nuevo.
- Cada respuesta es una **foto consistente**: se arma en el servidor sin que un tick quede a medias.

---

## 2. Simulación

| Método | Ruta | Cuerpo | Respuesta |
|---|---|---|---|
| `GET` | `/api/simulacion` | — | `EstadoSimulacion` |
| `POST` | `/api/simulacion/iniciar` | — | `EstadoSimulacion` |
| `POST` | `/api/simulacion/pausar` | — | `EstadoSimulacion` |
| `POST` | `/api/simulacion/paso` | — | `EstadoSimulacion`. Primero pausa y luego avanza **un** tick |
| `POST` | `/api/simulacion/reiniciar` | — | `EstadoSimulacion`. Pausa y vuelve al tick 0 con la misma semilla. Las compañías y máquinas creadas se conservan, y también el modo |
| `PUT` | `/api/simulacion/modo` | `{ "modo": "MANUAL" }` | `EstadoSimulacion`. `AUTOMATICO` o `MANUAL`, sin distinguir mayúsculas. No pausa: el tiempo sigue corriendo |
| `GET` | `/api/partida/resumen` | — | `ResumenPartida` |

Estas acciones actúan sobre **todas** las compañías a la vez: todas tienen siempre el mismo tick.

**`EstadoSimulacion`**

```json
{ "tick": 14, "semilla": 7, "enEjecucion": false, "modo": "AUTOMATICO",
  "duracionPartida": 1000, "partidaTerminada": false,
  "costoNuevaFabrica": 50000, "puedeCrearFabrica": true }
```

`costoNuevaFabrica` es lo que cuesta crear la próxima fábrica (Entrega 3): se duplica con cada una.
Si ya no alcanza al presupuesto inicial, `puedeCrearFabrica` es `false` y crear responde `409`.

`semilla` es la **semilla maestra**. La de la compañía `i` se deriva de ella: `maestra × 1000 + i`.

**Partida:** dura `duracionPartida` ticks. Al llegar, el reloj se pausa, `partidaTerminada` pasa a
`true` y `paso` ya no avanza: solo `reiniciar` empieza otra partida (y devuelve las cajas al
presupuesto inicial). Es el momento de mostrar el `ResumenPartida`.

**`ResumenPartida`** (se puede pedir en cualquier momento; con `terminada` en `true` es el final):

```json
{
  "tick": 1000, "duracionPartida": 1000, "terminada": true, "modo": "MANUAL",
  "companias": [ { "id": 0, "nombre": "Planta Norte", "...": "...", "caja": 1840500,
                   "ingresos": 3420000, "costos": 1879500, "numeroFallos": 186,
                   "disponibilidad": 0.79, "enQuiebra": false }, "..." ]
}
```

Cada elemento de `companias` es un `ResumenCompania` (sección 3). `ingresos` es lo que
entró a la caja (desde la Entrega 3, solo las ventas de productos),
`numeroFallos` cuenta las órdenes P1 a P3 y `disponibilidad` es la fracción del tiempo en que las
máquinas produjeron (de 0 a 1): desde la Entrega 3, una máquina produce si tiene una pieza adentro.

> **Dificultad: pospuesta.** No hay niveles de dificultad: `reiniciar` no recibe cuerpo.

---

## 3. Compañías

| Método | Ruta | Respuesta |
|---|---|---|
| `GET` | `/api/companias` | Lista de `ResumenCompania`, en el orden de sus ids |
| `GET` | `/api/companias/{id}` | `EstadoPlanta` de esa compañía |

Al arrancar hay 3 compañías: `0` "Planta Norte", `1` "Planta Centro" y `2` "Planta Sur", cada una
con las 6 máquinas y 4 técnicos (2 mecánicos y 2 eléctricos).

**`ResumenCompania`** (los totales para el dashboard):

```json
{
  "id": 0,
  "nombre": "Planta Norte",
  "numeroMaquinas": 6,
  "maquinasPorEstado": { "OPERANDO": 4, "EN_ALARMA": 1, "DETENIDA": 0,
                         "EN_MANTENIMIENTO": 1, "PARADA_MANUAL": 0, "EN_OVERHAUL": 0 },
  "eventosPendientes": 1,
  "ordenesPendientes": 2,
  "tecnicosLibres": 0,
  "caja": 312000,
  "ingresos": 54000,
  "costos": 42000,
  "numeroFallos": 3,
  "disponibilidad": 0.86,
  "enQuiebra": false
}
```

`maquinasPorEstado` trae siempre todos los estados, incluso los que tienen 0. `eventosPendientes`,
`ordenesPendientes` y `tecnicosLibres` son los tamaños de la cola de eventos, de la cola con
prioridad (los 4 carriles) y de las dos colas de técnicos libres, sumadas. `caja` es el dinero
disponible: si baja de 0, la compañía queda **en quiebra** (`enQuiebra`): su tick sigue avanzando,
pero no opera y todas sus acciones responden `409`.

**`EstadoPlanta`** (ejemplo del tick 14, recortado con `"..."`):

```json
{
  "idCompania": 0,
  "nombre": "Planta Norte",
  "tick": 14,
  "semilla": 7000,
  "enEjecucion": false,
  "modo": "AUTOMATICO",
  "caja": 312000,
  "ingresos": 54000,
  "costos": 42000,
  "enQuiebra": false,
  "maquinas": [
    {
      "indice": 0,
      "etiqueta": "PRENSA-01",
      "tipo": "PRENSA",
      "tipoDescripcion": "Prensa hidráulica",
      "estado": "OPERANDO",
      "carga": 60,
      "ticksDesdeMantenimiento": 14,
      "intervaloPreventivo": 60,
      "tieneAnomalia": false,
      "alarmaActiva": false,
      "puntajeFallos": 0,
      "numeroOverhauls": 0,
      "recomendacion": "NINGUNA",
      "overhaulPendiente": false,
      "ocupada": true,
      "sensores": [
        { "nombre": "Temperatura aceite", "unidad": "°C", "nominal": 55.0,
          "umbralAdvertencia": 70.0, "umbralAlto": 80.0, "umbralCritico": 90.0,
          "tipoFallo": "MECANICO" },
        "..."
      ],
      "lecturas": {
        "capacidad": 12,
        "tamano": 12,
        "indiceFrente": 2,
        "indiceFinal": 2,
        "sobrescrituras": 2,
        "celdas": [
          { "tick": 12, "valores": [55.56, 179.21, 2.36] },
          { "tick": 13, "valores": [56.58, 176.44, 2.27] },
          { "tick": 2,  "valores": [55.90, 178.31, 2.36] },
          "..."
        ]
      }
    },
    "..."
  ],
  "eventos": [],
  "tecnicos": [
    { "nombre": "Ana", "especialidad": "MECANICO", "libre": true, "ordenActual": null,
      "ticksRestantes": 0 },
    { "nombre": "Luis", "especialidad": "ELECTRICO", "libre": false, "ticksRestantes": 3,
      "ordenActual": { "id": 2, "indiceMaquina": 5, "etiquetaMaquina": "BOMBA-01",
        "prioridad": "P3", "descripcion": "Vibración en 6,1 mm/s (Ir a revisar)",
        "tickCreacion": 10, "duracionEstimadaTicks": 6, "tipoFallo": "MECANICO" } }
  ],
  "tecnicosLibres": { "MECANICO": ["Ana"], "ELECTRICO": [] },
  "colaPrioridad": {
    "carriles": [
      { "prioridad": "P1", "descripcion": "CRÍTICA", "ordenes": [] },
      { "prioridad": "P2", "descripcion": "ALTA", "ordenes": [] },
      { "prioridad": "P3", "descripcion": "MEDIA", "ordenes": [] },
      { "prioridad": "P4", "descripcion": "BAJA", "ordenes": [] }
    ],
    "siguiente": null,
    "tamano": 0
  },
  "pilaDeshacer": [],
  "bitacora": [
    "Tick 10: Clasificado: OT-2 BOMBA-01 → P3 MEDIA",
    "Tick 10: Luis atiende OT-2 BOMBA-01 (P3, 6 ticks)"
  ],
  "piezaSeleccionada": "EJE",
  "almacen": { "METAL": 18, "POLIMERO": 20, "ELECTRONICO": 20 },
  "piezasEnProceso": [
    { "id": 1, "tipo": "EJE", "indiceMaquina": 1, "ticksRestantes": 3, "etapasPendientes": 1 }
  ],
  "bodega": ["EJE", "EJE"],
  "camion": { "idCompania": 0, "estado": "EN_FABRICA", "umbral": 5, "carga": [], "...": "..." }
}
```

### Qué significa cada parte (y qué estructura dibuja)

| Campo | Estructura | Cómo leerlo |
|---|---|---|
| `semilla` | — | La semilla de **esta** compañía, derivada de la maestra |
| `modo`, `caja`, `ingresos`, `costos`, `enQuiebra` | — | El modo de la simulación y la economía de la compañía (la misma de `ResumenCompania`). Con `enQuiebra`, conviene mostrar el aviso y deshabilitar los botones |
| `maquinas` | Arreglo dinámico (`ArrayList`) | En orden de índice. `estado`: `OPERANDO`, `EN_ALARMA`, `DETENIDA`, `EN_MANTENIMIENTO`, `PARADA_MANUAL` o `EN_OVERHAUL` (un técnico del fabricante le hace un overhaul de 30 ticks; no produce). `tipo` es el código del catálogo (`PRENSA`, `TORNO`, `ROBOT`, `COMPRESOR`, `HORNO` o `BOMBA`), y `tipoDescripcion` el texto para mostrar |
| `maquinas[i].puntajeFallos` | Clave del ranking (árbol rojo-negro) | Suma de los pesos de sus fallos desde el último overhaul: P1 = 3, P2 = 2, P3 = 1 (un preventivo P4 no suma). `recomendacion` es `NINGUNA`, `OVERHAUL` o `REEMPLAZO` (sección 4b). `overhaulPendiente` indica que ya tiene una solicitud esperando en el montículo (sección 4c): con ella no se puede aprobar otra |
| `maquinas[i].lecturas` | Cola circular propia | `celdas` va en **orden físico** (índice 0 a 11), no en orden de llegada. Una celda vacía es `null`. `indiceFrente` es la lectura más antigua; `indiceFinal`, donde se escribirá la próxima. Cuando la cola está llena los dos coinciden, y la próxima lectura sobrescribe el frente. `valores[k]` corresponde a `sensores[k]` |
| `maquinas[i].sensores` | — | Umbrales para colorear cada valor: < advertencia normal; ≥ advertencia P3; ≥ alto P2; ≥ crítico P1. `tipoFallo` (`MECANICO` o `ELECTRICO`) es el tipo de los fallos de ese sensor |
| `eventos` | Cola FIFO (`ArrayDeque`) | El primero de la lista es el siguiente en clasificarse. Cada evento trae su `tipoFallo` |
| `tecnicosLibres` | Dos colas FIFO (`ArrayDeque`), una por especialidad | Objeto con las claves `MECANICO` y `ELECTRICO`. En cada cola, el primero de la lista recibe la siguiente orden de esa especialidad |
| `tecnicos` | — | Todos los técnicos, con su `especialidad`; los ocupados traen `ordenActual` y `ticksRestantes` |
| `ordenActual`, `colaPrioridad...ordenes[j]` | — | Cada orden trae su `tipoFallo`: la especialidad que pide. Si la atiende un técnico de la otra especialidad, tarda el doble, y `ticksRestantes` ya lo incluye |
| `colaPrioridad` | Cola con prioridad (arreglo de 4 colas) | Siempre 4 carriles, de P1 a P4. Cada carril es FIFO: el primero de `ordenes` sale primero. `siguiente` es el carril del que sale la próxima orden (`null` si no hay órdenes): es el que se resalta |
| `pilaDeshacer` | Pila (`ArrayDeque`) | El **primero** de la lista es la **cima**: lo que se deshace primero |
| `bitacora` | — | De la línea más antigua a la más reciente (máximo 200) |

---

## 4. Acciones del operador

Todas actúan sobre una compañía y devuelven su `EstadoPlanta` con código `200`. Cada compañía tiene
su propia pila de deshacer.

| Método | Ruta | Cuerpo | Se puede deshacer |
|---|---|---|---|
| `POST` | `/api/companias/{id}/maquinas/{indice}/inyectar-fallo` | `{ "indiceSensor": 0, "magnitud": "SEVERA" }` | No |
| `POST` | `/api/companias/{id}/maquinas/{indice}/parar-o-arrancar` | — | Sí |
| `POST` | `/api/companias/{id}/deshacer` | — | — |

- **Inyectar fallo:** `magnitud` es `LEVE`, `MODERADA` o `SEVERA`. Se rechaza si la máquina ya tiene
  un fallo activo (`tieneAnomalia` o `alarmaActiva`): conviene deshabilitar el botón en ese caso.
- **Parar o arrancar:** solo aplica si la máquina está `OPERANDO` (la para) o `PARADA_MANUAL` (la
  arranca). Conviene deshabilitar el botón en los demás estados.
- **Deshacer:** revierte la cima de la pila. Si la simulación ya cambió ese estado (por ejemplo, una
  alarma crítica detuvo la máquina), la acción se **descarta** sin revertirse, y la bitácora lo
  explica. Esa respuesta también es `200`.

### Botones del modo manual (el juego de gestión)

| Método | Ruta | Cuerpo | La estructura decide |
|---|---|---|---|
| `POST` | `/api/companias/{id}/clasificar-siguiente` | — | La cola FIFO de eventos entrega su frente |
| `POST` | `/api/companias/{id}/asignar-siguiente` | `{ "especialidad": "MECANICO" }` | La cola con prioridad entrega la orden; la cola de esa especialidad, el técnico |

- **Solo en modo manual.** En automático responden `409` (`La acción solo está disponible en modo
  manual`). En manual, el reloj sigue leyendo sensores, detectando, avanzando los trabajos, emitiendo
  preventivos y contabilizando, pero **no** genera fallos aleatorios (se inyectan), **no** clasifica y
  **no** asigna.
- **El jugador elige la cola, nunca el elemento.** `especialidad` es `MECANICO` o `ELECTRICO`, sin
  distinguir mayúsculas. Si no coincide con el `tipoFallo` de la orden, la reparación **tarda el
  doble** (y cuesta el doble de mano de obra). Para saber a qué cola mandar la orden, se mira el
  `tipoFallo` de `colaPrioridad.siguiente`.
- **Si el botón no tiene efecto, responde `409`** y la bitácora lo registra:
  `No hay eventos por clasificar en Planta Norte`, `No hay órdenes por asignar en Planta Norte` o
  `No hay técnicos eléctricos libres en Planta Norte`. Conviene deshabilitar el botón cuando
  `eventos`, `colaPrioridad` o `tecnicosLibres.<especialidad>` están vacíos.
- No se deshacen: deshacerlos obligaría a reinsertar por el frente de una cola FIFO o a sacar un
  elemento que no es el siguiente.

---

## 4a. Crear compañías y máquinas

| Método | Ruta | Cuerpo | Respuesta |
|---|---|---|---|
| `POST` | `/api/companias` | `{ "nombre": "Planta Oriente" }` | **`201`** con el `ResumenCompania` de la nueva (trae su `id`) |
| `POST` | `/api/companias/{id}/maquinas` | `{ "tipo": "TORNO", "etiqueta": "torno-02" }` | **`201`** con el `EstadoPlanta` de la compañía |
| `GET` | `/api/tipos-maquina` | — | El catálogo de tipos, para el formulario |

- **Compañía:** el nombre debe ser único en la organización. Se compara sin espacios a los lados y sin
  distinguir mayúsculas, pero se muestra como se escribió (sin los espacios). Entra al final de la
  lista con el id siguiente, con las 6 máquinas por defecto y 4 técnicos, y en el **tick actual**:
  todas las compañías tienen siempre el mismo tick. Su semilla es `maestra × 1000 + id`.
- **Costo (Entrega 3):** cada fábrica nueva cuesta el doble que la anterior (`costoNuevaFabrica` en
  `GET /api/simulacion`: 50.000, 100.000, 200.000…). Como no hay caja de la organización, el costo
  se descuenta del presupuesto inicial de la fábrica nueva: su `caja` en la respuesta ya viene
  descontada, y al reiniciar vuelve a ese valor. Si el costo alcanza al presupuesto, `409`.
- **Impuesto (Entrega 3):** cada 30 ticks, cada fábrica paga 2.000 por máquina de su inventario; la
  bitácora lo registra.
- **Máquina:** `tipo` es un código del catálogo (no distingue mayúsculas). La etiqueta debe ser única
  **dentro de su compañía** (en compañías distintas se puede repetir) y se guarda sin espacios a los
  lados y en mayúsculas. La máquina entra al final del inventario: su `indice` es el siguiente.
- **No se deshace ni se elimina.** Reiniciar la simulación conserva lo creado y lo devuelve a su
  estado inicial.

**Catálogo** (`GET /api/tipos-maquina`), en este orden:

```json
[
  { "tipo": "PRENSA",    "descripcion": "Prensa hidráulica",            "prefijo": "PRENSA" },
  { "tipo": "TORNO",     "descripcion": "Torno CNC",                    "prefijo": "TORNO" },
  { "tipo": "ROBOT",     "descripcion": "Brazo robótico de soldadura",  "prefijo": "ROBOT" },
  { "tipo": "COMPRESOR", "descripcion": "Compresor de tornillo",        "prefijo": "COMPRES" },
  { "tipo": "HORNO",     "descripcion": "Horno de tratamiento térmico", "prefijo": "HORNO" },
  { "tipo": "BOMBA",     "descripcion": "Bomba centrífuga",             "prefijo": "BOMBA" }
]
```

El `prefijo` sirve para sugerir la etiqueta siguiente (`TORNO-02`).

| Caso | Código | Ejemplo de mensaje |
|---|---|---|
| Nombre o etiqueta vacíos o que faltan | `400` | `El nombre de la compañía no puede estar vacío` |
| Tipo que no existe | `400` | `El tipo 'GRUA' no existe: use PRENSA, TORNO, ROBOT, COMPRESOR, HORNO, BOMBA` |
| Nombre de compañía repetido | `409` | `Ya existe una compañía llamada Planta Norte` |
| Etiqueta repetida en la compañía | `409` | `Ya existe una máquina con etiqueta TORNO-01 en Planta Norte` |
| La fábrica nueva cuesta más que el presupuesto | `409` | `Una fábrica más cuesta 1600000: no alcanza el presupuesto inicial de 1000000` |
| La compañía no existe | `404` | `No existe una compañía con id 99` |

---

## 4b. Ranking de fallos y recomendaciones

| Método | Ruta | Respuesta |
|---|---|---|
| `GET` | `/api/ranking` | `Ranking` global: las máquinas de todas las compañías |
| `GET` | `/api/ranking?compania={id}` | `Ranking` de esa compañía (`404` si no existe) |
| `GET` | `/api/ranking?puntajeMinimo={k}` | Solo las máquinas con puntaje ≥ k. Se combina con `compania` |

Cada ranking es un **árbol rojo-negro** (`TreeSet`) que el backend mantiene ordenado en cada fallo:
las respuestas no se ordenan al pedirlas. Con `puntajeMinimo` se hace una **consulta por rango** en
el árbol, O(log n + k): con `puntajeMinimo` igual a `umbralOverhaul` salen las candidatas a overhaul.

**`Ranking`** (ejemplo recortado):

```json
{
  "alcance": "Global",
  "umbralOverhaul": 30,
  "maximoOverhauls": 1,
  "maquinas": [
    { "posicion": 1, "idCompania": 2, "nombreCompania": "Planta Sur", "indice": 3,
      "etiqueta": "COMPRES-01", "tipo": "COMPRESOR", "estado": "OPERANDO",
      "puntajeFallos": 34, "numeroOverhauls": 0, "recomendacion": "OVERHAUL" },
    "..."
  ]
}
```

- `alcance` es `"Global"` o el nombre de la compañía. `posicion` empieza en 1.
- Orden: puntaje de mayor a menor; en un empate, por `idCompania` y luego por `indice`.
- Una máquina se identifica por `(idCompania, indice)`, igual que en las rutas de las acciones.
- **Recomendación:** `OVERHAUL` si `puntajeFallos ≥ umbralOverhaul`; `REEMPLAZO` si además ya tiene
  `numeroOverhauls ≥ maximoOverhauls`; si no, `NINGUNA`. Es una sugerencia: no asigna a nadie.

---

## 4c. Overhaul y reemplazo

| Método | Ruta | Cuerpo | Respuesta |
|---|---|---|---|
| `GET` | `/api/overhauls` | — | `EstadoOverhauls`: el montículo y los técnicos del fabricante |
| `POST` | `/api/overhauls` | `{ "idCompania": 0, "indiceMaquina": 3 }` | `EstadoOverhauls` después de aprobar |
| `POST` | `/api/overhauls/asignar-siguiente` | — | `EstadoOverhauls` después de despachar el camión. **Solo en modo manual** |
| `POST` | `/api/companias/{id}/maquinas/{indice}/reemplazo` | — | `EstadoPlanta` de la compañía con la máquina nueva |

**Aprobar un overhaul.** Solo si la máquina tiene `recomendacion` `OVERHAUL` o `REEMPLAZO`, no tiene
ya una solicitud (`overhaulPendiente`) y su compañía no está en quiebra. Se puede aprobar en los dos
modos: la recomendación filtra y el jugador decide cuándo, y si paga. La solicitud entra a un
**montículo** (`PriorityQueue`) con el puntaje de ese momento **congelado** como clave: sale primero
la máquina en peor estado y, en un empate, la que se aprobó antes (`secuencia`). Mientras espera, la
máquina sigue operando.

**Despachar el camión.** En automático, el tick lo hace solo. En manual lo hace el botón
`asignar-siguiente`: el montículo entrega su **cima**, el jugador no elige. Si la máquina de la cima
no está libre (tiene alarma, una orden o un técnico), el camión **espera**: no se salta a la segunda
solicitud. Al despachar se cobran `costoOverhaul`, la máquina pasa a `EN_OVERHAUL` durante
`duracionOverhaul` ticks y vuelve con puntaje 0 y un overhaul más.

**Reemplazar.** Solo si la máquina tiene `recomendacion` `REEMPLAZO` y está libre. Es inmediato, no
usa técnicos y cuesta `costoReemplazo`. La máquina nueva ocupa el **mismo índice**, con el mismo tipo
y la misma etiqueta, puntaje 0 y sin overhauls. No se deshace.

**`EstadoOverhauls`** (ejemplo recortado):

```json
{
  "modo": "MANUAL",
  "cima": { "idCompania": 2, "nombreCompania": "Planta Sur", "indiceMaquina": 3,
            "etiqueta": "COMPRES-01", "puntajeCongelado": 34, "secuencia": 4, "tickAprobacion": 610 },
  "ordenDeSalida": [ { "...": "la cima" }, { "...": "la siguiente" } ],
  "tecnicos": [
    { "nombre": "Fabricante 1", "libre": false, "ticksRestantes": 12,
      "solicitudActual": { "idCompania": 0, "...": "..." } },
    { "nombre": "Fabricante 2", "libre": true, "solicitudActual": null, "ticksRestantes": 0 }
  ],
  "tecnicosLibres": ["Fabricante 2"],
  "duracionOverhaul": 30,
  "costoOverhaul": 120000,
  "costoReemplazo": 300000
}
```

| Campo | Estructura | Cómo leerlo |
|---|---|---|
| `cima` | Montículo (`PriorityQueue`) | La solicitud que sale primero (`peek`); `null` si no hay. Es la que se resalta |
| `ordenDeSalida` | Montículo | Las solicitudes en el orden en que saldrán, la primera es la cima. **No es el arreglo interno del montículo**: `PriorityQueue` no lo expone, así que el backend lo calcula extrayendo de una copia. No se dibuja el árbol |
| `tecnicosLibres` | Cola FIFO (`ArrayDeque`) | El primero recibe el próximo overhaul. Al terminar, el técnico vuelve al final |
| `tecnicos` | — | Todos los técnicos del fabricante, compartidos por todas las compañías; los ocupados traen `solicitudActual` y `ticksRestantes` |

| Caso | Código | Ejemplo de mensaje |
|---|---|---|
| Falta `idCompania` o `indiceMaquina` | `400` | `Faltan idCompania e indiceMaquina` |
| La compañía o la máquina no existen | `404` | `No existe una máquina con índice 99` |
| Sin recomendación | `409` | `PRENSA-01 no tiene recomendación de overhaul: puntaje 12 de 30` |
| Solicitud repetida | `409` | `PRENSA-01 ya tiene un overhaul pendiente` |
| Despachar en automático | `409` | `La acción solo está disponible en modo manual` |
| El camión no pudo salir | `409` | `El camión espera: no hay solicitudes de overhaul`, `... no hay técnicos del fabricante libres` o `... PRENSA-01 no está libre` |
| Reemplazar sin recomendación de reemplazo | `409` | `PRENSA-01 no tiene recomendación de reemplazo` |
| Reemplazar una máquina ocupada | `409` | `PRENSA-01 no está libre: está En alarma` |

---

## 4d. Historial por ventana de ticks

| Método | Ruta | Respuesta |
|---|---|---|
| `GET` | `/api/historial` | `Historial` global, del tick 0 al último registrado |
| `GET` | `/api/historial?desde={a}&hasta={b}` | `Historial` global de la ventana [a, b], los dos incluidos |
| `GET` | `/api/historial?compania={id}` | `Historial` de esa compañía (`404` si no existe). Se combina con `desde` y `hasta` |

Hay dos series por tick: el **puntaje de fallos** (P1 = 3, P2 = 2, P3 = 1) y el **costo** (mano de
obra, overhauls y reemplazos). Cada una vive en un **árbol de segmentos** propio que guarda en cada
nodo la suma y el máximo de su rango: el total y el pico de cualquier ventana salen en O(log n), sin
recorrer los ticks. El global guarda en cada tick la suma de todas las compañías, así que su pico es
el del peor tick de la organización.

- `desde` es 0 si no viene; `hasta` es el último tick registrado (el anterior al tick actual). Los
  ticks que todavía no ocurren valen 0.
- La ventana debe cumplir `0 ≤ desde ≤ hasta ≤ duracionPartida - 1`; si no, `400`.

**`Historial`** (ejemplo recortado):

```json
{
  "alcance": "Global", "desde": 100, "hasta": 199,
  "totalFallos": 142, "picoFallos": 7, "totalCosto": 412500, "picoCosto": 123000,
  "fallosPorTick": [0, 3, 0, 1, "..."],
  "costoPorTick": [3000, 4500, 3000, "..."]
}
```

- `alcance` es `"Global"` o el nombre de la compañía.
- `fallosPorTick[i]` y `costoPorTick[i]` son los del tick `desde + i`: sirven para dibujar la
  gráfica. El total y el pico **no** se calculan en el frontend con estas listas: el backend los da
  ya hechos por el árbol, y la gráfica debe mostrarlos (por ejemplo, una línea horizontal en el pico).

---

## 4e. Mapa de la ciudad (Entrega 3)

| Método | Ruta | Respuesta |
|---|---|---|
| `GET` | `/api/mapa` | `Mapa` |

El mapa es un **grafo**: una cuadrícula de `lado × lado` intersecciones (nodos) unidas por calles
(aristas). Lo que cuesta recorrer una calle, en ticks, es su peso: 2 sin evento. En cada tick, con
probabilidad 0,6, aparece un **evento de tráfico** en una calle al azar que le suma entre 1 y 10
durante 1 a 10 ticks. Los camiones eligen su ruta con **Dijkstra** sobre estos costos, y la
recalculan cada vez que llegan a una intersección.

**`Mapa`** (ejemplo recortado):

```json
{
  "lado": 5,
  "nodoEnsambladora": 12,
  "calles": [
    { "id": 0, "nodoA": 0, "nodoB": 1, "costo": 2, "extraEvento": 0, "ticksEvento": 0 },
    { "id": 1, "nodoA": 0, "nodoB": 5, "costo": 9, "extraEvento": 7, "ticksEvento": 3 }
  ],
  "fabricas": [
    { "idCompania": 0, "nombre": "Planta Norte", "nodo": 0 },
    { "idCompania": 1, "nombre": "Planta Centro", "nodo": 4 },
    { "idCompania": 2, "nombre": "Planta Sur", "nodo": 20 }
  ],
  "camiones": [
    { "idCompania": 0, "estado": "DE_IDA", "umbral": 5, "carga": ["EJE", "EJE", "EJE", "EJE", "EJE"],
      "nodoActual": 1, "nodoSiguiente": 6, "calleActual": 3, "ticksRestantes": 1, "destino": 12,
      "ruta": [1, 6, 7, 12], "piezasEntregadas": 0 },
    { "idCompania": 1, "estado": "EN_FABRICA", "umbral": 5, "carga": [], "nodoActual": -1,
      "nodoSiguiente": -1, "calleActual": -1, "ticksRestantes": 0, "destino": -1, "ruta": [],
      "piezasEntregadas": 0 },
    "..."
  ]
}
```

- **Los nodos no se listan:** son los enteros de `0` a `lado² − 1`, y el nodo de la fila `f` y la
  columna `c` es `f × lado + c`. Con eso el frontend ubica cada intersección y dibuja cada calle
  entre `nodoA` y `nodoB`.
- `calles` viene ordenada por `id` y siempre tiene las mismas calles; solo cambian `costo`,
  `extraEvento` y `ticksEvento`. Una calle tiene evento si `extraEvento > 0`, y entonces
  `costo = 2 + extraEvento`.
- La ensambladora está en el centro y las fábricas en el borde, primero las esquinas. Caben **16
  fábricas**: crear la 17 responde `409`.
- **Camiones** (uno por compañía, en el orden de sus ids):
  - `EN_FABRICA`: estacionado en el nodo de su fábrica (`nodoActual = -1`). Sale cuando la bodega
    tiene al menos `umbral` piezas, y se lleva las primeras (la bodega es FIFO).
  - `DE_IDA` y `DE_REGRESO`: si `calleActual ≥ 0`, va de `nodoActual` a `nodoSiguiente` por esa
    calle y le faltan `ticksRestantes`; para dibujarlo en medio, la fracción recorrida es
    `1 − ticksRestantes / costo` de la calle (el costo con que entró puede ser distinto si después
    apareció un evento: basta con acotarla entre 0 y 1).
  - `ruta` es el último camino que calculó Dijkstra, desde `nodoActual` hasta `destino`. Cambia
    cuando el camión llega a una intersección y un evento hizo más barato otro camino.

---

## 4f. Producción: catálogo, pieza y materiales (Entrega 3)

| Método | Ruta | Cuerpo | Respuesta | Se puede deshacer |
|---|---|---|---|---|
| `GET` | `/api/catalogo` | — | `Catalogo` | — |
| `PUT` | `/api/companias/{id}/pieza` | `{ "tipo": "EJE" }` o `{ "tipo": null }` | `EstadoPlanta` | Sí |
| `POST` | `/api/companias/{id}/materiales` | `{ "material": "METAL", "cantidad": 10 }` | `EstadoPlanta` | No |
| `PUT` | `/api/companias/{id}/camion/umbral` | `{ "umbral": 5 }` | `EstadoPlanta` | No |

Una fábrica compra **material** y fabrica la **pieza seleccionada**. Cada pieza gasta su material al
entrar y recorre las máquinas de su **ruta** en orden: en cada etapa la máquina toma la carga de la
etapa y tarda sus ticks. Una máquina con pieza está `ocupada`; sin pieza tiene carga 0 y no falla. Si
la máquina siguiente no está disponible, la pieza espera ocupando la actual. Al terminar la ruta, la
pieza va a la **bodega** (tope 60; si está llena, la pieza se pierde).

- **Pieza:** `null` es "ninguna": no entran piezas nuevas, pero las que ya están adentro terminan.
  Si es la misma que ya fabrica, no se apila nada. En la pila aparece como `"Pieza: ninguna → Eje"`.
- **Materiales:** se cobran de la caja. `409` si se pasa del tope del almacén (50 por material), si
  no alcanza la caja o si la compañía está en quiebra; `400` si la cantidad no es positiva.
- **Umbral del camión:** de 0 (no sale nunca) a 10, la capacidad del camión; fuera de rango, `400`.
  Al reiniciar vuelve a 5.

**`Catalogo`** (ejemplo recortado):

```json
{
  "materiales": [ { "codigo": "METAL", "descripcion": "Metal", "precio": 1000 }, "..." ],
  "piezas": [
    { "codigo": "EJE", "descripcion": "Eje", "materiales": { "METAL": 2 },
      "ruta": [ { "tipoMaquina": "TORNO", "carga": 60, "ticks": 4 },
                { "tipoMaquina": "HORNO", "carga": 40, "ticks": 3 } ] },
    "..."
  ],
  "productos": [
    { "codigo": "VENTILADOR", "descripcion": "Ventilador",
      "piezas": { "EJE": 1, "CARCASA": 1, "PLACA": 1 }, "ticks": 3, "precio": 20000 },
    "..."
  ],
  "topeMaterial": 50,
  "topeBodega": 60
}
```

**Campos nuevos de `EstadoPlanta`:**

| Campo | Estructura | Cómo leerlo |
|---|---|---|
| `piezaSeleccionada` | — | Código de la pieza que fabrica, o `null` |
| `almacen` | `EnumMap` (arreglo indexado por el material) | Unidades de cada material |
| `piezasEnProceso` | `ArrayList`; cada pieza guarda sus etapas en una **cola FIFO** | En orden de entrada. `indiceMaquina` es dónde está; `ticksRestantes = 0` significa que terminó su etapa y espera la máquina siguiente |
| `bodega` | **Cola FIFO** con tope | De la más antigua (la primera que se lleva el camión) a la más reciente |
| `maquinas[i].ocupada` | — | Si la máquina tiene una pieza adentro |
| `camion` | — | El camión de la fábrica, con los mismos campos que en `GET /api/mapa` |

---

## 4g. Ensambladora (Entrega 3)

| Método | Ruta | Cuerpo | Respuesta | Se puede deshacer |
|---|---|---|---|---|
| `GET` | `/api/ensambladora` | — | `Ensambladora` | — |
| `PUT` | `/api/companias/{id}/ensamble/producto` | `{ "producto": "MOTOR" }` o `{ "producto": null }` | `Ensambladora` | No |

Una sola ensambladora, en el nodo central del mapa, con **una línea por compañía**. Los camiones
descargan sus piezas en la línea de su compañía. Cada línea arma el producto que eligió el jugador,
uno a la vez: si están sus piezas, las descuenta y empieza; al terminar sus ticks, lo **vende** y el
precio entra a la caja de **esa** compañía. Un producto de 0 ticks (tornillos al detal) se vende en el
mismo tick. La línea de una compañía en quiebra no trabaja.

**`Ensambladora`** (ejemplo recortado):

```json
{
  "nodo": 12,
  "lineas": [
    { "idCompania": 0, "nombre": "Planta Norte",
      "inventario": { "TORNILLO": 0, "EJE": 2, "CARCASA": 1, "PLACA": 0, "ROTOR": 0 },
      "productoSeleccionado": "VENTILADOR", "enCurso": "VENTILADOR", "ticksRestantes": 2,
      "vendidos": { "TORNILLOS_AL_DETAL": 0, "VENTILADOR": 3, "MOTOR": 0 } },
    "..."
  ]
}
```

| Campo | Estructura | Cómo leerlo |
|---|---|---|
| `lineas` | `ArrayList`, índice = id de la compañía | Una por compañía |
| `inventario`, `vendidos` | `EnumMap` | Piezas recibidas y productos vendidos, en el orden del catálogo |
| `enCurso`, `ticksRestantes` | — | El producto en la estación y lo que le falta; `null` si está libre |

- **Producto:** `400` si no existe, `404` si la compañía no existe, `409` si está en quiebra.

---

## 5. Errores

Todos los errores tienen el mismo cuerpo, con el mensaje en español listo para mostrar:

```json
{ "estado": 409, "mensaje": "No hay acciones para deshacer" }
```

| Código | Cuándo | Ejemplo de mensaje |
|---|---|---|
| `400` | Entrada inválida: pieza o material inexistentes, cantidad no positiva, magnitud, modo o especialidad inexistentes, ventana del historial inválida, JSON mal formado, índice que no es un número | `La cantidad debe ser positiva: 0` |
| `404` | La compañía, la máquina o el sensor no existen | `No existe una compañía con id 99` |
| `409` | La acción no se permite en el estado actual (también si la compañía está en quiebra, o un botón del modo manual en automático o sin nada que hacer), o el nombre o la etiqueta ya existen | `No se puede inyectar un fallo en PRENSA-01: ya tiene un fallo activo` |

En los rechazos `409` de inyectar y deshacer, la bitácora también registra el rechazo.

---

## 6. Ejecutar el backend

```bash
./mvnw spring-boot:run
# o bien
./mvnw package && java -jar target/simulador-planta.jar --planta.semilla=42 --server.port=8080
```

Probar desde la terminal:

```bash
curl -X POST localhost:8080/api/simulacion/paso
curl localhost:8080/api/companias
curl localhost:8080/api/companias/0
curl -X PUT -H 'Content-Type: application/json' -d '{"tipo": "EJE"}' localhost:8080/api/companias/0/pieza
```
