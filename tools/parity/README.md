# Oráculo de paridad con el anotador web original

`generate.mjs` ejecuta el `<script>` **original** de `reference/chinchon-original.html`
(sin tocarlo) en Node, dentro de un DOM falso mínimo, y lo maneja con clicks simulados
siguiendo guiones aleatorios con semilla fija: cantidad de jugadores, nombres raros,
puntajes (negativos, decimales, texto inválido, números grandes), reenganches,
deshacer, cancelar, revancha y nueva partida. `Date.now()` está reemplazado por un
reloj que controla el guion.

Después de cada paso guarda:

- `op` + argumentos: la acción, expresada como llamada a `GameEngine`;
- `now`: el reloj en ese momento;
- `state`: lo que el original guardó en `localStorage` (sin las rondas viejas: sólo
  `roundCount` y `lastRound`; el estado completo va en `final`, al terminar el guion);
- `view`: lo que el original mostró en pantalla (orden del tablero, punteros,
  posiciones finales, relojes, quién reparte).

El test `core/src/test/kotlin/.../ParityOracleTest.kt` repite cada paso con
`GameEngine` y exige el mismo estado y la misma vista.

## Regenerar

```sh
node tools/parity/generate.mjs            # 220 guiones, semilla 20261220, 4 archivos
node tools/parity/generate.mjs --scripts 500 --seed 7 --files 8 --steps 40
./gradlew :core:test
```

Requiere Node 18 o superior, sin dependencias. La salida va a
`core/src/test/resources/parity/games-XX.json` (se borran los anteriores). Con la
misma semilla el resultado es idéntico byte a byte. Si se cambia `--files`, hay que
actualizar la lista de archivos en `ParityOracleTest`.
