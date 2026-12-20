# Capturas y tests de UI de `:app`

Todo corre en la JVM con **Robolectric** (gráficos nativos) y **Roborazzi**: no hace falta
emulador ni teléfono. Las capturas son renders de Compose hechos por Robolectric,
**no** fotos de un dispositivo real.

## Un solo comando

```bash
# Todo: tests del motor + flujos de UI + catálogo de capturas + APK debug
./gradlew :core:test :app:testDebugUnitTest :app:assembleDebug

# Sólo regenerar las capturas (quedan en screenshots/current/)
./gradlew :app:testDebugUnitTest --tests '*ScreenshotCatalog*'

# Elegir la carpeta de salida (relativa a la raíz del proyecto, o absoluta)
./gradlew :app:testDebugUnitTest --tests '*ScreenshotCatalog*' -Pshots.dir=screenshots/current

# Sólo los flujos de comportamiento
./gradlew :app:testDebugUnitTest --tests '*.flow.*'
```

- `shots.dir` vale `screenshots/current` por defecto.
- `screenshots/baseline/` es la foto de la app **antes del rediseño** (port fiel de la web).
  No la pises: el catálogo de hoy ya no es comparable estado por estado con esa carpeta.
- `screenshots/current/` es la app rediseñada ("Anverso / Reverso", ver `DESIGN.md`).
- La tarea de tests nunca queda "up-to-date" ni sale de la caché de build (las capturas son un
  efecto lateral fuera de `build/`), así que el comando siempre vuelve a renderizar.
- Dos corridas seguidas dan PNG idénticos byte a byte: se pueden comparar con `cmp` / `diff -r`.
- La primera corrida baja de Maven Central el runtime de Android 16 de Robolectric (~220 MB, queda en `~/.m2`).

## Dónde está cada cosa

| Qué | Dónde |
| --- | --- |
| Catálogo de capturas | `app/src/test/java/app/chinchon/anotador/shots/ScreenshotCatalogTest.kt` |
| Hoja de glifos y marca | `app/src/test/java/app/chinchon/anotador/shots/GlyphSheetTest.kt` → `screenshots/current/glifos/` |
| Tests de UI sin flujo (borrador, contraste, splash, zonas de toque) | `app/src/test/java/app/chinchon/anotador/ui/` |
| Flujos de comportamiento | `app/src/test/java/app/chinchon/anotador/flow/` |
| Partidas de ejemplo (hechas con el motor real) | `app/src/test/java/app/chinchon/anotador/testing/Fixtures.kt` |
| Pantallas simuladas | `app/src/test/java/app/chinchon/anotador/testing/Device.kt` |
| Entorno (reloj, partida guardada, pantalla) | `app/src/test/java/app/chinchon/anotador/testing/AppHarness.kt` |
| Buscadores por etiqueta | `app/src/test/java/app/chinchon/anotador/testing/Ui.kt` |
| Etiquetas de test (producción) | `app/src/main/java/app/chinchon/anotador/ui/TestTags.kt` |
| Reloj inyectable (producción) | `app/src/main/java/app/chinchon/anotador/AppClock.kt` |
| Generador de los PNG de la marca (íconos `mipmap-*` de API 24–25, `store/icon-512.png`, `store/feature-graphic-1024x500.png`) | `tools/marca/marca.py` (Python + Pillow): `python3 tools/marca/marca.py .` desde la raíz |

Versiones (en `gradle/libs.versions.toml`): Robolectric 4.18.1 (`sdk=36` fijado en
`app/src/test/resources/robolectric.properties`), Roborazzi 1.82.0, androidx.test core 1.7.0 /
ext.junit 1.3.0 / espresso 3.7.0, `ui-test-junit4` y `ui-test-manifest` del BOM de Compose.
Ninguna sube las versiones de AndroidX/Compose de la app.

## Cómo se arma cada captura

