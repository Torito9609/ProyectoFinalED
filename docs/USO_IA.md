# Declaración del uso de inteligencia artificial

El enunciado del proyecto permite usar código generado con IA siempre que se declare el porcentaje
correspondiente. Este documento lleva ese registro desde el primer commit y se actualiza al cerrar
cada etapa de trabajo.

**Equipo:** Cristian Robayo y Kevin Toro.

---

## 1. Herramientas utilizadas

| Herramienta | Modelo | Para qué se usó |
|---|---|---|
| Claude Code (CLI) | Claude Opus 5 (Entrega 1) y Claude Opus 5.5 (Entrega 2) | Generación de código Java, pruebas JUnit, Javadoc y documentación del repositorio, siempre a partir del diseño definido por el equipo en `CLAUDE.md` |

No se usaron generadores de código adicionales ni plantillas de terceros, más allá del esqueleto
inicial de proyecto Maven que crea IntelliJ IDEA (que fue reemplazado por completo).

## 2. Cómo se trabajó

El diseño del sistema —arquitectura, elección de estructuras de datos, reglas de la simulación y
alcance de la entrega— lo definió el equipo y está escrito en `CLAUDE.md`, que funciona como fuente
de verdad. La IA se usó para **implementar ese diseño**, no para decidirlo: cada clase se genera
contra una especificación previamente acordada y el equipo la revisa antes de darla por terminada.

Trazabilidad en el historial de Git: los commits producidos con asistencia de IA conservan la línea
`Co-Authored-By` que agrega la herramienta. Los commits sin esa línea fueron escritos directamente
por el equipo.

## 3. Registro por archivo

Convención de la columna **Autoría**:

- **Equipo** — escrito a mano por Cristian o Kevin.
- **IA** — generado por la herramienta y revisado por el equipo.
- **Mixto** — generado por la herramienta y modificado de forma sustancial a mano.

### Etapa 0 — Esqueleto del proyecto

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `CLAUDE.md` | Equipo | Documento de diseño, escrito íntegramente por el equipo |
| `pom.xml` | IA | Versiones de Java, JUnit y plugins verificadas contra el documento de diseño |
| `.gitignore` | Mixto | Base generada por IntelliJ, ajustada a mano |
| `mvnw`, `mvnw.cmd`, `.mvn/wrapper/` | Herramienta | Generados por `maven-wrapper-plugin`, no escritos a mano |
| `src/main/java/edu/unal/planta/App.java` | IA | Punto de entrada provisional |
| `package-info.java` (5 paquetes) | IA | Contenido derivado de las secciones 4 y 5 de `CLAUDE.md` |
| `README.md` | IA | Redactado a partir del documento de diseño |
| `docs/BITACORA_DESARROLLO.md` | IA | Entrada de la etapa 0, redactada sobre el trabajo realmente ejecutado |
| `docs/MANUAL_USUARIO.md` | IA | Solo el índice; el contenido lo escribe el equipo |
| `docs/DOCUMENTO_EXPLICATIVO.md` | IA | Solo el índice; el contenido lo escribe el equipo |
| `docs/USO_IA.md` | IA | Este documento |

### Etapa 1 — Estructuras de datos

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `estructuras/ColaCircular.java` | IA | Implementada contra la especificación de la sección 5 de `CLAUDE.md`; el equipo verificó la aritmética de índices y la complejidad declarada en cada método |
| `modelo/Prioridad.java` | IA | Niveles, acciones y colores tomados de la sección 7 |
| `modelo/OrdenTrabajo.java` | IA | Campos tomados de la sección 6 |
| `modelo/ColaPrioridadOrdenes.java` | IA | Implementada contra la especificación de la sección 5 |
| `test/.../ColaCircularTest.java` | IA | Cubre los seis casos borde exigidos por el documento de diseño |
| `test/.../ColaPrioridadOrdenesTest.java` | IA | Cubre los cuatro casos exigidos por el documento de diseño |
| `docs/BITACORA_DESARROLLO.md` | IA | Entrada de la etapa 1 |

### Etapa 2 — Entidades del modelo

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/EstadoMaquina.java`, `modelo/Magnitud.java` | IA | Estados y magnitudes tomados de las secciones 6 y 7 |
| `modelo/Sensor.java`, `modelo/Lectura.java`, `modelo/Anomalia.java`, `modelo/EventoFallo.java` | IA | Campos tomados de la sección 6 |
| `modelo/Maquina.java`, `modelo/Tecnico.java` | IA | Revisadas por el equipo |
| `estructuras/ColaCircularSoloLectura.java` | Mixto | **Interfaz pedida por Kevin** para que la vista no pueda modificar la cola; implementada por IA |
| `modelo/ConfiguracionPlanta.java` | Mixto | Estructura generada por IA; **los valores de máquinas, sensores y umbrales los define Cristian** |
| `test/.../ConfiguracionPlantaTest.java` | IA | Tres pruebas de las condiciones de la sección 6 |

### Etapa 3 — Simulación

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/ObservadorPlanta.java` | IA | Patrón Observador, exigido por la sección 4 |
| `modelo/ColaPrioridadSoloLectura.java` | Mixto | **Interfaz pedida por Kevin**, igual que la de la cola circular |
| `modelo/GeneradorFallos.java` | IA | Pesos y fórmula tomados de la sección 7 |
| `modelo/Clasificador.java` | IA | Reglas de umbrales tomadas de la sección 7 |
| `modelo/comandos/*.java` | IA | Patrón Comando, según la sección 8 |
| `modelo/Planta.java` | IA | Los ocho pasos del tick, en el orden de la sección 7 |
| `test/.../PlantaTest.java` | IA | Seis pruebas de la simulación completa |

### Ajuste del inventario a 6 máquinas

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/ConfiguracionPlanta.java` | Mixto | **Decisión de Kevin**; las tres máquinas nuevas y sus sensores los redactó la IA y los valores quedan sujetos a revisión de Cristian |
| `CLAUDE.md` (secciones 2, 6 y 10) | Mixto | Actualizado para reflejar la decisión del equipo |
| `test/.../ConfiguracionPlantaTest.java` | IA | Prueba de que cada magnitud cae en su zona de umbrales |

### Calibración de la simulación

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Planta.java` (paso 5) | Mixto | **Decisión de Kevin** (opción 2); implementada por IA |
| `modelo/Maquina.java` (techo de desgaste) | IA | Hallazgo de la medición; revisado por el equipo |
| `modelo/ConfiguracionPlanta.java` (duraciones) | IA | Calibrado midiendo tres variantes; las tasas de fallo siguen siendo de Cristian |
| `CLAUDE.md` (sección 7, pasos 1 y 5) | Mixto | Actualizado para reflejar las decisiones |

