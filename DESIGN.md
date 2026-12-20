---
name: Chinchón · anotador
description: Anotador de Chinchón para Android. El mundo visual es la baraja española - anverso y reverso.
colors:
  # --- Reverso (esquema oscuro) ---
  reverso-fondo: "#0D1422"
  reverso-contenedor-minimo: "#0A101B"
  reverso-contenedor-bajo: "#121A2A"
  reverso-contenedor: "#172033"
  reverso-contenedor-alto: "#1D283D"
  reverso-contenedor-maximo: "#253149"
  reverso-tinta: "#EEF1F6"
  reverso-tinta-suave: "#B3BCCB"
  reverso-contorno: "#7C879A"
  reverso-divisor: "#303B50"
  # --- Anverso (esquema claro) ---
  anverso-fondo: "#EEF0F4"
  anverso-cartulina: "#FCFCFA"
  anverso-contenedor-minimo: "#FFFFFF"
  anverso-contenedor-bajo: "#F6F7F9"
  anverso-contenedor: "#F0F2F5"
  anverso-contenedor-alto: "#E9ECF1"
  anverso-contenedor-maximo: "#E2E6EC"
  anverso-tinta: "#111A2B"
  anverso-tinta-suave: "#465066"
  anverso-contorno: "#667085"
  anverso-divisor: "#C5CBD6"
  tinta-de-imprenta: "#14213D"
  # --- Los cuatro palos (oscuro / claro) ---
  oro: "#F2C230"
  oro-claro: "#FFCB2E"
  sobre-oro: "#241A00"
  oro-tinta: "#7A5A00"
  oro-contenedor: "#4A3800"
  oro-contenedor-claro: "#FFE594"
  copa: "#FFB4A9"
  copa-claro: "#B42318"
  copa-contenedor: "#7A1D1A"
  copa-contenedor-claro: "#FFDAD4"
  espada: "#9DBEFF"
  espada-claro: "#2450A6"
  espada-contenedor: "#213B6B"
  espada-contenedor-claro: "#D9E4FF"
  basto: "#8FD08A"
  basto-claro: "#2E6B32"
  basto-contenedor: "#1F4D25"
  basto-contenedor-claro: "#CFEBCB"
typography:
  cifra-grande:
    fontFamily: "Archivo Cifra (Archivo wdth 70, wght 800)"
    fontSize: "44sp"
    fontWeight: 800
    lineHeight: "44sp"
    fontFeature: "tnum"
  cifra-media:
    fontFamily: "Archivo Cifra"
    fontSize: "36sp"
    fontWeight: 800
    lineHeight: "36sp"
    fontFeature: "tnum"
  cifra-chica:
    fontFamily: "Archivo Cifra"
    fontSize: "28sp"
    fontWeight: 800
    lineHeight: "30sp"
    fontFeature: "tnum"
  titular:
    fontFamily: "Archivo"
    fontSize: "32sp"
    fontWeight: 800
    lineHeight: "36sp"
  titulo:
    fontFamily: "Archivo"
    fontSize: "22sp"
    fontWeight: 800
    lineHeight: "28sp"
  nombre:
    fontFamily: "Archivo"
    fontSize: "17sp"
    fontWeight: 600
    lineHeight: "22sp"
  cuerpo:
    fontFamily: "Archivo"
    fontSize: "16sp"
    fontWeight: 400
    lineHeight: "24sp"
  etiqueta:
    fontFamily: "Archivo"
    fontSize: "13sp"
    fontWeight: 600
    lineHeight: "16sp"
rounded:
  xs: "4dp"
  sm: "8dp"
  md: "12dp"
  lg: "20dp"
  xl: "28dp"
spacing:
  xxs: "4dp"
  xs: "8dp"
  sm: "12dp"
  md: "16dp"
  lg: "24dp"
  xl: "32dp"
  xxl: "48dp"
components:
  boton-principal:
    backgroundColor: "{colors.oro}"
    textColor: "{colors.sobre-oro}"
    rounded: "{rounded.md}"
    height: "56dp"
    padding: "0 24dp"
  tecla:
    backgroundColor: "{colors.reverso-contenedor-maximo}"
    textColor: "{colors.reverso-tinta}"
    rounded: "{rounded.md}"
    height: "56dp"
  fila-jugador:
    backgroundColor: "{colors.reverso-contenedor-bajo}"
    textColor: "{colors.reverso-tinta}"
    height: "72dp"
    padding: "10dp 16dp"
  fila-jugador-al-borde:
    backgroundColor: "{colors.copa-contenedor}"
    textColor: "#FFDAD6"
  casillero:
    backgroundColor: "{colors.reverso-contenedor}"
    textColor: "{colors.reverso-tinta}"
    rounded: "{rounded.sm}"
    size: "72dp x 48dp"
---

# Design System: Chinchón · anotador

Plataforma: Android nativo (Jetpack Compose, Material 3). Modo impeccable: **Operate**. Este
documento es la autoridad visual; el plan de obra está en `docs/REDISENO.md` y la verdad de
producto en `PRODUCT.md`.

Procedencia de la dirección: es una **dirección fijada por el director de diseño** a partir de
cuatro críticas impeccable sobre la línea base (`screenshots/baseline/`). El lanzador de impeccable
no se ejecutó (no disponible), así que no hubo `concept-seed` ni página de decisión: `seed: none
(pinned)`. El dueño no eligió entre alternativas; si la rechaza, la salida es la "canónica de la
categoría" (Material 3 de fábrica con un acento), no volver al paño verde.

## Overview

**Creative North Star: "Anverso / Reverso"**

