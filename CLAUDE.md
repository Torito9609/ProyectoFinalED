# Simulador de Monitoreo y Mantenimiento de Planta

Proyecto del curso **Estructuras de Datos** — Universidad Nacional de Colombia.
Equipo: **Cristian Robayo** y **Kevin Toro**.

Este documento es la fuente de verdad del diseño. Cualquier cambio de decisión se registra aquí antes de implementarlo.

**Estado:** la Entrega 1 está cerrada (versión Swing, etiqueta de Git `entrega-1`). La Entrega 2 está cerrada e integrada en `main` (la rama `entrega-2` se borró el 16 de noviembre de 2026): el proyecto migró a **Spring Boot** y este repositorio queda como **backend**. El frontend vive en un repositorio aparte. El diseño de la Entrega 2 está en la sección 16 y su plan de commits en la sección 17. **La Entrega 3 (final) está cerrada e integrada en `main`** de los dos repositorios (6 de diciembre de 2026; etiqueta `entrega-3` y la rama `entrega-3` borrada): grafos, con un mapa de la ciudad por donde viajan camiones con Dijkstra, y la cadena material → pieza → producto. Su diseño está en la sección 18 y su plan por hitos en la sección 19. **El avance (qué commit sigue) se lleva en la tabla "Control de etapas" de `docs/BITACORA_DESARROLLO.md`**, y el resumen de cada sesión de trabajo en `docs/sesiones/`.

---

## 1. Contexto y requisitos de la Entrega 1

**Presentación:** jueves 22 de octubre de 2026, en clase.

Requisitos del enunciado:
- Usar **al menos tres** estructuras lineales: arreglos dinámicos, pilas, colas, colas circulares, colas con prioridad. **Este proyecto usa las cinco.**
- Lenguaje: Java. Se permiten las estructuras de la librería estándar y código generado con IA, **declarando el porcentaje generado por IA**.
- Interfaz de usuario muy intuitiva (gráfica, idealmente).
- Repositorio en GitHub con:
  - documentación en línea de código (Javadoc),
  - manual de usuario,
  - documento explicativo del **por qué y cómo** se usó cada estructura,
  - video de máximo 5 minutos.

Lo que evalúa el profesor: **el funcionamiento y la claridad de la explicación**. Cada decisión de este documento debe poder defenderse en voz alta.

El proyecto es incremental: las entregas 2 y 3 añadirán estructuras sobre esta base. Esta entrega se limita a estructuras **lineales**.

### Entrega 2

**Presentación:** fecha por definir.

- Temas vistos en el curso que se pueden usar: árboles (n-arios, de búsqueda, balanceados, B), montículos, conjuntos y árboles de segmentos. Se siguen permitiendo las estructuras de la librería de Java.
- Lo que evalúa el profesor: que **las estructuras de datos queden muy claras**, es decir por qué se eligió cada una, cómo se usa y cómo está implementada. El framework no suma ni resta. Que el proyecto se vea atractivo **sí suma**.
- Decisión del 5 de noviembre de 2026: **migrar a Spring Boot** y separar el frontend en otro repositorio. Así la interfaz puede ser web, más visual e interactiva, y el modelo y las estructuras no cambian. Ver la sección 16 y `docs/BITACORA_DESARROLLO.md`.
- Decisión del 10 de noviembre de 2026: **el modo manual es un juego de gestión.** El jugador decide qué hacer, cuándo y con qué recurso, y paga por ello; la estructura decide qué elemento sale. Se agregan el tipo de fallo, técnicos con especialidad (dos colas), una economía por compañía con quiebra, partidas de 1000 ticks, el desgaste que hace valer el overhaul y niveles de dificultad. Ver la sección 16, "Modo manual: juego de gestión".
- Decisión del 10 de noviembre de 2026 (commit 14c): **la dificultad se pospone.** Una máquina en alarma produce a media capacidad, pero las mediciones mostraron que el overhaul y bajar la carga nunca superan al modo automático: los técnicos están saturados, y fallar menos no acorta la fila. Ver la sección 16, "Valores iniciales", y `docs/BITACORA_DESARROLLO.md`.
- Decisión del 10 de noviembre de 2026 (commit 14d): **2 técnicos de cada especialidad, máquinas que fallan más y mano de obra más barata.** Con un técnico por especialidad, cada cola de técnicos tenía a lo sumo un elemento y el juego era aburrido. Ver la sección 16, "Hallazgo del commit 14d".
- Decisión del 10 de noviembre de 2026: **el árbol n-ario se pospone** (opción A). Con una jerarquía de profundidad fija (organización → compañías → máquinas), una lista de compañías hace lo mismo. A cambio, se pueden **crear compañías y máquinas**, con nombres únicos garantizados por un conjunto (`TreeSet`). El árbol n-ario vuelve como **opción B** para la entrega final, con una jerarquía de niveles variables (sedes y líneas). Ver la sección 16, "Crear compañías y máquinas" y "Opción B".

### Entrega 3 (final)

**Presentación:** fecha por definir.

- Requisito: **incluir grafos** en el proyecto.
- Decisión del 6 de diciembre de 2026: se toma una **versión simplificada** de la propuesta de Cristian. Las fábricas (las compañías de hoy) compran material y fabrican **piezas**, que recorren una secuencia de máquinas. Las piezas terminadas van a una **bodega**, y un **camión** las lleva por un **mapa de la ciudad** (un grafo) hasta una **ensambladora**, que arma **productos** y los vende. El camión elige su ruta con **Dijkstra** y la recalcula en cada intersección, porque los eventos de tráfico cambian el costo de las calles. Ver la sección 18.
- De la propuesta se simplifica la ensambladora (sin máquinas, técnicos ni fallos, al menos por ahora) y se deja **un camión por fábrica**. Decisiones del equipo: la ensambladora tiene **una línea por compañía** (la venta va a la caja de esa compañía); la pieza y la compra de material **siempre las decide el jugador**, y el modo automático solo maneja el mantenimiento; se **quita el botón de cambiar la carga**, porque ahora la fija la pieza.

---

## 2. Qué hace el programa

Simula una planta con **6 máquinas** que reportan lecturas de sensores. El sistema:
1. Genera fallos aleatorios en las máquinas.
2. Detecta anomalías en las lecturas.
3. Las clasifica por prioridad (P1 a P4), con un esquema inspirado en ISA-18.2 (prioridad según severidad y tiempo de respuesta).
4. Genera órdenes de mantenimiento y las asigna a los técnicos disponibles.

**Cada estructura de datos tiene su propio panel en la interfaz, que muestra su comportamiento real** (FIFO, LIFO, prioridad, sobrescritura circular, acceso por índice).

---

## 3. Stack técnico

- **Java 21** (LTS), proyecto **Maven**, IDE **IntelliJ IDEA**.
- **Desde la Entrega 2: Spring Boot**, en la última versión estable de la línea 4.x, que se fija en el `pom.xml`.
  Las únicas dependencias permitidas son el starter **web MVC**, que trae Tomcat y Jackson para JSON, y el starter
  **de pruebas**, que trae JUnit Jupiter y MockMvc. No se agregan bases de datos, seguridad, Lombok ni otros starters.
- Interfaz: un frontend web en un **repositorio aparte**, que consume la API REST de este repositorio.
  La interfaz Swing de la Entrega 1 se retira del código y queda en la etiqueta `entrega-1`.
- Pruebas: JUnit para las estructuras y el modelo; MockMvc para los endpoints.

---

## 4. Arquitectura: MVC con la vista en otro repositorio

Paquete raíz: `edu.unal.planta`

```
edu.unal.planta
├── AplicacionPlanta         → punto de entrada de Spring Boot
├── estructuras/             → estructuras propias, genéricas y sin dependencias del dominio
│                              (ColaCircular; en la Entrega 2, ArbolSegmentos; ArbolNario en la opción B)
├── modelo/                  → dominio y simulación. Java puro: NO importa Spring, javax.swing ni java.awt
│   └── comandos/            → acciones del operador que se pueden deshacer
├── servicio/                → ServicioSimulacion: dueño único del modelo, reloj y acceso serializado
└── api/                     → controladores REST (@RestController) y manejo de errores
    └── dto/                 → records inmutables que viajan como JSON
```

La **vista** es el frontend web, en otro repositorio. Los **controladores** son las clases de `api/`, que reciben
las acciones del usuario y llaman al servicio.

La Entrega 1 tenía `App`, `vista/` (Swing) y `controlador/` (`javax.swing.Timer`). Se conservan en la etiqueta `entrega-1`.

### Reglas de la arquitectura (no se negocian)
1. **El modelo no conoce la vista ni el framework.** `modelo/` y `estructuras/` no importan nada de Spring. Por eso la migración no cambia el modelo y sus pruebas siguen pasando tal cual. `ObservadorPlanta` se conserva en el modelo, aunque la API no lo necesita: consulta el estado cuando se lo piden.
2. **La API solo expone DTOs.** Ningún endpoint devuelve un objeto del modelo. Los DTOs son `record` inmutables que se construyen copiando el estado, igual que en la Entrega 1 la vista recibía copias o vistas no modificables.
3. **Todas las acciones del usuario pasan por un endpoint**, que llama al servicio, y el servicio llama al modelo. Los controladores REST no tienen lógica de simulación.
4. **Un único dueño del modelo y acceso serializado.** Tomcat atiende cada petición en un hilo distinto y el reloj corre en otro, así que **sí hay concurrencia**. `ServicioSimulacion` es el único que guarda el modelo, y todos sus métodos públicos son `synchronized`, incluido el tick: una petición nunca ve un tick a medias, y dos acciones nunca se mezclan. Es la misma garantía que daba el EDT de Swing en la Entrega 1. Los DTOs se construyen **dentro** del método sincronizado, para que la foto sea consistente.
5. **El reloj es un `@Scheduled`** con un intervalo fijo configurado en `application.properties`. En cada disparo llama al tick del servicio solo si la simulación está en ejecución. No se crean hilos a mano.
6. **Aleatoriedad reproducible:** una semilla configurable. Con varias compañías hay una **semilla maestra**, y de ella se derivan las semillas de cada compañía de forma determinista. La misma semilla produce la misma simulación.
7. **El frontend consulta por sondeo** (`GET` periódico del estado). No se usan WebSockets ni SSE en esta entrega.
8. El contrato de la API se documenta en `docs/API.md`, que es lo que lee el repositorio del frontend.

---

## 5. Estructuras de datos (decisión final)

| Estructura | Implementación | Uso en el proyecto | Justificación |
|---|---|---|---|
| Arreglo dinámico | `ArrayList<Maquina>` | Inventario de máquinas | La operación más frecuente es recorrer todas las máquinas en cada tick y acceder por índice: O(1). Agregar al final cuesta O(1) amortizado. Las máquinas no se eliminan del inventario; solo cambian de estado. |
| Cola circular | **`ColaCircular<T>` propia** | Últimas N lecturas de cada máquina | Memoria fija: la lectura nueva sobrescribe la más antigua. Así funcionan los registradores de datos reales. **Java no provee una cola circular que sobrescriba**; por eso es la única estructura propia. |
| Cola FIFO | `ArrayDeque` (declarada como `Queue`) | Eventos por clasificar y técnicos disponibles | Orden de llegada estricto; encolar y desencolar en O(1). Más eficiente que `LinkedList`, que crea un nodo por elemento. |
| Cola con prioridad | **Arreglo de 4 colas** (`ArrayDeque`), índice = prioridad | Órdenes de trabajo P1–P4 | Insertar O(1). Extraer recorre 4 niveles fijos: O(k) con k = 4, constante en la práctica. El orden de llegada dentro de cada prioridad se cumple solo, porque cada nivel es FIFO. |
| Pila | `ArrayDeque` (`push`/`pop`) | Deshacer acciones del operador | La última acción es la primera en revertirse (LIFO); O(1). |

### Alternativas descartadas (para responder preguntas)
- **`PriorityQueue`:** internamente es un heap (aún no visto en el curso) y **no garantiza orden de llegada** entre elementos de igual prioridad.
- **Arreglo ordenado como cola con prioridad:** insertar cuesta O(n) por el desplazamiento de elementos.
- **`Stack`:** clase heredada de `Vector`, sincroniza todos sus métodos (costo innecesario) y permite acceso por índice, lo que rompe el concepto de pila. La documentación de Java recomienda `Deque`.
- **`LinkedList` como cola:** funciona, pero crea un objeto nodo por elemento. `ArrayDeque` es más eficiente.
- **`ArrayBlockingQueue` como cola circular:** internamente es circular, pero está diseñada para concurrencia, no sobrescribe (rechaza cuando está llena) y no expone sus índices.
- **Crecimiento de `ArrayList`:** al llenarse crea un arreglo 1,5 veces más grande y copia los elementos. Por eso agregar al final es O(1) *amortizado* y no O(1) puro.

