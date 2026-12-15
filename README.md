# AYNIQUEST V3

Turismo cultural interactivo de Puno, Perú. Proyecto de tres integrantes para SIS 227 — Desarrollo de Plataformas II, Universidad Nacional del Altiplano.

## Abrir en Android Studio en Windows o Linux Mint

1. Extrae el ZIP y abre la carpeta `AYNIQUEST`, donde está `settings.gradle.kts`.
2. Usa un JDK compatible con Gradle 8.9; se recomienda JDK 17 para reproducir la entrega. Se selecciona en **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**.
3. En SDK Manager comprueba **Android SDK Platform 35** y **Android SDK Build-Tools 34.0.0**. Android Studio normalmente crea `local.properties` con la ruta de tu SDK.
4. Sincroniza Gradle. La primera sincronización necesita internet para descargar dependencias.
5. Ejecuta `app` en un teléfono Android 7.0 o posterior (API 24+) o un emulador. Para el mapa integrado se requieren servicios de Google Play; en emuladores usa una imagen con Google APIs/Google Play.

En Windows, desde PowerShell en la raíz del proyecto, ejecuta lo siguiente. Conserva la ruta del SDK que crea Android Studio.

```powershell
.\gradlew.bat :app:assembleDebug
```

En Linux Mint usa la terminal en la raíz del proyecto.

```bash
chmod +x gradlew
./gradlew :app:assembleDebug
```

El APK resultante está en `app/build/outputs/apk/debug/app-debug.apk`.

La aplicación compila con la clave de Maps vacía. El APK V3 incluye un plano interactivo local del centro de Puno y la bahía hasta los Uros. Google Maps se habilita al configurar la clave y volver a compilar. No se necesita clave para probar las fotos, las misiones, el progreso ni las indicaciones externas.

## Configurar Google Maps

