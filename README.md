# Chinchón · Anotador

Anotador de puntos para el Chinchón, como app nativa de Android (Kotlin + Jetpack Compose).
Funciona sin conexión, no pide permisos y no recolecta datos.

![Pantallas de la app](docs/img/pantallas.png)

## Descargar

**[Descargar el APK (versión 1.0.0)](https://github.com/NicoRondan/chinchon-anotador/raw/main/descargas/chinchon-anotador-1.0.0.apk)**

Abrí el archivo en un celular Android y aceptá el aviso de "instalar apps desconocidas". Sólo funciona en Android.

## Qué hace

- De 2 a 8 jugadores, en el orden en que están sentados.
- Carga de puntos por ronda con teclado propio: "Cerró" (0) y "Chinchón" (−10).
- El que pasa de 100 queda afuera; puede reengancharse con el puntaje más alto que siga en juego.
- Muestra quién reparte, y rota el reparto solo.
- Relojes de partida y de ronda, historial, deshacer, revancha.
- La partida se guarda sola y sigue donde estaba al volver a abrir la app.

## Estructura

| Carpeta | Contenido |
|---|---|
| `core/` | Reglas del juego en Kotlin puro, con pruebas (incluye una comparación automática contra el HTML original). |
| `app/` | La app Android: pantallas en Compose, tema, splash, pruebas de flujo y capturas. |
| `reference/` | El anotador web original del que partió la app. |
| `docs/` | Guía para publicar (`PUBLICAR.md`), política de privacidad, plan de rediseño y cómo regenerar capturas. |
| `store/` | Ícono y gráfico para la ficha de Google Play. |
| `screenshots/` | Capturas generadas sin emulador (Robolectric + Roborazzi). |

`PRODUCT.md` y `DESIGN.md` describen para quién es la app y su sistema de diseño.

## Compilar

Hace falta JDK 17 o superior y el SDK de Android (plataforma 36, build-tools 36.0.0).
Creá `local.properties` con la ruta del SDK (`sdk.dir=/ruta/al/sdk`) o abrí la carpeta con Android Studio.

```bash
./gradlew :core:test :app:testDebugUnitTest
```

```bash
./gradlew :app:assembleDebug
```

Para la versión firmada, creá `keystore.properties` en la raíz con `storeFile`, `storePassword`,
`keyAlias` y `keyPassword`. Ese archivo y la clave (`*.jks`) no se suben al repositorio.

```bash
./gradlew :app:assembleRelease :app:bundleRelease
```

## Estado

Las pruebas automáticas pasan, pero la verificación visual se hizo con capturas renderizadas sin emulador.
El splash animado, el teclado del sistema, los gestos y la vibración conviene probarlos en un celular real.

## Licencias

La tipografía Archivo se distribuye bajo SIL Open Font License (ver `licenses/`).
