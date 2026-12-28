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

En **Ajustes → Método de instalación**, Automático prioriza el instalador nativo: confirmas en Android sin buscar ningún archivo. La primera vez tendrás que permitir que D4vRAM-Updater instale aplicaciones. Files de Google y el gestor de archivos del sistema quedan como alternativas y puedes fijar cualquiera de los tres.

Si eliges Files, D4vRAM-Updater te muestra estos pasos al terminar la descarga:

1. En Files, baja y toca **Almacenamiento interno**.
2. Entra en **Download** (o Descargas) y después en **D4vRAM-Updater**.
3. Toca el archivo que te indica el aviso.
4. Pulsa **Instalar**. Si Android pide permiso para Files, actívalo y vuelve atrás.

«Actualizar todo» abre una lista de pendientes. Toca la descarga de cada elemento y confirma cada instalación en Android. D4vRAM-Updater comprueba origen, paquete, certificado, compatibilidad y código de versión. Un APK descargado sigue pendiente hasta que cambie la versión instalada. Las protecciones de Android y Play Protect siguen activas.

## Descargar

Descarga el APK desde [Releases](https://github.com/D4vRAM369/D4vRAM-Updater/releases/latest) y ábrelo en el móvil. Android te pedirá permiso para instalar desde el navegador o el gestor de archivos que uses.

Huella SHA-256 del certificado de firma:

```text
f55b2d0f229fd92ebf7aa88f09781a4c1354a86ba58721f29119e30f9ca66945
```

## Etiquetas de estado

Cada app puede llevar una o varias etiquetas que indican en qué punto está el proyecto. **Las pongo yo, como autor**, para que sepas qué esperar antes de instalarla.

| Etiqueta | Qué significa |
| --- | --- |
| Activa | Sigo trabajando en ella |
| Experimental | Está en pruebas y puede cambiar o fallar |
| Solo correcciones | Arreglo errores, sin funciones nuevas |
| En pausa | El desarrollo está parado por ahora |
| Mantenimiento inactivo | No la estoy manteniendo |
| Vieja | Es un proyecto antiguo |
| Reemplazada | Hay otra app que ocupa su lugar |
| Archivada | El proyecto está cerrado |

Cuando cambio una etiqueta, todas las instalaciones reciben el cambio en su siguiente comprobación: una vez al día o al pulsar «Comprobar». Si tienes los avisos activados, también te llega una notificación.

Las etiquetas son informativas: no bloquean instalaciones ni actualizaciones. Solo yo puedo cambiarlas, y cualquiera puede consultarlas en su [repositorio público](https://github.com/D4vRAM369/D4vRAM-Updater-labels).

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