Cada captura abre la **app real** (`MainActivity` + `GameViewModel` + SharedPreferences) con una
partida guardada que se construyó llamando a `GameEngine` con marcas de tiempo fijas
(`Fixtures`). No hay UI de mentira ni estados armados a mano. Para llegar a estados de pantalla
(error del setup, hoja abierta, anotador desplegado, teclado de puntos con valores) el test toca
la app por semántica.

- El reloj de la app se fija con `AppClock.setForTest`: "Ronda" marca siempre `03:27` (salvo donde
  se indica) y "Partida" lo que corresponda a esa partida.
- El reloj de Compose va en manual y se avanza de a 1400 ms después de abrir y después de cada
  toque: más que la animación más larga de la app (450 ms), así cada captura cae con el cambio de
  pantalla, el teclado de puntos, la hoja y los totales ya asentados. La app no tiene animaciones
  en bucle.
- Si la pantalla (o el modal) tiene más contenido debajo, se agregan `…~p2.png`, `…~p3.png`
  scrolleando 85 % de la altura visible cada vez.

### Pantallas (`Device`)

| Carpeta | Pantalla |
| --- | --- |
| `phone-412x915/` | **Principal.** 412×915 dp, densidad 2.625 (1081×2402 px), esquema oscuro (Reverso) |
| `phone-light-412x915/` | El mismo teléfono con el esquema claro (Anverso) |
| `small-320x640/` | Teléfono chico, 320×640 dp, densidad 2 |
| `font130-360x800/` | 360×800 dp, densidad 3, letra del sistema al 130 % |
| `font200-360x800/` | 360×800 dp, densidad 3, letra del sistema al 200 % (el máximo de Android) |
| `tablet-800x1280/` | Tablet vertical, 800×1280 dp, densidad 1.5 |
| `phone-ime-412x595/` | Principal **con el teclado del sistema abierto** (aproximación, ver límites). Sólo el estado donde se usa ese teclado: los nombres del setup (05). La carga de puntos usa el teclado propio de la app y no necesita esta aproximación |
| `glifos/` | No es una pantalla: `glifos-oscuro.png` y `glifos-claro.png`, los cinco glifos de palo a 16/24/96 dp (en gris y con su tinta), las palabras de estado, los íconos utilitarios y la marca en todos sus tamaños |

Todas salvo `phone-light` se capturan en oscuro (`night`); la app sigue al sistema y no usa color
dinámico.

### Estados (`<nn>-<estado>.png`)