### Especificación de `ColaCircular<T>` (propia)
- Arreglo interno de **capacidad fija** definida al construirla.
- Mantiene `frente` (índice del elemento más antiguo), `tamaño` y un contador de sobrescrituras. El índice `final` se calcula como `(frente + tamaño) % capacidad`.
- **Encolar:** si hay espacio, escribe en `final`. Si está llena, sobrescribe la posición `frente`, avanza `frente` una posición (módulo capacidad) e incrementa el contador de sobrescrituras. Siempre O(1).
- **Desencolar** y **ver frente:** O(1). Lanzan excepción si está vacía.
- Consultas de solo lectura para la vista: capacidad, tamaño, índice frente, índice final, contenido de la celda i (puede ser vacía), elementos en orden lógico (del más antiguo al más reciente), número de sobrescrituras.
- Pruebas obligatorias: cola vacía, llenado exacto, sobrescritura, varias vueltas completas, desencolar después de dar la vuelta, capacidad 1.

### Especificación de la cola con prioridad (clase `ColaPrioridadOrdenes` en `modelo`)
- Arreglo de 4 `ArrayDeque<OrdenTrabajo>`: índice 0 = P1, … 3 = P4.
- **Insertar(orden):** encola en la cola de su nivel.
- **Extraer():** recorre los niveles desde P1 y saca el frente de la primera cola no vacía. Devuelve vacío si no hay órdenes.
- **Ver siguiente** (sin extraer), tamaño total, tamaño por nivel, contenido de cada nivel en solo lectura (para la vista).
- Pruebas obligatorias: orden por prioridad, FIFO dentro del mismo nivel, una P1 insertada de última sale primero, extraer con la estructura vacía.

---

## 6. Modelo de dominio

| Clase | Responsabilidad | Datos principales |
|---|---|---|
| `Maquina` | Estado y parámetros de una máquina | etiqueta (ej. `PRENSA-01`), tipo, estado, carga % (0–100), ticks desde el último mantenimiento, intervalo preventivo, tasa base de fallo, sensores, `ColaCircular<Lectura>`, anomalía activa (si existe), indicador de alarma activa |
| `Sensor` | Definición de una variable medida | nombre, unidad, valor nominal, ruido, umbral de advertencia, umbral alto, umbral crítico |
| `Lectura` | Medición de todos los sensores en un tick | tick, valor por sensor |
| `Anomalia` | Fallo físico en curso en una máquina | sensor afectado, magnitud (leve/moderada/severa), desplazamiento que aplica a la lectura |
| `EventoFallo` | Detección cruda, **sin prioridad** | máquina, sensor, valor leído, tick |
| `OrdenTrabajo` | Evento ya clasificado | id, máquina, prioridad, descripción, tick de creación, duración estimada |
| `Prioridad` (enum) | P1 CRÍTICA, P2 ALTA, P3 MEDIA, P4 BAJA | nivel (0–3), descripción, acción, color |
| `EstadoMaquina` (enum) | OPERANDO, EN_ALARMA, DETENIDA, EN_MANTENIMIENTO, PARADA_MANUAL | — |
| `Tecnico` | Persona de mantenimiento | nombre, orden actual, ticks restantes |
| `GeneradorFallos` | Decide si aparece una anomalía y su magnitud | usa el `Random` con semilla |
| `Clasificador` | Convierte `EventoFallo` → `OrdenTrabajo` | reglas de umbrales (sección 7) |
| `Planta` | Fachada del modelo: contiene todas las estructuras y ejecuta `tick()` | inventario, colas, pila, bitácora, tick actual, observadores |

**Por qué `EventoFallo` y `OrdenTrabajo` están separados:** así funciona en la industria. El PLC detecta, el SCADA clasifica y el sistema de mantenimiento genera la orden. Esta separación justifica que existan dos colas distintas.

### Máquinas iniciales (valores PROVISIONALES — los define Cristian)

Son **6 máquinas** y no 3. El cambio se decidió el 18 de octubre, tras medir la simulación: una máquina con anomalía activa no desarrolla otra, así que con 3 máquinas y 2 técnicos la cola con prioridad nunca pasaba de **una** orden y los paneles de colas se veían vacíos en toda la demostración. Con 6, la cola llegó a un máximo de 4 órdenes en la medición (no es un tope: una máquina puede tener a la vez una correctiva y un preventivo P4). Ver `docs/BITACORA_DESARROLLO.md`.
Todos los parámetros deben estar en **un solo lugar** (una clase de configuración o fábrica de máquinas) para poder ajustarlos sin tocar la lógica.

| Etiqueta | Tipo | Sensores | Criticidad |
|---|---|---|---|
| `PRENSA-01` | Prensa hidráulica | temperatura aceite (°C), presión (bar), vibración (mm/s) | Alta |
| `TORNO-01` | Torno CNC | temperatura husillo (°C), corriente motor (A), vibración (mm/s) | Media |
| `ROBOT-01` | Brazo robótico de soldadura | temperatura motor (°C), corriente (A), vibración (mm/s) | Media |
| `COMPRES-01` | Compresor de tornillo | temperatura descarga (°C), presión (bar), vibración (mm/s) | Alta |
| `HORNO-01` | Horno de tratamiento térmico | temperatura cámara (°C), temperatura carcasa (°C), consumo de gas (m³/h) | Media |
| `BOMBA-01` | Bomba centrífuga | temperatura rodamiento (°C), presión descarga (bar), vibración (mm/s) | Alta |

Condición para los valores: nominal + ruido debe quedar **claramente por debajo** del umbral de advertencia, para que no haya falsas alarmas sin anomalía.

Otros valores provisionales:
- Capacidad de la cola circular: **12 lecturas** por máquina.
- Técnicos: **2** (bastante menos técnicos que máquinas, para que se formen filas). Desde el commit 14d de la Entrega 2 son **4**: dos por especialidad (sección 16).
- Duración de reparación en ticks: P1 = 10, P2 = 8, P3 = 6, P4 = 4. Junto con las tasas de fallo, son los valores que deciden si la cola con prioridad forma filas visibles.

---

## 7. Simulación

### Orden exacto de un tick (`Planta.tick()`)
1. **Generar fallos.** Cada máquina OPERANDO **sin anomalía activa** desarrolla una con probabilidad
   `p = tasaBase × (carga / 100) × min(2, 1 + ticksDesdeMantenimiento / intervaloPreventivo)`.
   El factor de desgaste está **acotado a 2**: sin ese techo la fórmula se vuelve un lazo de realimentación, porque el preventivo es la prioridad más baja y puede quedar esperando, lo que hace fallar más la máquina y aleja todavía más el preventivo.
   Se elige un sensor al azar, y la magnitud con pesos **80 % leve / 15 % moderada / 5 % severa** (distribución recomendada por ISA-18.2 para tres prioridades).
   **Desde la Entrega 2** la probabilidad tiene dos factores más (historial de fallos y número de overhauls) y la dificultad escala la tasa y los pesos: ver la sección 16, "Desgaste" y "Niveles de dificultad".
2. **Leer sensores.** Cada máquina OPERANDO o EN_ALARMA genera una `Lectura` (nominal + ruido + desplazamiento de la anomalía) y la encola en su `ColaCircular`.
3. **Detectar.** Si la última lectura supera el umbral de advertencia en algún sensor **y la máquina no tiene alarma activa**, se crea un `EventoFallo`, se encola en la **cola de eventos** y la máquina pasa a EN_ALARMA. La regla de una sola alarma por máquina evita la inundación de alarmas.
4. **Clasificar.** Se desencola **un solo** evento por tick (así la cola puede acumularse y verse), se clasifica y se inserta en la **cola con prioridad**. Si es P1, la máquina pasa a DETENIDA de inmediato.
5. **Avanzar trabajos.** A cada técnico ocupado se le resta un tick. Al terminar: la máquina vuelve a OPERANDO, se borran la anomalía y la alarma, y el técnico se **encola al final** de la cola de técnicos.
   Los ticks desde el mantenimiento **solo se reinician si la orden atendida era P4**, es decir un preventivo. Una reparación correctiva arregla el fallo pero no es un servicio completo, así que el reloj del preventivo sigue corriendo. Decisión del 18 de octubre: sin esta distinción, cada reparación aplazaba el preventivo y el carril P4 no llegaba a usarse.
6. **Asignar.** Mientras haya técnicos libres y órdenes pendientes: se extrae la orden más prioritaria, se desencola el primer técnico y la máquina pasa a EN_MANTENIMIENTO.
7. **Preventivo.** Si una máquina supera su intervalo preventivo y no tiene orden P4 pendiente, se genera una orden P4 directamente (no es un fallo, no pasa por la cola de eventos).
8. Incrementar el tick y **notificar a los observadores**.

### Reglas de clasificación
El clasificador **no conoce** los pesos del generador; solo compara el valor leído contra los umbrales del sensor. Por eso funcionaría igual con datos reales.

| Valor leído | Prioridad | Acción |
|---|---|---|
| ≥ umbral crítico | P1 CRÍTICA | Paro inmediato de la máquina |
| ≥ umbral alto y < crítico | P2 ALTA | Atender en el turno |
| ≥ advertencia y < alto | P3 MEDIA | Ir a revisar |
| Intervalo preventivo cumplido | P4 BAJA | Mantenimiento programado |

La magnitud de la anomalía ubica la lectura en la zona correspondiente: leve → entre advertencia y alto, moderada → entre alto y crítico, severa → sobre crítico.

---

## 8. Acciones del operador y la pila de deshacer

Patrón **Comando**: cada acción deshacible guarda lo necesario para revertirse y se apila al ejecutarse.

**Se pueden deshacer:**
- Parar o arrancar manualmente una máquina (OPERANDO ↔ PARADA_MANUAL).
- Cambiar la carga de una máquina. **Se quitó en el commit E3-12 (Entrega 3):** ahora la carga la pone la pieza, y en su lugar se deshace el cambio de pieza seleccionada (sección 18).

**No se pueden deshacer:** clasificar, asignar ni inyectar un fallo. Deshacerlas obligaría a reinsertar por el frente de una cola FIFO o a sacar un elemento que no es el siguiente de la cola con prioridad. Ambas cosas violan el tipo abstracto de datos. **Esta explicación debe aparecer en el documento explicativo.**

**Caso borde:** un comando solo se revierte si el estado actual sigue siendo el que el comando dejó. Si la simulación ya lo cambió (por ejemplo, un P1 detuvo la máquina), se descarta y se registra en la bitácora.

---

## 9. Interfaz

> **Desde la Entrega 2, la interfaz es el frontend web del otro repositorio.** El diagrama de abajo es la
> distribución de la ventana Swing de la Entrega 1 (etiqueta `entrega-1`). Lo que se conserva como requisito para
> el frontend es la lista "Qué muestra cada panel": cada estructura debe seguir viéndose con su comportamiento real.
> Las vistas nuevas de la Entrega 2 están en la sección 16.

```
┌───────────────────────────────────────────────────────────────────────┐
│ [▶ Iniciar/⏸ Pausar] [Paso] [Reiniciar]          Tick: 42  Semilla: 7 │
├───────────────┬──────────────────────────────────────────┬────────────┤
│ INVENTARIO    │ COLA CIRCULAR (máquina seleccionada)      │ PILA       │
│ (ArrayList)   │ celdas con índice, frente/final           │ (deshacer) │
│ celdas por    ├────────────────────┬─────────────────────┤ cima arriba│
│ índice        │ COLA DE EVENTOS    │ COLA DE TÉCNICOS    │            │
├───────────────┤ (FIFO)             │ (FIFO) + en trabajo │ [Deshacer] │
│ DETALLE       ├────────────────────┴─────────────────────┤            │
│ máquina selec.│ COLA CON PRIORIDAD: 4 carriles P1..P4     │            │
│ carga, parar, │                                           │            │
│ inyectar fallo│                                           │            │
├───────────────┴──────────────────────────────────────────┴────────────┤
│ BITÁCORA (texto: qué pasó en cada tick)                                │
└───────────────────────────────────────────────────────────────────────┘
```

Qué muestra cada panel:
- **Inventario (`ArrayList`):** una celda por índice con la etiqueta de la máquina y un color según su estado. Clic para seleccionar.
- **Cola circular:** arreglo fijo de 12 celdas con índices 0–11, punteros `frente` y `final`, el valor del sensor seleccionado coloreado por zona, y el contador de sobrescrituras. Debe verse el `final` dar la vuelta.
- **Cola de eventos:** cajas de izquierda a derecha; "sale" en el frente, "entra" al final.
- **Cola de técnicos:** técnicos libres en fila FIFO, y aparte los técnicos trabajando con su orden y los ticks restantes.
- **Cola con prioridad:** 4 carriles horizontales (P1 rojo, P2 naranja, P3 amarillo, P4 azul), cada uno una fila FIFO. Resaltar el carril del que sale la siguiente orden.
- **Pila:** vertical, con la cima arriba y la descripción de cada acción.
- **Bitácora:** una línea por evento relevante ("Tick 42: PRENSA-01 vibración 9.8 mm/s → P2").
- **Inyectar fallo:** el operador elige sensor y magnitud para la máquina seleccionada. Sirve para forzar casos en la demo.
  **Se rechaza si la máquina ya tiene una anomalía o una alarma activa** (el botón se deshabilita y el modelo registra el rechazo en la bitácora). Una máquina guarda un solo fallo: aceptar otro lo reemplazaría, y una falla severa podía desaparecer detrás de una leve. Decisión del 26 de octubre; soportar varios fallos por máquina queda para otra entrega. Ver `docs/BITACORA_DESARROLLO.md`.

