# Cómo publicar "Chinchón · Anotador" para que la gente lo pueda descargar

> Guía escrita el **20 de diciembre de 2026**. Las reglas de Google cambian seguido: cada dato
> importante tiene el link a la página oficial para que lo puedas volver a chequear.
> Lo que no se pudo confirmar en una página oficial está marcado como **(sin verificar)**.
>
> Nota sobre las fuentes: las páginas de `developer.android.com` se leyeron completas.
> Las de `support.google.com` (Ayuda de Play Console) no se pudieron abrir directamente desde
> el entorno donde se armó esta guía; esos datos salen de los extractos que devuelve el buscador
> sobre esas mismas páginas oficiales. Son confiables, pero conviene que les des una leída vos.

---

## 0. Resumen: qué te recomiendo hacer

**Hacé las dos cosas en paralelo:**

1. **Hoy mismo: compartí el APK firmado por link** (WhatsApp, Google Drive, GitHub).
   Es gratis, no necesitás permiso de nadie y la gente lo instala en 1 minuto.
   Archivo: `dist/chinchon-anotador-<version>.apk`.

2. **Esta misma semana: empezá el trámite de Google Play.**
   Cuesta **US$ 25 una sola vez** y, siendo cuenta personal nueva, tarda como mínimo
   **unas 4 a 6 semanas** hasta que la app aparezca en la tienda (hay una prueba obligatoria
   de **12 personas durante 14 días**). Archivo: `dist/chinchon-anotador-<version>.aab`.

**Por qué conviene no dejar pasar lo de Google Play:** Google está activando en todo el mundo
la "verificación de desarrolladores" de Android. Según su documentación, **empieza a
desplegarse globalmente en enero de 2027** y la fecha objetivo para que todo esté registrado es
el **1 de marzo de 2027**. A partir de ahí, un APK de un desarrollador *no registrado* ya no se
va a poder instalar "tocando y listo" en un celular Android común: la persona tendría que
activar un "flujo avanzado" que incluye **esperar 24 horas**. O sea: **compartir el APK suelto
funciona bien hoy, pero se va a complicar en los primeros meses de 2027** si no registrás la app.
La buena noticia es que la misma cuenta de Play Console de US$ 25 te sirve también para
registrar la app que repartís por fuera de Play (ver sección 3).

| | Compartir el APK | Google Play |
|---|---|---|
| Costo | Gratis | US$ 25 (pago único) |
| Tiempo hasta que alguien lo instala | Minutos | 4 a 6 semanas la primera vez |
| Qué ve el que instala | Avisos de "origen desconocido" | Instalación normal, sin avisos |
| Actualizaciones | Manuales (mandás un APK nuevo) | Automáticas |
| Sirve después de marzo 2027 | Solo si registrás la app (sección 3) | Sí |

### Lo más importante de toda la guía: el archivo de firma (keystore)

Para generar el APK y el AAB se usa un **archivo de firma** (keystore, termina en `.jks` o
`.keystore`) con sus **contraseñas**. Ese archivo es la "identidad" de la app:

- **Hacé copias de seguridad ya** (pendrive + nube privada tuya + anotá las contraseñas en un
  gestor de contraseñas o en papel guardado).
- **No lo pierdas nunca.** Si lo perdés, no vas a poder publicar actualizaciones del APK que ya
  repartiste: la gente tendría que desinstalar la app (y perder la partida guardada) para
  instalar una versión firmada con otro archivo. Tampoco vas a poder registrar la app en la
  verificación de desarrolladores con esa firma.
- **No lo compartas ni lo subas a internet** (ni a GitHub, ni por WhatsApp, ni por mail). El que
  tenga ese archivo y las contraseñas puede publicar apps haciéndose pasar por vos.
- En Google Play hay una red de seguridad (si perdés la "clave de subida" se puede pedir que te
  la cambien, ver sección 2.4), pero para el APK directo **no hay ninguna**.

Fuente: <https://developer.android.com/studio/publish/app-signing> y
<https://developer.android.com/developer-verification/guides/faq> ("If you lose your signing
key you won't be able to register your packages").

---

## 1. Camino rápido: compartir el APK directamente

### 1.1 Checklist para vos

- [ ] Tener el archivo `dist/chinchon-anotador-<version>.apk` (el APK **firmado** de versión
      "release"; no sirve uno "debug").
- [ ] Tener hecha la copia de seguridad del keystore y sus contraseñas.
- [ ] Probarlo en tu celular: instalarlo, jugar una partida de prueba, cerrarlo y volver a abrir.
- [ ] Subirlo a algún lugar y conseguir un link. Opciones, de la más recomendable a la menos:
  1. **GitHub Releases** (gratis): creás una cuenta en github.com, un repositorio (puede ser
     público), entrás a *Releases → Draft a new release*, arrastrás el APK y publicás. Te queda
     un link fijo de descarga y un historial prolijo de versiones.
  2. **Google Drive / Dropbox**: subís el archivo y compartís con "cualquier persona con el
     enlace". Simple, pero el link cambia con cada versión.
  3. **WhatsApp**: mandás el archivo como **Documento** (no como foto). Práctico para la mesa
     de amigos; incómodo para mucha gente.
  4. **Tu propia página** (por ejemplo GitHub Pages, gratis): una página con un botón
     "Descargar" que apunte al archivo de GitHub Releases.