El mundo es **el mazo**, no la mesa. La línea base era el lugar común de la categoría (paño verde
petróleo + dorado de casino + tarjetas crema): cualquier app de póker o truco podía usarla sin
cambiar nada. La baraja española, en cambio, sólo es de este juego: cartulina blanca, tinta de
imprenta azul oscura, cuatro palos con cuatro tintas planas (amarillo, rojo, azul, verde) y un
dorso azul. De ahí salen las dos caras de la app:

- **Reverso** (esquema oscuro): el azul noche del dorso. Para la sobremesa con poca luz, que es la
  escena principal: un fondo oscuro no encandila durante 90 minutos con la pantalla prendida.
- **Anverso** (esquema claro): cartulina blanca fría con tinta azul. Para el patio o la playa a
  pleno sol, donde un fondo oscuro se vuelve espejo.

La app **sigue al sistema** (claro/oscuro). La escena física pide las dos: de noche bajo una
lámpara, de día al aire libre. No hay color dinámico (Material You): las tintas de los palos tienen
significado fijo y un fondo de pantalla no puede cambiarlo.

**La jugada propia (una sola): "los palos mandan".** Cada estado del juego es un palo: su tinta +
su glifo de 24 dp + su palabra. Siempre los tres juntos, en todas las pantallas:

| Palo | Tinta | Significa | Palabra |
| --- | --- | --- | --- |
| **Oro** | amarillo | el que va ganando / el que ganó / la acción principal | Puntero · Ganó |
| **Copa** | rojo | peligro: cerca de 100, pasado, afuera, destructivo | Al borde · Afuera |
| **Espada** | azul | quién reparte (el que corta el mazo) | Reparte |
| **Basto** | verde | sigue en carrera / reenganche (el palo que rebrota) | Volvió |

El mundo presta **sólo cuatro cosas**: tipografía, paleta, densidad y esa jugada. La estructura, la
navegación y los controles son Material 3 estándar. Nada de fileteado, paño, textura de papel,
letra manuscrita, cartas ilustradas ni trofeos: serían disfraz sobre una herramienta.

**Key Characteristics:**

- Los totales son el contenido: cifras condensadas extra-negras, las más grandes de la pantalla.
- Una sola familia tipográfica (Archivo, de Omnibus-Type, Buenos Aires) con un corte condensado
  para las cifras.
- Superficies planas por tonos; ni sombras de adorno, ni degradados, ni desenfoques, ni halos.
- Color con oficio: cada tinta tiene un único trabajo; el amarillo no decora.
- Orden de silla en todos lados; nada se mueve solo.
- Un único momento autoral: el ganador, sobre un campo de oro a sangre.

## Colors

Paleta completa de cuatro roles con nombre (los palos) sobre neutros azulados. Estrategia
impeccable: **Full palette**, contenida por la regla de un trabajo por tinta. Todos los pares de
abajo se midieron con la fórmula de luminancia relativa de WCAG; un test JVM los vuelve a verificar
en cada build (`ContrastTest`).

### Roles Material 3 — Reverso (oscuro)

| Rol M3 | Hex | Uso |
| --- | --- | --- |
| `background`, `surface` | `#0D1422` | Fondo de todas las pantallas |
| `surfaceContainerLowest` | `#0A101B` | Fila de jugador **afuera** |
| `surfaceContainerLow` | `#121A2A` | Tabla de jugadores, tabla de posiciones, hojas |
| `surfaceContainer` | `#172033` | Casilleros, barra inferior |
| `surfaceContainerHigh` | `#1D283D` | Teclado de puntos (fondo), diálogo |
| `surfaceContainerHighest` | `#253149` | Teclas, pista de 0→100, casillero con valor |
| `surfaceVariant` | `#253149` | (igual a Highest; no se usa para texto) |
| `onSurface`, `onBackground` | `#EEF1F6` | Texto principal — 16.3:1 sobre fondo, 13.0:1 sobre High |
| `onSurfaceVariant` | `#B3BCCB` | Texto secundario — 8.5:1 sobre Container, 6.8:1 sobre Highest |
| `outline` | `#7C879A` | Bordes de controles — 4.5:1 sobre Container |
| `outlineVariant` | `#303B50` | Divisores únicamente |
| `primary` / `onPrimary` | `#F2C230` / `#241A00` | **Oro** — 10.3:1 |
| `primaryContainer` / `onPrimaryContainer` | `#4A3800` / `#FFE08A` | Tecla/segmento seleccionado "oro" — 8.8:1 |
| `secondary` / `onSecondary` | `#9DBEFF` / `#0B2A5E` | **Espada** — 8.7:1 sobre Container |
| `secondaryContainer` / `onSecondaryContainer` | `#213B6B` / `#D6E3FF` | Insignia "reparte", fila activa — 8.6:1 |
| `tertiary` / `onTertiary` | `#8FD08A` / `#0B3811` | **Basto** — 8.9:1 sobre Container |
| `tertiaryContainer` / `onTertiaryContainer` | `#1F4D25` / `#BFEDBA` | Celda "volvió" — 7.5:1 |
| `error` / `onError` | `#FFB4A9` / `#5C0A0A` | **Copa** — 9.6:1 sobre Container |
| `errorContainer` / `onErrorContainer` | `#7A1D1A` / `#FFDAD6` | Fila al borde / se pasa — 8.1:1 |
| `inverseSurface` / `inverseOnSurface` | `#EEF1F6` / `#111A2B` | — |
| `inversePrimary` | `#7A5A00` | — |
| `scrim` | `#000000` a 60 % | Detrás de hoja y diálogo |
| `surfaceTint` | `#0D1422` | Sin tinte de elevación: los tonos son explícitos |

