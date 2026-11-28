# Create: Let's Automate

Create machines for the [Let's Do](https://modrinth.com/user/Satisfy) mods by Satisfy:
mince, cut, mix, dry and ferment Let's Do's foods with Create's kinetics, without
taking away the time those recipes are supposed to cost.

Create is required. Every Let's Do mod is optional — each integration switches on
only when its mod is present.

## Building

```
nix develop
./gradlew build
```

`nix develop` is the toolchain — JDK 21 and the wrapper's Gradle. CI runs the same shell,
so a Java difference between here and there cannot happen.

```
./gradlew :neoforge:runGametest    # GameTests, headless
./gradlew :neoforge:runClient      # dev client, with Create and Farm & Charm
./gradlew :neoforge:runData        # regenerate common/src/generated/resources
./gradlew :neoforge:installDevWorld
```

See [dev-world/](dev-world/README.md) for the hand-testing world.

## Credits

The Let's Do mods are by **Satisfy**. This mod references their item and block IDs
only: no Let's Do textures, models or resource files are copied or redistributed.
Their code is MIT; their assets are All Rights Reserved.

## Licence

MIT. See [LICENSE](LICENSE).