**No dibujar estado interno que `java.util` no expone** (por ejemplo, la capacidad del `ArrayList`). Se muestra el comportamiento del tipo abstracto, no una memoria inventada.

---

## 10. Alcance

**Mínimo obligatorio (Entrega 1):**
- 6 máquinas fijas, 2 técnicos.
- Iniciar, pausar, paso a paso y reiniciar con la misma semilla.
- Los 6 paneles descritos.
- Inyectar fallo, parar o arrancar máquina, cambiar carga, deshacer.
- Bitácora.
- Pruebas JUnit de `ColaCircular` y `ColaPrioridadOrdenes`, y una prueba del `tick()` sin interfaz.

**Solo si sobra tiempo:**
- Agregar máquinas desde la interfaz (deshacible: quitar la última, O(1)).
- Gráfica de las lecturas de la cola circular.
- Control de velocidad de la simulación.

**Fuera de alcance (Entrega 1):** conexión a PLC reales, persistencia en archivos o base de datos, estructuras no lineales.

**Mínimo obligatorio (Entrega 2, backend):**
- Paridad con la Entrega 1 a través de la API REST: control de la simulación, estado de cada estructura y acciones del operador.
- Varias compañías, con totales por compañía.
- Crear compañías y máquinas desde la API, con nombres únicos (conjunto `TreeSet`).
- Ranking de máquinas por puntaje de fallos, por compañía y global, con su recomendación (overhaul o reemplazo).
- Solicitudes de overhaul atendidas por técnicos del fabricante, y reemplazo de máquinas.
- Historial de fallos consultable por ventana de ticks (árbol de segmentos).
- Modo manual como juego de gestión, que se puede activar y desactivar con la simulación en marcha: tipo de fallo, técnicos con especialidad, economía con quiebra, partidas de 1000 ticks, desgaste y niveles de dificultad.
- Historial de fallos y de costos consultable por ventana de ticks.
- Pruebas JUnit de cada estructura nueva y del modelo; pruebas MockMvc de los endpoints.

**Fuera de alcance (Entrega 2):** autenticación de usuarios (el "superusuario" es una vista, no un login), persistencia, WebSockets, despliegue en la nube, **eliminar compañías o máquinas** (ver la sección 16), recursos como aceite y repuestos, y comparar partidas guardadas.

**Mínimo obligatorio (Entrega 3, backend):** el grafo con Dijkstra, el mapa con eventos de tráfico, el catálogo de materiales, piezas y productos, el almacén de materiales con compra, el recorrido de las piezas por las máquinas, la bodega, el camión, la ensambladora simplificada, el impuesto y el costo creciente de las fábricas nuevas, la API de todo lo anterior, y sus pruebas (sección 18).

**Fuera de alcance (Entrega 3, por ahora):** máquinas, técnicos y fallos en la ensambladora, un segundo camión por fábrica, un mostrador con demanda limitada y más de tres materiales. Se pueden retomar si sobra tiempo.

**Opcional para la entrega final:** la opción B (jerarquía con niveles variables en un árbol n-ario), la opción C (recursos con pedidos) y la opción D (guardar partidas y compararlas), en la sección 16.

---

## 11. Plan de trabajo

> Plan de la **Entrega 1**, ya cumplido. El plan de la Entrega 2 son los commits de la sección 17.

| Día | Kevin | Cristian |
|---|---|---|
| Dom 18 | Crear el repo, el proyecto Maven y los paquetes; README y `docs/USO_IA.md` | Definir los valores de máquinas, sensores y umbrales (sección 6) |
| Lun 19 | `ColaCircular`, `ColaPrioridadOrdenes`, sus pruebas y las entidades del modelo | Revisar las reglas de fallo y los tiempos de reparación |
| Mar 20 | `Planta.tick()` completo y probado **sin interfaz** | Paneles de vista: primero cola circular y cola con prioridad |
| Mié 21 | Controlador, integración y documento explicativo | Manual de usuario, guion y grabación del video (≤ 5 min) |
| Jue 22 | Ensayo y presentación | Ensayo y presentación |

**Orden obligatorio:** estructuras → modelo probado → vista → controlador. No empezar la interfaz antes de que el tick funcione en pruebas.

---

## 12. Entregables (lista de verificación)

- [x] Código en GitHub con Javadoc en todas las clases y métodos públicos
- [x] `README.md`: descripción, requisitos, cómo compilar y ejecutar, capturas
- [x] `docs/MANUAL_USUARIO.md`
- [x] `docs/DOCUMENTO_EXPLICATIVO.md`: por qué y cómo se usó cada estructura (secciones 5, 7 y 8)
- [x] `docs/USO_IA.md`: herramientas usadas, en qué partes y el porcentaje estimado
- [ ] Video de máximo 5 minutos (enlace en el README)

**Entrega 2 (este repositorio):**
- [x] Javadoc en todas las clases y métodos públicos nuevos, con la complejidad de cada operación en las estructuras
- [x] `docs/API.md`: el contrato de la API para el frontend
- [x] `docs/DOCUMENTO_EXPLICATIVO.md`: una sección nueva con el por qué y el cómo de cada estructura de la Entrega 2. **Es lo que más evalúa el profesor**
- [x] `README.md`: cómo ejecutar el backend y el enlace al repositorio del frontend
- [x] `docs/USO_IA.md` actualizado
- [x] `docs/MANUAL_USUARIO.md`: reescrito para la versión web (12 de noviembre). Faltan dos capturas que requieren un clic (`panel-maquina.png` y `quiebra.png`), marcadas en el manual con un comentario
- [ ] Video de máximo 5 minutos (enlace en el README)

**Entrega 3 (este repositorio):**
- [x] Javadoc de las clases nuevas, con la complejidad de `Grafo` y de Dijkstra
- [x] `docs/API.md` con los endpoints nuevos y el aviso de que se quitó `PUT .../carga`
- [x] `docs/DOCUMENTO_EXPLICATIVO.md`: una sección de la Entrega 3 (el grafo, Dijkstra con datos que cambian, las rutas como colas y el orden de máquinas que evita el bloqueo mutuo). **Pendiente de revisión del equipo**
- [x] `docs/MANUAL_USUARIO.md`, `README.md` y `docs/USO_IA.md` actualizados
- [ ] Video de máximo 5 minutos (enlace en el README)

---

## 13. Convenciones de código

- Identificadores en español, sin tildes ni ñ (`Maquina`, `ColaCircular`, `tamano`). Comentarios y Javadoc en español, con tildes.
- Javadoc obligatorio en clases y métodos públicos. En las estructuras, indicar la **complejidad** de cada operación.
- Clases pequeñas con una sola responsabilidad.
- El modelo y las estructuras nunca importan `javax.swing`, `java.awt` ni `org.springframework`.
- Rutas de la API en español, sin tildes y en minúscula con guiones (`/api/companias/{id}/clasificar-siguiente`). Los campos JSON van en camelCase y en español.
- Constantes y parámetros de simulación centralizados, sin números sueltos en la lógica.

---

## 14. Registro del uso de IA

El enunciado exige declarar el porcentaje de código generado con IA, así que se registra desde el primer commit:
- Los commits hechos con Claude Code conservan la línea `Co-Authored-By` que agrega la herramienta. Los commits sin esa línea son escritos por el equipo.
- `docs/USO_IA.md` lleva una tabla por archivo o componente: quién lo escribió (IA / equipo / mixto) y qué se revisó o modificó a mano.

---

## 15. Instrucciones para el asistente (Claude Code)

- Trabajar **por etapas, una a la vez**, siguiendo el orden de la sección 11 (Entrega 1), de la sección 17 (Entrega 2) o de la sección 19 (Entrega 3). Al terminar cada etapa: resumir qué se hizo y **esperar confirmación** antes de seguir. Antes de empezar una etapa, contar qué se va a hacer.
- **Commits pequeños y revisables (Entregas 2 y 3):** un commit de la sección 17 o 19 a la vez. Antes de cada commit: ejecutar `./mvnw test`, resumir el diff, pedir permiso y esperar la revisión manual del equipo. No juntar varios commits del plan en uno.
- **Mantenerlo simple.** Las pruebas cubren los casos que exige este documento, no todos los casos imaginables: unas pocas pruebas claras por estructura, sin casos defensivos extra salvo que el equipo los pida. Preferir la solución directa antes que la extensible. Antes de agregar clases, capas, interfaces o métodos que este documento no pida, **proponerlo** en vez de implementarlo. El criterio es que el equipo pueda explicar todo el código en clase.
- **Explicar cada clase que se cree:** su responsabilidad, la estructura que usa y la complejidad de sus operaciones. El equipo debe poder defender cada línea ante el profesor.
- Respetar las decisiones de las secciones 5, 16 y 18. **No usar** `Stack`, `LinkedList` ni `Vector`. `PriorityQueue` se usa **solo** donde lo dicen las secciones 16 (solicitudes de overhaul, con secuencia como desempate) y 18 (Dijkstra); la cola P1–P4 sigue siendo la de la sección 5.
- No agregar dependencias distintas de las de la sección 3 (Spring Boot web MVC y el starter de pruebas).
- El modelo y las estructuras no importan Spring. Si una tarea parece exigirlo, la lógica va en `servicio/` o en `api/`.
- Si una decisión de este documento resulta inviable o contradictoria, **decirlo y proponer el cambio antes de implementarlo**, y actualizar este documento.
- Ejecutar las pruebas antes de declarar terminada una etapa.
- **No hacer `commit` ni `push` sin pedir permiso.**
- Al cerrar cada etapa, actualizar `docs/USO_IA.md` con los archivos generados.

---

## 16. Entrega 2: diseño

### Qué se agrega
Varias **compañías** con la misma lógica que la `Planta` de la Entrega 1, y un **superusuario** que las ve todas e interactúa con cada una. Lo que gana el superusuario:
- un dashboard propio;
- un ranking de máquinas por fallos;
- una recomendación de **overhaul** o **reemplazo** para cada máquina;
- un **modo manual** para operar la simulación a mano.

### Estructuras de la Entrega 2

| Estructura | Implementación | Uso en el proyecto | Justificación |
|---|---|---|---|
| Arreglo dinámico | `ArrayList<Planta>` en `Organizacion` | Compañías; el id de una compañía es su índice | Mismo argumento que el inventario de la Entrega 1: se recorren todas en cada tick y se accede por id en O(1). Las compañías se agregan al final (O(1) amortizado) y no se eliminan. |
| Conjunto (árbol de búsqueda) | `TreeSet<String>` (árbol rojo-negro) | Nombres de compañías (uno en la organización) y etiquetas de máquinas (uno por compañía) | Al crear una compañía o una máquina, el nombre debe ser único. El conjunto responde "¿ya existe?" y agrega en O(log n); con la lista habría que recorrerla toda, O(n). Es el tipo abstracto que corresponde: un conjunto **es** una colección sin repetidos. |
| Árbol de búsqueda balanceado | `TreeSet<Maquina>` (árbol rojo-negro) envuelto en `RankingFallos` | Ranking por puntaje de fallos: uno por compañía y uno global | El orden siempre está listo. Insertar y eliminar cuestan O(log n), y el recorrido en orden da el ranking en O(n). `tailSet`/`headSet` dan la consulta por rango "puntaje ≥ umbral", que son las candidatas a overhaul. La altura queda acotada a 2·log2(n+1) aunque las máquinas lleguen ordenadas. |
| Montículo | `PriorityQueue<SolicitudOverhaul>` (montículo binario) | Solicitudes de overhaul aprobadas, de todas las compañías | Los técnicos del fabricante son pocos y compartidos, así que cuando se acumulan solicitudes debe salir la máquina en peor estado. Insertar y extraer cuestan O(log n). El comparador desempata por **número de secuencia**, y eso garantiza el orden de llegada entre empates, que era la razón para descartarlo en la Entrega 1. |
| Cola FIFO | `ArrayDeque<TecnicoExterno>` | Técnicos del fabricante libres | Mismo patrón que los técnicos internos: al terminar, el técnico se encola al final. |
| Cola FIFO (dos) | `ArrayDeque<Tecnico>`, una por especialidad (`MECANICO`, `ELECTRICO`) | Técnicos internos libres de cada compañía | Reemplaza la cola única de la Entrega 1. La orden pide una especialidad y se desencola el primero de **esa** cola, O(1). El jugador elige la cola, nunca el técnico. |
| Árbol de segmentos | **`ArbolSegmentos` propio** (arreglo de tamaño 2·potencia de 2; cada nodo guarda la suma y el máximo) | Historial por tick de dos series: **puntaje de fallos** y **costo**. Dos instancias de la misma clase por compañía, y dos globales | Responde "total y **pico** de fallos, o de gasto, entre el tick a y el b" en O(log n), con una ventana que elige el usuario. Actualizar una posición cuesta O(log n). El horizonte es la duración de la partida (1000 ticks). |

