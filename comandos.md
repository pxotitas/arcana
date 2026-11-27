# Comandos y permisos

| Comando | Permiso | Qué hace |
|---|---|---|
| `/enchants` (alias `/arcana`) | ninguno | Abre la guía de encantamientos |
| `/enchants book <encantamiento> [nivel]` | `arcana.admin` | Te da un libro encantado. Sin nivel, usa el nivel máximo |

Los operadores tienen `arcana.admin` por defecto.

## La guía

`/enchants` abre un menú de cofre bloqueado. La fila de arriba filtra por categoría, y cada libro muestra los niveles del encantamiento, a qué se aplica, qué hace, dónde encontrarlo, con qué es incompatible y qué linajes tienen afinidad con él (si Lineage está instalado).

Los comandos vanilla también funcionan, por ejemplo `/enchant @s arcana:hemorrhage 3`.
