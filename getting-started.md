# Getting started

## Requirements

- Paper 26.3 (Arcana is a Paper plugin and uses the registry bootstrap, so Spigot and older Paper versions won't load it)
- Java 25

## Installing

1. Put `arcana-1.0.0.jar` in the server's `plugins` folder.
2. Restart the server. A reload is not enough, because enchantments are registered while the server boots.
3. Check the console for `[Arcana] Loaded 30 enchantments.`

Arcana has no config file. Enchantments are added to the right vanilla tags (enchanting table, tradeable, treasure) on boot, and structure books are added to chest loot as it's generated.

## Building

```
git clone https://github.com/pxotitas/arcana
cd arcana
./gradlew build
```

The jar ends up in `build/libs`.