- [ ] Mandar el link junto con las instrucciones de abajo.
- [ ] Cuando saques una versión nueva: generás el APK nuevo **firmado con el mismo keystore**
      y con número de versión más alto, y lo volvés a compartir. La gente lo instala encima
      y **no pierde** sus datos.

### 1.2 Instrucciones para la gente (copiá y pegá)

```
Cómo instalar Chinchón · Anotador en Android

1. Tocá el link y descargá el archivo chinchon-anotador.apk.
2. Abrilo (desde la notificación de descarga o desde la app "Archivos" > Descargas).
3. La primera vez, el celu te va a avisar que "por seguridad, no se permite instalar apps
   desconocidas de esta fuente". Tocá "Configuración" y activá "Permitir de esta fuente"
   (es el permiso para Chrome, WhatsApp o la app desde donde abriste el archivo). Volvé atrás.
4. Tocá "Instalar".
5. Si aparece un cartel de Google Play Protect que ofrece "Analizar la app", aceptá el
   análisis y después tocá "Instalar".
6. Listo: buscá el ícono "Chinchón" entre tus aplicaciones.

La app no pide ningún permiso, no usa internet y no tiene publicidad.
```

Los textos exactos de los carteles cambian según la marca y la versión de Android
**(sin verificar el texto literal en cada marca)**.

### 1.3 Qué problemas puede tener este camino

- **Avisos de seguridad.** Android siempre pide habilitar "instalar apps desconocidas" para la
  app desde donde se abre el archivo, y Play Protect puede mostrar "Se recomienda analizar la
  app" cuando no la conoce. Es normal para cualquier app que no viene de la tienda. Como esta
  app no pide permisos, no debería ser bloqueada, pero los carteles asustan a algunas personas.
  (Descripción del análisis de Play Protect tomada de notas de prensa, no de una página de
  ayuda oficial actual: **sin verificar** el comportamiento exacto a hoy.)
- **Sin actualizaciones automáticas.** Tenés que avisar vos cuando hay versión nueva.
- **Algunas personas no se animan** a instalar algo que no está en la tienda.
- **Desde principios de 2027: verificación de desarrolladores** (sección 3). Es el punto más
  importante: si no registrás la app, instalar el APK va a pasar de "1 minuto" a "activar el
  modo desarrollador, reiniciar y esperar un día".

---

## 2. Google Play, de cero a producción

**Costo total:** US$ 25 (pago único de registro). No hay cuota anual.
Se paga con tarjeta de crédito o débito (no aceptan prepagas). Tu banco/tarjeta puede sumar
impuestos o percepciones locales por ser un consumo en dólares **(sin verificar cuánto)**.
Si la verificación de identidad falla, Google **no devuelve** el dinero, así que cargá los
datos con cuidado y exactamente como figuran en tu documento.

**Tiempo realista para una cuenta personal nueva:**

| Etapa | Cuánto tarda |
|---|---|
| Crear la cuenta y verificar identidad | De unas horas a varios días **(sin verificar el plazo oficial)** |
| Cargar la ficha, formularios y subir el AAB a prueba cerrada | 1 tarde de trabajo |
| Revisión de Google de la primera versión de prueba | Horas a unos días **(sin verificar)** |
| Prueba cerrada obligatoria: 12 testers durante 14 días seguidos | 14 días (más lo que tardes en juntar a los 12) |
| Pedir acceso a producción y que lo revisen | "Normalmente 7 días o menos", a veces más |
| Revisión de la versión de producción | Horas a unos días **(sin verificar)** |
| **Total** | **Entre 4 y 6 semanas si todo sale bien** |

### 2.1 Crear la cuenta de desarrollador (Play Console)

Entrá a <https://play.google.com/console/signup> con una cuenta de Google.

- [ ] **Elegí cuenta "Personal"** (no "Organización").
  - *Personal*: para una persona física. Es la que te corresponde.
  - *Organización*: para empresas; exige un número D-U-N-S (trámite gratuito pero que puede
    tardar hasta 28 días) y sitio web. Las cuentas de organización **no** tienen la exigencia
    de los 12 testers, pero no tiene sentido armar una empresa solo para eso.
- [ ] Tenés que ser **mayor de 18 años**.
- [ ] Activá la **verificación en dos pasos** en tu cuenta de Google **(sin verificar que Play
      Console la exija siempre; la consola nueva de Android sí la exige)**.