### Alternativas descartadas (para responder preguntas)
- **Ordenar el inventario cada vez que se pide el ranking:** cuesta O(n log n) por consulta, y el frontend consulta en cada sondeo. El `TreeSet` lo cambia por O(log n) por fallo. El argumento es de **lecturas contra escrituras**: hay muchas más consultas que fallos.
- **AVL propio:** daría lo mismo que `TreeSet`, y como la librería está permitida, el rojo-negro es suficiente.
- **Montículo para el ranking:** da la peor máquina en O(1), pero no da la lista ordenada, y `PriorityQueue` no permite cambiar una clave en su lugar.
- **Sumas prefijas en vez del árbol de segmentos:** los fallos siempre se agregan en el tick actual, nunca en el pasado. Para **sumas** en un rango bastaría un arreglo de sumas prefijas: agregar O(1) y consultar O(1). **El árbol de segmentos se justifica por el máximo en un rango arbitrario**, que las sumas prefijas no pueden responder. Si alguna vez solo se pidieran totales, sobraría.
- **Árbol B:** está pensado para minimizar los accesos a disco con nodos grandes. Aquí todo está en memoria y hay pocas máquinas.
- **Árbol n-ario para la jerarquía actual** (pospuesto el 10 de noviembre): la jerarquía tiene profundidad fija de 2 (organización → compañías → máquinas), y un `ArrayList` de plantas, cada una con su inventario, ya es ese árbol de forma implícita. Crear compañías o máquinas agrega hermanos, no niveles. El árbol n-ario se justifica cuando la profundidad es variable: ver "Opción B".
- **Recorrer la lista para validar nombres únicos:** O(n) en cada creación, contra O(log n) del conjunto.
- **`HashSet` para los nombres:** también sirve (O(1) esperado), pero las tablas hash no están en los temas del curso, y el `TreeSet` da O(log n) garantizado y los nombres en orden alfabético. Con 6 a 20 etiquetas por compañía, la diferencia de rendimiento no se nota: el argumento no es la velocidad. El campo se declara como `Set<String>`, así que si más adelante se ve hashing en el curso, cambiar a `HashSet` es una sola palabra.
- **Una sola cola de técnicos, buscando uno de la especialidad pedida:** habría que recorrerla, O(n), y sacar un elemento que no es el frente, lo que viola el tipo abstracto de datos. Con una cola por especialidad, la búsqueda desaparece: se elige la cola y se desencola su frente.
- **Técnicos del fabricante creados bajo demanda:** si siempre hay un técnico disponible, la cola nunca se forma y el montículo no tiene nada que decidir. Un número fijo de técnicos, compartidos entre compañías, es lo realista.

### Puntaje de fallos y recomendación
- `Prioridad` gana un **peso**: P1 = 3, P2 = 2, P3 = 1 y P4 = 0, porque un preventivo no es un fallo.
- `Maquina` gana dos campos: `puntajeFallos`, ponderado y acumulado desde el último overhaul, y `numeroOverhauls`.
- `Recomendacion` (enum `NINGUNA` / `OVERHAUL` / `REEMPLAZO`) es un **dato derivado**: se calcula, no se guarda.
  - `puntajeFallos ≥ umbralOverhaul` → OVERHAUL.
  - `numeroOverhauls ≥ maximoOverhauls` y además supera el umbral → REEMPLAZO.
- **El puntaje solo cambia en un lugar:** `RankingFallos.sumarFallo(maquina, peso)` hace **eliminar → sumar → insertar**, en el ranking de la compañía y en el global. Si la clave cambiara con la máquina dentro del `TreeSet`, el árbol quedaría desordenado y `remove` dejaría de encontrarla, sin lanzar ningún error. **Esta trampa debe aparecer en el documento explicativo.**
- **El ranking se actualiza cuando hay un evento, no cada cierto tiempo:** en el paso 4 del tick, cuando se clasifica un evento como P1–P3, ya sea en automático o en manual. También se reinserta al terminar un overhaul (el puntaje vuelve a 0), y con un reemplazo la máquina vieja sale y la nueva entra.
- **Ids (decisión del 10 de noviembre).** Cada máquina se identifica con una **clave compuesta** `(idCompania, indice)`, como la clave primaria de una tabla: el id de su compañía (su índice en la organización) y su índice en el inventario. Son los mismos números de la API (`/companias/{id}/maquinas/{indice}`), se fijan en el constructor (`final`) y nunca cambian, porque nada se elimina y un reemplazo ocupa el mismo índice.
- **Un solo comparador para los dos rankings:** puntaje descendente, luego `idCompania` y luego `indice`. Sin el desempate, el `TreeSet` trataría dos máquinas distintas como la misma. La clave usa solo números que nunca cambian, así que **no depende de las etiquetas**: que sean únicas es una regla del negocio, no de la estructura.
- **Una máquina vive en dos árboles** (el de su compañía y el global). El ranking de cada compañía conoce al global, y `agregar`, `quitar` y `sumarFallo` actúan sobre los dos. Cualquier cambio de puntaje (un fallo, el reinicio, el cierre de un overhaul) sigue la regla **se saca antes de cambiar la clave y se vuelve a meter después**.

### Overhaul y reemplazo
1. Al clasificar un evento se actualiza el ranking, y la recomendación aparece en la API. **La recomendación no asigna a nadie.**
2. El superusuario o la compañía **aprueba** el overhaul. **Solo se aprueba si la máquina tiene recomendación OVERHAUL o REEMPLAZO** (decisión del 10 de noviembre, opción a): la recomendación filtra y el jugador decide cuándo y si paga. El modo automático nunca aprueba. La solicitud entra al montículo con el puntaje de ese momento **congelado** como clave. Mientras espera, la máquina sigue operando, y su clave no cambia, por la misma trampa del `TreeSet`. Una máquina con una solicitud pendiente no puede tener otra: se detecta con una marca en la máquina, O(1), y no con `PriorityQueue.contains`, que es O(n).
   - **Cómo se muestra el montículo:** `PriorityQueue` no expone su arreglo interno (el orden de `toArray()` no está garantizado), así que la vista **no dibuja el árbol**. Muestra la **cima** (`peek`, O(1)) y el **orden de salida**, calculado extrayendo de una copia (O(s log s), con s pequeño).
3. En cada tick, mientras haya técnicos del fabricante libres, se **mira la cima** del montículo. Si la máquina está libre, se extrae la solicitud, se le asigna un técnico y la máquina pasa al estado nuevo **`EN_OVERHAUL`**. "Libre" significa sin alarma activa, sin orden correctiva pendiente y fuera de mantenimiento.
   Si la máquina de la cima **no** está libre, la asignación espera a un tick siguiente. No se salta a la segunda solicitud, porque eso violaría el tipo abstracto de datos.
4. Una máquina `EN_OVERHAUL` no lee sensores, no falla y no genera preventivos. Al terminar:
   - el puntaje vuelve a 0 y `numeroOverhauls` sube en 1;
   - se reinician los ticks desde el mantenimiento, porque el overhaul **es** un servicio completo;
   - la máquina se reinserta en los rankings y vuelve a OPERANDO;
   - el técnico vuelve al final de su cola.
5. **Reemplazo:** se aprueba sobre una máquina con recomendación REEMPLAZO que no esté `EN_OVERHAUL`. La máquina nueva usa el mismo tipo y la misma etiqueta, con `numeroOverhauls` y puntaje en 0. Entra en el **mismo índice** del `ArrayList` del inventario (`set`, O(1)), así se respeta la regla de que las máquinas no se eliminan, y se actualizan la jerarquía y los dos rankings. Es inmediato: no usa técnicos.
- **Orden P4 pendiente de una máquina que entra en overhaul (decisión del 10 de noviembre): descarte perezoso.** El overhaul es un servicio completo, así que el preventivo sobra, pero sacarlo del medio de la cola con prioridad viola el tipo abstracto de datos. Se queda en su carril y, cuando llega al frente y sale por `extraer`, se descarta sin asignarse ("OT-12 descartada: PRENSA-01 ya recibió overhaul"). Es la técnica habitual con colas de prioridad (Dijkstra la usa). Igual con el montículo: una solicitud de una compañía en quiebra se extrae y se descarta cuando llega a la cima, para que no bloquee los overhauls de las demás.

### Crear compañías y máquinas (decisión del 10 de noviembre)
- **Crear una compañía:** se da un nombre, que debe ser único en la organización (`TreeSet`, O(log n)). Entra al final del `ArrayList` de compañías y su id es su índice. Su semilla se deriva de la maestra y de su índice, así que la misma secuencia de acciones produce la misma simulación. Arranca con su propio ranking, su propio árbol de segmentos y los técnicos internos de la configuración. Arranca con las 6 máquinas por defecto (decisión del 10 de noviembre), y en el **tick actual de la organización**: todas las plantas tienen siempre el mismo tick. El nombre se compara sin espacios a los lados y sin distinguir mayúsculas, pero se muestra como lo escribió el usuario.
- **Crear una máquina:** se da la compañía, un tipo del catálogo de la sección 6 (los sensores y parámetros salen del tipo) y una etiqueta, que debe ser única **dentro de su compañía** (un `TreeSet` por compañía; entre compañías las etiquetas se pueden repetir, porque la clave de la máquina es su id compuesto). Se agrega al final del inventario (O(1) amortizado), con puntaje 0, y entra en el ranking de su compañía y en el global (O(log n) cada uno).
- **El tipo sale de un catálogo** (enum `TipoMaquina`), y los parámetros de cada tipo están en `ConfiguracionPlanta.crearMaquina`. La etiqueta se guarda sin espacios a los lados y en mayúsculas.
- **Reiniciar conserva lo creado** (decisión del 10 de noviembre): las máquinas y compañías creadas vuelven a su estado inicial como las demás, pero no se eliminan. Con la misma semilla y el mismo inventario, la simulación se repite igual.
- **Crear no se deshace.** Una máquina nueva puede fallar y entrar en las colas en el siguiente tick; deshacerla obligaría a sacarla de estructuras donde no es el siguiente elemento (sección 8).
- **No se eliminan compañías ni máquinas.** `ArrayList.remove` cuesta O(n) y corre los índices, que son los ids de la API. Además, una máquina eliminada podría tener una solicitud en el montículo, y sacarla con `PriorityQueue.remove(objeto)` cuesta O(n) y extrae un elemento que no es la cima, lo que viola el tipo abstracto de datos. Las máquinas se **reemplazan**, no se eliminan.
- Un nombre o etiqueta repetido responde `409`; un tipo inexistente o un nombre vacío, `400`.

### Opción B: jerarquía con árbol n-ario (para la entrega final, si hay tiempo)
El árbol n-ario se justifica cuando **la forma** de la jerarquía cambia, no solo la cantidad de elementos: compañía → sede → línea de producción → máquina, con niveles que el usuario crea y profundidad variable (una sede puede no tener líneas).
- **`ArbolNario<T>` propio**, en `estructuras/`: cada nodo guarda su valor y sus hijos en un `ArrayList`. Java no trae un árbol n-ario genérico; por eso es propio, igual que `ColaCircular`.
- Agregar un hijo (crear una sede, una línea o una máquina): O(1) amortizado. Las máquinas siempre son hojas.
- **Postorden:** los totales de fallos por rama (sede, línea, compañía): cada nodo suma lo de sus hijos. O(n).
- **Preorden:** el tick global y el dibujo del árbol en el frontend. O(n).
- La API que se propuso el 7 de noviembre (con `reducirPostorden`) está en `docs/sesiones/2026-11-07.md` y es el punto de partida.
- Si se retoma, el `ArrayList<Planta>` de la opción A pasa a ser los hijos de la raíz. El diseño detallado se registra aquí antes de implementarlo.
- **La ubicación vive en el árbol, no en la máquina.** `Maquina` guarda a qué compañía *pertenece* (su id, que nunca cambia), nunca *dónde está* (sede o línea). La posición del nodo en el árbol es la ubicación; la ruta para mostrar sale de recorrer el árbol. Si la máquina guardara su sede habría dos fuentes de verdad, y ese campo no podría ser parte de la clave del ranking, porque cambiaría con la máquina dentro del `TreeSet`.

