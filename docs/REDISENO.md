# Rediseño "Anverso / Reverso" — plan de obra

Documento para quien implementa. La verdad de producto está en `PRODUCT.md`; los tokens, los
componentes y **todos los textos finales** están en `DESIGN.md` (si algo de acá contradice a
`DESIGN.md`, gana `DESIGN.md`). Guía de diseño: skill *impeccable* (modo **Operate**, Android).

Cada ítem está marcado **MUST** (se construye ahora, en una sola pasada) o **LATER** (documentado,
no se construye).

Evidencia: no hay emulador. Todo lo visual se verifica con renders de Robolectric + Roborazzi
(`docs/CAPTURAS.md`). El splash, la háptica, los insets reales, el teclado del sistema y la
fluidez **no se pueden verificar acá**: se informan como "sin probar en dispositivo".

## 0. Decisiones (y conflictos entre críticos, resueltos)

| Tema | Decisión | Por qué |
| --- | --- | --- |
| Mundo visual | **Baraja española: Anverso / Reverso** (crítico visual). Se abandona paño verde + dorado + crema que dos críticos pedían conservar | El dueño liberó la estética ("no es necesario que se vea igual"). El paño es el lugar común de la categoría; el mazo sólo es de este juego |
| Claro / oscuro | **Los dos, siguiendo al sistema**. Sin color dinámico | Escena: lámpara de noche y patio de día. Las tintas de los palos tienen significado fijo |
| Tipografía | **Archivo** (una familia) + corte condensado para cifras. Se van Inter y Bricolage | Totales 47 % más altos en el mismo ancho; una familia alcanza en Operate |
| Jugada propia | **"Los palos mandan"**: tinta + glifo + palabra por estado. La libreta es una tabla estándar, no una segunda firma | Operate admite una sola jugada |
| Carga de ronda | **Teclado propio acoplado abajo, sin IME** (crítico de flujo). Se descarta "campos + teclado del sistema + botón fijo" (visual, nativo) | Pulgar, sin saltos de layout, previsualiza quién se pasa, no depende del teclado numérico del fabricante para el signo menos |
| Orden del tablero | **Orden de silla**, fijo. `GameEngine.boardOrder` queda sin uso en la UI | Un solo modelo mental: mesa, carga, reparto y libreta |
| Casillero vacío | **No se puede sumar hasta que todos los activos tengan valor** (antes vacío = 0) | Evita la ronda fantasma de ceros y los corrimientos. "Cerró" es un toque |
| Deshacer | Se vuelve **"Corregir"**: deshace la última ronda y abre la carga con esos puntos ya puestos | Un error de tipeo cuesta: Corregir, tocar la fila, retipear, Sumar. Un Corregir accidental se repara con un toque |
| Dónde viven Corregir y Nueva partida | **Corregir** en la barra inferior, al lado de la acción principal. **Nueva partida** como botón de contorno al pie del scroll. **Sin menú de tres puntos, sin snackbar** | Un `DropdownMenu` es una ventana aparte (rompe arnés y contrato de semántica) y la esquina superior es la peor zona para una mano. El tablero mismo confirma la ronda |
| Modales | **En el mismo árbol de composición**, con anatomía y tokens M3. No `Dialog` / `ModalBottomSheet` | Conserva "con un modal abierto el fondo sale de la semántica" y las capturas |
| Confirmación de partida nueva | Se conserva tal cual, también desde el final | `needsNewGameConfirmation` es del motor; no se cambia comportamiento |
| Quién reparte | Un toque elige y empieza (como hoy). Sin "elegir y confirmar" | No agregar un toque a cada partida |
| Ganador | Campo de oro a sangre + la marca. **Sin lluvia de palos ni trofeo** | Un momento autoral, no un espectáculo; las partículas no se pueden verificar en el arnés |
| Splash | Estático API 24–30, animado ("se da vuelta la carta") API 31+, salida con fundido. **Nunca retenido** | Pedido explícito del dueño; el estado ya carga sincrónico |

Rechazado (no se hace): fileteado, textura de paño o papel, letra manuscrita, cartas ilustradas,
trofeo; lluvia de palos/confeti; pulso infinito de "al borde"; sacudida de error; snackbars;
menú de desborde; "sortear" con animación; aviso "¿93 en una mano?"; exigir que cierre exactamente
uno; `LazyColumn` (rompe los buscadores; hay ≤ 8 filas); `material-icons-extended`;
`material3-adaptive`; subir el BOM de Compose; mover `ERROR_MIN_PLAYERS`.

## 1. Arquitectura de UI

```
app/src/main/java/app/chinchon/anotador/
  MainActivity.kt                 (splash + barras del sistema auto)            REEMPLAZAR
  GameViewModel.kt                (sin cambios de comportamiento)               TOCAR MÍNIMO
  ui/ChinchonApp.kt               (raíz: transición, modales, borrador-semilla) REEMPLAZAR
  ui/Textos.kt                    (TODOS los textos, objeto único)              CREAR
  ui/Puntos.kt                    (formato: total, delta, signo U+2212)         CREAR
  ui/Haptics.kt                   (mapa háptico con retrocompatibilidad)        CREAR
  ui/TestTags.kt                  (ver §8)                                      EDITAR
  ui/theme/Color.kt               (esquemas M3 + ChinchonColors extendidos)     REEMPLAZAR
  ui/theme/Type.kt                (Archivo + escala M3)                         REEMPLAZAR
  ui/theme/Shape.kt               (Shapes + Espacio)                            CREAR
  ui/theme/Motion.kt              (tokens + LocalReduceMotion)                  CREAR
  ui/theme/Theme.kt               (ChinchonTheme(dark = isSystemInDarkTheme())) REEMPLAZAR
  ui/components/PantallaBase.kt   (encabezado / cuerpo / barra inferior)        CREAR
  ui/components/Botones.kt        (envoltorios finos sobre botones M3)          CREAR
  ui/components/Palos.kt          (glifos + PalabraDeEstado)                    CREAR
  ui/components/Marca.kt          (el as de oros, vector)                       CREAR
  ui/components/Modales.kt        (Velo, Hoja, Dialogo en composición)          CREAR
  ui/components/Libreta.kt        (tabla de rondas)                             CREAR
  ui/components/Common.kt, Fields.kt                                            BORRAR
  ui/SetupScreen.kt, DealerPickScreen.kt, FinishedScreen.kt, ReentrySheet.kt,
  ui/ConfirmDialog.kt                                                           REEMPLAZAR
  ui/GameScreen.kt  → ui/game/GameScreen.kt, FilaJugador.kt, TecladoPuntos.kt,
                      EncabezadoPartida.kt, BorradorRonda.kt                    REEMPLAZAR / CREAR
app/src/main/res/
  font/archivo_*.ttf (5)                                                        CREAR (borrar inter_*, bricolage_*)
  drawable/ic_palo_{oro,copa,copa_llena,espada,basto}.xml                       CREAR
  drawable/ic_{deshacer,agregar,quitar,borrar,reloj,desplegar,volver}.xml       CREAR
  drawable/ic_marca.xml, splash_icon.xml ; drawable-v31/splash_icon.xml         CREAR
  drawable/ic_launcher_foreground.xml, ic_launcher_monochrome.xml               REEMPLAZAR
  drawable/ic_cup.xml, ic_card_back.xml, ic_timer.xml                           BORRAR
  values/colors.xml, values-night/colors.xml, values/themes.xml,
  values-night/themes.xml, values-v33/themes.xml, values/ic_launcher_background.xml
licenses/OFL-Archivo.txt (crear) ; OFL-Inter.txt, OFL-BricolageGrotesque.txt (borrar)
core/src/main/kotlin/.../GameEngine.kt  (+3 funciones puras, §7)                AGREGAR
```