### Roles Material 3 — Anverso (claro)

| Rol M3 | Hex | Uso |
| --- | --- | --- |
| `background` | `#EEF0F4` | Fondo (la "mesa" clara) |
| `surface` | `#FCFCFA` | Cartulina |
| `surfaceContainerLowest` | `#FFFFFF` | Fila afuera (con texto atenuado) |
| `surfaceContainerLow` | `#F6F7F9` | Tablas, hojas |
| `surfaceContainer` | `#F0F2F5` | Casilleros, barra inferior |
| `surfaceContainerHigh` | `#E9ECF1` | Teclado de puntos, diálogo |
| `surfaceContainerHighest` | `#E2E6EC` | Teclas, pista, casillero con valor |
| `surfaceVariant` | `#E2E6EC` | — |
| `onSurface`, `onBackground` | `#111A2B` | 16.9:1 sobre surface |
| `onSurfaceVariant` | `#465066` | 7.1:1 sobre fondo, 6.8:1 sobre High |
| `outline` | `#667085` | 4.4:1 sobre fondo, 4.0:1 sobre Highest |
| `outlineVariant` | `#C5CBD6` | Divisores |
| `primary` / `onPrimary` | `#14213D` / `#FFFFFF` | **Tinta de imprenta** (foco, botones de texto, radio) — 16.0:1 |
| `primaryContainer` / `onPrimaryContainer` | `#FFE594` / `#3A2B00` | Seleccionado "oro" — 11.1:1 |
| `secondary` / `onSecondary` | `#2450A6` / `#FFFFFF` | **Espada** — 7.4:1 |
| `secondaryContainer` / `onSecondaryContainer` | `#D9E4FF` / `#0A2A63` | 10.8:1 |
| `tertiary` / `onTertiary` | `#2E6B32` / `#FFFFFF` | **Basto** — 6.3:1 |
| `tertiaryContainer` / `onTertiaryContainer` | `#CFEBCB` / `#0C3A12` | 10.1:1 |
| `error` / `onError` | `#B42318` / `#FFFFFF` | **Copa** — 6.4:1 |
| `errorContainer` / `onErrorContainer` | `#FFDAD4` / `#5F0F0A` | 10.4:1 |
| `inverseSurface` / `inverseOnSurface` | `#111A2B` / `#EEF1F6` | — |
| `inversePrimary` | `#F2C230` | — |
| `scrim` | `#000000` a 45 % | — |
| `surfaceTint` | `#FCFCFA` | Sin tinte |

### Roles extendidos (`LocalChinchonColors`)

Un `CompositionLocal` con una data class inmutable; **ningún composable usa hex**.

| Rol | Oscuro | Claro | Uso |
| --- | --- | --- | --- |
| `oro` | `#F2C230` | `#FFCB2E` | Relleno del botón principal, campo del ganador |
| `onOro` | `#241A00` | `#241A00` | Texto/ícono sobre oro — 10.3:1 / 11.3:1 |
| `oroTinta` | `#F2C230` | `#7A5A00` | Texto e íconos con significado "oro" sobre superficies — 9.7:1 / 6.2:1 |
| `copa` | = `error` | = `error` | Alias |
| `espada` | = `secondary` | = `secondary` | Alias |
| `basto` | = `tertiary` | = `tertiary` | Alias |
| `keyline` | transparente | `#14213D` | Filete de 1 dp alrededor de todo relleno `oro` en claro |

### Named Rules

**La regla de un trabajo por tinta.** Oro = puntero, ganador y acción principal. Copa = peligro y
destrucción. Espada = reparto. Basto = en carrera y reenganche. Si un elemento no significa eso,
no lleva esa tinta. El resto es tinta neutra.

**La regla del filete.** En el Anverso, el amarillo tiene 1.5:1 contra la cartulina: todo relleno
`oro` lleva un filete de 1 dp en tinta de imprenta (`keyline`), que además es el lenguaje de
impresión del naipe. El amarillo nunca lleva texto ni íconos sobre claro: se usa `oroTinta`.

**La regla del gris prohibido.** Sobre `errorContainer`, `primaryContainer` u `oro` el texto
secundario es el rol `on…` correspondiente (a 80 % de opacidad como mínimo, verificando 4.5:1),
nunca `onSurfaceVariant`.

**La regla de la palabra.** Ningún estado va sólo en color: tinta + glifo + palabra.

## Typography

**Familia única: Archivo** (Omnibus-Type, Buenos Aires; SIL OFL). Una tipografía de la ciudad de
la audiencia, robusta, con eje de ancho. Se usa en todo: títulos, botones, cuerpo, datos.

**Corte de cifras: "Archivo Cifra"** = instancia estática de Archivo con `wdth 70`, `wght 800`.
Medido sobre el archivo variable de Google Fonts con fontTools: los dígitos tabulares avanzan
0.627 em a ancho 100 y ≈ 0.47 em a ancho 70 (0.497 em a 75; 0.429 em a 62). Un total de tres
cifras a 44 sp ocupa ≈ 62 dp — casi lo mismo que el Inter Bold de 30 sp de la línea base (≈ 56 dp)
— con dígitos un 47 % más altos (altura de mayúscula 0.686 em → 30 dp a 44 sp).

Se empaquetan **instancias estáticas** (minSdk 24 ignora `fontVariationSettings` antes de API 26),
recortadas de `Archivo[wdth,wght].ttf` con `fonttools varLib.instancer`:

