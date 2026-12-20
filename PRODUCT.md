# Product

<!-- impeccable:product-schema 1 -->

> Nota de origen: este archivo se escribió sin ronda de preguntas con el dueño (corrida delegada, sin
> mecanismo de respuesta). Todo sale del brief del dueño, del código y del anotador web original
> (`reference/`). Lo que es inferencia está marcado **(inferido)**; lo demás está confirmado por el
> brief o por el comportamiento actual de la app.

## Platform

android

## Users

Amigos y familia argentinos jugando al **Chinchón** con baraja española alrededor de una mesa.
Una sola persona (el que anota) carga los puntos de todos después de cada mano; el resto mira de
lejos y en ángulo.

- **El que anota**: tiene el celular en una mano o apoyado en la mesa, la otra mano ocupada
  (cartas, vaso, mate). Le dictan los puntos en voz alta, a veces todos a la vez. Quiere cargar la
  mano en segundos y volver al juego.
- **La mesa**: mira de reojo a 50–100 cm para saber tres cosas: quién reparte, quién va puntero y
  quién está por pasarse de 100.
- Sesiones de 30 a 90 minutos, pantalla siempre prendida, a veces con poca luz (sobremesa de
  noche), a veces al sol (patio, playa) **(el exterior es inferido)**.
- El celular pasa de mano en mano: no hay "dueño" de la sesión ni cuentas.

## Product Purpose

Reemplazar el papel y la birome: llevar los puntos de una partida de Chinchón sin errores de suma,
recordando a quién le toca repartir y resolviendo en el momento la decisión de reenganche.

Éxito = se carga una mano en menos de 10 segundos sin mirar dos veces, nadie discute una suma, y
si alguien cargó mal un número se corrige sin rehacer la ronda entera.

## Positioning

Es un anotador **de Chinchón**, no un contador genérico: conoce el límite de 100, el reenganche con
el puntaje más alto en juego, el 0 del que cierra, el −10 del chinchón y la rotación del reparto por
orden de silla. Funciona sin conexión, sin permisos y sin cuentas.

## Operating Context

- Mesa con cartas, vasos y poca atención disponible: la app nunca es el centro de la reunión.
- Una mano de Chinchón dura unos minutos; entre carga y carga la pantalla sólo se mira.
- Flujo: nombres en orden de mesa → quién reparte primero → (mano → cargar puntos → eventual
  reenganche) × N → ganador → revancha o partida nueva.
- El sistema puede matar el proceso en cualquier momento: la partida se guarda después de cada
  cambio y vuelve exactamente donde estaba.

## Capabilities and Constraints

Todo esto existe hoy y **tiene que seguir siendo posible**:

- De 2 a 8 jugadores con nombre (hasta 20 caracteres, límite del motor).
- Elegir quién reparte primero; el reparto rota por orden de silla salteando a los que están afuera.
- Carga de puntos por ronda para cada jugador en juego, incluidos 0 y negativos (−10 = chinchón).
- Pasarse de 100 deja afuera; si quedan al menos dos en juego, cada pasado decide si se engancha
  (vuelve con el puntaje más alto en juego) o queda afuera. La carga se puede cancelar sin perder
  lo cargado.
- Deshacer la última ronda (también desde la pantalla final, "des-terminando" la partida).
- Historial por ronda con quién repartió, duración, reenganches y afueras.
- Relojes de partida y de ronda derivados de marcas de tiempo guardadas.
- Pantalla final con posiciones, revancha (mismas sillas) y partida nueva con confirmación cuando
  hay rondas jugadas.
- Estado persistido después de cada cambio y restaurado tras la muerte del proceso.

Restricciones duras:

- La semántica del juego vive en `:core` (`GameEngine`) y está **congelada** (oráculo de paridad
  contra el JS original). Sólo se le agregan funciones puras con tests.
- `applicationId` `app.chinchon.anotador`, minSdk 24, target/compile 36. Sin red, sin analítica,
  sin permisos. Vertical en teléfonos.
- Sin emulador en el entorno de desarrollo: la evidencia visual son renders de Robolectric +
  Roborazzi, nunca pruebas en dispositivo.
- No subir versiones de AndroidX/Compose (ver `gradle/libs.versions.toml`).

Terminología del producto (una sola forma en toda la app): **puntero**, **al borde**, **afuera**
(nunca "fuera"), **se engancha / reenganche / volvió**, **cerró** (mano de 0 puntos), **chinchón**
(−10), **reparte**, **ronda**, **revancha**.

No decidido (queda para el dueño): nombres recientes entre partidas, sorteo de quién reparte,
excluir la partida del backup de Android.

## Brand Commitments

- Nombre: **Chinchón** (anotador). Español rioplatense con voseo, tono de mesa entre amigos:
  directo, corto, sin signos de admiración de marketing ni diminutivos.
- Brief vigente del dueño (textual): *"no es necesario que se vea igual, quiero que se vea mejor.
  usa impeccable para mejorar la ui/ux, agrega un splashscreen"*. La estética del anotador web
  original **ya no es un compromiso**; sí lo son el vocabulario y las reglas.
- Tiene que haber pantalla de inicio (splash) propia.

## Evidence on Hand

- Anotador web original: `reference/chinchon-original-sin-iconos.html` y `reference/screenshots/`.
- Capturas de la app antes del rediseño: `screenshots/baseline/<dispositivo>/` (renders JVM).
- Contrato de tests y capturas: `docs/CAPTURAS.md`, `app/src/test/`.
- No hay métricas de uso, testimonios ni pruebas con usuarios: no inventarlos.

## Product Principles

1. **La mano manda.** Cargar una ronda es el único camino caliente: se hace con el pulgar, abajo,
   sin teclado del sistema ni scroll, y se ve el resultado antes de confirmar.
2. **La mesa lee de lejos.** Los totales son el contenido. Quién reparte, quién va puntero y quién
   está al borde se entienden a un metro, con palabra + forma, no sólo con color.
3. **Un solo orden: el de las sillas.** Tablero, carga, reparto e historial usan el orden de la
   mesa real. Nada se reordena solo.
4. **Nunca perder lo que cargó el que anota.** Lo tipeado sobrevive a cancelar, a rotar, a que el
   sistema mate la app. Corregir un número no obliga a recargar la ronda.
5. **Las reglas no se tocan.** La UI puede prevenir errores (no sumar una ronda a medio cargar),
   pero el resultado de cada ronda lo decide siempre el motor.

## Accessibility & Inclusion

- Objetivo WCAG 2.2 AA: texto ≥ 4.5:1, componentes y gráficos ≥ 3:1, en esquema claro y oscuro.
- Toques ≥ 48×48 dp con ≥ 8 dp de separación; teclas del teclado de puntos ≥ 52 dp.
- Ningún estado se comunica sólo con color: siempre palabra + ícono.
- Respeta el tamaño de letra del sistema (verificado en capturas a 1.3 y 2.0) y "quitar
  animaciones".
- TalkBack: cada jugador se lee como una sola frase; las acciones nombran a quién afectan.