Regla de oro del código: fuera de `ui/theme` no hay `Color(0x…)`, ni `.sp`, ni radios sueltos; fuera
de `ui/Textos.kt` no hay literales de texto visibles. Sin dependencias nuevas.

## 2. Pantalla por pantalla

Convenciones: `PantallaBase(encabezado, barraInferior, cuerpo)` = `Column` a pantalla completa
sobre `background`: encabezado fijo (dueño del inset superior), cuerpo `weight(1f)` con
`verticalScroll` (dueño de los laterales), barra inferior fija (dueña de `navigationBars` + `ime`).
Contenido centrado con ancho máximo 600 dp, margen 16 dp (12 dp si el ancho < 360 dp).
"Compacto" = alto < 700 dp, o ancho < 360 dp, o `fontScale ≥ 1.15`.

### 2.1 Jugadores (setup) — MUST

- **Encabezado** (scrollea con el cuerpo, no es fijo): marca `Marca(40.dp)` + "Chinchón" en
  `headlineLarge` en una fila; 24 dp; "¿Quiénes juegan?" `headlineSmall` (heading); 4 dp; ayuda
  `bodyMedium` `onSurfaceVariant`. Sin panel, sin tarjeta: directo sobre el fondo.
- **Lista**: un `OutlinedTextField` por silla (56 dp, 8 dp entre filas), ícono inicial = número de
  silla, marcador "Nombre o apodo", ícono final = `IconButton` quitar (48 dp, `ic_quitar`,
  `onSurfaceVariant`; sólo con > 2 filas; descripción "Quitar a Caro" / "Quitar jugador 3").
  Texto de apoyo cuando el campo tiene 20 caracteres. `KeyboardCapitalization.Words`.
  IME: `Next` pasa al siguiente campo; en el último campo con texto y < 8 filas, `Next` agrega una
  fila y le da foco; con 8 filas o campo vacío, `Done` cierra el teclado.
- **Agregar jugador**: `FilledTonalButton` 48 dp con `ic_agregar`, alineado al inicio; no existe
  con 8.
- **Error** (`setup-error`): debajo de la lista, `bodyMedium` en `error` con glifo copa 16 dp,
  semántica `liveRegion = Assertive`. Texto = `GameEngine.ERROR_MIN_PLAYERS`.
- **Reglas**: 32 dp más abajo, "Cómo se juega" `titleSmall` + párrafo `bodyMedium`
  `onSurfaceVariant`. Al final del scroll.
- **Barra inferior**: `Button` principal "Empezar partida" 56 dp a todo el ancho, con
  `imePadding` (queda visible con el teclado abierto).
- 320 dp / letra grande: todo es una columna; nada que adaptar salvo márgenes de 12 dp. Tablet:
  columna de 600 dp centrada.
- LATER: reordenar sillas (flechas o arrastre); nombres recientes; aviso de nombres repetidos;
  corte por grafemas.

### 2.2 Quién reparte — MUST

- **Encabezado fijo**: fila de 56 dp con `IconButton` `ic_volver` (`dealer-exit`, descripción
  "Volver a los jugadores"). Debajo, en el cuerpo: "¿Quién reparte primero?" `headlineSmall`
  (heading) + ayuda `bodyMedium`.
- **Lista**: una `Surface(surfaceContainerLow, shapes.large)` con una fila por jugador, 64 dp
  (56 dp en compacto), divisores `outlineVariant`: insignia de silla, nombre `titleMedium`, glifo
  espada 24 dp en `espada` al final. `Role.Button`, descripción "Reparte Caro". Tocar elige y
  empieza (háptico `confirm`). Sin chevrones.
- Sin barra inferior. La lista arranca arriba (no se alinea abajo: descartado por raro).
- Atrás del sistema = `dealer-exit` (como hoy).
- LATER: "Sortear".

### 2.3 Partida — MUST (la pantalla que importa)

Una superficie con dos estados: **Mesa** (leer) y **Carga** (anotar). El borrador y el estado
abierto/cerrado viven en `BorradorRonda` (§3).

**Encabezado fijo** (`EncabezadoPartida`, ≈ 76 dp + inset de estado, fondo `background`):

```
Ronda 5                                   [reloj] 03:27
[espada] Reparte Maximiliano Fernánde    Partida 21:38
```

- "Ronda 5": `headlineSmall`, heading, `game-round-label`.
- Reloj de ronda: `ic_reloj` 16 dp + valor `titleSmall` `tnum` (`timer-round`, texto exacto).
- "Reparte" `titleSmall` `onSurfaceVariant` + nombre `titleSmall` en `espada` (`dealer-name`,
  texto exacto = nombre, hasta 2 líneas); glifo espada 16 dp delante.