| Recurso (`res/font/`) | Eje | Uso |
| --- | --- | --- |
| `archivo_regular.ttf` | wdth 100, wght 400 | cuerpo |
| `archivo_medium.ttf` | wdth 100, wght 500 | (reservado: valores de reloj) |
| `archivo_semibold.ttf` | wdth 100, wght 600 | nombres, etiquetas, botones |
| `archivo_extrabold.ttf` | wdth 100, wght 800 | títulos, marca |
| `archivo_cifra_extrabold.ttf` | wdth 70, wght 800 | todas las cifras de puntaje |

El archivo tiene `tnum`, U+2212 (−), ×, ·, → y los signos del castellano. Se eliminan los 4 Inter y
los 4 Bricolage; se agrega `licenses/OFL-Archivo.txt`.

### Hierarchy (roles Material 3, todo en sp)

| Rol M3 | Familia · peso | Tamaño / interlínea | Uso |
| --- | --- | --- | --- |
| `displayLarge` | Cifra 800, `tnum` | 44 / 44 | Total del jugador (2–5 jugadores) |
| `displayMedium` | Cifra 800, `tnum` | 36 / 36 | Total (6–8 jugadores, ancho < 360 dp, letra ≥ 1.15) |
| `displaySmall` | Cifra 800, `tnum` | 28 / 30 | Posiciones, valor del casillero, dígitos de teclas |
| `headlineLarge` | Archivo 800 | 32 / 36 | Nombre del ganador, marca "Chinchón" |
| `headlineMedium` | Archivo 800 | 26 / 32 | Ganador con nombre largo (reducción) |
| `headlineSmall` | Archivo 800 | 22 / 28 | "Ronda 5", títulos de pantalla, hoja y diálogo |
| `titleLarge` | Archivo 600 | 20 / 26 | (reservado) |
| `titleMedium` | Archivo 600 | 17 / 22 | Nombres de jugadores |
| `titleSmall` | Archivo 600 | 15 / 20 | "Reparte …", reloj de ronda, encabezados de sección |
| `bodyLarge` | Archivo 400 | 16 / 24 | Texto de hoja y diálogo |
| `bodyMedium` | Archivo 400 | 14 / 20 | Ayudas, deltas de la libreta (`tnum`) |
| `bodySmall` | Archivo 400 | 12 / 16 | Reloj de partida, totales corridos, notas |
| `labelLarge` | Archivo 600 | 15 / 20 | Botones |
| `labelMedium` | Archivo 600 | 13 / 16 | Palabras de estado, encabezados de columna |
| `labelSmall` | Archivo 600 | 12 / 16 | Insignia de silla, subrótulo de tecla |

Reglas:

- **Piso de 12 sp.** Nada más chico.
- **Sin mayúsculas espaciadas** ni "cejas" encima de títulos (prohibición de impeccable).
  `letterSpacing` = 0 en todos los roles.
- **Cifras siempre tabulares** (`fontFeatureSettings = "tnum"`) y alineadas a la derecha.
- **El menos es U+2212** en todo lo que se muestra ("−10"). Un único formateador
  (`Puntos.total`, `Puntos.delta`) lo garantiza. El texto editable interno sigue siendo ASCII.
- Los relojes no se animan ni "ruedan": texto exacto, tabular.
- Nombres: una línea con elipsis en filas; dos líneas donde se indica.

## Layout

- **Columna única**, margen de pantalla 16 dp (12 dp con ancho < 360 dp). Ancho máximo del
  contenido 600 dp, centrado; el teclado de puntos tiene ancho máximo 480 dp.
- **Escala de espacio**: 4 · 8 · 12 · 16 · 24 · 32 · 48 dp. Grupos apretados (4–8), separación
  generosa entre secciones (24–32), más aire arriba de un título que abajo.
- **Anatomía de pantalla** (`PantallaBase`): encabezado fijo arriba · cuerpo con scroll · barra
  inferior fija con la acción principal. La barra inferior es dueña de los insets de navegación e
  IME; el encabezado, del inset de estado; el cuerpo, de los laterales (cutout). Un solo dueño por
  borde.
- **Zona del pulgar**: toda acción frecuente vive en el 45 % inferior de la pantalla. Arriba sólo
  hay lectura.
- **Densidad por niveles** (tabla de jugadores): *amplio* = filas de 72 dp con `displayLarge`
  (hasta 5 jugadores, alto ≥ 700 dp, letra < 1.15); *compacto* = filas de 56 dp con
  `displayMedium` (6–8 jugadores, o alto < 700 dp, o ancho < 360 dp, o letra ≥ 1.15, o teclado
  abierto con más de 4 jugadores); *apilado* = nombre arriba y cifras abajo (letra ≥ 1.5).
- **Adaptación**: ramas por ancho/alto/escala de letra con `BoxWithConstraints`; nada depende del
  modelo de dispositivo. Tablet: misma columna centrada (dos paneles queda para después).

## Elevation & Depth

**Plano por tonos.** La jerarquía sale de los cinco tonos `surfaceContainer*` y de divisores
`outlineVariant` de 1 dp. `tonalElevation` es siempre 0: los contenedores se eligen a mano.

**Shadow Vocabulary** — sólo dos sombras en toda la app, ambas con desplazamiento y desenfoque
suave (nivel 3 de Material: `shadowElevation = 6.dp`):

- hoja de reenganche;
- diálogo de confirmación.

Prohibido: `softShadow`, halos de color sin desplazamiento, degradado radial de fondo, `blur`
detrás de modales, resplandores. El velo (`scrim`) es color plano.

## Shapes

| Token M3 | Radio | Dónde |
| --- | --- | --- |
| `extraSmall` | 4 dp | Pista 0→100, celdas de la libreta |
| `small` | 8 dp | Casillero de puntos, insignia de silla |
| `medium` | 12 dp | Botones, teclas, campos de nombre |
| `large` | 20 dp | Tablas (jugadores, posiciones, libreta) |
| `extraLarge` | 28 dp | Esquinas superiores de la hoja, diálogo |