### Orden de un tick de la organización (`Organizacion.tick()`)
1. Recorrer las compañías en el orden del `ArrayList` y ejecutar `Planta.tick()` en cada una (pasos 1–7 de la sección 7; el paso 4 actualiza los rankings).
2. **Avanzar overhauls:** a cada técnico del fabricante ocupado se le resta un tick, y se cierran los que terminan.
3. **Asignar overhauls** con la regla de la cima (solo en modo automático).
4. Registrar en los árboles de segmentos (los de la compañía y los globales) el puntaje de fallos y el costo de este tick. **Los acumuladores del tick se ponen en 0 al registrar, no al empezar el tick** (decisión del 10 de noviembre, commit 18): así el valor de un tick incluye lo que se cobra fuera del paso 7b, como el overhaul que despacha la organización o un reemplazo hecho a mano entre dos ticks. La consulta devuelve un `ResumenHistorial` (total y pico de las dos series).
5. Incrementar el tick de la organización. Si llega a la duración de la partida, la partida termina (ver "Economía y partida").

### Modo manual: juego de gestión (decisión del 10 de noviembre)
No hay motor de juego: es la misma simulación, con **palancas** que tienen efectos que se contraponen y una **medida del resultado** (la partida y su resumen). Eso basta para que haya mejores y peores decisiones.

- **Regla central: el jugador decide _qué_ hacer, _cuándo_ y _con qué recurso_, y paga por ello; la estructura decide _cuál_ elemento sale.** Escoger cualquier orden o cualquier técnico sería sacar un elemento que no es el siguiente de la cola con prioridad o saltarse la FIFO de técnicos, y viola el tipo abstracto de datos (el mismo argumento de la sección 8). Cada botón ejecuta la operación del tipo de dato (`extraer`, `desencolar`).
- Se puede **activar y desactivar con la simulación en marcha** (`AUTOMATICO` ↔ `MANUAL`). El tiempo **sigue corriendo**, con pausa, como en un juego de gestión. Las lecturas, la detección, el avance de los trabajos, los preventivos y la economía son automáticos en los dos modos.
- En modo manual se apagan el **paso 1** (fallos aleatorios: los fallos se inyectan), el **paso 4** (clasificar) y el **paso 6** (asignar), y la asignación de overhauls. Los botones solo funcionan en modo manual (en automático responden `409`). Reiniciar conserva el modo. Cambiar de modo no se deshace con la pila: es un interruptor de la simulación, no una acción sobre una máquina.

| Palanca (botón) | La estructura decide | Lo que gana | Lo que pierde |
|---|---|---|---|
| Clasificar el siguiente evento | La cola FIFO de eventos | — | — |
| Asignar a **mecánico** o a **eléctrico** | La cola con prioridad entrega la orden; la cola de esa especialidad, el técnico | La máquina vuelve a producir | Mano de obra. Con la especialidad equivocada, el trabajo **tarda el doble** |
| No hacer nada (dejar esperando) | — | No paga mano de obra | La máquina parada **no produce** |
| Cambiar la carga (ya existe) | — | Menos carga, menos fallos (la probabilidad es proporcional a la carga) | Produce menos |
| Aprobar overhaul y despachar el camión del fabricante | El montículo de solicitudes | Puntaje a 0: deja de fallar de más (ver "Desgaste") | Costo fijo alto |
| Reemplazar la máquina | El mismo índice del inventario | Máquina nueva, sin desgaste ni overhauls | Costo fijo muy alto |

- **La política del modo automático es ingenua a propósito:** nunca baja la carga, nunca pide overhauls ni reemplazos, y asigna siempre a la especialidad correcta aunque tenga que esperar. Es la referencia: con la misma semilla y la misma dificultad, un buen jugador debe superarla.

### Tipo de fallo y técnicos con especialidad
- Enum **`TipoFallo`**: `MECANICO` y `ELECTRICO`. **Cada sensor declara su tipo de fallo** en el catálogo de `ConfiguracionPlanta`, junto a sus umbrales (lo revisa Cristian). Son eléctricos 5 de los 18: la corriente del torno y del robot, la temperatura del motor del robot (devanado o drive), la temperatura de la cámara del horno (lazo de control) y el consumo de gas (válvula de control). Se pasaron dos sensores más de lo que daba la regla "corriente y consumo → eléctrico" para que el eléctrico reciba cerca del 28 % de los fallos y no el 17 %: si casi nunca tuviera trabajo, la decisión de especialidad no aparecería. Una anomalía en un sensor es un fallo de ese tipo; `Anomalia` no lo guarda porque ya guarda el sensor, y el tipo se copia a `EventoFallo` y `OrdenTrabajo`. El preventivo P4 es mecánico. El mismo enum es la especialidad del técnico.
- **El clasificador no cambia:** la prioridad sigue dependiendo solo del valor contra los umbrales. El tipo de fallo decide **quién** repara, no **qué tan urgente** es. Como el tipo sale del sensor y no del azar, el generador no cambia y la simulación sigue siendo reproducible.
- `Tecnico` gana su **especialidad**. Cada compañía tiene una cola FIFO de técnicos libres por especialidad (ver la tabla de estructuras); al terminar un trabajo, el técnico vuelve al final de la cola de **su** especialidad.
- **Asignación automática:** se mira la orden más prioritaria (`verSiguiente`). Si hay un técnico libre de su especialidad, se extrae la orden y se desencola el técnico. Si no, **espera**, aunque haya técnicos libres de la otra especialidad: no se salta a la orden siguiente, igual que la regla de la cima del overhaul.
- **Asignación manual:** el jugador elige la cola. Si el técnico no es de la especialidad del fallo, la reparación tarda **el doble**.

### Desgaste: por qué vale la pena el overhaul
Sin estas dos reglas el overhaul y el reemplazo solo costarían dinero y nunca convendrían. Las dos van en la probabilidad de fallo del paso 1 y están acotadas, como el factor de desgaste del preventivo:
- **Historial de fallos:** se multiplica por `min(2, 1 + puntajeFallos / umbralOverhaul)`. En el umbral, la máquina falla el doble. El overhaul deja el puntaje en 0 y quita ese castigo.
- **Cada overhaul rinde menos:** la tasa base sube un 25 % por cada overhaul recibido. Después de varios, la máquina falla aunque esté recién reparada, y conviene **reemplazarla**.
Así la recomendación OVERHAUL / REEMPLAZO del ranking deja de ser solo informativa.

### Economía y partida
- **Caja por compañía**, que arranca con un **presupuesto inicial**. El dashboard muestra las cajas de todas.
- **Ingresos:** cada máquina que produce (OPERANDO o EN_ALARMA) suma en cada tick un ingreso proporcional a su carga. **En alarma produce a media capacidad** (commit 14c): trabaja con el fallo en curso.
- **Costos:** mano de obra por cada tick de trabajo de un técnico, el overhaul (fijo, al despachar el camión) y el reemplazo (fijo). La máquina detenida no tiene un costo aparte: el castigo es que no produce.
- La economía se calcula en un paso nuevo del tick de la planta, después de los preventivos (**paso 7b, contabilizar**), en los dos modos. La lleva la clase **`Contabilidad`**, una por planta: caja, ingresos, costos, costo del tick y disponibilidad, todo en O(1).
- **Quiebra:** si la caja de una compañía baja de 0, la compañía queda **en quiebra**: sigue el reloj (todas las plantas tienen siempre el mismo tick), pero no opera ni acepta acciones. Las demás siguen.
- **Partida:** dura **1000 ticks**. Al llegar, la simulación se pausa y se muestra el **resumen**: caja final, número de fallos, costo total, producción y disponibilidad (porcentaje del tiempo que las máquinas produjeron). Reiniciar empieza otra partida y devuelve las cajas al presupuesto inicial.
- La comparación entre partidas (por ejemplo, jugador contra automático con la misma semilla) se hace por ahora a mano. Guardarlas es la opción D.

### Niveles de dificultad
- `FACIL`, `NORMAL` y `DIFICIL`: un conjunto de multiplicadores en la configuración, de la **partida** y para toda la organización. Se elige **al reiniciar**; no cambia a mitad de partida porque arruinaría la comparación.
- Escala la tasa de fallo, los pesos de la magnitud (más severos al subir), el presupuesto inicial y el ingreso por producción. La misma semilla, la misma dificultad y las mismas acciones dan el mismo resultado.
- El modo automático corre con la misma dificultad. La idea es que en fácil el automático termine con ganancias y en difícil quiebre, y que solo un jugador que maneje la carga y los overhauls sobreviva. **Si al calibrar no se nota la diferencia, la dificultad (commit 14c) se pospone sin afectar lo demás.** Se pospuso el 10 de noviembre: ver "Hallazgo del commit 14c" en los valores iniciales.

### Opción C: recursos con pedidos (para la entrega final, si hay tiempo)
Aceite, repuestos y otros insumos con stock por compañía. Algunas reparaciones los consumen; sin stock, la orden espera. Los pedidos tienen tiempos de entrega distintos según la urgencia y el precio, y llegan en un **montículo ordenado por tick de llegada**. Se diseña aquí antes de implementarlo.

### Opción D: guardar y comparar partidas (para la entrega final, si hay tiempo)
Guardar el resumen de cada partida (semilla, dificultad, modo e indicadores) para compararlas, por ejemplo con SQLite. **Contradice hoy las secciones 3 y 10** (sin bases de datos ni persistencia): si se retoma, primero se cambian esas secciones con el equipo.

### Valores iniciales (PROVISIONALES — los define Cristian)
- **3 compañías** ("Planta Norte", "Planta Centro", "Planta Sur"), cada una con las 6 máquinas de la sección 6 y 4 técnicos internos. La semilla de la compañía `i` es `maestra × 1000 + i`.
- **2 técnicos del fabricante**, compartidos. El overhaul dura **30 ticks**.
- `umbralOverhaul` = **30** puntos y `maximoOverhauls` = **1** (commit 16; antes 12 y 3). Con 12 todas las máquinas lo cruzaban en una partida; con 3 overhauls la recomendación de reemplazo nunca aparecía en 1000 ticks. Costo del overhaul: **120.000**; del reemplazo: **300.000** (commit 17). Horizonte del historial: la duración de la partida, 1000 ticks (antes 2000).
- Técnicos internos por compañía: **2 mecánicos y 2 eléctricos** (commit 14d; antes 1 y 1). Penalidad por especialidad equivocada: **× 2** la duración.
- Desgaste: factor de historial acotado a **2**; **+25 %** de tasa base por cada overhaul.
- Partida: **1000 ticks**. Economía (commit 14b, en `ConfiguracionPlanta`, dinero en enteros): presupuesto inicial **300.000**, ingreso por tick a carga 100 **1.000**, mano de obra por tick de trabajo **1.500** (**1.000** desde el commit 14d). Medición con 3 semillas, antes del desgaste: cada compañía en automático termina con unos 1,8 millones de caja (3,4 de ingresos y 1,9 de costos), unos 185 fallos y 79 % de disponibilidad. El costo del overhaul y del reemplazo se fijan en los commits 16 y 17.
- **Hallazgo del commit 16:** con el desgaste, la partida automática apenas cambia (caja final de 1,6 a 1,9 millones, unos 200 fallos por compañía). Dos causas: una máquina en alarma sigue produciendo al 100 %, y los técnicos están saturados (hacia el tick 700 casi todas las máquinas esperan en alarma, y una máquina con alarma no desarrolla otro fallo). El juego queda fácil y el overhaul no se recupera con claridad. Propuesta para el 14c: **una máquina en alarma produce a media capacidad**, y ajustar los valores midiendo partidas.
- **Hallazgo del commit 14c (decisión del 10 de noviembre):** se implementó la media capacidad en alarma (`PRODUCCION_EN_ALARMA` = 50 %): la caja automática baja de 1,75 a 0,85 millones, sin quiebras (5 semillas × 3 compañías). La dificultad **sí** se puede calibrar (con tasa × 1,5, pesos 65/25/10 e ingreso × 0,75, quiebran 13 de 15), pero un jugador que aprueba overhauls o baja la carga **nunca supera al automático**: con 2 técnicos las máquinas pasan el 40 % del tiempo esperando en alarma, así que fallar menos no acorta la fila (ni con el overhaul a 40.000). Con 3 técnicos la espera baja al 9 %, pero la mano de obra lleva a la quiebra. **La dificultad se pospone**; para retomarla, primero hay que quitar la saturación (más técnicos y mano de obra más barata) y medir hasta que las palancas paguen.
- **Hallazgo del commit 14d (decisión del 10 de noviembre):** con 1 técnico por especialidad, cada cola FIFO de técnicos libres tenía a lo sumo un elemento (no se veía el orden de llegada) y el juego era aburrido. Se pasó a **2 mecánicos y 2 eléctricos**, la **tasa base de cada máquina × 1,5** y la **mano de obra a 1.000** por tick (con 1.500 quebraban 8 a 15 de 15 compañías). Medición (5 semillas × 3 compañías): el tiempo en alarma baja del 40 % al **15 %**, hay unos 346 fallos por compañía (antes 198), 2,1 órdenes en promedio en la cola con prioridad y 1,6 técnicos esperando en las bancas; el automático termina con unos **215 mil** de caja, sin quiebras. **Bajar la carga al 70 % ya le gana al automático** (268 mil). **El overhaul sigue sin pagar**: ni a 30.000 ni sin la regla de +25 % de tasa por overhaul supera al automático (los fallos solo bajan un 10 %); se deja documentado y rediseñar el desgaste queda pendiente.
- Dificultad (pospuesta en el commit 14c): en `NORMAL`, los valores de arriba; en `FACIL` y `DIFICIL`, multiplicadores de la tasa de fallo (por ejemplo × 0,7 y × 1,5), pesos de la magnitud (por ejemplo 65/25/10 en difícil), presupuesto e ingresos.
- Todos estos valores van en `ConfiguracionPlanta` (o en una `ConfiguracionOrganizacion` si crece demasiado; se propone antes de crearla).