- "Partida" `bodySmall` `onSurfaceVariant` + valor `bodySmall` `tnum` (`timer-game`, exacto).
- Los valores de reloj siguen leyéndose sólo dentro de su propio `Text` (el tick no recompone la
  pantalla). Con `fontScale ≥ 1.5` o si el nombre no entra, la columna derecha baja a una tercera
  línea. Sin cajas, sin marca, sin botones.

**Cuerpo (scroll)**:

1. **Tabla de jugadores**: una `Surface(surfaceContainerLow, shapes.large)` con una `FilaJugador`
   por jugador **en orden de silla** (`state.players`), incluidos los que están afuera (en su
   silla, no al fondo). Anatomía, estados y niveles de densidad en `DESIGN.md`. `player-card-<id>`
   en la fila; `player-total-<id>` en el `Text` del total (texto exacto = `Puntos.total(n)`).
   Semántica fusionada por fila con la frase completa.
2. **Sólo en Mesa**: 24 dp; **Libreta** plegable (§2.6) si hay rondas (`history-toggle`, 56 dp);
   24 dp; `OutlinedButton` "Nueva partida" (`game-new`, 48 dp, a todo el ancho); 16 dp.

**Barra inferior en Mesa** (`surfaceContainer`, relleno 12 dp, divisor arriba):

```
[ Corregir ]  [        Cargar ronda 5        ]
```

- "Cargar ronda N": `Button` principal 56 dp, `weight(1f)` (`round-open`).
- "Corregir": `FilledTonalButton` 56 dp con `ic_deshacer` + rótulo (`game-undo`, descripción
  "Corregir la ronda N−1"). **No existe sin rondas.** En compacto o ancho < 360 dp es sólo ícono
  (56×56 dp). 8 dp entre ambos.

**Estado Carga**: la barra inferior se reemplaza por el **teclado de puntos**; del cuerpo
desaparecen libreta y "Nueva partida"; cada fila **activa** muestra el casillero
(`score-field-<id>`) entre el nombre y el total, y su línea de estado pasa a ser la
previsualización. La fila activa lleva borde 2 dp `primary` y se trae a la vista
(`BringIntoViewRequester`). Si hay teclado y más de 4 jugadores, la tabla usa el nivel compacto.

Fila en Carga:

```
[3] Sole                          [ +15 ]   88
    [copa] se pasa: 103
```

Teclado (`pad`; alto ≈ 320 dp, 296 dp en compacto):

```
Puntos de Sole                              [Cerrar]
Faltan 2
[ 1 ] [ 2 ] [ 3 ] [ borrar ]
[ 4 ] [ 5 ] [ 6 ] [ Cerró · 0 ]
[ 7 ] [ 8 ] [ 9 ] [ Chinchón · −10 ]
[ +/− ] [ 0 ] [      Siguiente      ]
```

Franja superior de 48 dp: nombre del jugador activo (`titleMedium`, 1 línea) y debajo
`bodySmall` "Faltan N" / "Listo para sumar"; `TextButton` "Cerrar" (`pad-close`). Grilla de 4
columnas iguales, teclas 56 dp (52 dp en compacto), 8 dp de separación, 12 dp de relleno, ancho
máximo 480 dp centrado. La tecla de acción ocupa 2 columnas.

**Adaptación**:

| Caso | Qué cambia |
| --- | --- |
| 412×915, 4 jug. | Mesa: filas 72 dp → todo en una pantalla con libreta plegada. Carga: 76 + 288 + 320 = 684 dp, sin scroll |
| 412×915, 8 jug. | Filas 56 dp: 448 dp. Carga: 76 + 448 + 320 = 844 dp, sin scroll |
| 320×640 | Compacto: filas 56 dp, total `displayMedium`, casillero 60×44, teclas 52 dp. En Carga se ven ≈ 4 filas; la tabla scrollea y sigue al jugador activo. Corregir = sólo ícono |
| Letra 1.3 | Compacto. Rótulos de teclas "Cerró"/"Chinchón" en `labelMedium` si no entran en una línea |
| Letra ≥ 1.5 (2.0) | Fila **apilada**: línea 1 insignia + nombre (hasta 2 líneas); línea 2 estado a la izquierda y, a la derecha, última/casillero + total. Teclas con alto mínimo 56 dp que crece con el texto; el teclado puede ocupar hasta 60 % del alto y el resto scrollea |
| Tablet 800 dp | Columna 600 dp centrada, teclado 480 dp centrado. LATER: dos paneles (tabla a la izquierda, teclado/libreta a la derecha) y captura apaisada 1280×800 |

### 2.4 Reenganche — MUST

Hoja en composición (`reentry-sheet`, `paneTitle`), pegada abajo, alto máximo 90 % de la pantalla.

1. Título `headlineSmall`: "{nombre} se pasó de 100" (uno) / "Se pasaron 3" (varios).
2. Ayuda `bodyLarge` `onSurfaceVariant`, una oración con el objetivo (`pending.target`).
3. Lista con scroll propio (`weight(1f, fill = false)`): por cada pasado, separados por
   divisores, un bloque de 16 dp de relleno vertical: nombre `titleMedium` + "llegó a 105"
   `labelMedium` en `error`; a la derecha (o debajo si ancho < 360 dp o letra ≥ 1.3) el control de
   dos segmentos de 48 dp: "Se engancha" (`reentry-in-<id>`) | "Queda afuera"
   (`reentry-out-<id>`). `selectableGroup` + `Role.RadioButton` + `selected`. Nada preelegido.
4. Pie **fijo** (fuera del scroll), acciones apiladas a todo el ancho: `Button` principal
   "Confirmar ronda" 56 dp (`reentry-confirm`, deshabilitado hasta elegir para todos); debajo,
   mientras esté deshabilitado, `bodySmall` "Falta elegir para Sole" / "Falta elegir para 2";
   `TextButton` "Corregir puntos" 48 dp (`reentry-cancel`) = `cancelPending` → vuelve a la Carga
   con el borrador intacto. Atrás del sistema hace lo mismo.

Elecciones en `rememberSaveable` como hoy. LATER: persistirlas tras matar el proceso.

### 2.5 Confirmación de partida nueva — MUST