### Etapa 4 — Paneles de la vista

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `vista/Colores.java`, `vista/SeleccionVista.java` | IA | Paleta y estado de selección |
| `vista/PanelEstructura.java` | IA | Clase base con método plantilla |
| `vista/Panel*.java` (7 paneles) | IA | Diseño acordado con Kevin antes de implementar; revisados sobre renders PNG |
| `vista/VentanaPrincipal.java` | IA | Distribución de la sección 9 del documento de diseño |
| `test/.../PanelesVistaTest.java` | IA | Una prueba: que ningún panel falle al dibujarse |
| `docs/img/ventana.png` | — | Captura generada del programa |

### Etapa 5 — Controlador e integración

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `controlador/ControladorPlanta.java` | IA | Reloj y acciones del operador, según la sección 8 |
| `vista/AccionesOperador.java` | IA | Frontera entre vista y controlador |
| `vista/PanelControlesMaquina.java` | IA | Controles de la sección 9 |
| `vista/VentanaPrincipal.java`, `vista/PanelInventario.java`, `vista/PanelPila.java` | IA | Interacción agregada sobre los paneles de la etapa 4 |
| `App.java` | IA | Armado final del patrón MVC |
| `test/.../ControladorPlantaTest.java` | IA | Cuatro pruebas de las acciones del operador |

### Manual de usuario

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `docs/MANUAL_USUARIO.md` | IA | Redactado sobre el índice acordado por el equipo; nombres de botones, colores y mensajes tomados del código de la vista y del modelo. Pendiente de revisión del equipo |
| `docs/img/manual/*.png` (15 capturas) | — | Generadas dibujando la ventana real del programa con la semilla 7; el programa que las genera no forma parte del repositorio |

### Documento explicativo

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `docs/DOCUMENTO_EXPLICATIVO.md` | IA | Redactado sobre el índice acordado y las decisiones de las secciones 5, 7 y 8 de `CLAUDE.md` y de `BITACORA_DESARROLLO.md`; fragmentos de código copiados del código real. Pendiente de revisión del equipo |

### Bloqueo de la inyección sobre un fallo activo (26 de octubre)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Planta.java` (`inyectarFallo`) | Mixto | **Decisión de Kevin**, tras reproducir con IA los casos en que un fallo reemplazaba a otro; implementada por IA |
| `vista/PanelControlesMaquina.java` (botón Inyectar) | Mixto | **Decisión de Kevin** de restringirlo también desde la interfaz; implementada por IA |
| `test/.../PlantaTest.java` | IA | Dos pruebas: una severa no se pierde detrás de una leve, y una máquina con alarma no acepta otro fallo |

### Entrega 2 — Commit 1: decisión y diseño (5 de noviembre)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `CLAUDE.md` (secciones 1, 3, 4, 9–13, 15, 16 y 17) | Mixto | **Decisiones del equipo:** migrar a Spring Boot, frontend aparte, árboles, overhaul con técnicos fijos del fabricante, fallo ponderado y modo manual. La IA propuso las estructuras y las alternativas descartadas, que el equipo aprobó, y redactó el texto |
| `docs/BITACORA_DESARROLLO.md` | IA | Entrada de la etapa A, desviaciones y control de etapas |

### Entrega 2 — Commit 2: proyecto Spring Boot

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `pom.xml` | IA | Padre de Spring Boot 4.1.2 (última estable, verificada en Maven Central), los dos starters permitidos por la sección 3 y el plugin de empaquetado |
| `AplicacionPlanta.java` | IA | Punto de entrada de Spring |
| `test/.../AplicacionPlantaTest.java` | IA | Prueba de humo: el contexto carga |

### Entrega 2 — Commit 3: retirar la interfaz Swing

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `App.java`, `vista/`, `controlador/`, `PanelesVistaTest`, `ControladorPlantaTest` | — | Eliminados; se conservan en la etiqueta `entrega-1` |
| `package-info.java` (raíz) | IA | Describe los paquetes `estructuras`, `modelo`, `servicio` y `api` |
| Javadoc de `ObservadorPlanta`, `EstadoMaquina`, `Prioridad`, `Planta`, `modelo/package-info` y `ColaCircular` | IA | Solo texto: ya no hablan de Swing ni del hilo de eventos. La lógica no cambia |
| `pom.xml` | IA | Se quita la `mainClass` explícita: queda un solo `main` |
| `README.md` | IA | Árbol de paquetes y nota que remite a la etiqueta `entrega-1` |

### Entrega 2 — Commit 4: servicio de simulación

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `servicio/ServicioSimulacion.java` | IA | Dueño único de la `Planta`; métodos `synchronized`, reloj con `@Scheduled` |
| `servicio/package-info.java` | IA | Documentación del paquete |
| `src/main/resources/application.properties` | IA | Semilla e intervalo del reloj |
| `AplicacionPlanta.java` | IA | Se agrega `@EnableScheduling` |
| `ConfiguracionPlanta.java` | IA | Se quita `MILIS_POR_TICK`: el intervalo pasa a `application.properties` |
| `test/.../ServicioSimulacionTest.java` | IA | 5 pruebas sin HTTP; el reloj se dispara a mano |

### Entrega 2 — Commit 5: DTOs del estado de la planta

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `api/dto/` (10 `record`s y `package-info`) | IA | Copias inmutables del modelo: máquina, sensor, lectura, cola circular (orden físico, `null` en celdas vacías), eventos, órdenes, técnicos, carriles, cola con prioridad y estado completo |
| `servicio/ServicioSimulacion.java` | IA | Se agrega `estadoPlanta()`, `synchronized`, que arma la foto dentro del candado |
| `test/.../EstadoPlantaDtoTest.java` | IA | 4 pruebas: es una copia, listas no modificables, cola circular fiel y cuatro carriles |
| `test/.../ServicioSimulacionTest.java` | IA | Una prueba más: la foto refleja tick, semilla y ejecución |

### Entrega 2 — Commit 6: endpoints de control y consulta

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `api/ControladorSimulacion.java` | IA | `GET /api/planta`, `GET /api/simulacion` y `POST` iniciar, pausar, paso y reiniciar; sin lógica |
| `api/package-info.java` | IA | Documentación del paquete |
| `api/dto/EstadoSimulacionDto.java` | IA | Tick, semilla y ejecución |
| `servicio/ServicioSimulacion.java` | IA | Las acciones de control devuelven su `EstadoSimulacionDto`, armado dentro del mismo método `synchronized`; nuevo `estadoSimulacion()` |
| `test/.../ControladorSimulacionTest.java` | IA | 5 pruebas MockMvc con el servicio real |

### Entrega 2 — Commit 7: endpoints de acciones del operador

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `api/ControladorOperador.java` | IA | Inyectar fallo, parar o arrancar, cambiar carga y deshacer; sin lógica |
| `api/ManejadorErrores.java` | IA | `@RestControllerAdvice`: 400, 404 y 409 con `ErrorDto` |
| `api/dto/InyeccionFalloDto.java`, `CargaDto.java`, `ErrorDto.java` | IA | Cuerpos de petición y de error |
| `servicio/NoEncontradoException.java`, `AccionNoPermitidaException.java` | IA | Excepciones que el manejador traduce a 404 y 409 |
| `servicio/ServicioSimulacion.java` | IA | Acciones del operador con sus validaciones; el rechazo se sigue registrando en la bitácora |
| `test/.../ControladorOperadorTest.java` | IA | 7 pruebas MockMvc: camino feliz, 400, 404, 409 y deshacer |