- [ ] Pagá los **US$ 25**.
- [ ] **Verificá tu identidad**: la cuenta se vincula a un "perfil de pagos de Google" con tu
      nombre legal y domicilio. Si ese perfil no está verificado, te piden un **documento
      oficial** (DNI o pasaporte). Los datos del documento tienen que coincidir **exactamente**
      con los del perfil.
- [ ] Verificá tu **mail de contacto** y **teléfono** (te mandan un código).
- [ ] **Verificá que tenés un celular Android real**: las cuentas personales nuevas deben
      instalar la app **"Google Play Console"** en un Android y completar ahí la verificación
      del dispositivo. Sin eso no podés publicar.
- [ ] Elegí un **"mail de desarrollador"** público. Conviene crear uno aparte
      (por ejemplo una cuenta de Gmail nueva solo para la app), porque se muestra en la tienda.

**Qué datos tuyos se ven en Google Play (cuenta personal, app gratis sin monetizar):**
tu **nombre legal**, tu **país** y el **mail de desarrollador**. La dirección completa y el
teléfono se muestran solo si monetizás o te declarás "comerciante" (no es tu caso: la app es
gratis y sin publicidad). Una página de ayuda más vieja dice que solo se muestra el mail, así
que tomá esto como "se va a ver tu nombre y apellido" y decidí con eso en mente.

Fuentes:
<https://support.google.com/googleplay/android-developer/answer/6112435> (primeros pasos, tarifa),
<https://support.google.com/googleplay/android-developer/answer/13628312> (datos requeridos),
<https://support.google.com/googleplay/android-developer/answer/10841920> (verificación de identidad).

### 2.2 Requisitos técnicos (ya están resueltos en el proyecto)

- **Nivel de API objetivo (target API):** desde el **31 de agosto de 2026**, las apps nuevas y
  las actualizaciones deben apuntar a **Android 16 (API 36)** o superior. Este proyecto usa
  `targetSdk 36`, así que cumple. (Existía una prórroga hasta el 1 de noviembre de 2026, que
  ya venció.) Google sube este requisito una vez por año: lo esperable es que hacia agosto de
  2027 pida API 37 y haya que sacar una actualización **(sin verificar: todavía no encontré el
  anuncio oficial de la fecha de 2027)**.
  Fuente: <https://developer.android.com/google/play/requirements/target-sdk>
- **Formato AAB:** las apps nuevas se suben a Play como **Android App Bundle (.aab)**, no como
  APK. Por eso el proyecto genera los dos archivos: el `.aab` para Play y el `.apk` para
  compartir directo.
- **Play App Signing (firma de apps de Play):** es obligatorio para apps nuevas. Funciona con
  dos claves:
  - la **clave de firma de la app**, que guarda Google y con la que firma lo que le llega a
    los usuarios;
  - la **clave de subida**, que es la de **tu keystore**, con la que firmás el `.aab` antes de
    subirlo para que Google sepa que sos vos.
  - Si **perdés la clave de subida** o te la roban, podés pedir un **reinicio de la clave de
    subida** desde Play Console y seguir actualizando la app. (Sin Play App Signing, perder la
    clave significaría no poder actualizar nunca más.)
  - La clave que uses para firmar debe tener vencimiento posterior al 22 de octubre de 2033
    (lo recomendado es 25 años o más).
  Fuente: <https://developer.android.com/studio/publish/app-signing>

**Una decisión a tomar al subir el primer AAB (firma):**

- *Opción simple (recomendada si no querés complicarte):* dejar que **Google genere** la clave
  de firma. Consecuencia: la app de Play y el APK que repartiste a mano quedan firmados con
  claves **distintas**. Quien ya tenga el APK instalado va a tener que **desinstalarlo** para
  pasarse a la versión de Play (pierde la partida guardada en curso, nada más).
- *Opción prolija:* en "Firma de apps" elegir **usar tu propia clave** y subirle a Google la
  clave de tu keystore. Así el APK directo y la versión de Play son intercambiables y se
  actualizan una sobre la otra. Requiere un paso técnico extra (exportar la clave con una
  herramienta de Google). La documentación oficial dice que si querés usar la misma firma en
  varias tiendas, tenés que elegir esta opción **al configurar** la app. Después cambiarlo es
  mucho más difícil, así que decidilo antes de subir el primer archivo.

### 2.3 Crear la app y completar todo lo que pide Play Console

En Play Console: **Crear app**.

- [ ] Nombre: `Chinchón: Anotador de puntos`
- [ ] Idioma predeterminado: **Español (Latinoamérica) – es-419**
- [ ] Tipo: **App** (no "Juego": es un anotador, no un juego)
- [ ] **Gratis**. (Ojo: una app publicada como gratis no se puede pasar después a paga —
      **sin verificar** en la página actual, es la regla histórica.)
- [ ] Aceptar las declaraciones.

Después, en el panel aparecen las tareas de **"Contenido de la app"**. Respuestas para esta app:

| Formulario | Qué responder |
|---|---|
| **Política de privacidad** | Es **obligatoria aunque la app no recolecte nada**. Pegá la URL donde publiques `docs/privacy-policy.html` (ver 2.6). |
| **Acceso a la app** | "Todas las funciones están disponibles sin restricciones" (no hay login). |
| **Anuncios** | **No**, la app no contiene anuncios. |
| **Clasificación de contenido** (cuestionario IARC) | Obligatorio para todas las apps. Categoría del cuestionario: la de utilidades / "todos los demás tipos de app". Respondé **No** a todo (violencia, sexo, lenguaje, drogas, apuestas con dinero, interacción entre usuarios, compartir ubicación, compras). El resultado esperable es "Apto para todo público / PEGI 3". *Aclaración sobre apuestas:* la app solo anota puntos de un juego de cartas; no simula apuestas ni maneja dinero. |
| **Público objetivo** | Marcá **13–15, 16–17 y 18 o más**. No marques edades de menos de 13: si incluís niños, la app entra en la "política de Familias", que suma requisitos. Si preguntan si podría atraer a niños sin querer: **No**. |
| **Seguridad de los datos** | Es obligatorio completarlo aunque no recolectes nada. ¿La app recopila o comparte alguno de los tipos de datos de usuario requeridos? → **No**. Con eso el formulario termina y la ficha muestra "No se recopilan datos" / "No se comparten datos con terceros". (Los datos de la partida se guardan solo en el teléfono y nunca salen de ahí: eso para Google **no** cuenta como "recopilar".) |
| **ID de publicidad** | **No** usa. |
| **Apps gubernamentales / funciones financieras / salud / noticias** | **No** a todo. (La lista exacta de declaraciones cambia cada tanto: **sin verificar** cuáles aparecen hoy.) |

En **"Configuración de la tienda"**:

- [ ] Categoría: **Herramientas** (alternativa válida: *Entretenimiento*).
- [ ] Datos de contacto: el mail de desarrollador (obligatorio). Sitio web y teléfono: opcionales.

Fuentes:
<https://support.google.com/googleplay/android-developer/answer/10787469> (Seguridad de los datos),
<https://support.google.com/googleplay/android-developer/answer/10144311> (política de Datos del usuario),
<https://support.google.com/googleplay/android-developer/answer/9859655> (clasificación de contenido),
<https://support.google.com/googleplay/android-developer/answer/9867159> (público objetivo).

**Detalle a tener en cuenta:** la política de Datos del usuario pide que la política de
privacidad esté enlazada en Play Console **y también dentro de la app** (un link o el texto).
Conviene que la app tenga, en alguna pantalla de información, la frase corta de privacidad o
el link a la página.

### 2.4 Ficha de Play Store: textos listos para pegar

Límites oficiales: **nombre 30** caracteres, **descripción breve 80**, **descripción completa
4000**. Fuente: <https://support.google.com/googleplay/android-developer/answer/9859152>

**Nombre de la app** (28 caracteres):

```
Chinchón: Anotador de puntos
```

**Descripción breve** (73 caracteres):

```
Anotá los puntos del chinchón, ronda por ronda. Sin anuncios ni internet.
```

**Descripción completa:**

```
Chinchón · Anotador es la libreta de la mesa, pero en el celu. Cargás a los jugadores, anotás lo que sumó cada uno en cada ronda y la app se encarga de las cuentas.

QUÉ HACE
• Anota los puntos de cada jugador, ronda por ronda, y lleva el total.
• 0 si cerraste, −10 si hiciste chinchón.
• Te dice quién reparte: el reparto va rotando una silla por ronda, en el mismo orden de la mesa.
• Avisa cuando alguien está al borde y cuando se pasó de 100.
• Reenganche: el que se pasa puede volver con el puntaje más alto que siga en juego, o quedar afuera. Vos elegís.
• Historial completo de rondas y la opción de deshacer la última si te equivocaste.
• Cronómetro de la ronda y de la partida.
• Al final, muestra quién ganó y con cuántos puntos.
• La partida queda guardada en el teléfono: si cerrás la app, seguís donde estabas.

SIMPLE Y SIN VUELTAS
• Gratis.
• Sin publicidad.
• Sin registrarte ni crear cuentas.
• Funciona sin internet.
• No pide ningún permiso y no recolecta ningún dato.

Ideal para la sobremesa, las vacaciones, el club o donde haya un mazo de cartas españolas.

Esta app es solo un anotador de puntos: no es un juego de cartas ni permite jugar por dinero.
```

*(Antes de publicar, revisá que cada punto de "Qué hace" coincida con la versión final de la app.)*

**Notas de la versión** (para la primera):

```
Primera versión de Chinchón · Anotador.
```

No uses en los textos frases como "la mejor", "N.º 1", "gratis" en el **nombre**, ni emojis
repetidos o palabras clave amontonadas: la política de metadatos de Play lo prohíbe.
Fuente: <https://support.google.com/googleplay/android-developer/answer/9898842>