### Superficie de la API (borrador; el contrato final está en `docs/API.md`)
- **Simulación:** `GET /api/simulacion` (con el tick de la partida y si terminó); `POST /api/simulacion/iniciar | pausar | paso | reiniciar` (reiniciar recibe la dificultad); `PUT /api/simulacion/modo`; `GET /api/partida/resumen`.
- **Organización:** `GET /api/companias` (lista con totales por compañía); `GET /api/companias/{id}`, con el estado completo de una planta: inventario, cola circular, eventos, técnicos, cola con prioridad, pila y bitácora. El tipo de cada máquina viaja como código del catálogo (`tipo`, el que se usa para crear máquinas y elegir su modelo 3D) y como texto (`tipoDescripcion`). Hecho en el commit 19.
- **Creación:** `POST /api/companias` (nombre) y `POST /api/companias/{id}/maquinas` (tipo y etiqueta).
- **Operador (por compañía):** inyectar un fallo, parar o arrancar, cambiar la carga, deshacer, clasificar el siguiente evento y asignar la siguiente orden **a una especialidad** (`MECANICO` o `ELECTRICO`). El estado de la compañía trae su caja y si está en quiebra; cada orden trae su `tipoFallo` y cada técnico su especialidad.
- **Superusuario:** `GET /api/ranking` (global o por compañía); `POST /api/overhauls` (aprobar), `GET /api/overhauls` (montículo y técnicos del fabricante), `POST /api/overhauls/asignar-siguiente`; `POST .../reemplazo`; `GET /api/historial?desde=&hasta=&compania=` (total y pico de fallos y de costo).
- **Errores:** `400` si la entrada es inválida, `404` si la compañía o la máquina no existe, y `409` si la acción no se permite en el estado actual (por ejemplo, inyectar un fallo en una máquina con alarma). El cuerpo lleva el mensaje en español.

### Vistas que el frontend debe ofrecer (requisito para el otro repositorio)
- **Vista de compañía:** los paneles de la sección 9 para una compañía.
- **Vista de superusuario (dashboard):**
  - las compañías con sus totales, y formularios para crear compañías y máquinas;
  - el ranking global con sus recomendaciones;
  - el montículo de solicitudes y los técnicos del fabricante;
  - una gráfica del historial con una ventana [a, b] seleccionable, que muestre el total y el pico;
  - el interruptor de modo, la dificultad al reiniciar y el resumen al terminar la partida.
- **En la vista de compañía, para el juego:** la caja, el tipo de fallo de cada orden (para saber a qué especialidad mandarla), los botones de asignar por especialidad y el aviso de quiebra.
- Como en la Entrega 1, cada estructura se dibuja con su comportamiento real, sin inventar estado interno que la librería no expone.
- **Estilo (decisión del 10 de noviembre):** la vista pesa mucho en la nota, así que el frontend es un **juego con cámara fija** (un diorama isométrico low-poly, con toda la planta a la vista), hecho con React + Vite + TypeScript + React Three Fiber, en el repositorio `ProyectoFinalED-frontend`. **Cada estructura es un objeto del mundo que se comporta como su tipo abstracto**: la cola circular es un tablero en anillo junto a cada máquina, la cola de eventos una banda transportadora, la cola P1–P4 un tablero de 4 carriles, la cola de técnicos una banca donde hacen fila y caminan a la máquina, y la pila un montón de carpetas. Un HUD encima muestra las cifras exactas (índices, `frente` y `final`, ticks restantes) y los controles. Se descartó Unity porque su parte visual se arma en el editor, que Claude Code no puede operar.

---

## 17. Entrega 2: plan de commits

Todo se trabajó en la rama `entrega-2`, ya integrada en `main` y borrada. Cada commit es pequeño, deja las pruebas en verde y se revisa a mano antes del siguiente (sección 15). Cada uno actualiza `docs/USO_IA.md` con sus archivos.

**Por qué la migración va primero:** así el repositorio del frontend puede empezar contra una API real con paridad de la Entrega 1, mientras aquí se construyen las estructuras nuevas. El modelo de la Entrega 1 ya está probado, así que no se rompe el orden "modelo probado → vista". La única consecuencia es el commit 19, que mueve las rutas de `/api/planta` a `/api/companias/{id}`, y se anuncia en `docs/API.md`.

**Antes del commit 2:** crear la etiqueta `entrega-1` sobre `main`, con el permiso del equipo para crearla y publicarla.

### Etapa A — Decisión
1. `docs: registrar la migración a Spring Boot y el diseño de la Entrega 2`: este documento, la bitácora y `USO_IA.md`.

### Etapa B — Migración a Spring Boot (paridad con la Entrega 1, el modelo no cambia)
2. `build: convertir el proyecto a Spring Boot`: padre de Spring Boot, los dos starters, `spring-boot-maven-plugin`, `AplicacionPlanta` y una prueba de que el contexto carga.
3. `refactor: retirar la interfaz Swing`: se eliminan `App`, `vista/`, `controlador/`, `PanelesVistaTest` y `ControladorPlantaTest`. Las pruebas del modelo siguen pasando sin cambios.
4. `feat: servicio de simulación`: `ServicioSimulacion` con sus métodos `synchronized`, el `@Scheduled`, iniciar, pausar, paso y reiniciar, y el intervalo en `application.properties`. Pruebas sin HTTP.
5. `feat: DTOs del estado de la planta`: `record`s para la máquina, la lectura, la cola circular (con frente, final, celdas y sobrescrituras), los eventos, los técnicos, los cuatro carriles, la pila y la bitácora. Prueba de que son copias.
6. `feat: endpoints de control y consulta`: `GET /api/planta`, `GET /api/simulacion` y `POST` para iniciar, pausar, paso y reiniciar. Pruebas MockMvc.
7. `feat: endpoints de acciones del operador`: inyectar un fallo, parar o arrancar, cambiar la carga y deshacer, más el manejador de errores 400/404/409. Pruebas MockMvc.
8. `feat: CORS para el frontend local y contrato de la API`: configuración de CORS para `localhost`, `docs/API.md` y el README con cómo ejecutar el backend.

**Numeración:** el 10 de noviembre se pospuso el árbol n-ario y se agregó crear compañías y máquinas. Para no romper las referencias de la bitácora, los números no se corren: el 9 queda pospuesto y los commits nuevos llevan letra (13a, 13b, 19a).

**Orden de ejecución (decisión del 10 de noviembre):** los números identifican cada commit, pero no fijan el orden. Después del 13b se hace una **pausa de QA con el frontend** (el repositorio hermano `ProyectoFinalED-frontend`, que arranca contra la API de la Entrega 1), y luego se adelantan los commits de API que no dependen del resto del modelo: **19 → 19a → 21**, para que el frontend pueda correr en automático varias compañías, crear compañías y máquinas y ver el ranking. Después siguen **14 → 14a → 14b → 15 → 16 → 17 → 18 → 20 → 22 → 23 → 14c** y la etapa F. La dificultad (14c) va al final (decisión del 10 de noviembre, después del 18): se calibra mejor jugando, con toda la API del juego disponible en el frontend. Por eso la dificultad al reiniciar sale del commit 20 y entra con el 14c.

### Etapa C — Estructuras nuevas (`estructuras/`, genéricas y sin dominio)
9. ~~`feat: árbol n-ario genérico`~~ **Pospuesto** a la opción B (etapa G).
10. `feat: árbol de segmentos de suma y máximo`: actualizar una posición y consultar un rango. Pruebas: el rango completo, un rango de un elemento, un máximo a mitad del rango y una actualización.

### Etapa D — Modelo de la Entrega 2 (sin HTTP, todo probado)
11. `feat: peso de fallo, puntaje y recomendación`: `Prioridad.peso`, los campos nuevos de `Maquina`, `Recomendacion` y los umbrales. Pruebas de la recomendación.
12. `feat: ranking de fallos por compañía`: `RankingFallos`, conectado al paso 4. Prueba: tras N ticks, el recorrido del ranking coincide con ordenar el inventario.
13. `feat: organización con varias compañías`: `Organizacion` con el `ArrayList<Planta>`, las semillas derivadas, el tick que recorre las compañías en orden y el ranking global. Prueba: misma semilla, mismo resultado.
13a. `feat: crear máquinas con etiqueta única`: el `TreeSet` de etiquetas de cada compañía, la creación desde un tipo del catálogo y la entrada en los dos rankings. Pruebas: la máquina queda al final del inventario y en los rankings, y una etiqueta repetida se rechaza.
13b. `feat: crear compañías con nombre único`: el `TreeSet` de nombres, la semilla derivada del índice y el ranking y el historial propios. Pruebas: el nombre repetido se rechaza, y la misma secuencia de creaciones da la misma simulación.
14. `feat: modo manual`: `ModoSimulacion`, el modo en `Planta` y `Organizacion` (una compañía creada después lo hereda), `clasificarSiguiente` y `asignarSiguiente` (comparten `asignarUna` con el paso 6). Pruebas: en manual no pasa nada solo; el ciclo inyectar → clasificar → asignar; los botones se rechazan en automático; el modo llega a todas las compañías; reiniciar lo conserva.
14a. `feat: tipo de fallo y técnicos con especialidad`: `TipoFallo` en los sensores y en `Anomalia`, `EventoFallo` y `OrdenTrabajo`; `Tecnico` con especialidad; una cola FIFO por especialidad; la asignación automática que espera a la especialidad; la manual con penalidad × 2. Pruebas: cada fallo pide la especialidad de su sensor, la orden espera a su especialidad y la penalidad duplica la duración.
14b. `feat: economía y partida`: caja por compañía, ingresos, mano de obra, quiebra, partida de 1000 ticks y su resumen. Pruebas: una máquina detenida no produce, la mano de obra se cobra, la quiebra congela la compañía y la partida termina en el tick 1000.
14d. `feat: dos técnicos por especialidad y más fallos`: la recalibración del juego (sección 16, "Hallazgo del commit 14d"). Se hizo después del 25, antes del commit F7 del frontend.
14c. `feat: una máquina en alarma produce a media capacidad`: la parte de la calibración que sí se hizo. **Los niveles de dificultad se pospusieron** (decisión del 10 de noviembre, sección 16): los multiplicadores y la elección al reiniciar quedan para cuando las palancas del jugador paguen.
15. `feat: solicitudes de overhaul y técnicos del fabricante`: `SolicitudOverhaul`, `TecnicoExterno`, aprobar (con rechazo de duplicadas), el montículo con secuencia y la cola FIFO. Pruebas: el mayor puntaje sale primero y los empates salen por orden de llegada.
16. `feat: ejecutar overhauls en el tick`: `EN_OVERHAUL`, la regla de la cima, el cierre del overhaul, su costo, y las **dos reglas de desgaste** (historial de fallos y +25 % por overhaul). **Se propone primero la regla pendiente sobre la P4.** Pruebas: no consume técnicos internos, vuelve con puntaje 0 y reinsertada, y el desgaste sube la probabilidad de fallo.
17. `feat: reemplazo de máquina`: `set` en el inventario, la jerarquía, los dos rankings y su costo. Prueba.
18. `feat: historial con árbol de segmentos`: dos series (puntaje de fallos y costo), por compañía y globales, alimentadas en el tick. Prueba de suma y pico en una ventana.

### Etapa E — API de la Entrega 2
19. `refactor: el servicio usa la organización y rutas por compañía`: `/api/companias` y `/api/companias/{id}/...`, con `docs/API.md` actualizado.
19a. `feat: endpoints para crear compañías y máquinas`: `POST /api/companias` y `POST /api/companias/{id}/maquinas`, con 400 y 409. Pruebas MockMvc.
20. `feat: endpoints del modo manual y la partida`: el modo, clasificar, asignar por especialidad, la caja y la quiebra en los DTOs y el resumen de la partida. La dificultad al reiniciar pasa al 14c.
21. `feat: endpoints del ranking y las recomendaciones`.
22. `feat: endpoints de overhaul y reemplazo`.
23. `feat: endpoint del historial por ventana de ticks`: total y pico de las dos series.