Cinco radios, no diez. Bordes: 1 dp `outline` en controles; 2 dp `primary` en el control activo o
con foco; 1 dp `keyline` en rellenos oro del Anverso. Sin bordes punteados. Sin barra lateral de
color en cajas redondeadas (la pista de 0→100 es una línea completa al pie de la fila, no un
borde de un lado).

## Components

### Iconografía

Una sola familia: viewport 24, trazo 2, extremos y uniones redondos, sin rellenos salvo donde se
indica; a juego con Material Symbols Rounded peso 500. Todo en `res/drawable` como
`VectorDrawable` con `android:fillColor`/`strokeColor` blancos y teñido por rol (`Icon(tint = …)`).
No se agrega ninguna dependencia de íconos. Los glifos decorativos llevan `contentDescription =
null`: la palabra de al lado es la que se lee.

**Glifos de palo (activos nuevos, a dibujar; punto de partida de los trazos):**

| Recurso | Dibujo | `pathData` de partida (viewport 24) |
| --- | --- | --- |
| `ic_palo_oro` | Moneda: círculo, anillo interior, punto central | `M12,3 a9,9 0 1,0 0.01,0 Z` (trazo 2) · `M12,7.5 a4.5,4.5 0 1,0 0.01,0 Z` (trazo 1.5) · punto `M12,10.6 a1.4,1.4 0 1,0 0.01,0 Z` (relleno) |
| `ic_palo_copa` | Copa de contorno: cáliz en U, tallo, base | cáliz `M6,4 H18 V8 a6,6 0 0,1 -12,0 Z` · tallo `M12,14 V19` · base `M8,20 H16` |
| `ic_palo_copa_llena` | La misma copa con el cáliz relleno | cáliz con `fillColor` + mismo trazo |
| `ic_palo_espada` | Espada corta vertical, punta arriba | hoja `M12,2.5 L14,6 V14.5 H10 V6 Z` · guarda `M7.5,15.5 H16.5` · empuñadura `M12,15.5 V19.5` · pomo `M12,20.3 a0.9,0.9 0 1,0 0.01,0 Z` (relleno) |
| `ic_palo_basto` | Garrote en diagonal, más grueso arriba, dos brotes | cuerpo `M8.2,20.5 L6.5,18.8 L14.2,5.2 a2.6,2.6 0 0,1 4.4,2.6 Z` · brotes `M10.5,11.5 L8,10.2` y `M14.6,14.2 L17.2,15.4` |

Criterio de aceptación de los glifos: se revisan agrandados en una captura (`glifos`) a 16, 24 y
96 dp, en claro y oscuro. Tienen que leerse como una familia (mismo grosor, mismo peso óptico) y
distinguirse entre sí a 16 dp **en gris** (sin color). Si alguno parece clip-art o una mancha, se
redibuja antes de cablearlo.

**Íconos utilitarios (trazos de Material Symbols Rounded, copiados a mano como vectores):**
`ic_deshacer` (undo), `ic_agregar` (add), `ic_quitar` (close), `ic_borrar` (backspace),
`ic_reloj` (timer), `ic_desplegar` (expand_more), `ic_volver` (arrow_back, `autoMirrored`).
Se eliminan `ic_cup` (trofeo) e `ic_card_back`.

**La marca ("el as de oros"):** un naipe vertical de cartulina blanca con filete de tinta, su
**pinta** (línea de marco interior — continua, como en los oros de la baraja real) y una moneda de
oro al centro, inclinado −6°. Es el ícono de la app, el splash y el emblema del ganador. Geometría
en viewport 108 (zona segura de 66): naipe 36×52 centrado en (54,54), radio 4.5, relleno
`#FCFCFA`, filete 1.75 `#14213D`; pinta: rectángulo 29×45, radio 2, trazo 1 `#14213D`; oro:
círculo r 9.5 relleno `#F2C230` con trazo 1.5 `#14213D`, anillo r 5.5 trazo 1, punto r 1.8.
La diagonal del naipe (63.2) entra en el círculo visible del splash (72). El **dorso** (sólo en la
animación del splash): mismo rectángulo relleno `#213B6B`, filete `#9DBEFF`, marco interior y un
rombo central en trazo `#9DBEFF`.

### Botones (Material 3)

| Variante | Componente | Alto | Color | Uso |
| --- | --- | --- | --- | --- |
| Principal | `Button` | 56 dp | `oro` / `onOro` (+ `keyline` en claro) | Una por pantalla: Empezar partida, Cargar ronda N, Sumar ronda N, Confirmar ronda, Revancha |
| Tonal | `FilledTonalButton` | 56 dp en barra, 48 dp resto | `surfaceContainerHighest` / `onSurface` | Corregir, Agregar jugador |
| Contorno | `OutlinedButton` | 48 dp | borde `outline`, texto `onSurface` | Nueva partida |
| Texto | `TextButton` | 48 dp | `primary` (oscuro: `onSurface`) | Corregir puntos, Cerrar, Cancelar |
| Destructivo | `TextButton` | 48 dp | `error` | Sólo "Nueva partida" dentro del diálogo |
| Ícono | `IconButton` | 48×48 dp | `onSurfaceVariant` | Quitar jugador, Volver |

Forma `medium` (12 dp), rótulo `labelLarge`. Estados: reposo · presionado (ripple de Material, sin
desplazamiento de 1 px ni sombra) · foco (anillo 2 dp `primary`, separado 2 dp) · deshabilitado
(valores por defecto de M3: contenedor `onSurface` 12 %, texto `onSurface` 38 %) **más una línea
de texto visible que explica por qué**. Los rótulos nunca se parten en dos líneas: si no entran,
los botones se apilan.