| nn | Estado | Qué muestra |
| --- | --- | --- |
| 01 | `setup-empty` | Primer arranque, dos casilleros vacíos |
| 02 | `setup-error` | "Empezar partida" sin nombres: mensaje con copa |
| 03 | `setup-4-names` | Caro, Nacho, Maximiliano Fernánde(z), Sole; aviso "Hasta 20 letras" bajo el nombre que llegó al tope |
| 04 | `setup-8-names` | Mesa llena: ya no está "Agregar jugador" |
| 05 | `setup-typing-focused` | Tipeando el segundo nombre (campo con foco) |
| 06 | `dealer-pick-4` | ¿Quién reparte primero? con 4 |
| 07 | `dealer-pick-8` | Ídem con 8 |
| 08 | `game-round1-empty` | Mesa, ronda 1, todo en cero, sin "Corregir" ni anotador; reloj de ronda `00:42` |
| 09 | `game-2-players-negative-total` | Mano a mano; Caro en −10 tras un chinchón |
| 10 | `game-mid-leader-risk-out-reentry` | Mesa, ronda 5: puntera (15, oro), dos al borde (87 que volvió ×1, 88; filas en rojo copa), uno afuera (107), último delta en cada fila |
| 11 | `game-8-players` | 8 jugadores, ronda 3 (filas compactas) |
| 12 | `game-entry-typed` | Carga: `7`, `−10` con la tecla "Chinchón" y `12`; previsualización "queda en…" / "justo en 100"; la tecla de acción ya dice "Sumar ronda 5" |
| 13 | `game-history-open` | Anotador desplegado: quién repartió (espada), duración, reenganche (verde) y afuera (rojo) |
| 14 | `game-8-players-history-open` | Anotador con 8 columnas |
| 15 | `game-long-match-timer` | Relojes de más de una hora (`h:mm:ss`) |
| 16 | `reentry-1-none-chosen` | Hoja de reenganche, 1 pasado, nada elegido ("Confirmar ronda" deshabilitado + qué falta) |
| 17 | `reentry-1-chosen-in` | Ídem con "Se engancha" elegido |
| 18 | `reentry-3-none-chosen` | 3 pasados, nada elegido |
| 19 | `reentry-3-all-chosen` | 3 pasados, todos elegidos (dos vuelven, uno afuera) |
| 20 | `confirm-new-game` | Confirmación de "Nueva partida" sobre la partida |
| 21 | `confirm-new-game-from-finished` | La misma confirmación sobre la pantalla final |
| 22 | `finished-normal` | Final de 4 jugadores: campo de oro del ganador + posiciones |
| 23 | `finished-long-winner-name` | Gana "Maximiliano Fernánde" |
| 24 | `finished-8-players` | Posiciones con 8 |
| 25 | `game-pad-open-empty` | Carga recién abierta: teclado de puntos, primer jugador activo, "Faltan 3" |
| 26 | `game-pad-preview-bust` | Carga con previsualización "se pasa: 103" y otro jugador activo |
| 27 | `game-pad-complete` | Carga completa por el camino semántico |
| 28 | `game-pad-8-players` | Carga con 8 jugadores: la tabla sigue al jugador activo |
| 29 | `game-after-corregir` | Después de "Corregir": ronda deshecha, teclado abierto con sus puntos, "Sumar ronda 4" lista |
| 30 | `finished-history-open` | Final con el anotador desplegado |
| 31 | `setup-name-limit` | Setup con un nombre de exactamente 20 letras |
| 32 | `reentry-1-chosen-out` | Hoja de reenganche con "Queda afuera" elegido |

Para agregar un estado: sumarlo **al final** de `SHOTS` (así no se renumeran los anteriores).

### Nombres de prueba

"Maximiliano Fernández" tiene 21 letras y la app corta los nombres en 20 (`GameEngine.MAX_NAME_LENGTH`,
igual que el `maxlength` de la web), así que en todas las capturas aparece como
"Maximiliano Fernánde". No es un error del render: es lo que hace la app hoy.
"María de los Ángeles" tiene exactamente 20.

## Límites del render (no reportarlos como bugs de la app)

Lo que **sí** es real: tipografías (Archivo y "Archivo Cifra" desde `res/font`), colores de los dos
esquemas, formas, vectores (glifos de palo y marca), el velo detrás de la hoja y del diálogo, el
corte de texto y el reflujo con letra grande.

Lo que **no** se ve o difiere de un teléfono:

1. **Sin barras del sistema ni recortes.** Robolectric reporta insets en cero: no hay barra de
   estado, barra de gestos ni notch. En un teléfono el contenido arranca ~24–48 dp más abajo y
   termina antes. Los márgenes contra los bordes superior e inferior de las capturas no son los reales.
2. **Sin teclado.** El IME no se dibuja ni genera insets. `phone-ime-412x595` lo aproxima
   achicando la ventana a lo que deja libre un teclado de ~320 dp (equivalente a `adjustResize`),
   pero no muestra el teclado, ni su tipo (numérico / texto), ni la tecla de acción.
3. **Animaciones congeladas.** Cada captura es un instante fijo, con todo asentado: no se ve el
   cambio de pantalla, la entrada de la hoja o del teclado de puntos, el total rodando, el momento
   del ganador ni el ripple. Tampoco se siente la háptica.