### 2.5 Gráficos que pide la ficha

| Gráfico | Requisito | Obligatorio |
|---|---|---|
| **Ícono** | 512 × 512 px, PNG de 32 bits (con transparencia), máximo 1024 KB | Sí |
| **Gráfico de funciones** | 1024 × 500 px, JPG o PNG de 24 bits (sin transparencia) | Sí |
| **Capturas de pantalla de teléfono** | **Mínimo 2** (se pueden subir hasta 8 **(sin verificar el máximo)**). JPG o PNG de 24 bits; cada lado entre 320 y 3840 px; el lado largo no puede superar 2,3 veces el corto (ojo: una captura de un celu muy alargado puede pasarse y hay que recortarla). Recomendado: 4 a 6 capturas verticales de 1080 × 1920. | Sí |
| Capturas de tablet de 7" y 10" | Mismos formatos | No |
| Video | Link de YouTube | No |

Ideas de capturas: (1) pantalla "¿Quiénes juegan?", (2) tablero con puntajes en plena partida,
(3) carga de puntos de una ronda, (4) cartel de reenganche, (5) pantalla del ganador, (6) historial.

Fuente: <https://support.google.com/googleplay/android-developer/answer/9866151>

### 2.6 Publicar la política de privacidad (gratis, con GitHub Pages)

1. En `docs/privacy-policy.html`, reemplazá `[TU EMAIL DE CONTACTO]` por tu mail de
   desarrollador y completá la fecha y tu nombre si falta.
2. Creá una cuenta en <https://github.com> y un repositorio **público** (por ejemplo
   `chinchon-anotador`).
3. Subí el archivo con el nombre `privacy-policy.html` (o `index.html`).
4. En el repositorio: *Settings → Pages → Source: "Deploy from a branch"* → rama `main`,
   carpeta `/ (root)` → *Save*.
5. En un par de minutos queda online en
   `https://TU-USUARIO.github.io/chinchon-anotador/privacy-policy.html`. Esa es la URL que va
   en Play Console.

Tiene que ser una página web pública (no un PDF ni un documento que pida iniciar sesión).

### 2.7 La prueba cerrada obligatoria: 12 testers, 14 días

Regla oficial vigente: las cuentas **personales creadas después del 13 de noviembre de 2023**
deben hacer una **prueba cerrada con al menos 12 testers que hayan estado inscriptos de forma
continua durante los 14 días previos** al momento de pedir el acceso a producción. (Hasta
diciembre de 2024 eran 20 testers; hoy son 12.)
Fuente: <https://support.google.com/googleplay/android-developer/answer/14151465>

Paso a paso:

- [ ] (Opcional) *Pruebas → Prueba interna*: subí el `.aab` y probá vos primero. La prueba
      interna **no cuenta** para el requisito.
- [ ] *Pruebas → Prueba cerrada → Crear versión*: subí `dist/chinchon-anotador-<version>.aab`.
- [ ] En *Testers*, creá una lista con los **mails de Google (Gmail)** de tus testers.
      **Invitá a 15–20 personas**, no a 12 justas: si alguno se baja, el que se va antes de
      los 14 días no cuenta.
- [ ] Elegí los países (al menos Argentina) y mandá la versión a revisión.
- [ ] Cuando Google la apruebe, copiá el **link de participación** y mandáselo a los testers
      con este mensaje:

```
¡Hola! Estoy por publicar mi app "Chinchón · Anotador" en Google Play y Google me pide
que 12 personas la prueben durante 14 días. ¿Me das una mano?

1. Abrí este link desde tu celular Android, con la misma cuenta de Gmail que me pasaste: [LINK]
2. Tocá "Convertirme en tester".
3. Tocá "Descargar en Google Play" e instalá la app.
4. Usala alguna vez durante estas dos semanas y, lo más importante: NO te salgas de la
   prueba ni desinstales la app hasta que te avise (son 14 días).

¡Gracias!
```

- [ ] Esperá **14 días corridos** con 12 o más inscriptos **sin interrupciones**. En el panel
      de Play Console se ve el contador.
- [ ] Pediles a los testers que la abran de verdad y, si podés, sacá una actualización chica
      durante la prueba con algo que te hayan comentado: Google mira que haya habido uso real
      y que hayas hecho algo con los comentarios (esto último sale de experiencias de otros
      desarrolladores: **sin verificar** como requisito formal).
- [ ] La **prueba abierta no reemplaza** a la cerrada para este requisito **(sin verificar
      en la página oficial; lo reportan otros desarrolladores)**.

Ojo con los servicios pagos que "venden 12 testers": no hacen falta y Google puede
rechazar pruebas sin uso real. Con familia, amigos y la barra del chinchón alcanza.

### 2.8 Pedir acceso a producción y publicar

- [ ] Cuando se cumplan los 14 días, en el panel se habilita **"Solicitar acceso a producción"**.
      **No es automático**: hay que pedirlo.
