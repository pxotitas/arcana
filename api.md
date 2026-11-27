# API

Outros plugins podem usar o Arcana pelo pacote `arcana.px.api`. Declare ele como dependência do Paper com `join-classpath: true`:

```yaml
dependencies:
  server:
    Arcana:
      load: BEFORE
      required: true
      join-classpath: true
```

## Buscar encantamentos

```java
Optional<ArcanaEnchant> ricochet = Arcana.find("ricochet");
List<ArcanaEnchant> all = Arcana.all();
ItemStack book = Arcana.book(ricochet.get(), 2);
```

O `ArcanaEnchant` expõe o id, o nome, o nível máximo, onde serve, a categoria, como é obtido e o `Enchantment` do Bukkit pelo `handle()`.

## Nível efetivo

Todo encantamento lê o nível pelo `Arcana.level(holder, item, enchant)`. Plugins podem dar níveis bônus pra jogadores:

```java
Arcana.setLevelBonus((player, enchant) -> player.hasPermission("vip") ? 1 : 0);
```

O bônus só vale quando o item já tem o encantamento.

## Evento de ativação

O `EnchantProcEvent` dispara toda vez que um encantamento faz efeito pra um jogador (um sangramento começa, uma flecha ricocheteia, o Last Breath te salva). Ele é cancelável, e cancelar impede o efeito.

```java
@EventHandler
public void onProc(EnchantProcEvent event) {
    event.getPlayer().sendMessage(event.enchant().name() + " " + event.level());
}
```

## Texto de afinidade

`Arcana.setAffinityProvider(enchant -> List.of(...))` adiciona uma linha "Affinity" em cada livro do `/enchants`. O Lineage usa isso pra listar as linhagens.

## Menus

`arcana.px.menu.Menu` é uma base pequena de menu de baú travado que o Lineage também usa. Estenda, implemente `draw()` e coloque itens com `set(slot, item, click -> ...)`.
