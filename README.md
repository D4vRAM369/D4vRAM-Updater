[English](README-EN.md) · **Español**

# UpdateIt-D4vRAM

Un solo catálogo para descubrir, instalar y actualizar las aplicaciones Android de [D4vRAM369](https://github.com/D4vRAM369) desde GitHub Releases. Sin cuenta obligatoria. Compatible con Android 10 o superior.

**En desarrollo · 0.1.0-dev**. La interfaz está en español. La traducción de la aplicación al inglés está prevista para el cierre del desarrollo.

<img src="docs/android/catalogo.png" alt="Catálogo Android" width="270"> <img src="docs/android/verificacion.png" alt="APK de PillMate verificado" width="270">

## Qué puedes probar

- Consulta las [12 aplicaciones del catálogo](docs/CATALOGO.md), busca por nombre y filtra las que tienen novedades o te faltan por instalar.
- Abre una ficha para comparar versiones, desplegar las notas de cada publicación y activar o silenciar avisos.
- Elige comprobaciones cada 6, 12 o 24 horas. La primera consulta establece la referencia sin avisarte de todo el historial. Android decide el momento exacto de las comprobaciones periódicas.
- Activa el tema claro, las versiones preliminares o las descargas solo por Wi-Fi. Exporta tus preferencias como JSON desde Backup y revisa el resumen antes de restaurar.
- En About Dev encontrarás contacto, enlaces de apoyo y una guía de donación opcional.

## Instalación de aplicaciones

En **Ajustes → Método de instalación**, Automático prioriza Files de Google, después el instalador nativo y por último el gestor de archivos del sistema. También puedes fijar uno de los tres. Con un gestor, busca el APK en Descargas → UpdateIt.

«Actualizar todo» abre una lista de pendientes. Toca la descarga de cada elemento y confirma cada instalación en Android. UpdateIt comprueba origen, paquete, certificado, compatibilidad y código de versión. Un APK descargado sigue pendiente hasta que cambie la versión instalada. Las protecciones de Android y Play Protect siguen activas.

## Compilar y probar

Usa JDK 17, Android SDK Platform 34 y Build Tools 36.0.0. Configura ANDROID_HOME para que apunte al SDK.

```sh
./gradlew assembleDebug lintDebug
sh tests/check.sh
```

En Windows usa `gradlew.bat` para Gradle. El APK de pruebas se genera en `app/build/outputs/apk/debug/app-debug.apk`. La firma de depuración es local. No hay una versión de producción publicada.

## Datos y mantenimiento

La aplicación consulta en GitHub los repositorios del catálogo y sus [etiquetas públicas](labels.json). La comparación con los paquetes instalados se hace en el dispositivo. El backup excluye credenciales, APK y datos de otras apps. Los permisos de escritura del repositorio controlan la edición de etiquetas.

[Documentación PBL](docs/README.md) · [Especificación](SPEC.md) · [Hoja de ruta](ROADMAP.md) · [Continuidad](HANDOFF.md) · [Fuentes públicas](mockups/SOURCES.md)

La [maqueta HTML](mockups/index.html) sigue disponible para comparar el diseño. Abre el archivo localmente junto con su carpeta de recursos. Sus datos son simulados.
