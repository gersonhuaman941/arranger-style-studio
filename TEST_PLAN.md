# Plan de pruebas - Arranger Style Studio 1.2.0

## Pruebas unitarias incluidas
- `StandardMidiWriterTest`: cabecera MIDI SMF formato 1.
- `StyleSectionTest`: canal 10 de batería e independencia de patrones.
- `PianoNoteTest`: conserva inicio, altura, duración y velocidad de una nota.

## Pruebas manuales pendientes
1. Sincronizar proyecto en Android Studio.
2. Ejecutar `gradle test`.
3. Abrir Piano Roll desde el editor.
4. Seleccionar Bajo, Piano, Guitarra y Metales.
5. Tocar una celda vacía para crear una nota.
6. Tocar una nota para seleccionarla y volver a tocarla para eliminarla.
7. Ajustar duración y velocidad de la nota seleccionada.
8. Cambiar de sección y comprobar que las notas no se mezclan.
9. Guardar, cerrar y abrir el proyecto; comprobar persistencia.
10. Exportar MIDI y abrirlo en un DAW/editor para comprobar notas, canales y duraciones.
11. Probar en un teléfono Android y revisar fluidez de interacción.

## Estado
Pruebas escritas, no ejecutadas en este entorno. La compilación y la ejecución física siguen pendientes de validación en Android Studio.
