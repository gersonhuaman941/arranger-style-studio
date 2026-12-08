# Arranger Style Studio

Aplicación Android independiente para Gerson. Este repositorio/proyecto no reutiliza ni modifica el proyecto anterior `MUSIC STYLE AI` (`gersonhuaman941/korg-ai`).

## Identidad
- Nombre de la aplicación: **Arranger Style Studio**.
- Marca visual: una **G** musical con el texto pequeño **sty studio** debajo.
- Paquete Android: `com.gerson.arrangerstylestudio`.
- Plataforma: Android 8.0 (API 26) o superior.
- Lenguaje: Kotlin + Jetpack Compose.

## Alcance de esta primera entrega
- Pantalla de inicio con identidad G / sty studio.
- Selector de marca KORG o YAMAHA.
- Catálogo inicial de modelos.
- Área de trabajo según marca/modelo seleccionado.
- Configuración inicial de compás, BPM y compases por sección.
- Estructura de secciones Korg y Yamaha.
- Ocho pistas instrumentales configurables.
- Guardado local de la configuración del estilo en JSON.
- Selección de archivo MIDI y lectura/validación de su cabecera SMF.

## Funciones que todavía no están implementadas
La primera entrega **no** contiene todavía el motor de reproducción multipista, piano roll, generación automática con IA, separación de instrumentos, bancos oficiales de sonidos ni exportación nativa `.STY` / `.PRS`. No se muestran como funciones terminadas. Se desarrollarán y probarán por fases.

## Abrir en Android Studio
1. Descomprime el ZIP.
2. En Android Studio selecciona **Open** y elige la carpeta `ArrangerStyleStudio`.
3. Configura Gradle 8.13 y JDK 17 si Android Studio lo solicita; permite que Gradle sincronice las dependencias.
4. Ejecuta la configuración `app` en un teléfono Android o emulador.
5. Si Android Studio solicita crear/actualizar el Gradle Wrapper, acepta la generación con Gradle 8.13.

## Compilar
Con Android SDK instalado y Gradle 8.13:

```bash
gradle --no-daemon testDebugUnitTest assembleDebug
```

El APK debug se genera en `app/build/outputs/apk/debug/app-debug.apk`.

## Separación de proyectos
Este proyecto tiene su propio paquete Android, estructura de código, configuración, identidad visual y ciclo de compilación. No apunta al repositorio del proyecto anterior.