Diálogo en composición (`confirm-dialog`), anatomía `AlertDialog`: título, cuerpo, dos
`TextButton` al final: "Seguir jugando" / "Cancelar" (`confirm-cancel`) y "Nueva partida" en
`error` (`confirm-accept`). Apilados si no entran en una línea. Atrás lo cierra. Comportamiento
idéntico al actual (`needsNewGameConfirmation`).

### 2.6 Libreta (historial) — MUST

Encabezado plegable de 56 dp: "Rondas jugadas (4)" `titleSmall` `onSurface` + `ic_desplegar`
(rota 180° en 150 ms), `Role.Button`, `stateDescription` abierto/cerrado. Abierta: una
`Surface(surfaceContainerLow, shapes.large)` con:

- **Margen izquierdo fijo de 48 dp**: número de ronda `labelLarge` + duración `bodySmall` `tnum`.
- **Fila de encabezado**: nombres en orden de silla, `labelMedium`, 1 línea, elipsis
  (descripción = nombre completo).
- **Una fila por ronda**, la más nueva arriba, 48 dp (`history-round-<n>` en la fila completa).
  Celda: delta `bodyMedium` `tnum` centrado ("+38", "0", "−10") y debajo el total corrido
  `bodySmall` `onSurfaceVariant` (de `GameEngine.totalsAfterEachRound`). Estados de celda en
  `DESIGN.md` (afuera, volvió, repartió, no jugaba).
- Ancho de columna = (ancho − 48 dp) / jugadores, mínimo `40.dp × fontScale`. Si no alcanza
  (320 dp con 7–8, letra grande), las columnas scrollean en horizontal con el margen fijo; el
  scroll horizontal no captura el vertical (un solo `horizontalScroll` compartido por encabezado y
  filas).
- Semántica: cada fila de ronda fusiona "Ronda 3, repartió Sole, 3 minutos 27: Caro más 8,
  Nacho más 22, se pasó y volvió con 50, …".
- LATER: fila de totales al pie; lista perezosa para partidas de más de 40 rondas.

### 2.7 Final — MUST

- **Campo del ganador** (encabezado, scrollea con el cuerpo): banda a sangre `oro`, relleno 24 dp
  (+ inset superior), contenido centrado: `Marca(72.dp)`; 12 dp; "Ganó" `titleMedium`; nombre
  `headlineLarge` centrado, hasta 2 líneas, baja a `headlineMedium` si pasa de 14 caracteres
  (`winner-name`, texto exacto = nombre); 4 dp; datos `bodyLarge`. Todo en `onOro`. Las barras del
  sistema toman íconos oscuros mientras el campo está arriba (LATER si complica: se acepta el
  estilo automático).
