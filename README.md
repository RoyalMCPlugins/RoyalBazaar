# RoyalBazaar

A market for Paper servers where the server always buys and sells, and prices move with demand. It works on a small server too, because nobody has to wait for another player to trade.

- Buying raises a price, selling lowers it, and over time it drifts back to its base
- Over 300 vanilla items in five categories, and custom items with eco
- Optional buy and sell orders, where a player names a price and waits for it
- Every menu, item and price is in a file you can change
- SQLite for one server, or MySQL and MariaDB to share one market between servers

## Requirements

Paper 26.2 or newer on Java 25, Vault, and an economy plugin that works through Vault. Everything else is optional.

## Documentation

- Setup, commands, items and menus: https://royalmcplugins.github.io/plugins/royalbazaar/
- Events, services and the API: https://royalmcplugins.github.io/plugins/royalbazaar/developers

### Buy and sell orders

See [Buy and sell orders](https://royalmcplugins.github.io/plugins/royalbazaar/orders), with the [buttons to add](https://royalmcplugins.github.io/plugins/royalbazaar/orders#adding-the-buttons) to older menu files.

### Linking items that craft into each other

See [Items that craft into each other](https://royalmcplugins.github.io/plugins/royalbazaar/items#items-that-craft-into-each-other), with the full list of `linked_to` and `ratio` lines.

### After a crash

See [After a crash](https://royalmcplugins.github.io/plugins/royalbazaar/troubleshooting#after-a-crash).

## Download

[GitHub releases](https://github.com/RoyalMCPlugins/RoyalBazaar/releases)

## Building

With Maven and JDK 25. This writes `target/RoyalBazaar.jar`. Leave out `-DskipTests` to run the tests as well:

```bash
mvn -DskipTests package
```

## License

MIT, see [LICENSE](LICENSE).