- [ ] Vas a tener que contestar un cuestionario sobre la prueba (cómo conseguiste a los
      testers, qué comentarios te dieron, qué cambiaste) y sobre la app (a quién está dirigida,
      por qué está lista). Contestá con detalle y honestidad. Ejemplo de respuestas:
  - *Testers:* "Amigos y familiares con los que juego al chinchón; la usaron en partidas reales."
  - *Comentarios:* los que te hayan hecho (tamaño de letra, algún botón, etc.) y qué ajustaste.
  - *Para quién es:* "Para cualquier persona que juegue al chinchón y quiera anotar los puntos
    sin papel. Es gratis, sin anuncios y funciona sin conexión."
- [ ] La revisión de la solicitud tarda **"normalmente 7 días o menos"**, a veces más. Si la
      rechazan, suele ser por poca actividad de los testers: hay que seguir probando y volver
      a pedir.
- [ ] Con el acceso aprobado: *Producción → Crear versión* → subir el `.aab` (o promover la
      versión de la prueba cerrada) → elegir países → **Enviar a revisión**.
- [ ] Cuando Google la aprueba, la app queda en `https://play.google.com/store/apps/details?id=app.chinchon.anotador`.
      Ese es el link para compartir.

### 2.9 Mantenimiento después de publicar

- Para actualizar: generás un `.aab` nuevo con número de versión más alto, firmado con el
  **mismo keystore**, y lo subís a Producción.
- **Una vez por año** (hacia agosto) hay que actualizar el "target API" y subir una versión
  nueva, aunque no cambies nada más. Si no, la app deja de mostrarse a usuarios con Android
  más nuevo.
- Mantené al día tu mail y tus datos en Play Console: Google cierra cuentas que no responden
  a sus verificaciones periódicas **(sin verificar plazos)**.
- Revisá el mail de la cuenta: los avisos de política llegan ahí y tienen fecha límite.

---

## 3. La "verificación de desarrolladores" de Android (afecta al APK compartido)

Esto es **nuevo** y es independiente de Google Play: aplica a **cualquier** app que se instale
en un Android "certificado" (prácticamente todos los celulares de marca que vienen con Play
Store), venga de donde venga.

### 3.1 Qué es y en qué fechas

Dato por dato, de la documentación oficial:

- Android va a exigir que toda app esté **registrada por un desarrollador verificado** para
  poder instalarse en dispositivos certificados con **Android 8 o superior**.
- **30 de septiembre de 2026:** empezó a regir en **Brasil, Indonesia, Singapur y Tailandia**,
  y por ahora solo para instalaciones desde las tiendas participantes (Google Play, Galaxy
  Store, Honor, Oppo, Xiaomi, Transsion/Palm Store, vivo).
- **Hoy (diciembre 2026) en Argentina:** no rige todavía. La propia FAQ dice que si la app se
  instala directo (sideload) o desde otras tiendas, los requisitos "todavía no aplican".
  **Compartir tu APK hoy funciona como siempre.**
- **Enero de 2027:** "empieza el despliegue global" con esas siete tiendas, y las protecciones
  "se van a ir expandiendo gradualmente a todos los países para cubrir **todas las fuentes de
  instalación**".
- **1 de marzo de 2027:** fecha objetivo que Google les da a las tiendas y desarrolladores
  para tener todo verificado y registrado ("in effect for other stores by March 2027").
- La página principal del programa es más vaga y solo dice "se expandirá globalmente en 2027".
  **Sin verificar:** la fecha exacta en que el APK directo sin registrar va a dejar de
  instalarse normalmente **en Argentina** (Google habla de despliegue "gradual, durante varios
  meses"). Lo prudente es tomar **el 1 de marzo de 2027** como fecha límite.

Fuentes:
<https://developer.android.com/developer-verification>,
<https://developer.android.com/developer-verification/guides>,
<https://developer.android.com/developer-verification/guides/faq>,
<https://developer.android.com/developer-verification/guides/distributor-resources> (de acá salen
"enero 2027" y "1 de marzo de 2027").

### 3.2 Qué pasa con un APK de una app NO registrada cuando esto rija

No se va a poder instalar ni actualizar de la forma normal. Quedan dos caminos para el usuario:

- **"Flujo avanzado"** (pensado para usuarios expertos; se configura una sola vez):
  1. activar el modo desarrollador en los ajustes;
  2. confirmar que nadie lo está presionando para hacerlo;
  3. reiniciar el teléfono y volver a autenticarse;
  4. **esperar un día (24 horas)** y confirmar con huella, cara o PIN;
  5. elegir si lo habilita por 7 días o para siempre. Igual va a ver un cartel de
     "desarrollador no verificado" con el botón "Instalar de todos modos".
- **ADB** (conectando el celular a una computadora con herramientas de desarrollador): sigue
  funcionando sin cambios.