- **Posiciones**: 24 dp; "Posiciones" `titleSmall` (heading); una `Surface(surfaceContainerLow,
  shapes.large)` con filas de 56 dp en el orden de `GameEngine.standings` (`standing-<pos>`):
  posición `labelLarge` `tnum`, nombre `titleMedium` con nota `bodySmall` debajo ("afuera en la
  ronda 4", "volvió ×1"), total `displaySmall` a la derecha. Primera fila: glifo oro + total en
  `oroTinta`. Filas afuera: glifo copa llena.
- **Libreta** (misma de §2.6), plegada.
- `OutlinedButton` "Nueva partida" (`finished-new`) al pie del scroll.
- **Barra inferior** (misma anatomía que la partida): "Corregir" tonal (`finished-undo`) +
  "Revancha" principal (`finished-rematch`).
- Momento autoral: ver Motion en `DESIGN.md`. Se dispara sólo si la composición vio pasar la fase
  de `PLAYING` a `FINISHED` (bandera en `ChinchonApp`), nunca al abrir ya terminada.

## 3. Carga de ronda en detalle — MUST

### 3.1 Estado: `BorradorRonda`

```kotlin
/** Borrador de la ronda en curso. Sólo UI: el motor no lo conoce. */
@Immutable data class BorradorRonda(
    val ronda: Int,                       // rounds.size + 1 para la que vale
    val valores: Map<String, String>,     // id -> texto ASCII ya pasado por sanitizeScoreInput
    val activo: String?,                  // id del jugador que recibe las teclas
    val abierto: Boolean,                 // teclado visible
)
```

Vive en `ChinchonApp` con `rememberSaveable` (Saver a `Bundle`), no en el ViewModel. Se descarta
cuando `rounds.size + 1 != ronda` (ronda sumada o deshecha), salvo que venga de "Corregir"
(§3.5). Sobrevive a "Corregir puntos" del reenganche, a rotar y a la muerte del proceso iniciada
por el sistema (como el `RoundEntriesSaver` actual).

Reductor **puro** (`BorradorRonda.kt`, testeable en JVM sin Robolectric):

| Evento | Efecto |
| --- | --- |
| `abrir(idInicial?)` | `abierto = true`; `activo` = `idInicial` o el primer activo **sin valor** en orden de silla (o el primero si todos tienen) |
| `cerrar` | `abierto = false`; conserva valores |
| `elegir(id)` | `activo = id` (y abre si estaba cerrado) |
| `digito(d)` | Sobre el activo: `""`/`"0"` → `d`; `"-"`/`"-0"` → `"-d"`; si ya hay 3 cifras → **ignora** (rechazo). No avanza |
| `signo` | `""` → `"-"`; `"-"` → `""`; `"12"` ↔ `"-12"`; `"0"` queda `"0"` |
| `borrar` | Quita el último carácter; `"-"` → `""` |
| `cerro` | valor = `"0"` y `siguiente` |
| `chinchon` | valor = `"-10"` y `siguiente` |
| `siguiente` | `activo` = próximo activo **sin valor** después del actual, dando la vuelta; si no queda ninguno, no se mueve |
| `escribir(id, texto)` | valor = `GameEngine.sanitizeScoreInput(texto)` (camino de accesibilidad / teclado físico / tests) |

"Tiene valor" = el texto contiene al menos un dígito (`"-"` solo no cuenta). `completo` = todos
los jugadores `ACTIVE` tienen valor. `faltan` = cuántos no.

### 3.2 Reglas de foco y avance

- Abrir desde "Cargar ronda N" → primer activo sin valor. Tocar una fila activa (en Mesa o en
  Carga) → abre/elige ese jugador. Tocar una fila afuera no hace nada.
- **Los dígitos nunca avanzan solos** (hay manos de una y de dos cifras; el ritmo mixto corre los
  valores de fila).
- "Cerró" y "Chinchón" escriben y avanzan.
- Tecla de acción: mientras `!completo` dice **"Siguiente"** (`pad-next`) y ejecuta `siguiente`
  (si el activo está vacío igual avanza: es navegación). Cuando `completo`, la misma tecla, en el
  mismo lugar, pasa a **"Sumar ronda N"** en oro (`round-submit`).
- "Cerrar" o Atrás del sistema → `cerrar` (el borrador queda; la Mesa no muestra borradores, y
  "Cargar ronda N" lo retoma).

### 3.3 Validación y prevención de errores

- No existe "sumar con huecos": `round-submit` sólo existe con `completo`. Reemplaza al
  comportamiento "vacío = 0" (cambio consciente de UI; el motor no cambia).
- Tope de 3 cifras por las teclas. Sin decimales por las teclas. El camino `escribir` conserva el
  saneado del motor tal cual (4 cifras, decimal que redondea) para no cambiar lo que ya aceptaba
  un texto pegado o dictado.
- Negativos: tecla "+/−" (cualquier negativo) y "Chinchón" (−10). 0: tecla "0" o "Cerró".
- No se bloquea por valores raros (reglas de la casa). El control es la previsualización.

### 3.4 Previsualización

Para cada activo con valor: `GameEngine.previewRound(state, valoresParseados)` (§7).

- `after ≤ 100`: línea de estado "queda en 99" (`onSurfaceVariant`); si `after == 100`, "justo en
  100" con copa de contorno.
- `after > 100`: fila con fondo `errorContainer`, copa + "se pasa: 107" en `onErrorContainer`.
- El **total grande no cambia** durante la carga (sigue siendo lo confirmado; `player-total-<id>`
  estable). La previsualización lleva `player-preview-<id>`.
- Sin valor: la fila muestra su estado normal de Mesa.

### 3.5 Mapeo al motor

- **Sumar**: `scores = activos.associate { it.id to GameEngine.parseScoreInput(valores[it.id]!!) }`
  → `viewModel.applyRound(scores)`. Si el motor deja `pending`, se muestra la hoja sobre la Carga
  (el teclado queda debajo, fuera de la semántica). Si la ronda se cierra, `rounds.size` cambia →
  el borrador se descarta → Mesa.
- **Corregir puntos** (hoja) / Atrás: `cancelPending()` → Carga con el borrador intacto.
- **Corregir** (barra, partida o final): antes de `viewModel.undo()` se toma
  `state.rounds.last()` y se arma `BorradorRonda(ronda = last.n, valores = last.scores.mapValues
  { it.value.toString() }, activo = primer activo, abierto = true)` como **semilla**; tras el
  `undo` la pantalla de partida abre la Carga con esos puntos. Como está `completo`, la tecla de
  acción ya dice "Sumar ronda N": un Corregir accidental se repara con un toque. Las decisiones de
  reenganche de esa ronda se vuelven a pedir y el reloj de ronda arranca de nuevo (como hoy).
- Háptica según el resultado (ver `DESIGN.md`), en un efecto sobre `(rounds.size, pending != null)`.

### 3.6 Semántica del casillero (accesibilidad y tests)

`score-field-<id>` (sólo en Carga, sólo jugadores activos) expone: `editableText` = valor ASCII,
`setText { escribir(id, it) }`, `insertTextAtCursor { escribir(id, valor + it) }`,
`onClick { elegir(id) }`, `requestFocus { elegir(id) }`, `focused = (activo == id)`,
`contentDescription` "Caro, más 12" / "Caro, sin cargar". Lo que se **ve** en el casillero es
`Puntos.delta(...)` (con U+2212 y signo "+").

## 4. Splash — MUST

Sin dependencias nuevas (`androidx.core:core-splashscreen` 1.2.0; `Theme.SplashScreen` ya es
DayNight). No se usa `setKeepOnScreenCondition`: el estado carga sincrónico y el primer frame ya
es la pantalla correcta.

### 4.1 Recursos

| Recurso | Contenido |
| --- | --- |
| `values/colors.xml` | `fondo` `#EEF0F4`, `tinta_imprenta` `#14213D`, `oro` `#F2C230`, `cartulina` `#FCFCFA` (se van `mesa`, `mesa_2`, `carta`) |
| `values-night/colors.xml` | `fondo` `#0D1422` |
| `drawable/splash_icon.xml` | **Estático** (API 24–30, donde la librería no anima): `<vector>` 288×288 dp, viewport 108: el as de oros (geometría en `DESIGN.md`), inclinado −6° alrededor de (54,54). Todo dentro del círculo de 72 de diámetro |
| `drawable-v31/splash_icon.xml` | `<animated-vector>` con vector `aapt:attr` en línea, **mismo cuadro final** que el estático. "Se da vuelta la carta", 450 ms: grupo `dorso` (pivote 54,54) `scaleX` 1→0 en 0–160 ms (`fast_out_linear_in`); grupo `cara` `scaleX` 0→1 en 160–400 ms (`linear_out_slow_in`); grupo `inclinacion` (envuelve a ambos) `rotation` 0→−6 en 160–450 ms; grupo `oro` escala 0.85→1 en 250–450 ms. Sólo transformaciones de grupo (sin `trimPath` ni morphing), sin rebote, sin bucle |
| `values/themes.xml` | `Theme.Chinchon` padre `android:Theme.Material.Light.NoActionBar`, `windowBackground = @color/fondo`. `Theme.Chinchon.Starting` padre `Theme.SplashScreen`: `windowSplashScreenBackground = @color/fondo`, `windowSplashScreenAnimatedIcon = @drawable/splash_icon`, `windowSplashScreenAnimationDuration = 450`, `postSplashScreenTheme = @style/Theme.Chinchon`. Sin fondo de ícono, sin imagen de marca |
| `values-night/themes.xml` | `Theme.Chinchon` padre `android:Theme.Material.NoActionBar` |
| `values-v33/themes.xml` | `Theme.Chinchon.Starting` + `android:windowSplashScreenBehavior = icon_preferred` |
| Ícono de la app | `ic_launcher_foreground.xml` = el as de oros (misma geometría); `ic_launcher_background` = `#14213D`; `ic_launcher_monochrome.xml` = contorno del naipe + moneda en un color. LATER: regenerar los PNG de `mipmap-*` (API 24–25) y `store/icon-512.png` (no hay generador en el repo: hasta entonces esos dos muestran el ícono viejo) |

API 24–30: fondo + ícono estático, y la salida animada de §4.2. API 31+: ícono animado del
sistema + la misma salida. API 33+: el ícono aparece también en arranques que no vienen del
launcher.

### 4.2 Salida (`MainActivity`)

```kotlin
val splash = installSplashScreen()           // antes de super.onCreate
enableEdgeToEdge(SystemBarStyle.auto(TRANSPARENT, TRANSPARENT), SystemBarStyle.auto(TRANSPARENT, TRANSPARENT))
splash.setOnExitAnimationListener { provider -> … }
```

- Si `ANIMATOR_DURATION_SCALE == 0` → `provider.remove()` directo.
- Espera: `restante = iconAnimationStartMillis + iconAnimationDurationMillis − uptimeMillis()`,
  acotado a 0..300 ms **sólo si la fase es SETUP**; en cualquier otra fase (partida restaurada)
  es 0. En API < 31 da 0.
- Vista del splash: `alpha → 0`, 220 ms, retardo `restante`, `PathInterpolator(0.3f, 0f, 0.8f,
  0.15f)`; al terminar, `remove()`.
- Ícono (`runCatching { provider.iconView }.getOrNull()`): escala a 0.92 y sube 24 dp en los
  mismos 220 ms.
- Seguro: `view.postDelayed({ remove() }, restante + 500)` con bandera para llamar `remove()` una
  sola vez. El splash nunca puede quedar pegado.
- Presupuesto: 220 ms al retomar una partida; como mucho 520 ms en el primer arranque.
- El primer frame de Compose usa `background` = `@color/fondo`: no hay salto de color.

### 4.3 Verificación posible acá

Test Robolectric `SplashResourcesTest`: `splash_icon` infla en SDK 36 y es
`AnimatedVectorDrawable`; en SDK 30 es `VectorDrawable`; el tema de la Activity después de
`onCreate` es `Theme.Chinchon`; `@color/fondo` resuelve distinto en `night` / `notnight`.
El aspecto y los tiempos reales quedan **sin probar en dispositivo** (una pasada por banda de API:
24–30, 31–32, 33+).

## 5. Tema, tipografía y fuentes — MUST

- `ChinchonTheme(dark: Boolean = isSystemInDarkTheme())` → `darkColorScheme(...)` /
  `lightColorScheme(...)` con **todos** los roles de `DESIGN.md` + `LocalChinchonColors` +
  `Typography` + `Shapes`. Comentario: sin color dinámico, a propósito.
- Fuentes: instanciar con fontTools desde `Archivo[wdth,wght].ttf` (copia local de Google Fonts
  en `/tmp/claude-0/s/918906185919/scratchpad/fonts/`; fontTools 4.69 ya está instalado):
  `fonttools varLib.instancer "Archivo[wdth,wght].ttf" wdth=100 wght=400 -o archivo_regular.ttf`,
  ídem 500, 600, 800, y `wdth=70 wght=800 -o archivo_cifra_extrabold.ttf`. Fijar el nombre de
  familia de la instancia condensada ("Archivo Cifra") para que no choque con las otras. Verificar
  después de instanciar: `tnum` presente, U+2212 presente, avance del dígito ≈ 0.47 em.
  Agregar `licenses/OFL-Archivo.txt` (texto de la OFL con el copyright de Omnibus-Type) y
  actualizar cualquier mención de licencias en `docs/`.
  **Plan B** si la instancia falla: `wdth=75` (medido: 0.497 em) y `displayLarge` a 42 sp.
- `ContrastTest` (JVM puro): recorre los pares on/contenedor de ambos esquemas y los extendidos y
  exige ≥ 4.5 (texto) y ≥ 3.0 (`outline`, `basto`/`copa` sobre `surfaceContainerHighest`).

## 6. Movimiento y háptica — MUST

Según `DESIGN.md` → Motion. Notas de obra:

- `LocalReduceMotion` se provee en `ChinchonApp`; se recalcula en `ON_RESUME`.
- Cambio de pantalla: `AnimatedContent(targetState = state, contentKey = { pantallaDe(it) })` con
  *fade-through*; el estado completo viaja como `targetState` para que la pantalla que sale siga
  dibujando su estado viejo. La pantalla que sale va con `clearAndSetSemantics {}` y sin toques.
  Con reducir movimiento: `EnterTransition.None togetherWith ExitTransition.None`.
  **Válvula**: si `AnimatedContent` desestabiliza `PersistenceFlowTest` (estado `rememberSaveable`)
  o duplica etiquetas en reposo, se vuelve al `when` directo y se anota en el informe.
- Total: `animateIntAsState(total, tween(450, easing = Settle))` en el **mismo** `Text` de
  `player-total-<id>` (texto exacto en reposo). La raya usa la misma especificación.
- Se elimina el pulso infinito, el `blur`, `softShadow`, el degradado y el desplazamiento de 1 px.
- LATER: tiras de fotogramas de movimiento (0/100/250/450 ms); gesto de atrás predictivo en la
  hoja; `enableOnBackInvokedCallback` (puede alterar `appHandlesBack()` del arnés: verificar antes).

## 7. Funciones puras nuevas en `:core` — MUST

Se **agregan** a `GameEngine`; ninguna función existente cambia. `./gradlew :core:test` sigue
verde (130 tests + los nuevos). El oráculo de paridad no las toca.

```kotlin
data class RoundPreview(val playerId: String, val before: Int, val delta: Int, val after: Int, val busts: Boolean)

/** Qué pasaría con cada jugador ACTIVO que tenga puntos en [scores], en orden de silla. No decide reenganches. */
fun previewRound(s: GameState, scores: Map<String, Int>): List<RoundPreview>

/** Total de cada jugador al terminar cada ronda (ya resueltos reenganches y afueras). Tamaño = rounds.size. */
fun totalsAfterEachRound(s: GameState): List<Map<String, Int>>

/** Para cada jugador que hoy está afuera: número de la ronda en la que quedó afuera definitivamente. */
fun eliminationRounds(s: GameState): Map<String, Int>
```

Tests (`GameEngineHelpersTest`):

- `previewRound`: mapa vacío → lista vacía; ignora ids desconocidos y jugadores `OUT`; 100 justo no
  se pasa y 101 sí; delta negativo; suma saturada cerca de `Int.MAX_VALUE` (misma
  `saturatingAdd` que `applyRound`); fuera de `PLAYING` o sin repartidor → lista vacía.
  **Propiedad** (200 estados/puntajes con semilla fija): `after` coincide con el total "de
  trabajo" que calcula `applyRound` (`pending.working` si hay pendiente; si no, `before + delta`
  contra `rounds.last().before`) y `{busts}` coincide con `pending.bustees` o con `outs` de la
  ronda cerrada.
