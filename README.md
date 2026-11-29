# Create: Farm to Factory

A [Create](https://modrinth.com/mod/create) add-on about industrial livestock farming for
Minecraft 1.21.1.

One machine, the knocking box, is where a live animal becomes an object. Carcasses travel an
overhead chain past stations that take the hide, the offal and the blood, then come down onto
belts for Create's own machinery. Cattle first.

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
