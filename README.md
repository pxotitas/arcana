<p align="center"><img src="assets/banner.png" alt="arcana"></p>

<p align="center">
  <a href="https://github.com/pxotitas/arcana/tree/docs">Documentation</a> ·
  <a href="https://github.com/pxotitas/arcana/tree/docs-pt">Documentação</a> ·
  <a href="https://github.com/pxotitas/arcana/tree/docs-es">Documentación</a> ·
  <a href="https://github.com/pxotitas/arcana/tree/docs/enchantments">Enchantments</a> ·
  <a href="https://github.com/pxotitas/lineage">Lineage</a>
</p>

Arcana adds 30 enchantments to a vanilla+ Paper server. They're registered in the game's own enchantment registry during bootstrap, so they behave like vanilla enchantments: they show up in tooltips, anvils, `/enchant` and the creative menu, and each one has its own particles and sounds.

## What's in it

- **30 enchantments** for swords, axes, bows, tridents, maces, tools, armor, elytra, shields and recovery compasses. Bleeding wounds, sonic echoes, boomerang axes, ricocheting arrows, whirlpools, a grappling hook, ore outlines through walls, a blink step and more.
- **Three ways to find them.** Some come from the enchanting table, some only from librarians, and the rarest only from specific structures, like Echo Strike in Ancient Cities or Last Breath in End Cities.
- **An in-game guide.** `/enchants` opens a menu with every enchantment, what it does and where to find it.
- **An API** with a proc event and level bonuses, used by [Lineage](https://github.com/pxotitas/lineage) for its affinity system.

## Requirements

- Paper 26.3
- Java 25

## Install

Drop the jar into `plugins/` and restart the server. Enchantments are registered while the server boots, so `/reload` won't pick them up.

## Build

```
./gradlew build
```

The jar ends up in `build/libs`.

## Layout

```
src/main/java/arcana/px
├── ArcanaBootstrap.java   registers enchantments and tags on boot
├── ArcanaPlugin.java      wires listeners and commands
├── api/                   Arcana API and EnchantProcEvent
├── enchant/               base class and enchantment metadata
├── enchants/              one file per enchantment
├── loot/                  structure loot
├── menu/                  /enchants guide and the shared menu base
├── command/
└── util/
```

The full documentation lives on the [`docs` branch](https://github.com/pxotitas/arcana/tree/docs).