- `totalsAfterEachRound`: tamaño = `rounds.size`; el elemento `i` es igual a los totales de
  `rounds[i+1].before` y el último a los de `players`; un reenganchado figura con el objetivo; tras
  `undo` pierde el último; partida sin rondas → lista vacía.
- `eliminationRounds`: activos y nunca-afuera no figuran; uno que se reenganchó en la ronda 2 y
  quedó afuera en la 4 → 4; tras `undo` de la ronda que lo dejó afuera ya no figura; partida
  terminada: todos menos el ganador figuran.

## 8. Contrato de etiquetas y migración de tests — MUST

Ningún test se borra para que pase. Cada cambio de expectativa queda escrito acá y en
`docs/CAPTURAS.md`.

### 8.1 Etiquetas

| Etiqueta | Estado | Nota |
| --- | --- | --- |
| `setup-*`, `dealer-*`, `game-screen`, `game-round-label`, `timer-game`, `timer-round`, `dealer-name`, `player-card-<id>`, `history-toggle`, `history-round-<n>`, `reentry-*`, `confirm-*`, `finished-*`, `winner-name`, `standing-<pos>` | **Se conservan** en el elemento que cumple la misma función | `game-round-label` pasa del panel de carga al encabezado |
| `player-total-<id>` | Se conserva | El texto ahora es `Puntos.total(n)`: los negativos llevan U+2212 ("−10") |
| `game-undo` | Se conserva; **cambia de efecto**: deshace y abre la carga con los puntos de esa ronda | Sigue sin existir sin rondas |
| `finished-undo` | Ídem desde el final | |
| `game-new` | Se conserva; ahora al pie del scroll | `tap()` con `performScrollTo` sigue sirviendo |
| `score-field-<id>` | Se conserva; **sólo existe con el teclado abierto** | Texto editable por semántica (§3.6) |
| `round-submit` | Se conserva; **sólo existe con el borrador completo** | Es la tecla de acción |
| `quick-zero-<id>`, `quick-chinchon-<id>` | **Se eliminan** | Reemplazo: elegir la fila + `pad-zero` / `pad-chinchon` |
| `round-open` | **Nueva** | "Cargar ronda N" |
| `pad`, `pad-close`, `pad-next`, `pad-digit-<0..9>`, `pad-sign`, `pad-back`, `pad-zero`, `pad-chinchon` | **Nuevas** | |
| `player-preview-<id>` | **Nueva** | Línea de previsualización |