4. **Sin splash.** La pantalla de inicio la dibuja el sistema antes del primer frame; Robolectric
   no la renderiza ni corre su animación ("se da vuelta la carta", `drawable-v31/splash_icon.xml`)
   ni la salida. `SplashResourcesTest` sólo verifica que los recursos resuelven bien en cada API y
   que la Activity queda con el tema de la app. Hay que mirarla en un dispositivo.
5. **Sombras aproximadas.** Se renderiza por hardware (`robolectric.pixelCopyRenderMode=hardware`),
   pero la luz que usa Robolectric no es la de un dispositivo: la forma y la intensidad de las
   sombras pueden variar un poco.
6. **Suavizado de texto.** El rasterizado es el de Skia en la JVM de escritorio: el hinting y el
   subpíxel pueden diferir mínimamente del de un panel real. Los anchos de texto sí son correctos.
7. **Tema claro/oscuro**: la app sigue al sistema con su propia paleta (sin colores dinámicos).
   El catálogo fuerza `night` o `notnight` por calificador; el cambio en caliente entre uno y otro
   y el color de los íconos de las barras del sistema no se ven acá.
8. **Foco inicial.** Sin "modo táctil", Robolectric le da foco al primer elemento enfocable al
   abrir; puede aparecer un indicador de foco que en un teléfono táctil no se ve.

## Tests de comportamiento (`flow/`)

Manejan la app real por semántica y afirman **comportamiento y estado guardado**, nunca
posiciones, tamaños ni colores. Son la red de regresión del rediseño.

| Clase | Qué cubre |
| --- | --- |
| `FullMatchFlowTest` | Partida completa: nombres → empezar → quién reparte → cargar rondas con el teclado de puntos (casilleros, "Cerró" y "Chinchón") → uno se pasa y se reengancha → otro se pasa y queda afuera → final → corregir desde el final (reabre la carga con esos puntos) → terminar otra vez → revancha → nueva partida con confirmación. Además: corregir en partida (y repararlo con un toque), final con varios pasados a la vez, anotador, relojes |
| `PersistenceFlowTest` | Recrear la Activity y "matar el proceso" (Activity + ViewModel nuevos) en setup, quién reparte, mitad de partida (incluido el borrador: valores, teclado abierto y jugador activo), reenganche pendiente, confirmación abierta y final; datos guardados rotos |
| `BackButtonFlowTest` | Atrás en quién reparte, con el teclado de puntos abierto (lo cierra y conserva el borrador), en la hoja de reenganche, en la confirmación (sobre partida y sobre final), y dónde la app **no** lo ataja |
| `SetupValidationFlowTest` | Menos de 2 nombres → error; tope de 8 oculta "Agregar jugador"; quitar; recorte a 20 caracteres; partida de 8 |
| `ScoreEntryFlowTest` | Abrir/cerrar la carga, tocar una fila, "Siguiente" (saltea cargados y da la vuelta), no se puede sumar con un casillero vacío ni con un "−" solo, negativos por teclas y tipeados, limpieza y redondeo de lo tipeado, tope de 3 cifras por teclas y borrar, teclas rápidas, previsualización ("queda en", "justo en 100", "se pasa"), 100 justo no es pasarse, varios pasados |

Fuera de `flow/`, en `app/src/test/.../ui/`:

| Clase | Qué cubre |
| --- | --- |
| `game/BorradorRondaTest` | El reductor puro del borrador de ronda (JVM, sin Android): abrir, dígitos, signo, borrar, "Cerró"/"Chinchón", siguiente, completo/faltan, saneado |
| `ContrastTest` | Contraste WCAG de los pares de color que la UI usa, en los dos esquemas (texto ≥ 4.5:1; contornos ≥ 3:1) |
| `SplashResourcesTest` | Ícono del splash animado en API 31+ y estático antes; fondo de ventana claro/oscuro; tema de la Activity después de `onCreate` |
| `TouchTargetTest` | Todo lo que tiene `OnClick` mide ≥ 48×48 dp, pantalla por pantalla, en el teléfono principal, 320 dp y letra al 130 % |