### Fila de jugador (componente firma del tablero)

Fila dentro de una única `Surface(surfaceContainerLow, shapes.large)`; las filas no son tarjetas.

- Izquierda: **insignia de silla** 32 dp (28 dp en compacto), `shapes.small`: número de silla en
  `labelSmall` sobre `surfaceContainerHighest`; si el jugador **reparte**, glifo espada sobre
  `secondaryContainer` / `onSecondaryContainer`.
- Centro (peso 1): nombre `titleMedium` (1 línea, elipsis) y debajo la **línea de estado**
  `labelMedium`: glifo 16 dp + palabra.
- Derecha: **última ronda** (`labelMedium` `tnum`, `onSurfaceVariant`: "+15", "0", "−10") y el
  **total** (`displayLarge`/`displayMedium`, ancho fijo de 3 cifras, alineado a la derecha).
- Al pie, a todo el ancho con sangría de 16 dp: **la raya** — pista de 4 dp `extraSmall` de 0 a
  100, fondo `surfaceContainerHighest`, relleno `basto` (< 85) o `copa` (≥ 85 o afuera). Hace
  también de divisor entre filas (no se agrega otro).

| Estado | Fondo de fila | Total | Línea de estado |
| --- | --- | --- | --- |
| En juego | — | `onSurface` | (vacía, o "Volvió ×1" con basto en `basto`) |
| Puntero | — | `oroTinta` | oro + "Puntero" en `oroTinta` |
| Al borde (≥ 85) | `errorContainer` | `onErrorContainer` | copa + "Al borde · le quedan 13" |
| Afuera | `surfaceContainerLowest` | `onSurfaceVariant` | copa llena + "Afuera" en `error` |
| Activa (cargando) | borde 2 dp `primary` | — | previsualización |
| Se pasa (previsualización) | `errorContainer` | — | copa + "se pasa: 107" |

Prioridad de la línea de estado: Afuera > Al borde > Puntero; "Volvió ×n" se agrega después con
" · " si entra (si no, se omite: el dato sigue en la libreta). Nunca alfa sobre la fila entera.

### Casillero de puntos

72×48 dp (60×44 en compacto), `shapes.small`, fondo `surfaceContainer`, borde 1 dp `outline`;
valor `displaySmall` centrado con signo ("+12", "0", "−10"). Vacío = sin texto (nunca un "0" de
relleno). Con valor = fondo `surfaceContainerHighest`. Activo = borde 2 dp `primary`. Sólo existe
con el teclado de puntos abierto.

### Teclado de puntos

Superficie `surfaceContainerHigh` acoplada abajo, esquinas superiores `large`, divisor
`outlineVariant` arriba. Teclas `surfaceContainerHighest`, `shapes.medium`, 56 dp de alto (52 dp
con alto < 700 dp), separación 8 dp, dígitos en `displaySmall`. Teclas especiales: "Cerró" y
"Chinchón" (rótulo `labelLarge` + valor `labelSmall` debajo: "0", "−10"); borrar (ícono);
"+/−" (`titleMedium`). Tecla de acción (2 columnas): "Siguiente" tonal
(`secondaryContainer`/`onSecondaryContainer`) → "Sumar ronda N" principal (`oro`). Estados:
reposo, presionado (ripple + escala 0.97 en 100 ms), deshabilitado no existe (las teclas inválidas
responden con háptico de rechazo).

### Campo de nombre

`OutlinedTextField` de M3, 56 dp, `shapes.medium`, ícono inicial = número de silla (`labelLarge`,
`onSurfaceVariant`), marcador "Nombre o apodo", ícono final = `IconButton` quitar (sólo con más
de 2 filas). Estados M3: reposo, foco (borde 2 dp `primary`), error (`isError` + texto de apoyo),
deshabilitado. Texto de apoyo al llegar a 20 caracteres.

### Hoja de reenganche y diálogo de confirmación

Se componen **dentro del mismo árbol** (no `Dialog`/`ModalBottomSheet`: se conserva el contrato de
semántica y de capturas), con anatomía y tokens de Material 3:

- Velo `scrim` plano a pantalla completa (cubre las barras del sistema). Sin desenfoque.
- **Hoja**: `surfaceContainerLow`, esquinas superiores `extraLarge`, a todo el ancho (máx. 600 dp),
  pegada abajo, sombra nivel 3. Contenido: título, una línea de ayuda, lista **plana** de pasados
  separados por divisores (nada de tarjeta dentro de tarjeta), pie fijo con las acciones apiladas.
- **Control de dos segmentos** por pasado (`SingleChoiceSegmentedButtonRow`, 48 dp): "Se engancha"
  | "Queda afuera". Seleccionado: `primaryContainer`/`onPrimaryContainer` (engancha) o
  `errorContainer`/`onErrorContainer` (afuera), con tilde de M3. Si no entran lado a lado (ancho
  < 360 dp o letra ≥ 1.3) se apilan como dos filas de radio de 48 dp.
- **Diálogo**: `surfaceContainerHigh`, `extraLarge`, centrado, ancho 280–560 dp, título
  `headlineSmall`, cuerpo `bodyLarge`, dos `TextButton` alineados al final (apilados si no entran).

### La libreta (historial)

