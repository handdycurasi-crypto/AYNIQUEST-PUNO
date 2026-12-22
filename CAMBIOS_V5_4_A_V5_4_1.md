# AYNIQUEST — Cambios V5.4 a V5.4.1

21 de diciembre de 2026. SIS227 · UNA Puno. Base: AYNIQUEST_V5_4_CRONOLOGIAS_IMAGENES(1)(2).zip. Se contrastó el informe de V5.4, los CSV y ProyectoFinal.pdf, que se incluye en docs/origen.

## Cambios funcionales y de contenido

- 21 atractivos, 52 hitos en 20 lugares, 77 fotos y 124 audios. Se conserva todo el material previo, incluidos María, mapa, misiones, pasaporte y textos narrados.
- Mercado Laykakota: una foto nueva y auténtica del acceso (tesis Guadalupe Calsin Marin, UPSC 2026, figura 07); portada y contexto del hito de 1965, con fecha aproximada de toma y atribución CC BY-NC-SA 4.0. Solo para uso no comercial. Las tres imágenes anteriores permanecen en su álbum.
- Coca, Royedi y Milenario: advertencias expresas de fotografía temática o de contexto, fuentes externas identificadas. No se obtuvieron imágenes propias con derechos comprobados. Milenario conserva su archivo sin cronología.
- Seis hitos pasan a enlaces alternativos contrastados y conservan referencias anteriores. Se verificaron 44 URL, 41 con 200 y tres con 406 o 432. No se certifica disponibilidad permanente.
- Los iniciadores ya no cargan datos demo automáticamente. Con --demo se exige APP_ENV=development o test, base vacía si no hay marca; se bloquea producción, entorno no declarado y staging. No se elimina información demo que ya exista. La nueva API sigue declarando contrato 5.0.0, compatible con Android 5.4.1.
- Android versionCode 9. Identificador, permisos, endpoints, almacenamiento cifrado de sesión, GPS y esquema intactos.

## Archivos modificados

| Ruta | Cambio |
|---|---|
| INICIAR_BACKEND_LINUX.sh, INICIAR_BACKEND_WINDOWS.bat | Migración normal, argumento demo explícito y validación |
| backend/db.py, backend/setup_db.py | Entorno explícito, guardas y protección de filas preexistentes |
| backend/main.py, docs/openapi.json | Descripción de compatibilidad, sin alterar contrato |
| backend/verify_startup.py (nuevo) | Pruebas de arranque normal, demo y preservación con MySQL |
| app/app/build.gradle.kts | Android 5.4.1, código 9 |
| app/app/src/main/assets/v4/catalog.json | Foto nueva, portada, vínculos, procedencia, avisos y referencias |
| app/app/src/main/assets/photos/aq541_laykakota_2026_fig07.webp y app/app/src/main/res/drawable-nodpi/aq541_laykakota_2026_fig07.webp (nuevos) | La misma fotografía optimizada en ambos recursos |
| app/app/src/main/java/pe/edu/unap/ayniquest/data/PlaceCatalog.kt, TourismGallery.kt | Metadatos de portada y selección |
| app/app/src/main/java/pe/edu/unap/ayniquest/v4/V4Museum.kt, V4Screens.kt, V4TimelinePhoto.kt | Avisos de contexto, referencias y créditos |
| app/app/src/main/java/pe/edu/unap/ayniquest/v5/PortalScreens.kt | Portada y créditos en el directorio |
| app/app/src/test/java/pe/edu/unap/ayniquest/CatalogTest.kt y app/app/src/integration/java/Timeline54Test.kt | Validaciones para la fotografía institucional y su vínculo |
| README.md, app/README.md, docs/Manual_tecnico.md, docs/Especificacion_API.md, docs/Matriz.md/html, docs/Aportes.md, docs/Checklist_dispositivo.md | Actualización documental |
| docs/*V5_4_1* y evidencias/v541/ (nuevos) | Informe, guías, manual, matriz, inventarios, resultados y capturas |
| instalable/AYNIQUEST_V5_4_1_DEBUG.apk | APK debug real compilado |

## Pruebas ejecutadas

24/24 pruebas base; 63/63 pruebas ampliadas JVM, incluidas las 24 base. Cero fallos, errores o saltos en los conjuntos finales. MySQL 8.0.46 y FastAPI real en BD desechable, comprobaciones HTTP y SQL correctas. Arranque Linux real HTTP 200, datos intactos y demo bloqueado en producción. Firma APK v2 comprobada y decodificación de 124 MP3 sin errores. Se conservan los registros de dos fallos iniciales resueltos. Las 39 capturas son de Robolectric. Véase evidencias/v541/RESULTADOS.md.

## Pendientes

Ejecución .bat en Windows, prueba física de Android Keystore, GPS, TalkBack, reproducción perceptual de audio, instalación independiente y aportes/prototipo manual reales. Las tres fichas con fotografías meramente contextuales quedan identificadas. Para uso comercial sustituir la foto de Laykakota u obtener autorización. No se declara una nota académica ni autoría individual de los cambios.

## Instalar sin perder datos de V5.4

1. Extrae en una carpeta nueva. Conserva la versión previa y una copia de seguridad.
2. Si FastAPI y MySQL ya funcionan y quieres actualizar el servicio, detén el anterior, copia privadamente su backend/.env a la nueva carpeta y mantén la misma BD y puerto. Para el servidor de producción usa APP_ENV=production, aplica setup_db.py sin --demo y arranca FastAPI con la configuración segura habitual. Para desarrollo ejecuta el iniciador sin argumentos. Nunca ejecutes verify.py contra datos reales.
3. Abre la carpeta app/ en Android Studio. Conserva sdk.dir, API_URL y MAPS_API_KEY en local.properties privado. Compila con ./gradlew :app:assembleDebug o gradlew.bat en Windows.
4. Usa el mismo paquete, dispositivo y firma anterior. Si el APK incluido tiene una firma diferente, no desinstales; genera tu propia compilación con la firma previa.
5. Abre la app y comprueba cuenta, planes, favoritos, reseñas, pasaporte y museo. Si la sesión venció (8 horas), vuelve a entrar. No borres datos, no recrees tablas y no hagas Wipe Data del emulador.
