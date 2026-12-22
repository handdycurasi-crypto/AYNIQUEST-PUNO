# AYNIQUEST · Cambios de V5.2 a V5.3

**Universidad Nacional del Altiplano, Puno · SIS227 · Desarrollo de Plataformas II**  
Docente Ing. Miguel Romilio Aceituno Rojo · 20 de diciembre de 2026  
Equipo CURASI ZEVALLOS HANDDY RONALD, YANA MENDOZA CARLOS BENEDICTO y BELIZARIO YANA DAVID VÍCTOR.

## Actualizar en Windows conservando los datos

1. Conserva la carpeta anterior, la clave de firma y el emulador de V5.2. Extrae el ZIP en una carpeta nueva y corta, por ejemplo `C:\Ayni53`. Si la base contiene información importante, conserva una copia de seguridad privada.
2. Deja funcionando MySQL 8.0 y el FastAPI actual. Abre [salud de la API](http://127.0.0.1:8000/health) y comprueba que responde `{"ok":true}`. No ejecutes la creación de la base, la semilla ni las pruebas sobre tus datos. El servidor y las migraciones son compatibles y no necesitas reiniciarlos.
3. En Android Studio abre `app`, la carpeta que contiene `settings.gradle.kts` y `gradlew.bat`. Reutiliza el `sdk.dir` de tu equipo en `app/local.properties`. Para el emulador conserva `API_URL=http://10.0.2.2:8000/`. El plano local está disponible sin clave de Google.
4. Usa el mismo usuario de Windows, la firma de depuración anterior y el mismo emulador. Sincroniza Gradle y pulsa **Run**. Ante un aviso de firma incompatible, cancela y recupera la firma anterior. **No desinstales ni borres los datos**. El APK incluido se generó en otro equipo y está pensado para un emulador limpio.
5. Abre Mi cuenta, comprueba favoritos, itinerarios y pasaporte. Si ya vencieron las ocho horas de la sesión, entra de nuevo con la misma cuenta. Una sesión vigente conserva su formato de almacenamiento. La actualización sobre una instalación Windows real queda por comprobar.
6. Si decides mover el servicio al nuevo directorio, detén primero el servidor anterior, conserva tu `backend/.env` privado solo en el equipo y sigue el [manual de Windows y usuario](docs/Manual_Windows_y_usuario_V5_3.pdf). No ejecutes dos servidores en el puerto 8000. Para USB o Wi-Fi recompila con la dirección adecuada.

## Qué se corrigió

| Área | Comportamiento en V5.3 | Evidencia |
|---|---|---|
| Mapa y permisos | Mi ubicación explica el motivo antes del diálogo del sistema. Se puede continuar sin ubicación, consultar la lista o abrir Ajustes si el sistema deja de mostrar el diálogo. Al reanudar se revisa el permiso y se descarta una lectura si el acceso cambia. | LocationLifecycleTest, SmallScreenTest y capturas 08, 09, 20 y 30. |
| Posición y misiones | Se distinguen lecturas del dispositivo, aproximadas, simuladas y ausentes. Se limita la espera a 18 segundos y se descartan lecturas inválidas o de más de dos minutos. Las marcadas por Android como simuladas se reservan para la demostración. El mapa usa la lectura puntual y conserva fotos, lista y plano local. | LocationService, AyniViewModel, MissionRules y pruebas de ubicación simulada. |
| Red y errores | Se diferencian errores de conexión, tiempo de espera, datos mal formados y respuestas del servidor. Una caída temporal conserva el último estado visible en memoria. Los mensajes explican cuándo reintentar. | ResilienceTest, StateTest y respuestas 503 y 200 en [api.txt](evidencias/api.txt). |
| Evitar duplicados | Se bloquea el doble envío. Si se pierde la respuesta, **Reintentar** consulta el servidor antes de repetir un cambio. En el alta de planes se comparan los identificadores anteriores y el nombre, la fecha y las paradas. La comprobación vive en memoria. Si se cerró la app, verifica la lista antes de crear otro plan. | InterruptedWriteTest registró un solo POST en el ensayo de corte TCP. No hay garantía global ante reenvíos desde otros procesos. |
| Sesión y privacidad | El 401 de una sesión vencida limpia el estado privado. Un fallo temporal conserva la sesión. Al salir sin red se borra la sesión local y se advierte si quedó pendiente la revocación remota. Se excluyen las preferencias cifradas de las reglas de copia y traslado. | SessionRestoreTest con clave de ensayo y [revisión de seguridad](evidencias/seguridad.txt). |
| Accesibilidad | Se reforzaron contraste, encabezados, etiquetas, mensajes de error, áreas táctiles y disposición con texto ampliado. Se corrigió el control Mi cuenta de 40 a 48 dp. | 32 capturas de Compose, 150 composiciones de texto y [10 pares de colores](evidencias/contraste.txt). |
| Defensa | Se revisaron las 30 prácticas anteriores y se añadieron 12. Cada integrante tiene 14 ejercicios con ubicaciones y cambios reversibles. Hay 12 diapositivas con notas, un guion de 13 minutos y espacios para evidencias auténticas. | [Ensayo conjunto](evidencias/ensayo_42.txt) y [localizadores](evidencias/localizadores.txt). |

Se mantuvieron el identificador `pe.edu.unap.ayniquest`, el contrato Retrofit, los permisos del manifiesto, `SecureSessionStore.kt` y el servidor operativo. Versión Android 5.3.0, código 7. Los 178 archivos de assets se compararon con la V5.2 y con el APK. Siguen los 21 atractivos, fotografías, María, pasaporte y misiones. Se decodificaron 95 WebP y 124 MP3. El único cambio en los recursos res es la regla de copia. El backend solo cambió en el verificador aislado. No hay SQL nuevo.

## Resultados y pendientes

- **Aprobadas.** Compilación limpia, firma de depuración y 56 pruebas JVM, incluidas las 24 de la ejecución normal. Ninguna omitida. FastAPI con MySQL 8.0.46 en una base temporal comprobó registro, credenciales, expiración, propiedad, operaciones turísticas y gestión. Se simularon dos respuestas de base inaccesible y se comprobó la recuperación. Las configuraciones USB y Wi-Fi se compilaron aparte.
- **Fallidas y corregidas.** En la primera ronda una prueba buscaba el texto anterior del mapa. En la segunda se detectó la altura insuficiente de Mi cuenta. La última ejecución pasó completa. Se incluyen [los fallos previos](evidencias/incidencias_iniciales.txt).
- **Alcance limitado.** Las 42 ediciones se aplicaron juntas a otra copia. Se compiló Android y se comprobó la sintaxis Python. Queda practicar cada interacción. Las pruebas usan Robolectric API 34, ubicaciones inyectadas y una clave de ensayo. Una lectura sin marca de simulación no demuestra por sí sola que provenga de un GPS físico.
- **Requieren Android.** Permiso del sistema y revocación, GPS, cierre y reapertura con Android Keystore, reproducción de audio, TalkBack, Wi-Fi interrumpido, celular por USB y Google Maps con clave propia. No hubo AVD ni teléfono disponible. Usa la [lista para el dispositivo](docs/Checklist_dispositivo_V5_3.pdf).
- **Requieren al equipo.** CA-03 y CA-09 quedan parciales, CA-10 necesita que otra persona instale con el README. Completen el registro de aportes y las fotos del prototipo manual con evidencias reales. La [matriz](docs/Matriz.md) especifica el alcance de cada requisito y la [bitácora](evidencias/RESULTADOS.md) separa las pruebas aprobadas, corregidas y pendientes.

## Inventario de archivos

Base recibida `AYNIQUEST_V5_2_FINAL(3).zip`, idéntica byte a byte a la entrega V5.2. SHA-256 `d4a978d06caad85e2473ca11b7252ccde12109bb841cbb972f624dc457333848`. El enunciado utilizado es la copia `ProyectoFinal(3).pdf`. Las rutas siguientes parten de la raíz del ZIP.

### Código, pruebas, configuración y documentos modificados

- `README.md`
- `app/README.md`
- `app/app/build.gradle.kts`
- `app/app/src/integration/java/ComposeFlowTest.kt`
- `app/app/src/integration/java/SmallScreenTest.kt`
- `app/app/src/integration/java/StateTest.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/data/LocationService.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/model/MissionRules.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/navigation/AyniQuestApp.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/ui/AyniViewModel.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/ui/components/CatalogFilters.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/ui/screens/LocalCityMap.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/ui/screens/MapScreen.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/ui/screens/MissionsScreen.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/ui/screens/ProgressScreen.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/ui/theme/Theme.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/util/DeviceTools.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/v4/AnaMaria.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/v4/V4Experiences.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/v4/V4LabScreen.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/v4/V4Screens.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/v5/Management.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/v5/PortalRepository.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/v5/PortalScreens.kt`
- `app/app/src/main/java/pe/edu/unap/ayniquest/v5/PortalViewModel.kt`
- `app/app/src/main/res/xml/data_extraction_rules.xml`
- `backend/verify.py`
- `docs/Aportes.md`
- `docs/Especificacion_API.md`
- `docs/Manual_tecnico.md`
- `docs/Matriz.html`
- `docs/Matriz.md`
- `docs/Prototipo_software.html`

### Pruebas y materiales incorporados

- `app/app/src/integration/java/InterruptedWriteTest.kt`
- `app/app/src/integration/java/LocationLifecycleTest.kt`
- `app/app/src/test/java/pe/edu/unap/ayniquest/ResilienceTest.kt`
- `docs/Checklist_dispositivo.md`
- `docs/Checklist_dispositivo_V5_3.pdf`
- `docs/Defensa_Carlos_V5_3.md`
- `docs/Defensa_Carlos_V5_3.pdf`
- `docs/Defensa_David_V5_3.md`
- `docs/Defensa_David_V5_3.pdf`
- `docs/Defensa_Handdy_V5_3.md`
- `docs/Defensa_Handdy_V5_3.pdf`
- `docs/Guion_equipo.md`
- `docs/Informe_tecnico_V5_3.pdf`
- `docs/Manual_Windows_y_usuario_V5_3.pdf`
- `docs/Matriz_docente_V5_3.pdf`
- `docs/Sustentacion_AYNIQUEST_V5_3.pdf`
- `docs/Sustentacion_AYNIQUEST_V5_3.pptx`
- `docs/evidencia_equipo/README.md`
- `instalable/AYNIQUEST_V5_3_DEBUG.apk`

### Material anterior conservado en docs/antecedentes/V5_2

- `docs/Cambios_AYNIQUEST_V5_2.pdf`
- `docs/Guia_defensa_AYNIQUEST_V5_2.md`
- `docs/Guia_defensa_AYNIQUEST_V5_2.pdf`
- `docs/Instalacion_AYNIQUEST_V5_2.pdf`
- `docs/Matriz_docente_AYNIQUEST_V5_2.pdf`
- `docs/Pruebas_AYNIQUEST_V5_2.pdf`
- `docs/Sustentacion_AYNIQUEST_V5_2.pdf`
- `docs/Sustentacion_AYNIQUEST_V5_2.pptx`

Se sustituyó el APK de V5.2 por el de depuración de V5.3. Se renovó el directorio `evidencias/` con las salidas de esta versión, los XML de JUnit y las capturas. La bitácora explica cómo interpretarlos. Los documentos anteriores permanecen como antecedentes históricos.