Notas:

- **"Matar el proceso"** = cerrar la Activity y abrir otra: ViewModel nuevo que sólo tiene lo que
  quedó en SharedPreferences. No reinicia la JVM ni verifica el `fsync` a disco.
- **Atrás sin nadie que lo ataje**: en Android 12+ el sistema manda la app al fondo (no la destruye).
  Los tests afirman que la app no registra ningún callback en esas pantallas y que la partida
  sigue guardada, no que la Activity se cierre.
- Los flujos corren con las animaciones del sistema en 0 ("quitar animaciones"): la app pasa todas
  sus transiciones a corte instantáneo y cada afirmación ve el estado final.
- **Ya no existe "vacío = 0"**: una ronda sólo se puede sumar cuando todos los jugadores en juego
  tienen valor. Los ayudantes de `AppFlowTest` (`playRound`) cargan un `0` explícito a quien no
  se nombre.
- Hay dos caminos para cargar un casillero y los dos están probados: las teclas del teclado de
  puntos (`pad-digit-<d>`, tope de 3 cifras) y el camino semántico `setText` / inserción sobre
  `score-field-<id>` (TalkBack, dictado, teclado físico; conserva el saneado del motor, 4 cifras).
- `AppEnvironmentRule` resetea por reflexión `AndroidViewModelFactory._instance`: ese estático
  guarda la primera `Application` y, como cada test de Robolectric crea una nueva, sin el reset el
  ViewModel leería las preferencias de otro test. Es un artefacto del entorno de test.

## Etiquetas de test (`TestTags`)

El rediseño puede cambiar textos, estructura y estilo, pero **tiene que conservar estas
etiquetas** en el elemento que cumple la misma función (o migrarlas a conciencia, actualizando
`TestTags.kt`, los tests y esta lista). Los ids de jugador son `p0`, `p1`, … en orden de silla.

Los buscadores de `Ui.kt` miran el árbol **sin fusionar** y sólo nodos **colocados**, así que una
etiqueta puede quedar dentro de un contenedor con `mergeDescendants` sin romper nada.

