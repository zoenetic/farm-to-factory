# Create: Farm to Factory

A [Create](https://modrinth.com/mod/create) add-on about industrial livestock farming for
Minecraft 1.21.1.

Live animals are moved, penned and sorted with Create's own logistics — belts as races,
fences as pens. One machine, the stunner, is where an entity becomes an item; everything
downstream is ordinary Create. Cattle first.

See [docs/design.md](docs/design.md) for the design, and
[docs/industrial-food-reference.md](docs/industrial-food-reference.md) for the domain this
draws on.

## Building

The dev environment is a Nix flake. With [direnv](https://direnv.net) installed it loads on
`cd`; otherwise:

```
nix develop --command ./gradlew build
```

Run the game with `:neoforge:runClient`, the tests with `:neoforge:runGametest`.

## Licence

MIT. See [LICENSE](LICENSE).
