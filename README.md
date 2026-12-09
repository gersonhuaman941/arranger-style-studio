# Arranger Style Studio

Aplicación Android nativa en Kotlin + Jetpack Compose para crear y editar patrones rítmicos y notas MIDI.

## Identidad
- Nombre: Arranger Style Studio
- Marca: G / STY STUDIO
- Package: `com.gerson.arrangerstylestudio`
- Idioma: español
- Plataforma inicial: Android

## Incluido en la versión 1.2.0
- Selector de perfil Korg / Yamaha (no equivale a exportación nativa).
- Tempo de 50 a 220 BPM y compás configurable.
- 15 secciones de arreglo: 3 intros, 4 variaciones, 4 fills, break y 3 endings.
- Secuenciador de 16 pasos y 8 pistas editables.
- Patrones independientes por sección, persistidos en JSON.
- Copiar patrón a todas las secciones y limpiar la sección actual.
- Editor Piano Roll de dos octavas (MIDI 48–71) para pistas melódicas.
- Crear, seleccionar y borrar notas tocando la cuadrícula.
- Editar duración y velocidad MIDI de la nota seleccionada.
- Guardado local de notas MIDI por sección y pista.
- Exportación Standard MIDI File formato 1, incluyendo notas del Piano Roll.
- Preview rítmico básico con tonos del sistema Android.
- Compatibilidad de lectura de proyectos guardados en 1.0.0 y 1.1.0.

## Alcance y limitaciones
No genera todavía archivos nativos Korg `.STY` ni Yamaha `.STY`/`.PRS`. Tampoco importa MP3, separa instrumentos ni reproduce SoundFonts GM. El preview usa tonos del sistema, no instrumentos GM reales. El Piano Roll actual trabaja sobre una cuadrícula de 16 pasos y dos octavas; zoom, scroll, cuantización avanzada y edición multipista simultánea quedan para siguientes hitos. La exportación MIDI estándar no equivale a exportación nativa de estilos de teclado.

## Requisitos
- Android Studio Ladybug o posterior.
- JDK 17.
- Android SDK 35.
- Android Gradle Plugin 8.7.3.

## Abrir y compilar
1. Descomprime el ZIP.
2. Abre la carpeta `Arranger-Style-Studio` en Android Studio.
3. Espera la sincronización de Gradle.
4. Ejecuta la app en emulador o dispositivo Android.
5. Ejecuta pruebas con `gradle test`.
6. Genera APK desde **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
7. APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Subir manualmente a GitHub
Sube el contenido de esta carpeta a tu repositorio. No subas `local.properties`, `.gradle/`, carpetas `build/` ni claves privadas.

## Próximos hitos
- M3: cuantización, swing, zoom, scroll y edición de notas con arrastre.
- M4: motor de audio SoundFont/muestras, mezcla y preview GM real.
- M5: importación MIDI y progresiones/Chord Variations.
- M6: ingeniería y exportación nativa Korg/Yamaha validada con archivos reales.

## Compilar en la nube sin instalar Android Studio
El repositorio incluye `.github/workflows/android-build.yml`.
1. Sube el contenido del ZIP a tu repositorio GitHub en la rama `main` o `master`.
2. Abre la pestaña **Actions** del repositorio.
3. Selecciona **Android build** y pulsa **Run workflow** (también se ejecuta al subir cambios a main/master).
4. Espera a que terminen las pruebas y la compilación.
5. En el resultado de la ejecución, descarga el artefacto `arranger-style-studio-debug-apk`.
6. Dentro encontrarás `app-debug.apk`.

Si el workflow falla, comparte aquí el texto completo del primer error rojo del registro. No es necesario instalar Android Studio en tu computadora.
