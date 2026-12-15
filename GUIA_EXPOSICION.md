# AYNIQUEST — guía breve de exposición

**Curso:** SIS 227 — Desarrollo de Plataformas II, UNA Puno.

**Idea central:** conocer Puno mediante lugares reales, preguntas culturales y un progreso que se conserva en el teléfono.

## Qué mostrar

1. **Inicio:** identidad inspirada en el Titicaca, acceso a lugares, mapa y misiones.
2. **Detalle:** historia de la Catedral, fotografía con crédito, fuente MINCETUR e información adicional consultada a Wikipedia.
3. **Misiones:** responder primero mal y después bien; explicar que solo el acierto confirmado suma 100 puntos. El modo demostración permite exponer desde el aula.
4. **Progreso:** mostrar puntos, niveles e insignias. Reabrir la misión para demostrar que no vuelve a sumar y reiniciar la app para comprobar persistencia.
5. **Mapa:** seleccionar un marcador, abrir su detalle, solicitar ubicación y abrir indicaciones en Google Maps. Preparar la clave antes de la exposición. Si no hay conexión o configuración, mostrar el catálogo alternativo y explicar su función.

## Distribución sugerida para tres integrantes

| Integrante | Parte que explica | Archivos que debe reconocer |
| --- | --- | --- |
| 1 | Objetivo, diseño de las cinco pantallas, componentes de clase y navegación. Demuestra Inicio y Detalle. | `MainActivity.kt`, `navigation/AyniQuestApp.kt`, `ui/screens/`, `ui/theme/Theme.kt`. |
| 2 | Misiones, validación, puntos únicos, niveles y guardado. Demuestra una respuesta incorrecta, una correcta y el progreso persistente. | `ui/AyniViewModel.kt`, `model/MissionRules.kt`, `model/ExplorerProgress.kt`, `data/ProgressRepository.kt`, pruebas en `src/test/`. |
| 3 | Google Maps, permisos, coordenadas, API pública, alternativas sin conexión y verificación. | `ui/screens/MapScreen.kt`, `data/LocationService.kt`, `data/TourismRepository.kt`, `data/PlaceCatalog.kt`, `app/build.gradle.kts`. |

## Explicaciones cortas que deben dominar

- **MVVM:** las pantallas dibujan el estado; el ViewModel coordina las acciones; los repositorios consultan y guardan datos.
- **Elevación de estado:** el estado compartido se controla fuera de las pantallas y se pasa junto con funciones de respuesta.
- **NavController y NavHost:** controlan qué pantalla se muestra y cómo regresar; el detalle recibe el ID del lugar.
- **Persistencia:** DataStore conserva IDs de misiones y el modo elegido. Los puntos se calculan a partir de esos IDs, sin acumular un contador duplicable.
- **Modo visita:** valida ubicación reciente, precisión y cercanía. **Demostración:** permite responder sin desplazarse. Comparten puntos y distinguen cómo se completó cada misión.
- **API:** MediaWiki devuelve JSON real. Se utiliza el artículo de la Catedral y los apartados de Arco Deustua y Huajsapata en Puno. La historia local sigue disponible si falla la red.
- **Mapas:** la clave se configura en `local.properties`; las indicaciones usan Google Maps URLs. No se usa Routes API.
- **Tres animaciones:** `animateFloatAsState` en el avance; `Crossfade` en la consulta; `AnimatedVisibility` en la respuesta de la misión.

## Antes de presentar

- Abrir el proyecto y ejecutar `./gradlew :app:assembleDebug`.
- Configurar la clave de Maps, su paquete y SHA-1; volver a compilar e instalar.
- Preparar internet y ubicación si se demostrará una visita. Para las preguntas en el aula, usar demostración.
- Revisar el apartado de verificación del README: distinguir las pruebas ejecutadas de las comprobaciones pendientes en el teléfono.
