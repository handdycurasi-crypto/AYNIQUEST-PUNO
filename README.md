# AYNIQUEST V5.4.1 · Correcciones finales

**SIS227, Desarrollo de Plataformas II. Universidad Nacional del Altiplano, Puno. FIMEES, IV B.**  
Docente Ing. Miguel Romilio Aceituno Rojo.  
Equipo CURASI ZEVALLOS HANDDY RONALD, YANA MENDOZA CARLOS BENEDICTO y BELIZARIO YANA DAVID VÍCTOR.

El museo, las narraciones de María, el pasaporte y el plano local funcionan sin servidor. Para usar el directorio actualizado, la cuenta, las reseñas y los planes, deja FastAPI y MySQL encendidos. El APK de demostración apunta al emulador de Android Studio.

## Entrega actual

- [Cambios V5.4 a V5.4.1](CAMBIOS_V5_4_A_V5_4_1.md)
- [Revisión de fotografías y fuentes](docs/REVISION_FOTOGRAFICA_V5_4_1.md)
- [Inventario actualizado](docs/INVENTARIO_CRONOLOGIAS_V5_4_1.csv)
- [Créditos actualizados](docs/CREDITOS_FOTOGRAFICOS_V5_4_1.csv)
- [Pruebas de V5.4.1](evidencias/v541/RESULTADOS.md)

## Qué ver en el museo

Los 21 atractivos conservan sus fichas y narraciones. Hay 52 hitos en 20 lugares y 77 fotos en total. Cada hito conserva una imagen distinta. La etiqueta distingue 41 vistas de contexto, siete referencias temáticas, tres publicaciones de archivo y una foto del acontecimiento. La nueva portada de Laykakota procede de una tesis de 2026 con licencia CC BY-NC-SA 4.0. Esta fotografía solo se distribuye para fines no comerciales. El Mirador Puno Milenario conserva su archivo sin una cronología inventada.

- [Informe ilustrado de los 21 lugares (antecedente V5.4)](docs/INFORME_CRONOLOGIAS_AYNIQUEST_V5_4.pdf)
- [Inventario anterior V5.4](docs/INVENTARIO_CRONOLOGIAS_V5_4.csv)
- [Créditos anteriores V5.4](docs/CREDITOS_FOTOGRAFICOS_V5_4.csv)
- [Pruebas anteriores de V5.4](evidencias/v54/RESULTADOS.md)
- [APK de depuración 5.4.1 para un emulador de ensayo](instalable/AYNIQUEST_V5_4_1_DEBUG.apk)

Para la exposición, abre el Yavarí y avanza hasta «Un corazón Bolinder». Compara el año del hito, 1914, con la toma del 17 de marzo de 2010. Toca la foto para verla completa. Abre «Créditos y licencia». Después compara en la Catedral la publicación de 1926 con la placa de 1964 fotografiada en 2017. Las fotos y sus leyendas están en el teléfono. Los enlaces externos requieren conexión.

## Si ya utilizas V5.1, V5.2, V5.3 o V5.4 en Windows