### Entrega 2 — Commit 8: CORS y contrato de la API

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `api/ConfiguracionCors.java` | IA | `GET`, `POST` y `PUT` en `/api/**` desde orígenes locales |
| `src/main/resources/application.properties` | IA | Propiedad `planta.cors.origenes` |
| `test/.../ConfiguracionCorsTest.java` | IA | 2 pruebas MockMvc: origen local permitido y origen externo rechazado |
| `docs/API.md` | IA | Contrato para el frontend; los ejemplos de respuesta son salidas reales del servidor |
| `README.md` | IA | Cómo ejecutar el backend, enlace a la API, estado de la Entrega 2 |

### Entrega 2 — Commit 10: árbol de segmentos

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `estructuras/ArbolSegmentos.java` | IA | Generada contra la API que aprobó el equipo: arreglos paralelos de tamaño 2·m, actualización iterativa y consultas recursivas |
| `estructuras/package-info.java` | IA | Menciona la nueva estructura propia |
| `test/.../ArbolSegmentosTest.java` | IA | 4 pruebas del plan sobre un árbol de tamaño 6 (con hojas de relleno) |

### Entrega 2 — Commit 11: peso de fallo, puntaje y recomendación

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Prioridad.java` | IA | Campo `peso`: P1 = 3, P2 = 2, P3 = 1, P4 = 0 |
| `modelo/Maquina.java` | IA | `puntajeFallos`, `numeroOverhauls` y `recomendacion()`; `sumarPuntaje` y `completarOverhaul` con visibilidad de paquete |
| `modelo/Recomendacion.java` | IA | Enum `NINGUNA` / `OVERHAUL` / `REEMPLAZO` |
| `modelo/ConfiguracionPlanta.java` | IA | `UMBRAL_OVERHAUL = 12`; `MAXIMO_OVERHAULS = 3`, valor que decidió el equipo |
| `test/.../MaquinaTest.java` | IA | 4 pruebas de la recomendación |

### Entrega 2 — Commit 12: ranking de fallos por compañía

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/RankingFallos.java` | IA | `TreeSet` con orden por puntaje descendente y etiqueta; `sumarFallo` (eliminar → sumar → insertar), `enOrden`, `conPuntajeMinimo` y `reconstruir` |
| `modelo/Planta.java` | IA | El paso 4 suma el fallo al ranking; `reiniciar()` reconstruye el ranking; nuevo `rankingFallos()` |
| `test/.../RankingFallosTest.java` | IA | 3 pruebas: reordenar, empate y consulta por umbral |
| `test/.../PlantaTest.java` | IA | 1 prueba: tras 500 ticks el ranking coincide con ordenar el inventario, y se rehace al reiniciar |

### Entrega 2 — Commit 13: organización con varias compañías

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Organizacion.java` | IA | `ArrayList<Planta>` (id = índice), semillas `maestra × 1000 + id`, tick en orden y ranking global |
| `modelo/Maquina.java` | IA | Clave compuesta `(idCompania, indice)`, decisión del equipo |
| `modelo/RankingFallos.java` | IA | Un solo comparador por clave compuesta; referencia al global; `agregar` y `quitar`; se retira `reconstruir` |
| `modelo/Planta.java` | IA | Id, nombre y ranking global; `reiniciar()` saca y vuelve a meter cada máquina en los rankings |
| `modelo/ConfiguracionPlanta.java` | IA | `crearMaquinas(idCompania)` y `NOMBRES_COMPANIAS` |
| `test/.../OrganizacionTest.java` | IA | 2 pruebas: misma semilla maestra, mismo resultado; ranking global igual a ordenar las 18 máquinas |
| `test/.../RankingFallosTest.java`, `PlantaTest.java` | IA | Ajustados al desempate por clave compuesta |

### Entrega 2 — Commit 13a: crear máquinas con etiqueta única

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/TipoMaquina.java` | IA | Catálogo de los 6 tipos, con descripción y prefijo de etiqueta |
| `modelo/ConfiguracionPlanta.java` | IA | `crearMaquina(tipo, id, indice, etiqueta)` con un `switch`; los valores de Cristian no cambian, solo se movieron |
| `modelo/Maquina.java` | IA | Guarda el `TipoMaquina` en vez de un texto |
| `modelo/Planta.java` | IA | `Set<String> etiquetas = new TreeSet<>()`, `existeEtiqueta` y `crearMaquina`; reiniciar conserva las máquinas creadas (opción A del equipo) |
| `api/dto/MaquinaDto.java` | IA | Envía `tipo().descripcion()`: el JSON no cambia |
| `test/.../PlantaTest.java`, `OrganizacionTest.java` | IA | 3 pruebas: crear, etiqueta repetida y misma etiqueta en otra compañía |

### Entrega 2 — Commit 13b: crear compañías con nombre único

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Organizacion.java` | IA | `Set<String> nombres = new TreeSet<>()` con clave en minúsculas, `existeCompania` y `crearCompania`; la compañía nueva arranca con las 6 máquinas (opción A del equipo) |
| `modelo/Planta.java` | IA | Parámetro `tickInicial`: todas las plantas tienen el tick de la organización |
| `test/.../OrganizacionTest.java` | IA | 2 pruebas: crear a mitad de la simulación y reproducibilidad con creaciones |

### Entrega 2 — Commit 19: el servicio usa la organización y rutas por compañía

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `servicio/ServicioSimulacion.java` | IA | Guarda la `Organizacion`; las acciones reciben `idCompania`; `resumenCompanias` y `estadoCompania`, todos `synchronized` |
| `api/ControladorCompanias.java` | IA | `GET /api/companias` y `GET /api/companias/{id}` |
| `api/ControladorSimulacion.java`, `api/ControladorOperador.java` | IA | Sale `GET /api/planta`; las acciones pasan a `/api/companias/{id}/...` |
| `api/dto/ResumenCompaniaDto.java` | IA | Totales por compañía, con las máquinas por estado |
| `api/dto/EstadoPlantaDto.java`, `api/dto/MaquinaDto.java` | IA | `idCompania` y `nombre`; `tipo` como código del catálogo y `tipoDescripcion` |
| `test/.../ControladorCompaniasTest.java` y pruebas adaptadas | IA | 4 pruebas nuevas de compañías, 1 de independencia entre compañías y 2 del servicio |
| `docs/API.md` | IA | Contrato con las rutas por compañía |

### Entrega 2 — Commit 19a: endpoints para crear compañías y máquinas

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `servicio/ServicioSimulacion.java` | IA | `crearCompania`, `crearMaquina` y `tiposMaquina`; el repetido se revisa antes para responder 409 y no 400 |
| `api/ControladorCompanias.java` | IA | `POST /api/companias`, `POST /api/companias/{id}/maquinas` (201) y `GET /api/tipos-maquina` (opción a del equipo) |
| `api/dto/CrearCompaniaDto.java`, `CrearMaquinaDto.java`, `TipoMaquinaDto.java` | IA | Cuerpos de las peticiones y el catálogo |
| `test/.../ControladorCreacionTest.java` | IA | 6 pruebas, con `@DirtiesContext` porque reiniciar conserva lo creado |
| `docs/API.md` | IA | Sección "Crear compañías y máquinas" |

### Entrega 2 — Commit 21: endpoints del ranking y las recomendaciones

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Planta.java`, `modelo/Organizacion.java` | IA | `rankingConPuntajeMinimo` y `rankingGlobalConPuntajeMinimo`: exponen la consulta por rango de `RankingFallos` |
| `servicio/ServicioSimulacion.java` | IA | `ranking(idCompania, puntajeMinimo)`, sin ordenar nada |
| `api/ControladorSuperusuario.java` | IA | `GET /api/ranking` con `compania` y `puntajeMinimo` opcionales |
| `api/dto/RankingDto.java`, `EntradaRankingDto.java` | IA | El ranking con los umbrales y una entrada por máquina |
| `api/dto/MaquinaDto.java` | IA | `puntajeFallos`, `numeroOverhauls` y `recomendacion` |
| `test/.../ControladorSuperusuarioTest.java`, `OrganizacionTest.java` | IA | 5 pruebas MockMvc tras 300 ticks y 1 del modelo para la consulta por rango |
| `docs/API.md` | IA | Sección "Ranking de fallos y recomendaciones" |