### Etapa F — Documentación
24. `docs: documento explicativo de la Entrega 2`: el por qué y el cómo de cada estructura de la sección 16, con sus complejidades, la trampa de la clave que cambia y la justificación del árbol de segmentos frente a las sumas prefijas.
25. `docs: README, USO_IA y cierre de la bitácora de la Entrega 2`.

### Etapa G — Opción B, para la entrega final (opcional)
Solo si hay tiempo y el equipo lo aprueba. El diseño detallado se registra en la sección 16 antes de empezar.
- G1. `feat: árbol n-ario genérico`: la API propuesta el 7 de noviembre. Pruebas: un árbol de un solo nodo, preorden, postorden, totales por rama y eliminación.
- G2. `feat: jerarquía con sedes y líneas`: la organización guarda las compañías en el árbol; el tick en preorden y los totales por rama en postorden.
- G3. `feat: endpoints de la jerarquía`: crear sedes y líneas, y el árbol con los totales por rama.

---

## 18. Entrega 3: diseño (decisión del 6 de diciembre de 2026)

Es la versión simplificada de la propuesta de Cristian. En el código, la "fábrica" sigue siendo la clase `Planta` y la "compañía" de la API: no se renombra nada.

### La cadena completa
```
comprar material → almacén ─┐
pieza seleccionada ─────────┴→ la pieza recorre sus máquinas → bodega (cola, tope 60)
  → camión (Dijkstra por el mapa) → ensambladora, línea de la compañía → producto → venta → caja
```

### Estructuras de la Entrega 3

| Estructura | Implementación | Uso en el proyecto | Justificación |
|---|---|---|---|
| Grafo ponderado no dirigido | **`Grafo` propio**, con lista de adyacencia: `ArrayList<ArrayList<Arista>>` | Mapa de la ciudad: las intersecciones son nodos y las calles, aristas | Java no trae grafos; por eso es propio, igual que `ColaCircular`. La cuadrícula es **dispersa** (cada nodo tiene a lo sumo 4 vecinos, E ≈ 2V): con la lista, recorrer los vecinos de un nodo cuesta O(grado) y la memoria es O(V + E). El peso se guarda **por calle** (un arreglo dinámico indexado por el id de la calle, porque al construir el grafo no se sabe cuántas calles tendrá), no por arista, así que cambiarlo cuesta O(1) y lo ven los dos sentidos. |
| Montículo | `PriorityQueue` dentro de **Dijkstra** (`Grafo.caminoMasCorto`) | Ruta más barata del camión | O((V + E) log V). Usa **descarte perezoso**: un nodo puede entrar varias veces con distancias distintas; al salir, si ya estaba cerrado, se ignora. Es la misma técnica que la P4 que se descarta en la sección 16. Los empates se rompen por id de nodo, para que la ruta sea reproducible. |
| Cola FIFO | `ArrayDeque<Etapa>` en cada `PiezaEnProceso` | Etapas que le faltan a la pieza | La pieza visita sus máquinas en orden y nunca vuelve atrás: es una cola. Pasar a la siguiente etapa es `poll()`, O(1). Con un `ArrayList` y `remove(0)` costaría O(n), porque corre los elementos. |
| Cola FIFO con tope | `ArrayDeque<TipoPieza>` en `Planta` | Bodega de piezas terminadas (tope 60) | El camión se lleva **las primeras** n piezas: orden de llegada. Encolar y desencolar en O(1); el tope lo controla la planta. |
| Arreglo indexado por enum | `EnumMap<Material, Integer>` y `EnumMap<TipoPieza, Integer>` | Almacén de materiales, recetas e inventario de la ensambladora | Por dentro es un arreglo indexado por el ordinal del enum: consultar y actualizar en O(1). Es el mismo argumento que el arreglo de 4 colas de la cola P1–P4. |
| Arreglo dinámico | `ArrayList<PiezaEnProceso>` en `Planta`; `ArrayList<LineaEnsamble>` en `Ensambladora` | Piezas dentro de la fábrica; una línea por compañía | Las piezas en proceso son a lo sumo una por máquina (p ≤ n), así que recorrerlas y quitar la que termina cuesta O(n) con n pequeño. La línea de cada compañía está en el **índice igual a su id**, como las compañías en `Organizacion`: O(1). |

### Alternativas descartadas (para responder preguntas)
- **Matriz de adyacencia:** con 25 nodos ocuparía 625 celdas para 40 calles, y ver los vecinos de un nodo costaría O(V) en vez de O(4). Conviene en grafos densos, y una ciudad no lo es.
- **BFS:** encuentra el camino con menos calles, no el más barato. Solo sirve si todas las calles pesan lo mismo, y los eventos rompen eso.
- **Floyd-Warshall:** calcula todos los pares en O(V³). Como los pesos cambian con cada evento, habría que repetirlo entero; a un camión solo le importa **un** origen.
- **Calcular la ruta una sola vez al salir:** sería correcto con pesos fijos. **Recalcular en cada intersección es lo que justifica Dijkstra aquí**: un evento puede volver cara la ruta que se eligió. Solo se recalcula al llegar a un nodo, no en cada tick, porque dentro de una calle el camión no puede cambiar de camino.
- **A\*:** con la distancia Manhattan como heurística exploraría menos nodos, pero no está en los temas del curso, y con 25 nodos no se nota.
- **`HashMap` para el almacén:** funciona, pero `EnumMap` es un arreglo, no necesita hashing y recorre en el orden del enum.

### Mapa de la ciudad
- Cuadrícula de **5 × 5 intersecciones** (25 nodos y 40 calles), no dirigida. El nodo de la fila f y la columna c es `f × 5 + c`.
- **La ensambladora** está en el nodo central (12). **Las fábricas** ocupan los 16 nodos del borde, en un orden fijo (primero las esquinas): la compañía `i` recibe la posición `i`. Por eso hay **como máximo 16 compañías**; crear la 17 responde `409`.
- **Costo de una calle:** 2 ticks sin evento.
- **Eventos de tráfico:** en cada tick, con probabilidad **60 %**, aparece un evento en una calle al azar que no tenga uno. Suma un costo k ∈ [1, 10] durante d ∈ [1, 10] ticks: la calle cuesta 2 + k. Al vencer vuelve a 2. En promedio hay unas 3 calles con evento a la vez (0,6 × 5,5). La lista de eventos activos es un `ArrayList` que se recorre en cada tick: O(e).
- El mapa usa su propio `Random`, con semilla derivada de la maestra (`maestra × 1000 − 1`): la misma semilla produce los mismos eventos.

### Camión (uno por fábrica)
- Estados: `EN_FABRICA`, `DE_IDA` y `DE_REGRESO`. Capacidad: **10 piezas**.
- **Umbral de envío** (0 a 10, por defecto 5; lo cambia el jugador): si el camión está en la fábrica y la bodega tiene al menos el umbral, carga las **primeras** `umbral` piezas (`poll` repetido) y sale. Con umbral 0 no sale nunca.
- **Moverse, en cada tick:**
  - en una calle: resta un tick; al llegar a 0, queda en el nodo del otro extremo;
  - en un nodo: si es el destino, actúa. Si no, corre Dijkstra desde ese nodo, toma el primer paso de la ruta y entra en esa calle con el costo **que tiene en ese momento**. Un evento que aparece después no afecta a un camión que ya está en la calle.
- **Al llegar a la ensambladora** descarga en la línea de su compañía en el mismo tick y emprende el regreso, otra vez con Dijkstra. Al llegar a la fábrica queda `EN_FABRICA`.
- El camión de una compañía en quiebra no se mueve. Viajar no cuesta dinero (por ahora): el castigo de una mala ruta es que las piezas tardan más en venderse.
- **Dónde vive (commit E3-8):** el camión es de la compañía, así que lo guarda la `Planta` y su estado viaja en el DTO de la compañía. Lo **mueve la `Organizacion`**, que es la dueña del mapa. Para entrar a la primera calle del camino, el grafo da `calleEntre(a, b)`, O(grado). Hasta el E3-9, las piezas entregadas solo se anotan en la bitácora. El umbral es un ajuste, no una acción: no se deshace, y al reiniciar vuelve a 5.

### Materiales y almacén
- Enum **`Material`**: `METAL`, `POLIMERO`, `ELECTRONICO`.
- Cada fábrica tiene un almacén (`EnumMap`) con **tope de 50** por material y arranca con **20** de cada uno.
- **Comprar** (material y cantidad) cobra precio × cantidad de la caja. Responde `400` si la cantidad no es positiva, y `409` si se pasa del tope, si no alcanza la caja o si la compañía está en quiebra. La compra no se deshace: es plata que ya salió.

### Piezas: el recorrido por las máquinas
- Catálogo en el enum **`TipoPieza`**: materiales que gasta y **ruta**, una lista de `Etapa(tipoMaquina, carga, ticks)`.
- **Pieza seleccionada** por fábrica: un `TipoPieza` o **ninguna**. Con ninguna no entran piezas nuevas, pero las que ya están adentro terminan. Cambiar la selección **se puede deshacer** (comando `CambiarPiezaSeleccionada`, que reemplaza a `CambiarCargaMaquina` en la pila), con el mismo caso borde de la sección 8. Es el primer comando que no actúa sobre una máquina: su `maquina()` devuelve `null`.
- `Maquina` gana la marca **`ocupada`**. Una máquina está **disponible** si está OPERANDO y no está ocupada. Las etapas piden un **tipo** de máquina, no una máquina: se toma la primera disponible de ese tipo en el orden del inventario, O(n).
- **La carga la pone la pieza:** al entrar a una etapa, la máquina toma la carga de esa etapa, y al liberarse vuelve a **0**. Una máquina sin pieza tiene carga 0 y, con la fórmula de la sección 7, **no falla**. El preventivo sigue contando por calendario (no cambia).
- **Paso 5b del tick de la planta (producir)**, después de avanzar los trabajos y antes de los preventivos. Va en los dos modos:
  1. **Avanzar:** cada pieza resta un tick si su máquina está OPERANDO. Si la máquina está EN_ALARMA, avanza **solo en los ticks pares** (media capacidad, como el commit 14c). En cualquier otro estado (detenida, en mantenimiento, parada manual) espera.
  2. **Pasar:** las piezas que terminaron su etapa, en orden de entrada. Si a la pieza no le quedan etapas, va a la bodega y libera la máquina. **Si la bodega está llena, la pieza se pierde** y se registra en la bitácora: para eso existe "ninguna". Si le quedan etapas, busca una máquina disponible del tipo siguiente. Si la encuentra, libera la actual, ocupa la nueva y hace `poll` de la etapa. Si no, **espera ocupando la actual**.
  3. **Lanzar:** si hay pieza seleccionada, materiales suficientes y una máquina disponible del tipo de la primera etapa, descuenta los materiales y la pieza entra. Entra **a lo sumo una pieza por tick**.
- **Cómo se evita el bloqueo mutuo:** una pieza en la máquina A que espera una máquina B, mientras otra pieza en B espera a A, se quedarían así para siempre. La regla: **toda ruta visita los tipos de máquina en el orden del enum `TipoMaquina`** (PRENSA, TORNO, ROBOT, COMPRESOR, HORNO, BOMBA), sin repetir tipo. Así, en el grafo de espera ("la pieza en A espera a B"), las flechas siempre van hacia un tipo mayor, el grafo no tiene ciclos y nunca hay bloqueo, aunque se cambie de pieza con piezas adentro. Una prueba revisa que el catálogo cumple la regla. **Este argumento va en el documento explicativo**: es otro uso de grafos.
- **Una máquina con pieza** no está libre para el overhaul (se suma a la definición de "libre" de la sección 16), y no se puede reemplazar: responde `409`. Una pieza en una máquina que falla espera hasta que la reparen.
- **Ingresos:** se quita el ingreso por producir de cada máquina (sección 16, "Economía"). Ahora la plata entra solo al **vender productos**. La disponibilidad cuenta como "produjo" a una máquina con pieza que avanzó en el tick.
- **Presupuesto inicial: 500.000** (calibrado en el E3-15; en el E3-7 había subido de 300.000 a 1.000.000). Sin ingreso por tick, el capital inicial tiene que alcanzar hasta las primeras ventas.

### Ensambladora (simplificada)
- Una sola, en el nodo central, con una **`LineaEnsamble` por compañía** (índice = id de la compañía). Cada línea tiene:
  - el inventario de piezas recibidas (`EnumMap`, sin tope);
  - el **producto seleccionado** (`TipoProducto` o ninguno), que elige el jugador;
  - una sola estación: un producto en curso y sus ticks restantes.