### 8.2 Ayudantes de test (`testing/Ui.kt`, `flow/AppFlowTest.kt`)

- `tap(tag)`: hacer `performScrollTo()` **sólo si** el nodo tiene un ancestro con scroll (los
  botones de las barras fijas no lo tienen y `performScrollTo` lanza). Documentarlo.
- `openPad()`: si existe `round-open`, tocarlo.
- `typeScore(id, texto)`: `openPad()` + `performTextReplacement`/`performTextInput` sobre
  `score-field-<id>` (camino semántico).
- `quick(id, PadKey.CERRO | CHINCHON)`: `openPad()`, tocar `score-field-<id>`, tocar la tecla.
- `playRound(vararg pares)`: `openPad()`; para **cada jugador activo** escribe el valor dado o
  `"0"` explícito (reemplazando lo que hubiera: tras "Corregir" hay valores precargados); avanza
  el reloj; toca `round-submit`.
- `assertTotal(id, n)`: compara contra `Puntos.total(n)`.
- `assertNoScoreField(id)`: `openPad()` y después `assertNoTag` (si no, la afirmación sería trivial
  con el teclado cerrado).

### 8.3 Tests cuyo significado cambia (migración consciente)

| Test | Antes | Ahora |
| --- | --- | --- |
| `ScoreEntryFlowTest.teclado_siguiente_pasaAlProximoJugador_y_listo_sumaLaRonda` | Acciones del IME | `pad-next` avanza al próximo sin valor (`focused`); con todo cargado existe `round-submit` y suma |
| `…casilleroVacio_cuentaComoCero` | Vacío = 0 | **Renombrar** `casilleroVacio_noDejaSumar`: con un valor de tres no existe `round-submit` y nada se guarda; al completar con "Cerró" los otros dos, suma y guarda `{p0=0, p1=25, p2=0}` |
| `…loTipeado_seLimpia_letrasAfuera_decimalRedondea` | Sobre el campo de texto | Igual, por el camino semántico (`escribir` usa el mismo `sanitizeScoreInput`). Se agrega un caso: por teclas, el 4.º dígito se ignora |
| `…botonRapido_reemplazaLoTipeado_y_dejaElFocoEnEseCasillero` | El foco queda en el mismo casillero | **Renombrar** `…_y_avanzaAlSiguienteSinCargar`: "Cerró" reemplaza lo tipeado y el foco pasa al próximo sin valor |
| `…negativoTipeado_resta` | Texto "-10" | Igual por semántica + caso nuevo por teclas (`1`,`0`,`+/−`) |
| `FullMatchFlowTest`, `PersistenceFlowTest` (usos de `quick-*`, `game-undo`) | — | Usan `quick(...)`; después de `game-undo` se afirma además que el teclado quedó abierto con los puntos de la ronda deshecha |
| `PersistenceFlowTest.enPartida_recrearLaActivity_conservaTablero_y_loTipeado` | Campos de texto | Borrador (valores + teclado abierto + jugador activo) tras recrear |
| `BackButtonFlowTest` | — | Caso nuevo: con el teclado abierto, Atrás lo cierra y conserva el borrador; con el teclado cerrado la app sigue sin atajar Atrás |
| `SetupValidationFlowTest.ochoJugadores…` | Casilleros siempre presentes | `openPad()` antes de afirmar los 8 casilleros |