### Entrega 2 — Decisión: el modo manual es un juego de gestión

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `CLAUDE.md`, `docs/BITACORA_DESARROLLO.md` | Mixto | Las ideas (juego de gestión, presupuesto, especialidades, tipo de fallo, dificultad, conservar el historial de fallos) son del equipo; la IA propuso la regla central, las reglas de desgaste y la redacción |

### Entrega 2 — Commit 14: modo manual

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/ModoSimulacion.java` | IA | `AUTOMATICO` y `MANUAL` |
| `modelo/Planta.java` | IA | El tick se salta los pasos 1, 4 y 6 en manual; `clasificarSiguiente` y `asignarSiguiente` reutilizan el paso 4 y `asignarUna` (el cuerpo del paso 6); reiniciar conserva el modo |
| `modelo/Organizacion.java` | IA | `cambiarModo` aplica el modo a todas las compañías; una compañía creada después lo hereda |
| `test/.../PlantaTest.java`, `OrganizacionTest.java` | IA | 5 pruebas: nada pasa solo en manual, el ciclo clasificar → asignar, los botones rechazados en automático, reiniciar conserva el modo y el modo llega a todas |

### Entrega 2 — Commit 14a: tipo de fallo y técnicos con especialidad

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/TipoFallo.java` | IA | `MECANICO` y `ELECTRICO`; también es la especialidad del técnico |
| `modelo/Sensor.java`, `ConfiguracionPlanta.java` | IA | Cada sensor declara su tipo (5 de 18 eléctricos, aprobado por el equipo); `PENALIDAD_ESPECIALIDAD = 2`; Ana mecánica y Luis eléctrico |
| `modelo/EventoFallo.java`, `OrdenTrabajo.java`, `Clasificador.java` | IA | El tipo se copia del sensor; el preventivo es mecánico |
| `modelo/Tecnico.java` | IA | Especialidad y penalidad al asignar |
| `modelo/Planta.java` | IA | `EnumMap` de dos colas FIFO; la asignación automática espera a la especialidad; `asignarSiguiente(especialidad)` en manual |
| `api/dto/*` | IA | `tipoFallo`, `especialidad` y `tecnicosLibres` como dos colas |
| `test/.../PlantaTest.java`, `ColaPrioridadOrdenesTest.java` | IA | 3 pruebas nuevas: el tipo sale del sensor, el automático espera a su especialidad y la penalidad |
| `docs/API.md`, `CLAUDE.md` | IA | El contrato nuevo y la asignación de tipos de fallo |

### Entrega 2 — Commit 14b: economía y partida

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Contabilidad.java` | IA | Caja, ingresos, costos, costo del tick y disponibilidad, en enteros; quiebra con caja negativa |
| `modelo/ConfiguracionPlanta.java` | IA | Presupuesto 300.000, ingreso 1.000, mano de obra 1.500 y partida de 1000 ticks, calculados con una medición de la simulación |
| `modelo/Planta.java` | IA | Paso 7b (contabilizar), contador de fallos, la quiebra congela la compañía y rechaza acciones |
| `modelo/Organizacion.java`, `servicio/ServicioSimulacion.java` | IA | La partida termina en el tick 1000 y el reloj se pausa |
| `api/ManejadorErrores.java` | IA | `IllegalStateException` del modelo → 409 |
| `test/.../ContabilidadTest.java`, `PlantaTest.java`, `OrganizacionTest.java`, `ServicioSimulacionTest.java` | IA | 6 pruebas |

### Entrega 2 — Commit 15: solicitudes de overhaul y técnicos del fabricante

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/SolicitudOverhaul.java` | IA | Puntaje congelado y comparador con secuencia para los empates |
| `modelo/TecnicoExterno.java` | IA | Técnico del fabricante; asignar y terminar llegan en el commit 16 |
| `modelo/Organizacion.java` | IA | Montículo (`PriorityQueue`), cola FIFO de técnicos del fabricante, `aprobarOverhaul` (solo con recomendación, opción a del equipo), la cima y el orden de salida |
| `modelo/Maquina.java` | IA | Marca `overhaulPendiente`, con visibilidad de paquete para cambiarla |
| `modelo/Planta.java`, `ConfiguracionPlanta.java` | IA | `anotar` para la bitácora; 2 técnicos del fabricante y `DURACION_OVERHAUL = 30` |
| `test/.../SolicitudOverhaulTest.java`, `OrganizacionTest.java` | IA | 3 pruebas: el orden del comparador, la salida por puntaje y los rechazos con el reinicio |

