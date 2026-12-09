# Arquitectura inicial

La aplicación está organizada por responsabilidades:
- `model`: datos puros del estilo, secciones y pistas.
- `audio`: previsualización temporal del patrón.
- `data`: persistencia local JSON.
- `export`: serialización Standard MIDI File.
- `MainActivity`: interfaz Compose y coordinación.

## Decisiones
- Kotlin nativo y Jetpack Compose para facilitar evolución Android.
- Persistencia local sin cuenta ni servicios remotos.
- Exportación MIDI independiente de formatos propietarios.
- El motor de audio se mantiene aislado para poder sustituir el preview por SoundFont/SF2 o muestras.

## Limitaciones técnicas actuales
- El patrón de 16 pasos es una vista inicial; las secciones están seleccionables pero aún no almacenan patrones independientes.
- La previsualización usa tonos del sistema y no representa timbres GM reales.
- No se realiza conversión Korg/Yamaha nativa.
