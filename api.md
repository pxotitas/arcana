# API

Otros plugins pueden usar Arcana a través del paquete `arcana.px.api`. Decláralo como dependencia de Paper con `join-classpath: true`:

```yaml
dependencies:
  server:
    Arcana:
      load: BEFORE
      required: true
      join-classpath: true
```

## Buscar encantamientos

```java
Optional<ArcanaEnchant> ricochet = Arcana.find("ricochet");
List<ArcanaEnchant> all = Arcana.all();
ItemStack book = Arcana.book(ricochet.get(), 2);
```

`ArcanaEnchant` expone el id, el nombre, el nivel máximo, a qué se aplica, la categoría, cómo se obtiene y el `Enchantment` de Bukkit con `handle()`.

## Nivel efectivo

Todos los encantamientos leen su nivel con `Arcana.level(holder, item, enchant)`. Los plugins pueden dar niveles extra a los jugadores:

```java
Arcana.setLevelBonus((player, enchant) -> player.hasPermission("vip") ? 1 : 0);
```

La bonificación solo cuenta cuando el objeto ya tiene el encantamiento.

## Evento de activación

`EnchantProcEvent` se dispara cada vez que un encantamiento hace efecto para un jugador (empieza un sangrado, una flecha rebota, Last Breath te salva). Es cancelable, y cancelarlo impide el efecto.

```java
@EventHandler
public void onProc(EnchantProcEvent event) {
    event.getPlayer().sendMessage(event.enchant().name() + " " + event.level());
}
```

## Texto de afinidad

`Arcana.setAffinityProvider(enchant -> List.of(...))` añade una línea "Affinity" a cada libro de `/enchants`. Lineage lo usa para listar sus linajes.

## Menús

`arcana.px.menu.Menu` es una pequeña base de menú de cofre bloqueado que Lineage también usa. Extiéndela, implementa `draw()` y coloca objetos con `set(slot, item, click -> ...)`.