### Entrega 2 — Commit 16: ejecutar overhauls en el tick

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/EstadoMaquina.java` | IA | `EN_OVERHAUL` |
| `modelo/Maquina.java` | IA | Las dos reglas de desgaste en `probabilidadFallo` |
| `modelo/TecnicoExterno.java` | IA | Asignar, avanzar, terminar y liberar |
| `modelo/Planta.java` | IA | `iniciarOverhaul` (cobra), `terminarOverhaul` (reinserta en los rankings), descarte perezoso de la P4, sin preventivos ni fallos inyectados en overhaul |
| `modelo/Organizacion.java` | IA | Avanzar overhauls, la regla de la cima, el descarte de solicitudes de compañías en quiebra y el botón manual |
| `modelo/ConfiguracionPlanta.java` | IA | Umbral 30, máximo 1, costo 120.000 y los factores de desgaste (aprobados por el equipo) |
| `test/...` | IA | 4 pruebas nuevas (desgaste, ciclo, cima y descarte perezoso) y 3 ajustadas al umbral nuevo |

### Entrega 2 — Commit 17: reemplazo de máquina

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Planta.java` | IA | `reemplazarMaquina` (`set` en el mismo índice, los dos rankings, cobra); deshacer descarta el comando de una máquina reemplazada |
| `modelo/Organizacion.java` | IA | Descarte perezoso de la solicitud de una máquina reemplazada; usa `Maquina.estaLibre` |
| `modelo/Maquina.java` | IA | `estaLibre`, la regla que comparten el overhaul y el reemplazo |
| `modelo/comandos/*.java` | IA | `maquina()` en `ComandoOperador` y sus dos comandos (aprobado por el equipo) |
| `modelo/ConfiguracionPlanta.java` | IA | `COSTO_REEMPLAZO = 300.000` |
| `test/.../OrganizacionTest.java`, `PlantaTest.java` | IA | 3 pruebas nuevas (reemplazo, rechazos, descartes de la pila y del montículo) y 1 ajustada al mensaje nuevo |

### Entrega 2 — Commit 18: historial con árbol de segmentos

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/ResumenHistorial.java` | IA | Record nuevo: total y pico de las dos series (aprobado por el equipo) |
| `modelo/Planta.java` | IA | Dos `ArbolSegmentos` por compañía, `puntajeDelTick`, `registrarHistorial` e `historial(desde, hasta)` |
| `modelo/Organizacion.java` | IA | Dos árboles globales, paso 4 del tick e `historial(desde, hasta)` |
| `modelo/Contabilidad.java` | IA | El costo del tick se pone en 0 al registrar el historial (aprobado por el equipo) |
| `test/.../OrganizacionTest.java`, `PlantaTest.java` | IA | 2 pruebas nuevas (ventana por compañía y global contra un cálculo directo; reemplazo entre ticks y reinicio) y 1 ajustada |

### Entrega 2 — Commit 20: endpoints del modo manual y la partida

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `api/dto/ModoDto.java`, `AsignacionDto.java`, `ResumenPartidaDto.java` | IA | Cuerpos del modo y de la asignación; resumen de la partida |
| `api/dto/EstadoSimulacionDto.java`, `EstadoPlantaDto.java`, `ResumenCompaniaDto.java` | IA | Modo, partida, caja, ingresos, costos, fallos, disponibilidad y quiebra |
| `servicio/ServicioSimulacion.java` | IA | `cambiarModo`, `clasificarSiguiente`, `asignarSiguiente` (409 si el botón no tiene efecto), `resumenPartida` y un conversor de enumerados |
| `api/ControladorSimulacion.java`, `ControladorOperador.java` | IA | `PUT /simulacion/modo`, `GET /partida/resumen`, `POST clasificar-siguiente` y `asignar-siguiente` |
| `test/.../ControladorJuegoTest.java` | IA | 4 pruebas MockMvc: el modo, los botones en automático, el ciclo manual y la economía con el resumen |
| `docs/API.md` | IA | Contrato de los endpoints nuevos |

### Entrega 2 — Commit 22: endpoints de overhaul y reemplazo

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `api/dto/AprobarOverhaulDto.java`, `SolicitudOverhaulDto.java`, `TecnicoExternoDto.java`, `EstadoOverhaulsDto.java` | IA | Cuerpo de aprobar; la foto del montículo (cima y orden de salida, sin dibujar el árbol) y de los técnicos del fabricante |
| `api/dto/MaquinaDto.java` | IA | Campo `overhaulPendiente` (aprobado por el equipo) |
| `servicio/ServicioSimulacion.java` | IA | `aprobarOverhaul`, `asignarSiguienteOverhaul` (409 con la razón si el camión no sale), `estadoOverhauls` y `reemplazarMaquina` |
| `api/ControladorSuperusuario.java`, `ControladorOperador.java` | IA | `GET` y `POST /overhauls`, `POST /overhauls/asignar-siguiente` y `POST .../maquinas/{indice}/reemplazo` |
| `test/.../ControladorOverhaulTest.java` | IA | 4 pruebas MockMvc: el montículo vacío, aprobar (400, 404, 409 y éxito), despachar el camión y reemplazar |
| `docs/API.md` | IA | Sección 4c: contrato del overhaul y el reemplazo |

### Entrega 2 — Commit 23: endpoint del historial por ventana de ticks

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Planta.java`, `Organizacion.java` | IA | `serieFallos` y `serieCostos`: el valor de cada tick de una ventana, leído hoja por hoja con `ArbolSegmentos.valor` (aprobado por el equipo) |
| `api/dto/HistorialDto.java` | IA | Total, pico y serie por tick de las dos series |
| `servicio/ServicioSimulacion.java` | IA | `historial`: ventana por defecto y validación (400) |
| `api/ControladorSuperusuario.java` | IA | `GET /api/historial` |
| `test/.../ControladorHistorialTest.java` | IA | 3 pruebas: el total y el pico contra la serie, el global contra la suma de las compañías, la ventana de una compañía y los errores |
| `docs/API.md` | IA | Sección 4d: contrato del historial |

### Entrega 2 — Commit 14c: media capacidad en alarma (la dificultad se pospuso)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/ConfiguracionPlanta.java`, `Planta.java` | IA | `PRODUCCION_EN_ALARMA` = 50 y su uso en el paso 7b (aprobado por el equipo tras las mediciones) |
| `test/.../PlantaTest.java` | IA | 1 prueba: una máquina en alarma produce la mitad |
| `CLAUDE.md`, `docs/BITACORA_DESARROLLO.md` | IA | Mediciones de calibración y la decisión de posponer la dificultad |

### Entrega 2 — Commit 24: documento explicativo de la Entrega 2

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `docs/DOCUMENTO_EXPLICATIVO.md` | IA | Segunda parte (secciones 10 a 19): por qué y cómo de cada estructura nueva, la trampa de la clave que cambia, el descarte perezoso, el árbol de segmentos frente a las sumas prefijas y la tabla de complejidades. **Pendiente: revisión del equipo para defenderlo en clase** |