1. En [Google Cloud](https://console.cloud.google.com/) crea o selecciona tu proyecto. Habilita **Maps SDK for Android** y la facturación que exige Google Maps Platform.
2. Crea una clave y restringe su API a **Maps SDK for Android**. En las restricciones de aplicación selecciona Android y agrega el paquete `pe.edu.unap.ayniquest` y la huella SHA-1 de tu firma de depuración.
3. En Windows ejecuta `.\gradlew.bat signingReport`. En Linux Mint obtén la huella de **tu equipo** con el siguiente comando.

```bash
./gradlew signingReport
```

4. Agrega solo la línea de la clave a `local.properties` sin comillas. Conserva el `sdk.dir` que generó Android Studio en tu equipo.

```properties
MAPS_API_KEY=TU_CLAVE_REAL
```

`local.properties.example` sirve de referencia. `local.properties` está excluido de Git y de la entrega. No pongas la clave en archivos Kotlin ni en el repositorio. En Android una clave usada por el SDK se incorpora al APK: las restricciones de paquete, firma y API son las que limitan su uso.

5. Vuelve a compilar e instalar. Cambiar el archivo después de instalar un APK no modifica ese APK. Para actualizar sin perder el progreso, usa la misma firma que en la instalación anterior. Si compilas en otra computadora, la firma de depuración puede cambiar. Android rechaza la actualización con firma distinta. Desinstalar borra el progreso local.

Los 21 atractivos se agrupan en cuatro categorías. En **Lugares** puedes buscar, filtrar y encuadrar los resultados. Toca un círculo con un número para separar los lugares del grupo. Un toque corto en una foto muestra su tarjeta y una pulsación prolongada permite ver las fotos hasta soltar el dedo. **Explorar lugar** abre la ficha. **Cómo llegar** usa [Google Maps URLs](https://developers.google.com/maps/documentation/urls/get-started) sin Routes API. Para los Uros se indica el tramo a pie hasta el embarcadero.

Si falta la clave, los servicios de Google o la conexión, aparece el plano local. El botón **Lugares** abre el catálogo. El plano admite desplazamiento y zoom y muestra el GPS si está dentro de su cobertura. El botón de encuadre vuelve al centro de Puno y quita los filtros. Una clave inválida o mal restringida también puede producir un mapa vacío: comprueba Maps SDK, facturación, paquete y SHA-1.

## Recorrido rápido para demostrarla

1. En **Inicio**, abre la Catedral, el Arco Deustua o Huajsapata y lee su historia y la consulta de Wikipedia.
2. Pulsa **Iniciar misión**. El modo demostración está activado inicialmente y no necesita GPS.
3. Elige una respuesta y pulsa **Comprobar respuesta**. Una respuesta incorrecta permite reintentar; una correcta guarda 100 puntos.
4. Completa las tres misiones para alcanzar 300 puntos y el nivel **Guardián de Puno**.
5. Abre **Progreso**, cierra por completo la aplicación y vuelve a abrirla: los datos deben conservarse. Reabrir una misión completada no entrega puntos adicionales.
6. Con la clave configurada, prueba **Mapa**, sus marcadores, **Mi ubicación** y **Cómo llegar**.

Para volver al estado inicial en una exposición se pueden borrar los datos de AYNIQUEST desde los ajustes de aplicaciones de Android; esto elimina el progreso de ese dispositivo.

## Pantallas y comportamiento

| Pantalla | Funciones |
| --- | --- |
| Inicio | Presentación, búsqueda de 21 lugares, filtros, acceso al mapa, misiones y progreso. |
| Mapa | Google Maps, marcadores, selección, ubicación a petición e indicaciones externas; catálogo alternativo. |
| Detalle | Imagen, historia local verificable, enlaces a las fuentes de cada lugar, consulta real a MediaWiki y acceso a misión. |
| Misiones | Tres preguntas, validación, reintentos y recompensa única por lugar. Los retos se abren en un diálogo dentro de esta pantalla. |
| Progreso | Puntos, misiones, niveles, cuatro insignias y distinción entre demostración y visita. |

El modo **visita** comprueba que la lectura GPS tenga menos de dos minutos, precisión de 100 m o mejor y distancia de hasta 150 m al atractivo. Se solicita ubicación solo al pulsar el botón, sin rastreo en segundo plano. Una ubicación aproximada puede no alcanzar esa precisión; se muestra el motivo y se conserva el modo demostración como alternativa.

Ambos modos comparten las mismas recompensas. Una misión completada en demostración no puede volverse a cobrar en visita, ni se transforma automáticamente en una visita verificada. Las insignias se obtienen en ambos modos; el contador **Visitas** incluye únicamente misiones completadas con ubicación verificada.

Los niveles son: 0 puntos, **Nuevo caminante**; 100, **Caminante del lago**; 200, **Explorador cultural**; 300, **Guardián de Puno**. Las insignias corresponden a cada lugar y a completar el circuito.

## Organización del código

Arquitectura MVVM sencilla. Las pantallas reciben estado y callbacks; el ViewModel coordina las reglas y los repositorios. No hay backend, cuentas de usuario ni claves para Wikipedia.

| Ubicación dentro de `app/src/main/java/pe/edu/unap/ayniquest/` | Responsabilidad |
| --- | --- |
| `MainActivity.kt` | Inicia Compose. |
| `AyniQuestApplication.kt` | Una instancia compartida de cada repositorio y de DataStore. |
| `navigation/AyniQuestApp.kt` | NavController, NavHost, cinco destinos y permisos. |
| `ui/AyniViewModel.kt` | Estado compartido, validación, guardado y consultas. |
| `ui/screens/` | Las cinco pantallas. `PhotoMap.kt` observa los gestos sobre las posiciones proyectadas y `LocalCityMap.kt` dibuja el plano sin conexión. |
| `ui/components/QuestComponents.kt` | Tarjetas, imágenes, mensajes e indicador de progreso. |
| `ui/theme/Theme.kt` | Colores inspirados en el Titicaca, tipografía y formas. |
| `model/` | Modelos y reglas de misión independientes de la interfaz. |
| `data/PlaceCatalog.kt` | Lugares, historias, coordenadas y preguntas. |
| `data/ProgressRepository.kt` | DataStore Preferences: modo e IDs únicos completados. |
| `data/TourismRepository.kt` | HTTP a MediaWiki, lectura JSON, selección del apartado y caché en memoria. |
| `data/LocationService.kt` | Obtiene una ubicación puntual con permiso. |
| `util/DeviceTools.kt` | Conectividad e intents de enlaces. |

Los puntos se calculan a partir de los IDs completados. La escritura atómica de DataStore evita recompensas duplicadas incluso ante solicitudes simultáneas. El guardado confirmado precede al mensaje de recompensa. Si el almacenamiento falla se muestra un error y no se confirma la recompensa. El progreso se conserva al cerrar la app; se elimina al borrar sus datos o desinstalarla.

Se aplican los conceptos de los seis PDF revisados: Column, Row, Box, Text, Button, Card, Image, estados con `remember`/`rememberSaveable`, `mutableStateOf`, elevación de estado y navegación. Entre las animaciones se incluyen las siguientes.

- `animateFloatAsState`: avance del indicador de progreso.
- `Crossfade`: carga, resultado y error de Wikipedia.
- `AnimatedVisibility`: respuesta al reto cultural.

## API y funcionamiento sin conexión

Se utiliza [MediaWiki Action API](https://www.mediawiki.org/wiki/API:Query) en `https://es.wikipedia.org/w/api.php`, con `action=query`, `prop=extracts`, `format=json`, `formatversion=2` y texto plano. La Catedral tiene artículo propio; Arco Deustua y Huajsapata usan sus apartados en el artículo **Puno**, ya que no tienen artículos individuales en español en la revisión realizada. Si cambia la estructura, se identifica el resultado como **Contexto de Puno**.

Ejemplo de consulta de la Catedral:

```text
https://es.wikipedia.org/w/api.php?action=query&format=json&formatversion=2&prop=extracts&exintro=1&explaintext=1&titles=Catedral%20de%20Puno
```

Las consultas se realizan fuera del hilo principal, con tiempos límite y reintento. La caché en memoria evita repetir la descarga de Puno durante una misma ejecución; no se conservan respuestas fallidas. Los extractos se identifican como Wikipedia, se enlaza el artículo original y se indica CC BY-SA 4.0.

Las historias base, preguntas, fotografías, plano local y progreso funcionan sin internet. Google Maps necesita configuración y conectividad. Tanto con el plano como con el mapa de Google, los enlaces externos necesitan una aplicación que los abra y conexión para obtener rutas. La API ofrece un error claro y conserva disponible la historia local.

## Datos y recursos utilizados

Cada ficha tiene enlaces de información y ubicación en `data/PlaceCatalog.kt`. Las imágenes de Puno Milenario, Royedi, el Museo de la Coca y Laykakota son de contexto y se identifican en la aplicación. La tabla recoge los tres lugares con misión.

| Lugar | Latitud, longitud | Fuente histórica | Fuente de coordenadas |
| --- | --- | --- | --- |
| Catedral de Puno | -15.84111111, -70.02916667 | [MINCETUR, ficha 408](https://consultasenlinea.mincetur.gob.pe/fichaInventario/index.aspx?cod_Ficha=408) | [Artículo y coordenadas de Wikipedia](https://es.wikipedia.org/wiki/Catedral_de_Puno), contrastadas mediante la API. |
| Arco Deustua | -15.83469315, -70.02893418 | [MINCETUR, ficha 954](https://consultasenlinea.mincetur.gob.pe/fichaInventario/index.aspx?cod_Ficha=954) | [MINCETUR, anexo de zonas turísticas, octubre de 2025](https://transparencia.mincetur.gob.pe/documentos/newweb/portals/0/transparencia/pmi/Anexo_4-CPS-CB-ZonaDesarrolloTuristico-14102025.pdf). |
| Cerrito de Huajsapata | -15.84088889, -70.03133333 | [MINCETUR, ficha 956](https://consultasenlinea.mincetur.gob.pe/fichaInventario/index.aspx?cod_Ficha=956) | [Dirección de Hidrografía y Navegación, junio de 2025](https://www.dhn.mil.pe/Archivos/avilona_puno/avilonas/2025/06-2025.pdf), posición de la cima 15°50′27.2″ S, 70°01′52.8″ O convertida a decimal. |

Las 45 fotos de Wikimedia Commons se incluyen como WebP optimizadas. Al tocar una foto en la ficha, el visor muestra autor, fecha, licencia y enlace al archivo original. Los créditos y enlaces de licencia también están en `data/TourismGallery.kt`. Los archivos adaptados conservan la licencia indicada para cada original. Las fechas de archivo de la Catedral y del Arco Deustua corresponden a la publicación en la revista *Ciudad y Campo y Caminos*.

El plano local se dibujó con datos de [© OpenStreetMap y sus colaboradores](https://www.openstreetmap.org/copyright), bajo ODbL. Cubre Puno y su bahía entre las longitudes −70.051 y −69.946 y las latitudes −15.864 y −15.804. El centro histórico dispone de una segunda imagen de mayor detalle. Es una referencia de ubicación. Para la navegación a pie se abre Google Maps.

Se revisó una sola vez [Sample_Maps_Routes](https://github.com/mighel15/Sample_Maps_Routes). Se tomó la idea de combinar GoogleMap, estado de cámara y marcadores con una pantalla Compose y ViewModel. La implementación de AYNIQUEST es propia; no se reutilizaron su backend de rutas ni su integración de Routes API. Referencias de integración: [Maps Compose oficial](https://github.com/googlemaps/android-maps-compose), [configuración del SDK](https://developers.google.com/maps/documentation/android-sdk/get-api-key).

## Verificación

En Windows ejecuta `.\gradlew.bat :app:testDebugUnitTest`. En Linux Mint usa el siguiente comando para las pruebas de reglas, persistencia y lectura de la API.

```bash
./gradlew :app:testDebugUnitTest
```

Las pruebas comprueban los filtros, la agrupación, el catálogo, respuestas correctas e incorrectas, requisitos GPS, bloqueo de duplicados entre modos, escritura simultánea, reapertura del almacenamiento, niveles y lectura de apartados de Wikipedia.

Prueba el mapa autenticado con la clave configurada. Para la ubicación real se requiere permiso y un dispositivo o emulador con servicios de Google.

Pruebas manuales recomendadas en el dispositivo: recorrer las cinco pantallas; responder mal y luego bien; repetir una misión; cerrar y abrir la app; retirar el permiso; desactivar internet; comprobar marcadores e indicaciones con la clave configurada.

Versiones fijadas: AGP 8.7.3, Gradle 8.9, Kotlin/Compose Compiler 2.0.21, Compose BOM 2024.12.01, Material 3, Navigation 2.8.5, Lifecycle 2.8.7, DataStore 1.1.1, Maps Compose 6.4.1 y Play Services Location 21.3.0. No es necesario actualizar dependencias para abrir esta entrega.