- **En cada tick**, por línea: si la estación está libre, hay producto seleccionado y están las piezas, las descuenta y empieza. Al terminar, el producto se **vende de inmediato** y su precio entra a la caja de la compañía (el mostrador se simplifica: no hay límite de demanda). Un producto con 0 ticks se vende en el mismo tick: así funciona la venta directa de una pieza.
- La línea lleva la cuenta de lo vendido por producto, para la vista. No tiene máquinas, técnicos ni fallos (fuera de alcance, sección 10).
- **Commit E3-9:** las líneas van en un `ArrayList` con índice = id de la compañía (O(1)), como las compañías. Cambiar el producto **no se deshace**: la pila de deshacer es de la fábrica. La línea de una compañía en quiebra no trabaja. En un tick se pueden vender a lo sumo dos productos: el que termina y uno de 0 ticks que empieza.

### Impuesto y costo de las fábricas nuevas
- **Impuesto:** cada 30 ticks, cada fábrica que no esté en quiebra paga **1.000 por máquina** de su inventario (E3-15; antes 2.000). Se cobra en el paso 7b (contabilizar) cuando `(tick + 1) % 30 == 0`.
- **Costo de una fábrica nueva:** 50.000 la primera que se crea, y se **duplica** con cada una (100.000, 200.000, …). Como la organización no tiene caja, la fábrica nueva arranca con **presupuesto inicial − costo**, y al reiniciar vuelve a ese valor. Si el costo alcanza al presupuesto, crearla responde `409`. Con el presupuesto de 500.000 (E3-15) se pueden crear 4 fábricas más, así que el límite de 16 del mapa no se alcanza con estos valores. El costo de la próxima viaja en `GET /api/simulacion` (`costoNuevaFabrica` y `puedeCrearFabrica`).

### Catálogo (calibrado en el commit E3-15)

| Material | Precio por unidad |
|---|---|
| Metal | 1.000 |
| Polímero | 800 |
| Electrónico | 3.000 |

| Pieza | Materiales | Ruta: máquina (carga, ticks) |
|---|---|---|
| Tornillo | 1 metal | PRENSA (10 %, 2) |
| Eje | 2 metal | TORNO (60 %, 4) → HORNO (40 %, 3) |
| Carcasa | 2 polímero | COMPRESOR (50 %, 3) → HORNO (40 %, 3) |
| Placa | 1 electrónico + 1 polímero | ROBOT (70 %, 4) |
| Rotor | 2 metal + 1 electrónico | PRENSA (80 %, 3) → TORNO (70 %, 4) → BOMBA (50 %, 3) |

| Producto | Piezas | Ticks | Precio | Costo de material |
|---|---|---|---|---|
| Tornillos al detal | 1 tornillo | 0 | 2.500 | 1.000 |
| Ventilador | carcasa + eje + placa | 3 | 30.000 | 7.400 |
| Motor | rotor + eje + carcasa + placa | 5 | 60.000 | 12.400 |

El margen sube con la complejidad (× 2,5, × 4 y × 4,8): conviene fabricar lo difícil, pero exige cambiar de pieza a tiempo y llenar la bodega con la mezcla correcta. Los precios de materiales y los tiempos de las etapas no cambiaron en la calibración.

### Calibración (commit E3-15, 6 de diciembre)
Se hizo con `herramientas/Calibracion.java`, que juega partidas completas con estrategias fijas (5 semillas × 3 compañías × 1000 ticks, mantenimiento en automático). Las estrategias fabrican siempre la pieza de su receta de la que menos tienen y reponen el material cuando baja de 10.

**Con los valores provisionales, ninguna estrategia ganaba plata** (todas terminaban bajo el millón inicial). El impuesto se llevaba unos 396 mil por partida, y la mano de obra de las reparaciones crece con la carga de las piezas difíciles (unos 174 fallos por compañía con motores). Cambios: impuesto 2.000 → **1.000**; precios 2.000 / 20.000 / 40.000 → **2.500 / 30.000 / 60.000**; presupuesto 1.000.000 → **500.000**, para que haya tensión.

| Estrategia (caja final promedio) | Umbral del camión 10 | Umbral 5 | Umbral 3 |
|---|---|---|---|
| Nada | 6 mil | 6 mil | 6 mil |
| Tornillos al detal | 0,50 M (empata) | 0,17 M | quiebran 11/15 |
| Ventiladores | 1,11 M | 1,06 M | quiebran 9/15 |
| Motores | 1,45 M | 1,49 M | 0,65 M |

Lo que muestra: no hacer nada deja la caja casi en 0; lo complejo paga más; y **el umbral del camión es una decisión que importa**: con un umbral bajo el camión viaja casi vacío (un viaje ida y vuelta tarda unos 18 ticks) y la venta se frena. El overhaul sigue sin medirse en esta calibración (queda como en el 14d).

### Orden del tick de la organización (reemplaza al de la sección 16)
1. El tick de cada planta (pasos 1–7b, con el 5b nuevo).
2. y 3. Overhauls, igual que antes.
4. **Mapa:** vencen los eventos que terminan y se intenta crear uno nuevo.
5. **Camiones**, en el orden de las compañías: salir, moverse, descargar.
6. **Ensambladora:** cada línea empieza, avanza o vende.
7. Historial (antes paso 4) e incrementar el tick.

### Cambios en la API (borrador; el contrato final va en `docs/API.md`)
- **Se quita** `PUT /api/companias/{id}/maquinas/{indice}/carga`. **Cambio incompatible** para el frontend.
- `GET /api/catalogo`: materiales con su precio, piezas con su receta y su ruta, productos con sus piezas y su precio.
- `PUT /api/companias/{id}/pieza` (`{"tipo": "EJE"}` o `null`); `POST /api/companias/{id}/materiales` (`{"material", "cantidad"}`); `PUT /api/companias/{id}/camion/umbral`.
- El estado de la compañía gana el almacén, la pieza seleccionada, las piezas en proceso (con la etapa y los ticks restantes), la bodega, el camión y si cada máquina está ocupada.
- `GET /api/mapa`: el lado de la cuadrícula (los nodos se deducen de él), calles con su costo y su evento, la posición de las fábricas y la ensambladora, y cada camión con su nodo, su calle, los ticks restantes y la ruta que calculó.
- `GET /api/ensambladora` y `PUT /api/companias/{id}/ensamble/producto`.
- `GET /api/simulacion` trae el costo de la próxima fábrica; la `caja` de la compañía creada ya viene descontada.

### Vistas que el frontend debe agregar (requisito para el otro repositorio)
- **Pestaña de mapa:** la ciudad en 3D con calles en cuadrícula, las fábricas, la ensambladora, las calles con evento resaltadas con su costo y los camiones moviéndose, con la ruta calculada dibujada.
- **En la fábrica:** el selector de pieza arriba a la izquierda (lista desplazable con receta y ruta, más "ninguna"), los almacenes de material (clic: existencias, tope, precio, compra y piezas que lo usan), la bodega como un cuadro junto a la fábrica (contenido, tope, umbral) y el camión estacionado.
- **Ensambladora:** su propia ventana con la línea de cada compañía, el selector de producto y lo vendido.

---

## 19. Entrega 3: plan de commits, por hitos

Se trabajó en la rama **`entrega-3`** (ya integrada en `main` y borrada; la entrega queda en la etiqueta `entrega-3`). Mismas reglas que la sección 17: un commit a la vez, pruebas en verde y revisión manual antes del siguiente. Los números llevan el prefijo **E3-** para no confundirlos con los de la Entrega 2.

**Hitos (decisión del 6 de diciembre):** los commits se agrupan en hitos **verticales**. Cada hito deja un pedazo de la cadena funcionando de punta a punta (modelo probado, su endpoint y algo que el frontend puede mostrar), en vez de hacer todo el modelo y después toda la API. **Al cerrar cada hito:** pruebas en verde, resumen y pausa para revisión (y QA con el frontend si el equipo quiere). Los números identifican cada commit; el orden de ejecución es el de los hitos.

| Hito | Qué se ve al terminar | Commits |
|---|---|---|
| **0. Diseño** | — | E3-1 |
| **1. La ciudad** | El mapa en el frontend, con calles que se encarecen y vuelven a 2 | E3-2, E3-3, E3-11 |
| **2. Material y piezas** | Elegir pieza, comprar material y ver las piezas pasar por las máquinas hasta la bodega | E3-4, E3-5, E3-6, E3-7, E3-12 |
| **3. El camión** | Camiones que salen cargados, esquivan eventos y vuelven | E3-8, E3-13 |
| **4. Ensambladora y venta** | La cadena completa: vuelven los ingresos y el juego es jugable otra vez | E3-9, E3-14 |
| **5. Reglas y calibración** | Partidas medidas, con impuesto y fábricas que cuestan | E3-10, E3-15 |
| **6. Documentación** | Los entregables | E3-16, E3-17 |

**El hito 2 es el más grande y el que rompe cosas:** quita el ingreso por carga y el botón de la carga, y adapta las pruebas del tick. Entre los hitos 2 y 4 el juego no tiene ingresos; por eso se trabaja en la rama.

### Hito 0 — Diseño
- E3-1. `docs: diseño de la Entrega 3 y su división en hitos`: las secciones 18 y 19, la bitácora y `USO_IA.md`.

### Hito 1 — La ciudad
- E3-2. `feat: grafo ponderado con Dijkstra` (en `estructuras/`): `Grafo` (lista de adyacencia, peso por calle) y `caminoMasCorto`. Pruebas: un camino en un grafo pequeño, el empate se resuelve igual siempre, subir el peso de una calle cambia la ruta, origen igual a destino, y destino inalcanzable.
- E3-3. `feat: mapa de la ciudad con eventos de tráfico`: `Mapa` y `EventoVial`, la cuadrícula y las posiciones, conectado al tick de la organización. Pruebas: 25 nodos y 40 calles, un evento sube el costo y al vencer vuelve a 2, y la misma semilla da los mismos eventos.
- E3-11. `feat: endpoint del mapa`: `GET /api/mapa` con nodos, calles, eventos, fábricas y ensambladora (los camiones llegan en el E3-13). Prueba MockMvc.

### Hito 2 — Material y piezas
- E3-4. `feat: catálogo de materiales, piezas y productos`: `Material`, `Etapa`, `TipoPieza` y `TipoProducto`. Prueba: toda ruta respeta el orden de `TipoMaquina` (la regla contra el bloqueo mutuo).
- E3-5. `feat: almacén de materiales y compra`: prueba de la compra, el tope y la caja insuficiente.
- E3-6. `feat: pieza seleccionada que se puede deshacer`: `CambiarPiezaSeleccionada`. Como actúa sobre la fábrica y no sobre una máquina, su `maquina()` devuelve `null`, y `deshacer` solo revisa el reemplazo cuando hay máquina. Prueba de deshacer. (`CambiarCargaMaquina` se quita en el E3-12, junto con el endpoint que lo usa.)
- E3-7. `feat: las piezas recorren las máquinas`: `PiezaEnProceso`, el paso 5b, la marca `ocupada`, la carga de la etapa, la bodega y el fin del ingreso por carga. **Aquí se adaptan las pruebas del tick que contaban con máquinas cargadas desde el inicio.** Pruebas: una pieza hace su ruta completa y llega a la bodega, espera si la siguiente máquina está ocupada, una máquina sin pieza no falla, y la bodega llena pierde la pieza.
- E3-12. `feat: endpoints del catálogo, la pieza y los materiales`: `GET /api/catalogo`, `PUT .../pieza`, `POST .../materiales`, el estado de la compañía con almacén, piezas en proceso y bodega; **se quitan `PUT .../carga` y el comando `CambiarCargaMaquina`**, con sus pruebas. Pruebas MockMvc.

### Hito 3 — El camión
- E3-8. `feat: camión que viaja con Dijkstra`: pruebas: sale al llegar al umbral con las primeras piezas, recalcula solo al llegar a un nodo, esquiva una calle con evento, y descarga y regresa.
- E3-13. `feat: endpoints del camión`: `PUT .../camion/umbral` y los camiones (nodo, calle, ticks restantes y ruta) en `GET /api/mapa`. Pruebas MockMvc.

### Hito 4 — Ensambladora y venta
- E3-9. `feat: ensambladora con una línea por compañía`: pruebas: arma el producto si están las piezas, la venta entra a la caja de su compañía, y el producto de 0 ticks se vende en el mismo tick.
- E3-14. `feat: endpoints de la ensambladora`: `GET /api/ensambladora` y `PUT .../ensamble/producto`. Pruebas MockMvc.

### Hito 5 — Reglas y calibración
- E3-10. `feat: impuesto y costo creciente de las fábricas nuevas`: pruebas del cobro cada 30 ticks y del costo que se duplica hasta el `409`; el costo de la próxima fábrica en `GET /api/simulacion`.
- E3-15. `feat: calibrar precios y tiempos midiendo partidas`: la hizo Kevin con `herramientas/Calibracion.java` (ver "Calibración" en la sección 18).

### Hito 6 — Documentación
- E3-16. `docs: documento explicativo de la Entrega 3`.
- E3-17. `docs: API, manual, README, USO_IA y cierre de la bitácora de la Entrega 3`.

El frontend (`ProyectoFinalED-frontend`) puede empezar la pestaña del mapa al cerrar el hito 1.
