# Nearby Client Nametags (Fabric 1.21.11)

Client-side mod that restores **vanilla-style player nametags** within **16 blocks**,
**only when the player is actually visible** (no nametags through walls).

This is useful if the server disabled nametags via scoreboard teams.

## Build

Requirements:
- Java 21
- Gradle 8.14.x (or use your installed Gradle)

Build:
```bash
gradle build
```

Result jar:
`build/libs/nearby-client-nametags-<version>.jar`

## Notes

- Pure client-side: no Fabric API dependency.
- Uses a Mixin into `LivingEntityRenderer#hasLabel` to bypass server team "nametag visibility".
