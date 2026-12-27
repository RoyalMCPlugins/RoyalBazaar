# Bazaar price check

`verify_bazaar.py` checks that nobody can make money by buying items on the bazaar, crafting or cooking them, and
selling the result back. It is not part of the plugin jar.

| file | what it does |
|---|---|
| `verify_bazaar.py` | Checks the prices in `src/main/resources/categories`. Run it after every price change. |
| `vanilla_recipes.txt` | Vanilla crafting, stonecutting and cooking recipes, read by the check and by the build. |

```bash
python3 tools/verify_bazaar.py crafting     # must print: PASS: no crafting or smelting arbitrage
```

For every crafting, stonecutting or cooking recipe whose output and inputs are all listed, the bazaar must not
pay more for the output than the inputs cost to buy on the bazaar. It is checked twice: with every item
at its `base_price`, and with every item at its floor (`base_price x floor_pct`), using each item's own
spread. A remainder (the glass bottle back from honey) counts at what the bazaar pays for it. The rule:
**a crafted item must sell for no more than its ingredients cost to buy.**

`mvn test` runs the same rule (`CategoryPricesCraftingTest`), so a price edit that opens a loop fails the
build. When a crafted item has a lower `floor_pct` input (farm crops use 0.25), the output needs the
same lower floor or a lower base price, or the loop opens once both markets bottom out.

The recipes come from `vanilla_recipes.txt`, generated from the server jar (Minecraft 26.2). After a
Minecraft update, unpack the recipes from the server jar and regenerate it:

```bash
mkdir -p /tmp/rx && cd /tmp/rx
unzip -q -o /path/to/cache/mojang_<ver>.jar "META-INF/versions/<ver>/server-<ver>.jar"
unzip -q -o META-INF/versions/<ver>/server-<ver>.jar "data/minecraft/recipe/*" "data/minecraft/tags/item/*"
cd -
python3 tools/verify_bazaar.py extract-recipes /tmp/rx    # /tmp/rx/data/minecraft/recipe, .../tags/item
```

Remainders are not in the recipe data; they are kept by hand in `REMAINDERS` in `verify_bazaar.py`.

Cooking recipes (furnace, blast furnace, smoker, campfire) are checked the same way, plus fuel. The fuel
assumption is **1 coal per 8 items, at the bazaar's own coal price**: a furnace smelts 8 items per coal, and
a blast furnace or smoker burns it twice as fast but also cooks twice as fast, so it is 8 there too. A
campfire burns nothing, so campfire food (cooked meat and fish, baked potato, dried kelp) must sell for no
more than the raw item alone. Furnace time is not counted. To check against another fuel:

```bash
python3 tools/verify_bazaar.py crafting --fuel coal_block --fuel-smelts 80
python3 tools/verify_bazaar.py crafting --fuel charcoal --fuel-smelts 8
```

At the shipped prices charcoal (4.0) and coal blocks (45.0) are a little cheaper per item than coal, and a
few smelts (glass, brick, copper, popped chorus, raw iron and gold) still come out a fraction of a coin
ahead with them. The coal default leaves that open: the margin is under 3%, one furnace makes about 6
items a minute, and both fuels are bought on the bazaar, which pushes their price up.
`CategoryPricesCraftingTest` uses the same coal default (`FUEL`, `FUEL_SMELTS`).