Tabla real, no chips: encabezado con los nombres en orden de silla, una fila por ronda (la más
nueva arriba), margen izquierdo con número de ronda y duración. Celda: delta `bodyMedium` `tnum`
y debajo el total corrido `bodySmall` `onSurfaceVariant`. Celdas con estado: **afuera** = fondo
`errorContainer` + copa llena; **volvió** = fondo `tertiaryContainer` + basto + total de vuelta;
**repartió** = glifo espada de 12 dp en la esquina superior izquierda de la celda; jugador que ya
no jugaba = punto medio centrado en `outline`. Es una tabla estándar: sin renglones dibujados ni
textura de papel.

### Campo del ganador

Único uso de color "comprometido": banda a sangre (de borde a borde, bajo la barra de estado)
rellena de `oro` con tinta `onOro`: la marca a 72 dp, "Ganó", el nombre en `headlineLarge` y la
línea de datos. En claro lleva `keyline` al pie.

### Motion

Tokens (`ui/theme/Motion.kt`):

| Token | Duración | Uso |
| --- | --- | --- |
| `Instant` | 100 ms | Respuesta al toque |
| `Quick` | 150 ms | Salidas, selección de segmento |
| `Standard` | 250 ms | Cambios de estado, entrada del teclado y de la hoja |
| `Settle` | 450 ms | Total que rueda + raya que avanza (juntos) |
| `Focal` | ≤ 600 ms | Sólo el ganador |

Curvas: `Enter` = `CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)` · `Exit` =
`CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)` · `Settle` = `CubicBezierEasing(0.22f, 1f, 0.36f, 1f)`.
Sin rebote ni elástico en ningún lado. Las salidas son más cortas que las entradas.

Qué se mueve (y nada más):

1. **Cambio de pantalla**: *fade-through* (sale 90 ms, entra 210 ms con retardo de 90 ms).
2. **Ronda sumada**: cada total rueda al nuevo valor y su raya avanza, 450 ms `Settle`; la
   insignia "reparte" cambia de fila con un fundido de 150 ms. No hay reordenamiento que animar.
3. **Teclado de puntos**: entra deslizando desde abajo 250 ms `Enter`; sale 150 ms `Exit`.
4. **Hoja/diálogo**: velo 150 ms lineal; hoja desliza su alto completo 250 ms `Enter`; salida
   150 ms.
5. **El momento autoral (uno)**: al pasar de jugar a terminado, la marca del ganador escala de
   0.85 a 1 y aparece (350 ms `Enter`) y el nombre sube 16 dp con fundido 80 ms después. Una vez;
   no se repite al rotar ni al restaurar.

No hay bucles infinitos (se elimina el pulso de "al borde"), ni partículas, ni secuencias de carga.
Todo se escribe dentro de `graphicsLayer` o con `animate*AsState`; el contenido es visible por
defecto.

**Reducir movimiento** (`LocalReduceMotion`, leído de `ANIMATOR_DURATION_SCALE == 0` y refrescado
en `ON_RESUME`): los cambios de pantalla, el teclado, la hoja, los totales y el ganador pasan a
corte instantáneo. Se conservan color, estado y háptica.

**Háptica** (`ui/Haptics.kt`, vía `View.performHapticFeedback`, sin permiso `VIBRATE`, respetando
el ajuste del sistema):

| Evento | Háptico (API ≥ 30/34 → anterior) |
| --- | --- |
| Tecla del teclado de puntos | `KEYBOARD_TAP` |
| Tecla inválida (4.º dígito) | `REJECT` → `LONG_PRESS` |
| Elegir segmento de reenganche, agregar/quitar jugador, corregir | `SEGMENT_TICK` → `CLOCK_TICK` |
| Empezar partida, elegir quién reparte, ronda sumada sin pasados, confirmar ronda | `CONFIRM` → `VIRTUAL_KEY` |
| Ronda con alguien pasado (se abre la hoja), error del setup | `REJECT` → `LONG_PRESS` |
| Ganador | `LONG_PRESS`, una vez |
| Relojes, scroll, abrir la libreta | ninguno |

El háptico de la ronda se elige **después** del resultado del motor (efecto sobre
`rounds.size`/`pending`), no en el `onClick`.

### Accesibilidad

- Toques ≥ 48×48 dp, ≥ 8 dp entre ellos; teclas ≥ 52 dp.
- Contraste: texto ≥ 4.5:1 y no-texto ≥ 3:1 en ambos esquemas (test `ContrastTest`).
- Cada fila de jugador fusiona su semántica en una frase: "Sole, 88 puntos, al borde, le quedan
  12, última ronda más 15". "Reparte", "puntero" y "afuera" se dicen con palabras.
- Los botones nombran a quién afectan: "Quitar a Caro", "Reparte Caro", "Se engancha, Nacho".
- Región viva *polite* (invisible) con el último hecho: "Ronda 4 sumada. Nacho se pasó de 100.
  Reparte Sole." / "Ganó Caro". Los relojes quedan fuera. El error del setup es *assertive*.
- Títulos con semántica `heading`; hoja y diálogo con `paneTitle`; con un modal abierto el fondo
  sale del árbol de semántica.
- El casillero de puntos expone texto editable y `setText`, así se puede cargar con TalkBack,
  teclado físico o dictado sin pasar por las teclas.
- Letra del sistema hasta 2.0 sin recortes: las filas se apilan, los botones se apilan, las tablas
  scrollean.

### Voz y textos finales (rioplatense, voseo)

Frases cortas, verbos de la mesa, sin signos de admiración. Los controles dicen lo que hacen.

**Jugadores (setup)**