Para tu público (gente que quiere anotar el chinchón) ninguno de los dos es razonable.
**Conclusión: hay que registrar la app.**

### 3.3 Tus opciones para registrarla

| Opción | Costo | Documento | Alcance | Para quién |
|---|---|---|---|---|
| **A. Cuenta de Play Console** (la misma de la sección 2) | US$ 25 (ya los pagás para Play) | Sí (la verificación de Play ya cuenta) | Sin límite. Sirve para la app en Play **y** para el APK que repartís por fuera | **Recomendada** |
| **B. Android Developer Console – distribución completa** | US$ 25 | Sí | Sin límite, solo fuera de Play | Si decidís **no** publicar en Play |
| **C. Android Developer Console – distribución limitada** | **Gratis** | **No** (solo cuenta de Google con verificación en dos pasos, perfil de pagos con nombre y domicilio, y un mail de contacto) | Hasta **50 dispositivos**; cada persona tiene que aceptar una invitación (por link o código QR) | Si solo es para familia y amigos |
| **D. No registrar** | Gratis | No | Solo quien haga el "flujo avanzado" de 24 h o use ADB | No recomendada |

Detalles:

- **Opción A:** si ya tenés cuenta de Play Console, la verificación de identidad que hiciste
  ahí vale también para esto, y cuando creás la app en Play el nombre de paquete
  (`app.chinchon.anotador`) queda registrado automáticamente a tu nombre. Para el APK que
  repartís por fuera hay que **registrar además la clave de tu keystore** desde la página
  "Verificación de desarrolladores de Android" de Play Console (la consola permite varias
  claves para un mismo paquete). **Sin verificar:** los pasos exactos de pantalla; la
  documentación dice que se puede pero no los detalla.
  Fuente: <https://developer.android.com/developer-verification/guides/google-play-console>
- **Opciones B y C:** se hacen en <https://android.google.com/developerconsole>. El registro de
  la app pide el nombre de paquete y la **huella SHA-256 del certificado** de tu keystore, y
  para probar que la clave es tuya te hacen subir un APK firmado con ella.
  Se puede pasar de cuenta limitada a completa más adelante, pero **no** al revés.
  Fuentes: <https://developer.android.com/developer-verification/guides/android-developer-console>,
  <https://developer.android.com/developer-verification/guides/limited-distribution>
- En todos los casos necesitás el **keystore original**: sin él no se puede registrar.

**Plan sugerido:** abrí la cuenta de Play Console esta semana (opción A). Con eso resolvés Play
y el registro del APK con un solo pago y una sola verificación de identidad. Si por lo que sea
no querés dar tu documento, usá la opción C y repartí el APK solo a tu grupo (hasta 50 celulares).

---

## 4. Alternativas: tabla comparativa

| Alternativa | Costo | Esfuerzo | Alcance | Contras / comentarios |
|---|---|---|---|---|
| **APK por link (GitHub Releases, Drive, WhatsApp, web propia)** | Gratis | Muy bajo | El que reciba el link | Avisos de "origen desconocido" y Play Protect; sin actualizaciones automáticas; desde 2027 requiere registrar la app (sección 3). |
| **Google Play** | US$ 25 único | Alto la primera vez (4–6 semanas, 12 testers × 14 días) | Máximo: casi todos los Android de Argentina | Trámite largo; se ve tu nombre legal; mantenimiento anual del target API. |
| **PWA: el HTML original publicado en GitHub Pages** | Gratis | Muy bajo (ya existe) | Cualquiera con el link; **sirve también para iPhone** | Se "instala" desde el menú del navegador ("Agregar a pantalla de inicio" / "Instalar app"); no figura en ninguna tienda; hay gente que no sabe hacerlo. El HTML original intenta registrar un archivo `sw.js` que no viene incluido: para que funcione **sin conexión** hay que agregar ese archivo junto con el `manifest`. No le afecta la verificación de desarrolladores porque no es un APK. |
| **TWA (Trusted Web Activity)**: empaquetar la PWA para subirla a Play | US$ 25 (cuenta de Play) | Medio-alto | El de Play | Pasa por **los mismos requisitos de Play** (cuenta, 12 testers, formularios) y además depende de tener la web siempre online. Ya teniendo la app nativa, **no tiene sentido**. |
| **F-Droid** | Gratis | Alto | Chico (público técnico; hay que instalar antes la tienda F-Droid) | Solo acepta apps de **código abierto** y las compila ella misma desde el código fuente con herramientas 100 % libres; la inclusión tarda semanas. F-Droid se opone públicamente a la verificación de desarrolladores y no está claro cómo va a funcionar en celulares certificados en 2027 **(sin verificar)**. |
| **IzzyOnDroid** (repositorio compatible con F-Droid) | Gratis | Medio | Chico | Toma el APK ya compilado de tus GitHub Releases, pero también exige código abierto. Requisitos exactos (límite de tamaño, etc.) **sin verificar**. |
| **Amazon Appstore** | — | — | **Nulo en celulares** | Amazon **cerró** su tienda para celulares y tablets Android el 20 de agosto de 2025; solo sigue en dispositivos Fire. No sirve. |
| **Samsung Galaxy Store** | Registro sin costo | Medio-alto | Solo celulares Samsung | Para distribuir hay que obtener el estado de "vendedor comercial"; hay respuestas de Samsung que indican que piden datos de empresa/D-U-N-S, así que **no está claro que un particular pueda** **(sin verificar)**. Es una de las tiendas que ya exige verificación de desarrolladores. |
| **Huawei AppGallery** | Sin costo publicado **(sin verificar)** | Medio | Chico en Argentina (celulares Huawei sin servicios de Google) | Admite desarrolladores individuales con verificación de identidad (documento; a veces tarjeta bancaria). |
| **Uptodown** | Gratis según su propia página | Bajo-medio | Medio (tienda española, conocida en Latinoamérica) | Cuenta de desarrollador validada + revisión (antivirus). Los usuarios instalan igual un APK, con los mismos avisos. |
| **Aptoide** | Hay vía gratuita, con información contradictoria sobre planes pagos **(sin verificar)** | Bajo-medio | Chico | Mismos avisos de APK. |
| **APKPure** | **Sin verificar** | **Sin verificar** | Medio | No encontré un proceso oficial de envío para desarrolladores. Suelen copiar apps de Play por su cuenta. |
| **itch.io** | Gratis | Bajo | Chico (público gamer) | Permite subir un APK para descargar **(política actual sin verificar)**; está pensado para juegos, no para un anotador. |

