# Dev world

A saved world for checking machines by hand, committed so that it is the same world every
time and after a `runs/` wipe.

`runs/` is gitignored, so the world lives here and is copied in:

```
./gradlew :neoforge:installDevWorld
./gradlew :neoforge:runClient
```

The copy will not overwrite an existing `runs/client/saves/dev`, so in-game changes are
never silently destroyed. To take your changes as the new baseline, copy
`neoforge/runs/client/saves/dev` back over this directory and commit it — minus
`session.lock` and `level.dat_old`.

Nothing is here yet: create a flat creative world named `dev` in `runClient`, build the
machines worth having, then copy it in.