| Dónde | Texto |
| --- | --- |
| Marca | Chinchón |
| Título | ¿Quiénes juegan? |
| Ayuda | De 2 a 8, en el orden en que están sentados. Así rota el reparto. |
| Marcador del campo | Nombre o apodo |
| Apoyo al llegar a 20 | Hasta 20 letras. Con el apodo alcanza. |
| Quitar (descripción) | Quitar a {nombre} · Quitar jugador {n} |
| Agregar | Agregar jugador |
| Error | Cargá al menos dos jugadores para empezar. *(constante del motor, sin cambios)* |
| Reglas (título) | Cómo se juega |
| Reglas | El que pasa de 100 queda afuera. Puede volver enganchándose con el puntaje más alto que siga en juego, siempre que queden al menos dos jugando. Gana el último en pie. |
| Principal | Empezar partida |

**Quién reparte**

| Dónde | Texto |
| --- | --- |
| Volver (descripción) | Volver a los jugadores |
| Título | ¿Quién reparte primero? |
| Ayuda | Después reparte el de al lado, en este orden. |
| Fila (descripción) | Reparte {nombre} |

**Partida — mesa**

| Dónde | Texto |
| --- | --- |
| Título | Ronda {n} |
| Reparto | Reparte {nombre} |
| Reloj de ronda (descripción) | Tiempo de esta ronda |
| Reloj de partida | Partida {mm:ss} |
| Estados | Puntero · Al borde · le quedan {n} · Al borde · justo en 100 · Afuera · Volvió ×{n} |
| Principal | Cargar ronda {n} |
| Corregir | Corregir *(descripción: Corregir la ronda {n−1})* |
| Libreta | Rondas jugadas ({n}) |
| Libreta, encabezado del margen | Ronda |
| Al pie | Nueva partida |

**Partida — carga**

| Dónde | Texto |
| --- | --- |
| Franja del teclado | Puntos de {nombre} |
| Franja, segunda línea | Faltan {n} · Falta 1 · Listo para sumar |
| Cerrar | Cerrar |
| Teclas | Cerró (0) · Chinchón (−10) · +/− *(descripción: Cambiar el signo)* · Borrar |
| Acción | Siguiente → Sumar ronda {n} |
| Previsualización | queda en {n} · justo en 100 · se pasa: {n} |
| Casillero vacío (descripción) | {nombre}, sin cargar |

**Reenganche**

| Dónde | Texto |
| --- | --- |
| Título (uno) | {nombre} se pasó de 100 |
| Título (varios) | Se pasaron {n} |
| Ayuda | El que se engancha vuelve con {objetivo}, el puntaje más alto que sigue en juego. |
| Por jugador | {nombre} · llegó a {total} |
| Segmentos | Se engancha · Queda afuera |
| Principal | Confirmar ronda |
| Motivo si está deshabilitado | Falta elegir para {nombre} · Falta elegir para {n} |
| Secundario | Corregir puntos |

**Confirmación de partida nueva**

| Dónde | Texto |
| --- | --- |
| Título | ¿Empezar una partida nueva? |
| Cuerpo (jugando) | Se borran los puntos de esta partida. Los nombres quedan. |
| Cuerpo (terminada) | Se borra el resultado de esta partida. Los nombres quedan. |
| Cancelar | Seguir jugando *(terminada: Cancelar)* |
| Aceptar | Nueva partida |

**Final**

| Dónde | Texto |
| --- | --- |
| Sobre el nombre | Ganó |
| Datos | con {n} puntos · {n} rondas · {duración} *(1 punto / 1 ronda en singular)* |
| Sección | Posiciones |
| Nota de fila | afuera en la ronda {n} · volvió ×{n} |
| Principal | Revancha |
| Corregir | Corregir *(descripción: Deshacer la última ronda y corregirla)* |
| Al pie | Nueva partida |

**Región viva (sólo lector de pantalla)**: "Ronda {n} sumada." · "{nombre} se pasó de 100." ·
"{nombre} volvió con {n}." · "{nombre} quedó afuera." · "Reparte {nombre}." · "Ganó {nombre}." ·
"Se deshizo la ronda {n}."

## Do's and Don'ts

### Do:

- **Do** leer todo color de `MaterialTheme.colorScheme` o `LocalChinchonColors`; todo texto de
  `MaterialTheme.typography`; toda forma de `MaterialTheme.shapes`.
- **Do** acompañar cada tinta de palo con su glifo y su palabra.
- **Do** poner la acción principal en la barra inferior, a 56 dp, una sola por pantalla.
- **Do** mantener el orden de silla en tablero, carga, reparto y libreta.
- **Do** formatear todo número mostrado con `Puntos.total` / `Puntos.delta` (menos U+2212, `tnum`).
- **Do** explicar con una línea de texto por qué un botón está deshabilitado.
- **Do** verificar cada cambio en las capturas de Roborazzi, en oscuro y claro, a 320 dp y con
  letra 1.3 y 2.0 — y decir que son renders JVM, no un dispositivo.

### Don't:

- **Don't** escribir `Color(0x…)`, `.sp` o radios sueltos fuera de `ui/theme`.
- **Don't** usar oro como adorno, ni texto amarillo sobre claro (usar `oroTinta` `#7A5A00`).
- **Don't** volver al paño verde, al dorado metálico ni a las tarjetas crema.
- **Don't** anidar tarjetas, ni dar sombra a las filas, ni usar degradados, desenfoques o halos.
- **Don't** usar mayúsculas espaciadas ni "cejas" sobre los títulos.
- **Don't** usar caracteres Unicode como íconos (×, ›, ↩, ⌫): siempre un vector de la familia.
- **Don't** atenuar un componente entero con alfa para expresar un estado.
- **Don't** agregar animaciones en bucle, partículas ni secuencias de carga; el splash no se
  retiene con temporizador.
- **Don't** reordenar la tabla por puntaje ni mover controles entre rondas.
- **Don't** activar color dinámico (Material You).
