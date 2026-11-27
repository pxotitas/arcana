# Primeiros passos

## Requisitos

- Paper 26.3 (o Arcana é um plugin Paper e usa o bootstrap de registros, então Spigot e versões antigas do Paper não carregam ele)
- Java 25

## Instalação

1. Coloque o `arcana-1.0.0.jar` na pasta `plugins` do servidor.
2. Reinicie o servidor. Um reload não basta, porque os encantamentos são registrados enquanto o servidor liga.
3. Confira no console a linha `[Arcana] Loaded 30 enchantments.`

O Arcana não tem arquivo de configuração. Os encantamentos entram nas tags certas do jogo (mesa de encantamento, trocas, tesouro) quando o servidor liga, e os livros das estruturas são adicionados ao loot dos baús conforme ele é gerado.

## Build

```
git clone https://github.com/pxotitas/arcana
cd arcana
./gradlew build
```

O jar fica em `build/libs`.