### Entrega 2 — Commit 14d: dos técnicos por especialidad y más fallos

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/ConfiguracionPlanta.java` | IA | 4 técnicos, tasas × 1,5 y mano de obra 1.000, elegidos por el equipo tras las mediciones |
| `test/.../PlantaTest.java`, `ControladorCompaniasTest.java` | IA | Ajustadas a 4 técnicos; la de espera por especialidad pasó a 3 fallos eléctricos |
| `CLAUDE.md`, `docs/BITACORA_DESARROLLO.md`, `docs/API.md` | IA | Mediciones y decisión |

### Entrega 2 — Commit 25: cierre de la documentación

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `README.md` | IA | Enlace al frontend, estructuras y estado de la Entrega 2 |
| `docs/USO_IA.md`, `docs/BITACORA_DESARROLLO.md`, `CLAUDE.md` | IA | Porcentajes, cierre de la bitácora y lista de entregables |

### Script para levantar backend y frontend (12 de noviembre)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `levantar.sh` | IA | Pedido por Kevin: levanta los dos servidores con un comando y Ctrl+C los detiene. Probado al arrancar, al detener y con un puerto ocupado |
| `README.md` | IA | Cómo usar el script |

### Script para Windows (16 de noviembre)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `levantar.ps1` | IA | Pedido por Kevin: la versión para PowerShell de `levantar.sh`. Llama a Vite con `node` para que Ctrl+C no pregunte si se termina el trabajo por lotes, y detiene el backend con `taskkill /T`. Guardado en UTF-8 con BOM para que Windows PowerShell 5.1 lea las tildes. **Escrito sin PowerShell a mano: lo prueba el equipo en Windows** |
| `levantar.cmd` | IA | Pedido por Kevin: doble clic que llama a `levantar.ps1` con `-ExecutionPolicy Bypass`; si algo falla, espera una tecla para leer el error. Con fin de línea CRLF. Sin probar en Windows |
| `README.md`, `docs/MANUAL_USUARIO.md` | IA | Cómo usar el script en Windows |

### Manual de usuario de la Entrega 2 (12 de noviembre)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `docs/MANUAL_USUARIO.md` | IA | Reescrito para la versión web: instalación con `levantar.sh`, el diorama, el panel de la máquina, el modo manual, la vista del superusuario, una guía de demostración con valores reales de la semilla 7, preguntas frecuentes y glosario. El de la Entrega 1 queda en la etiqueta `entrega-1` |
| `docs/img/web/*.png` (9 capturas) | — | Tomadas del frontend real con Chrome headless, con el estado preparado por la API y la semilla 7. Las que requieren un clic (panel de la máquina y quiebra) las toma el equipo |

### Frontend (repositorio `ProyectoFinalED-frontend`, 10 al 12 de noviembre)

El frontend vive en otro repositorio y no lleva su propio registro: se declara aquí. Todos sus commits
(16 al 12 de noviembre) llevan la línea `Co-Authored-By`.

| Archivo o componente | Autoría | Revisión del equipo |
|---|---|---|
| `src/api/` (cliente y tipos) | IA | Copia del contrato de `docs/API.md` |
| `src/estado/` (sondeo de la compañía, del dashboard y del historial) | IA | Revisado por Kevin |
| `src/escena/` (diorama: máquinas, anillo de la cola circular, banda de eventos, tablero P1–P4, bancas de técnicos, carpetas de la pila y camión del fabricante) | IA | **Decisiones de Kevin:** el estilo de juego con cámara fija y qué objeto representa cada estructura. Cada commit lo probó Kevin en el navegador antes de aprobarlo |
| `src/hud/` (paneles, dashboard, ranking, overhauls, gráfica del historial, resumen de la partida) | IA | Igual que la escena |
| `README.md`, `CLAUDE.md` del frontend | IA | Redactados sobre las decisiones del equipo |

### Entrega 3 — Commit E3-1: diseño (6 de diciembre)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `CLAUDE.md` (secciones 1, 10, 12, 15, 18 y 19) | Mixto | **Propuesta de Cristian:** materiales, piezas con ruta de máquinas, bodega, camiones, mapa con eventos y Dijkstra, ensambladora, impuesto y costo creciente. **Decisiones de Kevin:** versión simplificada, una línea por compañía, el jugador decide la pieza y las compras, y se quita la carga. La IA propuso las estructuras, las alternativas descartadas, la regla contra el bloqueo mutuo, el catálogo provisional y la división en hitos verticales (pedida por Kevin), y redactó el texto |
| `docs/BITACORA_DESARROLLO.md` | IA | Entrada del E3-1, desviaciones y control de etapas |

### Entrega 3 — Commit E3-2: grafo ponderado con Dijkstra

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `estructuras/Grafo.java` | IA | Lista de adyacencia, peso por calle y Dijkstra con descarte perezoso, según la sección 18 |
| `estructuras/GrafoTest.java` | IA | Los cinco casos de la sección 19 |
| `estructuras/package-info.java` | IA | Se agrega el grafo a la lista de estructuras propias |

### Entrega 3 — Commit E3-3: mapa de la ciudad con eventos de tráfico

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Mapa.java` y `modelo/EventoVial.java` | IA | Cuadrícula de 5 × 5 sobre `Grafo`, eventos de tráfico y ubicación de fábricas y ensambladora, según la sección 18 |
| `modelo/Organizacion.java` | IA | El mapa con su semilla derivada, su paso en el tick, el reinicio y el límite de fábricas |
| `modelo/ConfiguracionPlanta.java` | IA | Constantes del mapa (provisionales) |
| `modelo/MapaTest.java` | IA | Los tres casos de la sección 19 y el límite de fábricas |

### Entrega 3 — Commit E3-11: endpoint del mapa

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `api/ControladorMapa.java` y `api/dto/MapaDto.java`, `CalleDto.java`, `FabricaMapaDto.java` | IA | `GET /api/mapa`, con la foto armada dentro del método sincronizado del servicio |
| `servicio/ServicioSimulacion.java` | IA | Método `mapa()` |
| `api/ControladorMapaTest.java` | IA | Una prueba MockMvc |
| `docs/API.md` | IA | Sección 4e |

### Entrega 3 — Frontend F11: pestaña del mapa (repositorio `ProyectoFinalED-frontend`)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `escena/Ciudad.tsx`, `escena/VistaMapa.tsx`, `hud/PanelMapa.tsx`, `estado/useMapa.ts` | IA | La ciudad en 3D con las calles del grafo, los eventos y su panel de cifras |
| `api/tipos.ts`, `api/cliente.ts`, `colores.ts`, `App.tsx`, `hud/Hud.tsx`, CSS | IA | Tipos y cliente de `GET /api/mapa`, colores de los eventos y la pestaña "Mapa" |

### Entrega 3 — Commit E3-4: catálogo de materiales, piezas y productos

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Material.java`, `Etapa.java`, `TipoPieza.java`, `TipoProducto.java` | IA | El catálogo provisional de la sección 18, con `EnumMap` para recetas y materiales |
| `modelo/CatalogoTest.java` | IA | La regla contra el bloqueo mutuo |

### Entrega 3 — Commit E3-5: almacén de materiales y compra

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Planta.java` | IA | El almacén (`EnumMap`), su llenado inicial al crear y al reiniciar, `comprarMaterial` y `existencias` |
| `modelo/ConfiguracionPlanta.java` | IA | Tope y cantidad inicial de material (provisionales) |
| `modelo/AlmacenTest.java` | IA | La compra y el tope |

### Entrega 3 — Commit E3-6: pieza seleccionada que se puede deshacer

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/comandos/CambiarPiezaSeleccionada.java` | IA | Comando deshacible sobre la fábrica |
| `modelo/comandos/ComandoOperador.java`, `modelo/Planta.java` | IA | `maquina()` puede ser `null`; la pieza seleccionada en la planta |
| `modelo/PiezaSeleccionadaTest.java` | IA | Cambiar dos veces y deshacer dos veces |

### Entrega 3 — Commit E3-7: las piezas recorren las máquinas

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/PiezaEnProceso.java` | IA | Las etapas pendientes en una cola FIFO (`ArrayDeque`) |
| `modelo/Planta.java` | IA | Paso 5b (avanzar, pasar y lanzar), la bodega con tope, el fin del ingreso por carga y `ingresar` del paquete |
| `modelo/Maquina.java` | IA | La marca `ocupada`, `disponible()`, `ocupar` y `liberar`; una máquina ocupada no está libre para overhaul ni reemplazo |
| `modelo/ConfiguracionPlanta.java` | IA | Carga inicial 0, tope de la bodega y presupuesto de 1.000.000; se quitan el ingreso por tick y la producción en alarma |
| `modelo/ProduccionTest.java` | IA | Ruta completa, espera de la máquina siguiente y máquina sin pieza que no falla |
| Pruebas de la Entrega 2 | IA | Se borraron 2 pruebas del ingreso por carga; 7 que esperaban fallos al azar ahora cargan las máquinas o inyectan un fallo |

### Entrega 3 — Commit E3-12: endpoints del catálogo, la pieza y los materiales

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `api/ControladorFabrica.java`, `api/dto/CatalogoDto.java`, `PiezaEnProcesoDto.java`, `PiezaSeleccionDto.java`, `CompraMaterialDto.java` | IA | `GET /api/catalogo`, `PUT .../pieza` y `POST .../materiales` |
| `api/dto/EstadoPlantaDto.java`, `MaquinaDto.java` | IA | Pieza seleccionada, almacén, piezas en proceso, bodega y `ocupada` |
| `servicio/ServicioSimulacion.java`, `api/ControladorOperador.java` | IA | Métodos nuevos; se quitan `cambiarCarga` y `PUT .../carga` |
| `modelo/comandos/CambiarCargaMaquina.java`, `api/dto/CargaDto.java` | — | Borrados |
| `api/ControladorFabricaTest.java` y pruebas ajustadas | IA | Tres pruebas nuevas; se borra la del endpoint de la carga y se adaptan dos que la usaban |
| `docs/API.md` | IA | Sección 4f y aviso del cambio incompatible |

### Entrega 3 — Frontend F12: piezas, almacenes y bodega (repositorio `ProyectoFinalED-frontend`)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `hud/SelectorPieza.tsx`, `hud/PanelAlmacen.tsx`, `hud/PanelBodega.tsx`, `estado/useCatalogo.ts` | IA | Selector de pieza con receta y ruta, compra de material y bodega en orden FIFO |
| `escena/Almacenes.tsx`, `escena/Bodega.tsx`, `escena/PiezaModelo.tsx` | IA | Los objetos del diorama |
| `api/tipos.ts`, `api/cliente.ts`, `estado/usePlanta.ts`, `App.tsx`, `escena/Escena.tsx`, `hud/Hud.tsx`, `hud/PanelMaquina.tsx`, `reglas.ts`, `colores.ts`, CSS | IA | Tipos y cliente de la Entrega 3; se quita el control de carga |

### Entrega 3 — Commit E3-8: camión que viaja con Dijkstra

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Camion.java`, `modelo/EstadoCamion.java` | IA | Salir, moverse recalculando en cada nodo, descargar y volver |
| `modelo/Planta.java`, `modelo/Organizacion.java` | IA | El camión de cada fábrica, sacar de la bodega, el umbral y el paso de los camiones en el tick |
| `estructuras/Grafo.java`, `modelo/Mapa.java` | IA | `calleEntre(a, b)` |
| `modelo/ConfiguracionPlanta.java` | IA | Capacidad del camión y umbral inicial |
| `modelo/CamionTest.java` | IA | Viaje completo, no recalcula dentro de una calle, sale al llegar al umbral y umbral 0 |

### Entrega 3 — Commit E3-13: endpoints del camión

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `api/dto/CamionDto.java`, `api/dto/UmbralDto.java` | IA | El camión en el mapa y en el estado de la compañía |
| `api/ControladorFabrica.java`, `servicio/ServicioSimulacion.java`, `api/dto/MapaDto.java`, `api/dto/EstadoPlantaDto.java` | IA | `PUT .../camion/umbral` y los camiones en `GET /api/mapa` |
| Pruebas MockMvc | IA | Umbral válido y fuera de rango; los camiones en el mapa |
| `docs/API.md` | IA | Camiones en la sección 4e y umbral en la 4f |

### Entrega 3 — Frontend F13: camiones con su ruta de Dijkstra (repositorio `ProyectoFinalED-frontend`)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `escena/Ciudad.tsx`, `hud/PanelMapa.tsx` | IA | Cada camión en la calle según lo recorrido, con su ruta punteada, y el panel de camiones |
| `escena/Camion.tsx` | IA | Color, giro y escala opcionales, para reusar el modelo del camión del fabricante |
| `escena/Escena.tsx`, `hud/PanelBodega.tsx`, `App.tsx`, `api/*`, `estado/usePlanta.ts`, `colores.ts` | IA | Camión estacionado junto a la bodega y umbral de envío |

### Entrega 3 — Commit E3-9: ensambladora con una línea por compañía

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Ensambladora.java`, `modelo/LineaEnsamble.java` | IA | Inventario de piezas y ventas en `EnumMap`; una estación por línea |
| `modelo/Organizacion.java` | IA | El camión descarga en la línea de su compañía; el paso de ensamblar; la venta entra a la caja; cambiar el producto |
| `modelo/EnsambladoraTest.java` | IA | Arma y vende, venta directa de 0 ticks y la venta en la caja de su compañía |

### Entrega 3 — Commit E3-14: endpoints de la ensambladora

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `api/ControladorEnsambladora.java`, `api/dto/EnsambladoraDto.java`, `LineaEnsambleDto.java`, `ProductoSeleccionDto.java` | IA | `GET /api/ensambladora` y `PUT .../ensamble/producto` |
| `servicio/ServicioSimulacion.java` | IA | Métodos `ensambladora()` y `cambiarProducto` |
| `api/ControladorEnsambladoraTest.java` | IA | La foto inicial y cambiar el producto (400 y 404) |
| `docs/API.md` | IA | Sección 4g |

### Entrega 3 — Frontend F14: pestaña de la ensambladora (repositorio `ProyectoFinalED-frontend`)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `hud/VistaEnsambladora.tsx`, `estado/useEnsambladora.ts` | IA | Una tarjeta por línea: producto, estación con barra de avance, piezas recibidas y vendidos |
| `api/tipos.ts`, `api/cliente.ts`, `hud/Hud.tsx`, `App.tsx`, `escena/VistaMapa.tsx`, `escena/Ciudad.tsx`, CSS | IA | Tipos y cliente de la ensambladora, la pestaña y los vendidos en el mapa |

### Entrega 3 — Commit E3-10: impuesto y costo creciente de las fábricas nuevas

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `modelo/Planta.java` | IA | El impuesto en el paso 7b y el presupuesto inicial como parámetro |
| `modelo/Organizacion.java` | IA | El costo que se duplica, descontado del presupuesto de la fábrica nueva |
| `modelo/ConfiguracionPlanta.java` | IA | Periodo e importe del impuesto y costo de la primera fábrica (provisionales) |
| `api/dto/EstadoSimulacionDto.java`, `servicio/ServicioSimulacion.java` | IA | `costoNuevaFabrica` y `puedeCrearFabrica` |
| `modelo/ImpuestoYFabricasTest.java`, `MapaTest.java`, `ControladorCreacionTest.java` | IA | Pruebas nuevas; la del límite del mapa se adaptó (el costo frena antes) |
| `docs/API.md` | IA | El costo y el impuesto |

### Entrega 3 — Frontend F15: costo de la fábrica nueva (repositorio `ProyectoFinalED-frontend`)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `hud/FormulariosCreacion.tsx`, `hud/Dashboard.tsx`, `App.tsx`, `api/tipos.ts` | IA | El costo de la próxima fábrica en el formulario, que se deshabilita cuando ya no alcanza |

### Entrega 3 — Commit E3-15: calibración midiendo partidas

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `herramientas/Calibracion.java` | IA | Juega partidas con estrategias fijas y mide caja, ventas, fallos y quiebras. Kevin pidió hacer la calibración con él, sin esperar a Cristian |
| `modelo/ConfiguracionPlanta.java`, `modelo/TipoProducto.java` | IA | Impuesto 1.000, precios 2.500 / 30.000 / 60.000 y presupuesto 500.000, elegidos con las mediciones |
| `modelo/OrganizacionTest.java`, `modelo/ImpuestoYFabricasTest.java` | IA | Caja de sobra para la organización en manual; el impuesto con su constante |
| `CLAUDE.md` (sección 18), `docs/API.md` | IA | Tabla de la calibración y valores nuevos |

### Entrega 3 — Commit E3-16: documento explicativo

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `docs/DOCUMENTO_EXPLICATIVO.md` (tercera parte, secciones 20 a 28) | IA | Redactada sobre el diseño de la sección 18 de `CLAUDE.md` y el código real; **pendiente de revisión del equipo** |

### Entrega 3 — Commit E3-17: cierre de la documentación

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `README.md` (backend y frontend), `docs/MANUAL_USUARIO.md`, `CLAUDE.md` (secciones 12 y estado), `docs/BITACORA_DESARROLLO.md` | IA | Las vistas y estructuras de la Entrega 3; el manual con las secciones 8 a 10, la guía G y la guía D reescrita |
| `docs/img/web/mapa-camiones.png`, `fabrica-produccion.png`, `ensambladora.png` | IA | Capturas tomadas con el backend y el frontend corriendo |

### Entrega 3 — Frontend F17: etiqueta del camión encimada (repositorio `ProyectoFinalED-frontend`)

| Archivo | Autoría | Revisión del equipo |
|---|---|---|
| `escena/Ciudad.tsx` | IA | Kevin reportó la etiqueta encimada; se oculta cerca de los edificios y se escalona por compañía |

## 4. Porcentaje estimado

| Componente | Generado con IA | Observación |
|---|---|---|
| Documento de diseño (`CLAUDE.md`) | 0 % en la Entrega 1; mixto desde la Entrega 2 | Las secciones de la Entrega 2 las redactó la IA sobre decisiones del equipo |
| Esqueleto del proyecto (etapa 0) | ~95 % | Configuración de Maven y documentación de paquetes |
| Estructuras de datos y sus pruebas (etapa 1) | ~95 % | Generadas contra una especificación escrita por el equipo, que define capacidad, punteros, complejidades y casos de prueba obligatorios |

| Modelo, servicio y API de la Entrega 2 | ~100 % | Generados contra el diseño de las secciones 16 y 17 de `CLAUDE.md`; cada commit lo revisó el equipo antes de aprobarlo |
| Pruebas de la Entrega 2 | ~100 % | Los casos obligatorios los fija `CLAUDE.md` |
| Frontend (`ProyectoFinalED-frontend`) | ~100 % | Unas 4.000 líneas en `src/`, todas de commits con `Co-Authored-By` (16 de 16 al 12 de noviembre) |
| Documentación (`docs/`, `README.md`) | ~100 % | Redactada sobre las decisiones del equipo; el documento explicativo está pendiente de revisión del equipo |

**Estimación global del proyecto, medida al cerrar la Entrega 2 (10 de noviembre de 2026).** Se
contó con `git blame` a qué commit pertenece cada línea de Java que existe hoy en el repositorio:

| Código | Líneas | De commits con `Co-Authored-By` |
|---|---|---|
| `src/main/java` | 8.244 | 8.244 (100 %) |
| `src/test/java` | 3.185 | 3.185 (100 %) |

Es decir, **el código fuente es 100 % generado con IA** según la trazabilidad de Git: 61 de los 71
commits llevan la línea `Co-Authored-By` al momento de medir. Los otros 10 son 7 merges, 2 ediciones
del README hechas desde GitHub y el documento de diseño inicial (`CLAUDE.md`), escrito por el equipo. Las líneas que el equipo ajustó a mano durante la revisión quedaron dentro de esos
mismos commits, así que no se pueden separar.

**Lo que aportó el equipo** no son líneas de código sino las decisiones que el código implementa:
el problema y su dominio, la elección y justificación de cada estructura, las reglas de la
simulación, los valores de las máquinas y los sensores (Cristian), el diseño del juego de gestión
(Kevin), la aprobación o el rechazo de cada propuesta antes de implementarla y la revisión de cada
commit. Todo eso está registrado, con fecha, en `CLAUDE.md` y en `docs/BITACORA_DESARROLLO.md`.

**Medición al cerrar la Entrega 3 (6 de diciembre de 2026)**, con el mismo método (`git blame` sobre la
rama `entrega-3` de cada repositorio):

| Código | Líneas | De commits con `Co-Authored-By` |
|---|---|---|
| Backend, `src/main/java` | 10.732 | 10.732 (100 %) |
| Backend, `src/test/java` | 3.905 | 3.905 (100 %) |
| Frontend, `src` | 5.472 | 5.472 (100 %) |

En el backend, 92 de los 101 commits llevan la línea `Co-Authored-By`; los otros son los mismos de la
Entrega 2 (merges, ediciones del README desde GitHub y el diseño inicial). **El código fuente sigue
siendo 100 % generado con IA.** En la Entrega 3, el equipo aportó la propuesta de la cadena de
producción (Cristian), la decisión de simplificarla, las tres decisiones de diseño (una línea por
compañía, el jugador decide la producción, quitar la carga), la división en hitos, la revisión de cada
commit y la decisión de calibrar con el script (Kevin).
