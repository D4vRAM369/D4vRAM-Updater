[English](README-EN.md) · **Español**

<p align="center"><img src="images/icono.png" alt="Icono de D4vRAM-Updater" width="160"></p>

# D4vRAM-Updater

Un solo catálogo para descubrir, instalar y actualizar las aplicaciones Android de [D4vRAM369](https://github.com/D4vRAM369) desde GitHub Releases. Sin cuenta obligatoria. Compatible con Android 10 o superior.

La interfaz está en español. La traducción al inglés está prevista para más adelante.

<img src="images/catalogo.png" alt="Catálogo Android" width="270"> <img src="images/notas.png" alt="Notas de versión con imágenes" width="270">

## Qué puedes probar

- Consulta las aplicaciones del catálogo, busca por nombre y filtra las que tienen novedades o te faltan por instalar.
- Abre una ficha para comparar versiones, desplegar las notas de cada publicación y activar o silenciar avisos.
- Elige comprobaciones cada 6, 12 o 24 horas. La primera consulta establece la referencia sin avisarte de todo el historial. Android decide el momento exacto de las comprobaciones periódicas.
- Activa el tema claro, las versiones preliminares o las descargas solo por Wi-Fi. Exporta tus preferencias como JSON desde Backup y revisa el resumen antes de restaurar.
- En About Dev encontrarás contacto, enlaces de apoyo y una guía de donación opcional.

## Instalación de aplicaciones

D4vRAM-Updater no instala por sí misma: descarga, verifica y te lleva al APK para que lo abras con Files de Google o el gestor de archivos del sistema. En **Ajustes → Método de instalación**, Automático usa Files si está instalado. No pide el permiso para instalar aplicaciones porque, con él, Play Protect bloqueaba la app.

Con Files, D4vRAM-Updater te muestra estos pasos al terminar la descarga:

1. En Files, baja y toca **Almacenamiento interno**.
2. Entra en **Download** (o Descargas) y después en **D4vRAM-Updater**.
3. Toca el archivo que te indica el aviso.
4. Pulsa **Instalar**. Si Android pide permiso para Files, actívalo y vuelve atrás.

Sin Files, la app abre Descargas con tu gestor: entra en la carpeta **D4vRAM-Updater**, toca el APK y pulsa **Instalar**.

«Actualizar todo» abre una lista de pendientes. Toca la descarga de cada elemento e instala cada APK desde tu gestor de archivos. D4vRAM-Updater comprueba origen, paquete, certificado, compatibilidad y código de versión. Un APK descargado sigue pendiente hasta que cambie la versión instalada. Las protecciones de Android y Play Protect siguen activas.

## Descargar

Descarga el APK desde [Releases](https://github.com/D4vRAM369/D4vRAM-Updater/releases/latest) y ábrelo en el móvil. Android te pedirá permiso para instalar desde el navegador o el gestor de archivos que uses.

Huella SHA-256 del certificado de firma:

```text
f55b2d0f229fd92ebf7aa88f09781a4c1354a86ba58721f29119e30f9ca66945
```

## Etiquetas de estado

Debajo del nombre de cada app verás una o varias etiquetas. Te dicen en qué punto está el proyecto, para que sepas qué esperar antes de instalarla o de seguir usándola.

| Etiqueta | Qué significa | Qué supone para ti |
| --- | --- | --- |
| Activa | Sigo trabajando en ella | Puedes esperar mejoras y correcciones |
| Experimental | Está en pruebas | Puede fallar o cambiar bastante entre versiones |
| Solo correcciones | Arreglo errores, sin añadir funciones | Lo que ves es lo que seguirá habiendo |
| En pausa | El desarrollo está parado por ahora | Puedes usarla, pero las novedades tardarán |
| Mantenimiento inactivo | No la estoy manteniendo | Si algo falla, puede que no se arregle |
| Vieja | Es un proyecto antiguo | Puede ir peor en versiones recientes de Android |
| Reemplazada | Otra app ocupa su lugar | Te conviene pasar a la nueva |
| Archivada | El proyecto está cerrado | No habrá más versiones |

Pueden combinarse. Por ejemplo, «Vieja · Experimental» es un proyecto antiguo que se quedó en pruebas.

### Quién las pone y por qué cambian

Las pongo yo, como autor de las apps. Un proyecto cambia con el tiempo: una app en pausa puede volver a estar activa, una experimental puede madurar y otra puede quedar sustituida. Cuando eso ocurre, cambio su etiqueta.

**El cambio les llega a todas las personas que tienen D4vRAM-Updater**, sin instalar nada. Lo verás en la siguiente comprobación, que se hace una vez al día o al pulsar «Comprobar». Si tienes los avisos activados, también recibirás una notificación.

Las etiquetas solo informan: no borran, bloquean ni actualizan ninguna app. Tú decides qué instalar y qué conservar.

## Compilar y probar

Usa JDK 17, Android SDK Platform 34 y Build Tools 36.0.0. Configura ANDROID_HOME para que apunte al SDK.

```sh
./gradlew assembleDebug lintDebug
sh tests/check.sh
```

En Windows usa `gradlew.bat` para Gradle. El APK de pruebas se genera en `app/build/outputs/apk/debug/app-debug.apk`. La firma de depuración es local y no sirve para actualizar la versión publicada.

## Datos y mantenimiento

La aplicación consulta en GitHub los repositorios del catálogo. Las apps nuevas se descubren cada día a partir de los repositorios públicos que publican un APK. La app comprueba novedades una vez al día y permite cuatro comprobaciones manuales cada 24 horas. La comparación con los paquetes instalados se hace en el dispositivo. El backup excluye credenciales, APK y datos de otras apps.

La [maqueta HTML](mockups/index.html) sigue disponible para comparar el diseño. Abre el archivo localmente junto con su carpeta de recursos. Sus datos son simulados.

## Licencia

[GPL-3.0](LICENSE).