Tests nuevos: `BorradorRondaTest` (reductor, JVM puro), `ContrastTest`, `SplashResourcesTest`,
`GameEngineHelpersTest`, y `TouchTargetTest` (recorre los nodos con `OnClick` de cada pantalla en
`PHONE` y `SMALL` y exige ≥ 48×48 dp).

## 9. Catálogo de capturas — MUST

- Salida en `screenshots/current/`. **`screenshots/baseline/` no se toca.**
- `Device` gana `night: Boolean` (calificador `night`/`notnight`). Dispositivos:

| Carpeta | Pantalla | Estados |
| --- | --- | --- |
| `phone-412x915/` | Principal, **oscuro** | Todos |
| `phone-light-412x915/` | Principal, **claro** (nuevo) | Todos |
| `small-320x640/` | Oscuro | Todos |
| `font130-360x800/` | Oscuro, letra 1.3 | Todos |
| `font200-360x800/` | Oscuro, letra 2.0 (nuevo) | Todos |
| `tablet-800x1280/` | Oscuro | Todos |
| `phone-ime-412x595/` | Teclado del sistema (aprox.) | Sólo 05 (el 12 ya no usa IME: `typing = false`) |

- Estados existentes 01–24: conservan número y nombre. Cambian sus `arrange`: 12 abre el teclado y
  carga `7`, Chinchón y `12`; 13/14 abren la libreta; 20 activa `game-new`.
- Estados nuevos, **al final**:

| nn | Estado | Qué muestra |
| --- | --- | --- |
| 25 | `game-pad-open-empty` | Ronda 5 de 4 jugadores, teclado recién abierto, primer jugador activo, "Faltan 3" |
| 26 | `game-pad-preview-bust` | Valores cargados con uno que se pasa (Sole 88 + 15): fila roja "se pasa: 103" |
| 27 | `game-pad-complete` | Todos con valor: tecla "Sumar ronda 5" en oro, "Listo para sumar" |
| 28 | `game-pad-8-players` | 8 jugadores, activo el sexto: la tabla siguió al jugador |
| 29 | `game-after-corregir` | Tras `game-undo`: teclado abierto con la ronda anterior precargada |
| 30 | `finished-history-open` | Final con la libreta abierta |
| 31 | `setup-name-limit` | Nombre de 20 letras con su texto de apoyo |
| 32 | `reentry-1-chosen-out` | Segmento "Queda afuera" elegido (color copa) |

- Captura aparte `glifos` (test `GlyphSheetTest`, sin Activity): los cinco glifos de palo y la
  marca a 16 / 24 / 96 dp, en claro y oscuro. Se mira **antes** de cablear los glifos.
- Actualizar `docs/CAPTURAS.md` (dispositivos, estados, etiquetas, límite 7 "tema claro/oscuro",
  tipografías reales = Archivo).

## 10. Orden de trabajo

Una invocación de Gradle por vez. Después de cada bloque: `./gradlew :core:test` o
`:app:testDebugUnitTest` según corresponda.

1. **MUST `:core`** — `previewRound`, `totalsAfterEachRound`, `eliminationRounds` + tests. Verde.
2. **MUST Tema** — fuentes Archivo (instanciar, licencias), `Color.kt`, `Type.kt`, `Shape.kt`,
   `Motion.kt`, `Theme.kt`, `ContrastTest`. Recursos de color/tema día-noche.
3. **MUST Glifos y marca** — vectores, `Palos.kt`, `Marca.kt`, `GlyphSheetTest`; mirar la captura
   `glifos` y corregir trazos.
4. **MUST Piezas** — `Textos.kt`, `Puntos.kt`, `Haptics.kt`, `PantallaBase`, `Botones`, `Modales`.
5. **MUST Partida** — `BorradorRonda` + `BorradorRondaTest`; `EncabezadoPartida`, `FilaJugador`,
   `TecladoPuntos`, `GameScreen` (Mesa/Carga), "Corregir" con semilla en `ChinchonApp`.
6. **MUST Hoja de reenganche y diálogo**.
7. **MUST Libreta**.
8. **MUST Jugadores, Quién reparte, Final** (incluye el campo del ganador y su momento).
9. **MUST Splash e ícono** — drawables, temas, `MainActivity`, `SplashResourcesTest`.
10. **MUST Movimiento** — transición de pantallas, rodado de totales, teclado/hoja, reducir
    movimiento.
11. **MUST Tests** — migrar ayudantes y flujos (§8), `TouchTargetTest`; todo verde.
12. **MUST Capturas** — `Device` (claro, letra 2.0), estados 25–32; regenerar en
    `screenshots/current/`; **abrir y mirar** oscuro, claro, 320 dp, 1.3, 2.0 y tablet; corregir
    recortes y contrastes; actualizar `docs/CAPTURAS.md`.
13. **MUST Cierre** — `./gradlew :core:test :app:testDebugUnitTest :app:assembleDebug`; borrar
    código y recursos muertos (`ChinchonColors` viejo, fuentes, `ic_cup`, `Common.kt`); informe
    que diga qué es render JVM y qué quedó sin probar en dispositivo.

### LATER (documentado, no se construye)

- Dos paneles en ≥ 600 dp y captura apaisada de tablet.
- Reordenar sillas en el setup; nombres recientes; aviso de nombres repetidos; corte por grafemas.
- "Sortear" quién reparte.
- Persistir las elecciones de reenganche tras matar el proceso.
- Excluir la partida del backup (`dataExtractionRules`) — decisión del dueño.
- `enableOnBackInvokedCallback` + atrás predictivo en la hoja.
- Soltar `keepScreenOn` tras 20 min sin actividad.
- Teclas del teclado físico (dígitos, Enter, Retroceso) en la carga.
- PNG heredados del ícono (API 24–25) y gráficos de `store/`.
- Mover los textos a `strings.xml` con plurales.
- Tiras de fotogramas de movimiento; dispositivo con insets falsos en el arnés.
- `assembleRelease` + prueba de humo minificada en la verificación.