1. Conserva la carpeta anterior y extrae este ZIP en otra carpeta corta. Mantén tus procesos de MySQL 8.0 y FastAPI. Comprueba [la conexión](http://127.0.0.1:8000/health). El backend y el esquema se conservan. No necesitas recrear la base ni iniciar otro servidor.
2. Abre la carpeta **app** del nuevo proyecto en Android Studio. Conserva el valor de `sdk.dir` de tu equipo y, si los usabas, los de `API_URL` y `MAPS_API_KEY` en el nuevo `app/local.properties`. Mantén los datos privados en tu equipo.
3. Usa el mismo usuario de Windows, la misma clave de firma de depuración y el emulador que usabas antes. Sincroniza Gradle y pulsa Run. Si se indica que la firma es incompatible, cancela la desinstalación y recupera la firma anterior. Desinstalar o borrar datos elimina la sesión y el progreso local.
4. Verifica perfil, plan, favoritos y pasaporte. El servidor limita la sesión a ocho horas. Si ya venció, vuelve a iniciar sesión. El APK incluido sirve para una instalación limpia de demostración en un emulador y puede tener otra firma.

Lee [el manual ilustrado](docs/Manual_Windows_y_usuario_V5_4_1.pdf). Para mover el servicio a la carpeta nueva, detén el anterior y reutiliza tu `backend/.env` anterior solo en la copia local. Evita compartirlo.

## 1. Preparación de un equipo nuevo

Extrae todo el ZIP en una ruta corta. Mantén juntas las carpetas app, backend y database. La primera instalación descarga dependencias. Utiliza Python 3.12 con pip y venv, MySQL 8.0 o MariaDB con InnoDB, JDK 17 y Android SDK 35 con Build Tools 34.0.0. En V5.4.1 se probó MySQL 8.0.46 en Debian 13. Las instrucciones para XAMPP y Linux Mint requieren una comprobación en esos equipos.

### Windows con MySQL 8.0 o XAMPP

1. Inicia tu servicio MySQL. Si utilizas XAMPP, activa MySQL en su panel. Usa un solo servidor por puerto. Anota el puerto mostrado, normalmente 3306. Puedes dejar Apache apagado.
2. Ejecuta INICIAR_BACKEND_WINDOWS.bat en la raíz. El iniciador crea un entorno virtual privado. Si Windows no encuentra Python, verifica en una terminal que funcione `py -3 --version` o `python --version`.
3. En la primera ejecución acepta el puerto correcto y escribe **s** para crear la base exclusiva ayniquest y el usuario local ayni_app. Usa una cuenta administradora de tu instalación de MySQL o MariaDB. Si esa cuenta carece de contraseña local, pulsa Enter cuando corresponda. La clave administrativa no se escribe en archivos. La aplicación recibe otra clave aleatoria en backend/.env.
4. En una instalación nueva, si ya creaste una base vacía y un usuario con permisos, responde **N** y proporciona sus datos. Si la base tiene tablas ajenas, crea una base separada antes de continuar. Nunca borres una base para repetir este paso.

### Linux Mint

Si ya tienes MySQL o MariaDB y Python con venv, omite la instalación. Los comandos siguientes son para una instalación nueva con MariaDB. Desde la raíz del paquete ejecuta lo necesario.

```bash
sudo apt update
sudo apt install python3 python3-venv mariadb-server
sudo systemctl start mariadb
sudo mariadb
```

Cuando el administrador local usa el socket de Linux, crea el usuario desde esa consola. Sustituye el texto entre comillas por una contraseña nueva, solo local.

```sql
CREATE DATABASE ayniquest CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'ayni_app'@'127.0.0.1' IDENTIFIED BY 'REEMPLAZAR_ANTES_DE_EJECUTAR';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, INDEX, REFERENCES, ALTER ON ayniquest.* TO 'ayni_app'@'127.0.0.1';
EXIT;
```

```bash
chmod +x INICIAR_BACKEND_LINUX.sh app/gradlew
./INICIAR_BACKEND_LINUX.sh
```

En la primera ejecución responde **N**, confirma base y usuario y escribe la contraseña que elegiste. Para un XAMPP de Linux en ejecución se puede usar la opción **s** directamente en su propio puerto. Evita levantar dos servidores de base de datos en el mismo puerto.

### Datos de demostración opcionales

En una base vacía creada exclusivamente para ensayar, usa `APP_ENV=development` o `APP_ENV=test` en su .env y ejecuta desde la raíz `INICIAR_BACKEND_WINDOWS.bat --demo` en CMD o `./INICIAR_BACKEND_LINUX.sh --demo` en Bash. También puedes cargarla desde backend con el entorno virtual activo mediante `python setup_db.py --demo`. El comando rechaza producción, entornos no declarados y bases ocupadas por usuarios o lugares sin marca de semilla. Si la marca ya existe, no se duplica nada. Sin argumento, el arranque nunca invoca la semilla. Una instalación limpia sin semilla tiene roles y tablas, pero el directorio en línea estará vacío hasta cargar contenido real con una cuenta administradora. Los 21 atractivos locales se mantienen disponibles.

Para producción usa `APP_ENV=production`, `python setup_db.py` y, si hace falta una primera cuenta, `python setup_db.py --admin correo@dominio.tld` (contraseña interactiva). Usa configuración HTTPS y otros controles descritos en el manual técnico. La API REST conserva su contrato 5.0.0 compatible con Android 5.4.1. El puerto de desarrollo sigue en 8000. No se borran usuarios, planes, sesiones, favoritos ni reseñas previas. Si ya hay datos demo de una versión anterior, esta corrección no los retira automáticamente.

### Comprobación del servidor

Abre [salud de la API](http://127.0.0.1:8000/health) en la computadora. Debe responder `{"ok":true}`. Abre [catálogo](http://127.0.0.1:8000/places?limit=30) y [Swagger](http://127.0.0.1:8000/docs). Deja abierta la terminal. Para detener el servidor usa Ctrl+C. Los iniciadores aplican únicamente migraciones por defecto. La carga de demostración requiere una acción explícita. No restablecen tus datos en cada inicio. Si falla la detección del entorno, sigue docs/Manual_tecnico.md.

## 2. Android

Abre en Android Studio **app/**, la carpeta con settings.gradle.kts y gradlew. El módulo interno también se llama app. Conserva sdk.dir en app/local.properties. Sincroniza Gradle, selecciona un emulador o un celular con Android 7.0 o posterior y ejecuta Run. Para Maps con ubicación usa una imagen con Google Play Services.

- **Emulador de Android Studio.** La dirección por defecto es `http://10.0.2.2:8000/`. Puedes arrastrar el APK de demostración al emulador y usarlo sin recompilar. Si tienes una versión instalada, compila V5.4.1 con tu clave de depuración anterior desde Android Studio para conservar DataStore. Desinstalar borra el progreso.
- **Celular por Wi-Fi.** Identifica la IPv4 privada del equipo con `ipconfig` en Windows o `hostname -I` en Mint. En backend/.env cambia HOST a `0.0.0.0`, reinicia el servidor y limita el puerto TCP 8000 a la red privada. Conecta ambos equipos a la misma red. Desde el navegador del teléfono abre la dirección del equipo terminada en /health. Si, por ejemplo, la IP es 192.168.1.50, añade `API_URL=http://192.168.1.50:8000/` a app/local.properties. Recompila e instala. No escribas 0.0.0.0 en API_URL.
- **Celular por USB.** Como alternativa, habilita depuración USB, autoriza el dispositivo, ejecuta `adb reverse tcp:8000 tcp:8000` y compila con `API_URL=http://127.0.0.1:8000/`. Conserva HOST=127.0.0.1 en la computadora.
- **Maps opcional.** El APK entregado utiliza el plano local de Puno. Para Google Maps añade `MAPS_API_KEY=tu_clave` en app/local.properties, con restricciones para el paquete pe.edu.unap.ayniquest y la huella SHA-1 de tu firma. Recompila. El proveedor puede requerir facturación y aplica cuotas propias. El plano local funciona sin cuenta de Maps.

Para compilar desde la raíz del paquete en Linux:

```bash
cd app
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

En Windows, desde la carpeta app usa `gradlew.bat :app:testDebugUnitTest :app:assembleDebug`. El resultado a partir de la raíz es `app/app/build/outputs/apk/debug/app-debug.apk`. También hay dos scripts GENERAR_APK dentro de app.

## 3. Cuentas exclusivamente de demostración

| Acceso | Correo | Clave de prueba |
|---|---|---|
| Visitante | Abrir sin cuenta | No requiere |
| Turista | turista@example.invalid | Ayni-turista-V5! |
| Segundo turista | otro@example.invalid | Ayni-otro-V5! |
| Responsable de Mesa de Quinua | responsable@example.invalid | Ayni-responsable-V5! |
| Administrador | admin@example.invalid | Ayni-admin-V5! |

Los cuatro negocios son ficticios. Sus fotos muestran lugares de contexto. No uses datos privados ni expongas las cuentas demo en Internet. HTTP de depuración se limita al host que seleccionaste y transmite los datos sin cifrar. Vuelve a HOST=127.0.0.1 al terminar la práctica de red.

## 4. Recorrido de comprobación

Usa una copia de ensayo y cuentas ficticias. No edites un itinerario o una reseña previa del equipo. Evita publicar cambios de un negocio real. Si simulas un error de red usa el servidor de pruebas.

1. Desde Inicio abre los negocios turísticos y la ficha de Mesa de Quinua. Desde Explorar entra al museo, elige Catedral y prueba la narración y el comparador.
2. En Mapa pulsa Mi ubicación, prueba Sin ubicación y abre Lugares. Elige Continuar en otro intento y prueba la denegación del sistema. Repite concediendo ubicación y, con señal, selecciona una foto para consultar la distancia aproximada.
3. Toca el icono superior de cuenta. Entra como turista y abre Planes. Crea «Mi recorrido por Puno», elige una fecha y añade Plaza Mayor, Catedral, Casa del Corregidor y Mesa de Quinua. Baja la Catedral una posición. Guarda y abre Editar y ordenar.
4. Abre una ficha del directorio, guarda un favorito y publica una reseña. Cierra sesión y vuelve a entrar. Comprueba Mis favoritos, Recomendaciones y Mis reseñas.
5. Accede como responsable y propone un horario. Con la cuenta administradora revisa Cambios de negocios, aprueba la solicitud y comprueba el horario público. Reporta una reseña desde otra cuenta y resuélvela en Moderación.

## 5. Documentación actual y material de exposición

Los documentos de V5.4 y V5.3 se conservan como antecedentes. Las capturas previas están identificadas. Para esta entrega usa las guías, matriz, manuales y pruebas de V5.4.1. La presentación de V5.3 sigue como material de ensayo y debe acompañarse del informe actual.

- [Cambios y pasos de actualización](CAMBIOS_V5_2_A_V5_3.md), [informe técnico](docs/Informe_tecnico_V5_4_1.pdf) y [manual para Windows, emulador y USB o Wi-Fi](docs/Manual_Windows_y_usuario_V5_4_1.pdf).
- [Matriz por requisito](docs/Matriz_docente_V5_4_1.pdf) y [versión interactiva](docs/Matriz.html). Abre el HTML después de extraer todo el ZIP para que funcionen las rutas de los archivos.
- [Presentación de 13 minutos](docs/Sustentacion_AYNIQUEST_V5_3.pptx), [diapositivas PDF](docs/Sustentacion_AYNIQUEST_V5_3.pdf) y [guion por turno](docs/Guion_equipo.md).
- Guías de ejercicios de [Carlos](docs/Defensa_Carlos_V5_4_1.pdf), [David](docs/Defensa_David_V5_4_1.pdf) y [Handdy](docs/Defensa_Handdy_V5_4_1.pdf). Cada una tiene 15 ejercicios y preguntas comunes. Las versiones Markdown incluyen las rutas físicas dentro del ZIP.
- [Prototipo de software](docs/Prototipo_software.html), [registro de aportes](docs/Aportes.md) y [espacio para evidencia auténtica](docs/evidencia_equipo/README.md).
- [Checklist del dispositivo](docs/Checklist_dispositivo_V5_4_1.pdf), [pruebas y limitaciones](evidencias/v541/RESULTADOS.md), [API](docs/Especificacion_API.md) y [manual técnico](docs/Manual_tecnico.md).
- [APK para emulador de prueba](instalable/AYNIQUEST_V5_4_1_DEBUG.apk). El APK es de depuración, con mapa local y API_URL=http://10.0.2.2:8000/. Para actualizar una instalación anterior usa tu misma firma.

Las guías de V5 y V5.2 se mantienen como antecedentes en docs/antecedentes. Sus rutas y resultados corresponden a esas entregas. Para la defensa usa los materiales actuales de docs y evidencias. No hay contribuciones ni prototipos manuales acreditados por el solo hecho de asignar los turnos.