| Etiqueta | Elemento | Lo que los tests esperan de él |
| --- | --- | --- |
| `setup-screen` | Pantalla de setup | Existe sólo en esa pantalla |
| `setup-name-<i>` | Campo de nombre `i` (0…7) | Editable; su texto es el nombre |
| `setup-remove-<i>` | Quitar jugador `i` | Clic; no existe con 2 jugadores |
| `setup-add` | Agregar jugador | Clic; no existe con 8 |
| `setup-start` | Empezar partida | Clic |
| `setup-error` | Mensaje de error | Existe sólo si hay error |
| `dealer-screen` | Pantalla "quién reparte" | Existe sólo en esa pantalla |
| `dealer-option-<id>` | Elegir a ese jugador | Clic |
| `dealer-exit` | Volver | Clic (vuelve al setup) |
| `game-screen` | Pantalla de partida | Existe sólo en esa pantalla (y sale del árbol con un modal abierto) |
| `game-round-label` | Título "Ronda N" | Existe |
| `game-undo` | Corregir (deshace la última ronda y reabre la carga con sus puntos) | Clic; no existe sin rondas ni con el teclado de puntos abierto |
| `game-new` | Nueva partida | Clic; no existe con el teclado de puntos abierto |
| `timer-game` | Valor del reloj de partida | Texto exacto `mm:ss` / `h:mm:ss` |
| `timer-round` | Valor del reloj de ronda | Ídem |
| `dealer-name` | Nombre de quien reparte | Texto exacto = nombre |
| `player-card-<id>` | Fila del jugador | Existe (también si está afuera); clic abre la carga en ese jugador |
| `player-total-<id>` | Total confirmado del jugador | Texto exacto = `Puntos.total(n)` (menos tipográfico: `−10`) |
| `round-open` | "Cargar ronda N" (estado Mesa) | Clic abre el teclado de puntos; no existe con el teclado abierto |
| `pad` | Teclado de puntos (estado Carga) | Existe sólo en Carga |
| `pad-close` | Cerrar el teclado | Clic; el borrador se conserva |
| `pad-digit-<d>` | Tecla 0…9 | Clic agrega la cifra al jugador activo (nunca avanza sola; la 4.ª se ignora) |
| `pad-sign` | Tecla +/− | Clic cambia el signo |
| `pad-back` | Borrar | Clic saca el último carácter |
| `pad-zero` | "Cerró" (0) | Clic: fija `0` y pasa al siguiente sin cargar |
| `pad-chinchon` | "Chinchón" (−10) | Clic: fija `-10` y pasa al siguiente sin cargar |
| `pad-next` | Tecla de acción "Siguiente" | Existe mientras falte alguien; clic pasa al próximo sin valor |
| `round-submit` | Tecla de acción "Sumar ronda N" | Existe **sólo** cuando todos los jugadores en juego tienen valor; clic suma |
| `score-field-<id>` | Casillero de puntos | Sólo en Carga y si el jugador está en juego. Texto editable ASCII (`"12"`, `"-10"`); `setText` e inserción; *focused* = jugador activo; clic lo elige |
| `player-preview-<id>` | Previsualización de la fila | Sólo con valor cargado: "queda en N", "justo en 100" o "se pasa: N" (el texto puede estar en un hijo) |
| `history-toggle` | Encabezado "Rondas jugadas (N)" | Clic abre/cierra; no existe sin rondas |
| `history-round-<n>` | Fila de la ronda `n` del anotador | Existe sólo con el anotador abierto |
| `reentry-sheet` | Hoja de reenganche | Existe mientras hay ronda pendiente |
| `reentry-in-<id>` | "Se engancha" de ese jugador | Clic; estado *selected* |
| `reentry-out-<id>` | "Queda afuera" de ese jugador | Clic; estado *selected* |
| `reentry-cancel` | "Corregir puntos" (cancela la carga pendiente) | Clic |
| `reentry-confirm` | Confirmar ronda | Clic; *disabled* hasta que todos tengan elección |
| `confirm-dialog` | Confirmación de nueva partida | Existe mientras está abierta |
| `confirm-cancel` | Seguir jugando / Cancelar | Clic |
| `confirm-accept` | Nueva partida | Clic |
| `finished-screen` | Pantalla final | Existe sólo en esa pantalla |
| `winner-name` | Nombre del ganador | Texto exacto = nombre |
| `standing-<pos>` | Fila de posiciones (1…N) | Existe una por jugador |
| `finished-rematch` | Revancha | Clic |
| `finished-new` | Nueva partida | Clic |
| `finished-undo` | Corregir (deshace la última ronda) | Clic |

Etiquetas que el rediseño **eliminó**: `quick-zero-<id>` y `quick-chinchon-<id>` (los botones
rápidos por fila pasaron a ser las teclas `pad-zero` y `pad-chinchon`, que actúan sobre el
jugador activo).

Otros contratos que los tests dan por sentados:

- Con un modal abierto, la pantalla de atrás **no** está en el árbol de semántica.
- Los modales viven en la misma composición que la pantalla (no son `Dialog` / ventanas aparte):
  si el rediseño los pasa a `Dialog` o `ModalBottomSheet`, hay que cambiar la captura a
  `captureScreenRoboImage` y revisar los buscadores.
- Lo clickeable del contenido tiene que poder traerse a la vista con scroll (`performScrollTo`);
  lo que vive en barras fijas (barra inferior, teclado de puntos, pie de la hoja) no tiene
  ancestro con scroll y se toca directo (`tap` en `Ui.kt` distingue los dos casos).
- La hora sale siempre de `AppClock.now()` (nunca `System.currentTimeMillis()` directo).
