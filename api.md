# API

Other plugins can build on Arcana through `arcana.px.api`. Declare it as a Paper dependency with `join-classpath: true`:

```yaml
dependencies:
  server:
    Arcana:
      load: BEFORE
      required: true
      join-classpath: true
```

## Looking up enchantments

```java
Optional<ArcanaEnchant> ricochet = Arcana.find("ricochet");
List<ArcanaEnchant> all = Arcana.all();
ItemStack book = Arcana.book(ricochet.get(), 2);
```

`ArcanaEnchant` exposes the id, name, max level, target, category, how it's obtained and its Bukkit `Enchantment` through `handle()`.

## Effective level

Every enchantment reads its level through `Arcana.level(holder, item, enchant)`. Plugins can add bonus levels for players:

```java
Arcana.setLevelBonus((player, enchant) -> player.hasPermission("vip") ? 1 : 0);
```

The bonus only applies when the item already has the enchantment.

## Proc event

`EnchantProcEvent` fires each time an enchantment takes effect for a player (a bleed starts, an arrow ricochets, Last Breath saves you). It's cancellable, and cancelling it stops that effect.

```java
@EventHandler
public void onProc(EnchantProcEvent event) {
    event.getPlayer().sendMessage(event.enchant().name() + " " + event.level());
}
```

## Affinity text

`Arcana.setAffinityProvider(enchant -> List.of(...))` adds an "Affinity" line to each book in `/enchants`. Lineage uses it to list its lineages.

## Menus

`arcana.px.menu.Menu` is a small locked chest menu base that Lineage also uses. Extend it, implement `draw()`, and place items with `set(slot, item, click -> ...)`.