**Importante para todas las alternativas que reparten un APK** (Uptodown, Aptoide, F-Droid,
itch.io, etc.): en 2027 van a depender igual de que la app esté registrada en la verificación
de desarrolladores (sección 3).

---

## 5. Plan concreto, en orden

**Hoy**
- [ ] Copia de seguridad del keystore y contraseñas (dos lugares distintos).
- [ ] Probar `dist/chinchon-anotador-<version>.apk` en tu celular.
- [ ] Subirlo a GitHub Releases (o Drive) y mandar el link con las instrucciones de 1.2.

**Esta semana**
- [ ] Crear la cuenta personal de Play Console (US$ 25) y completar la verificación de
      identidad y del dispositivo.
- [ ] Publicar la política de privacidad en GitHub Pages (2.6).
- [ ] Armar la lista de 15–20 testers con sus mails de Gmail.

**Apenas te aprueben la cuenta**
- [ ] Crear la app, completar "Contenido de la app" y la ficha (2.3 a 2.5).
- [ ] Decidir lo de la firma (2.2) y subir el `.aab` a prueba cerrada (2.7).
- [ ] Registrar también la clave de tu keystore para el APK directo (3.3, opción A).

**Día 14 de la prueba**
- [ ] Solicitar acceso a producción (2.8).

**Antes del 1 de marzo de 2027**
- [ ] Confirmar en Play Console (página "Verificación de desarrolladores de Android") que
      `app.chinchon.anotador` figura como **Registrada**, tanto para la clave de Play como para
      la de tu APK directo.

---

## 6. Lista de cosas marcadas "sin verificar"

Para que las chequees vos en la página oficial o en la propia consola:

1. Fecha exacta en que el APK directo sin registrar deja de instalarse normalmente en Argentina
   (oficial: despliegue global gradual desde enero de 2027, objetivo 1 de marzo de 2027).
2. Pasos de pantalla para registrar, desde Play Console, la clave de una app distribuida fuera de Play.
3. Requisito de target API para 2027 (esperable: API 37 hacia agosto de 2027).
4. Plazos de verificación de la cuenta y de revisión de cada versión.
5. Impuestos locales sobre el pago de US$ 25.
6. Lista exacta de declaraciones de "Contenido de la app" y redacción actual de las preguntas
   de Seguridad de los datos y del cuestionario de clasificación.
7. Máximo de capturas de pantalla (8) y regla "gratis no puede pasar a pago".
8. Que la prueba abierta no cuenta para los 12 testers; y qué mira exactamente Google sobre la
   "actividad" de los testers.
9. Textos literales de los carteles de instalación y de Play Protect en cada marca.
10. Situación actual de Samsung Galaxy Store para particulares, costo de Huawei AppGallery,
    planes de Aptoide, proceso de APKPure, política de itch.io para APK, requisitos de
    IzzyOnDroid y cómo va a funcionar F-Droid con la verificación de desarrolladores.
11. Todo lo tomado de `support.google.com`: no se pudo abrir la página completa desde el entorno
    de trabajo; los datos (US$ 25, 12 testers / 14 días, verificación de dispositivo, política
    de privacidad obligatoria, límites 30/80/4000, medidas de gráficos) vienen de extractos del
    buscador sobre esas páginas oficiales.
