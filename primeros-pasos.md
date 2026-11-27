# Primeros pasos

## Requisitos

- Paper 26.3 (Arcana es un plugin de Paper y usa el bootstrap de registros, así que Spigot y las versiones antiguas de Paper no lo cargan)
- Java 25

## Instalación

1. Pon `arcana-1.0.0.jar` en la carpeta `plugins` del servidor.
2. Reinicia el servidor. Un reload no basta, porque los encantamientos se registran mientras arranca el servidor.
3. Comprueba en la consola la línea `[Arcana] Loaded 30 enchantments.`

Arcana no tiene archivo de configuración. Los encantamientos se añaden a las etiquetas correctas del juego (mesa de encantamientos, intercambios, tesoro) al arrancar, y los libros de las estructuras se añaden al botín de los cofres a medida que se genera.

## Compilación

```
git clone https://github.com/pxotitas/arcana
cd arcana
./gradlew build
```

El jar queda en `build/libs`.
