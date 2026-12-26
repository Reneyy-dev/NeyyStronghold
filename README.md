# Neyy Stronghold 0.2.0

A client-only, touch-friendly stronghold triangulation helper for **Minecraft Java 1.21.1 + Fabric**. It is designed for MJLauncher on Android and does not require a server mod.

## Pakai di MojoLauncher

1. Taruh `neyy-stronghold-0.2.0.jar` dan Fabric API di folder `mods`.
2. Di editor kontrol, tambahkan dua tombol: keycode `H` (simpan lemparan) dan `G` (buka panel). Tanpa tombol, ketik `/ns` di chat untuk membuka panel.
3. Lempar Eye of Ender, diam, bidik tengah Eye, lalu tekan `H`.
4. Geser jauh ke samping, lempar lagi, simpan lagi. Perkiraan koordinat muncul di HUD.

Data dihapus otomatis saat keluar dari world atau server.

## Accuracy and limitations

This is a **first working prototype**, not a complete Ninjabrain Bot replacement. It performs geometric least-squares triangulation; it does not yet implement Bayesian inference, stronghold ring priors, chunk/biome snapping, standard-deviation calibration, subpixel correction, or ranked candidate probabilities. The `FIT` value is a geometric RMS line error, **not a confidence percentage**. With exactly two lines, the fit error is normally zero even when both angles are inaccurate.

Measurements are held in memory and clear when Minecraft restarts. Capture is manual in this version: aim at the Eye and press the capture button. Automatic projectile tracking is intentionally not used for the calculation because the measurement is the player's view angle toward the Eye, not the projectile's velocity vector.

## Dependencies

- Minecraft Java 1.21.1
- Fabric Loader 0.16.10 or newer (the user's 0.20.1 loader is suitable)
- Fabric API 0.116.19+1.21.1
- Java 21

No Fabric Language Kotlin, Sodium, Lithium, or server-side component is required by this mod.

## Build

Build requires a working network connection for Gradle to download Minecraft, mappings, and dependencies.

```bash
gradle build
```

The mod JAR is generated at:

```text
build/libs/neyy-stronghold-0.2.0.jar
```

To run the unit tests:

```bash
gradle test
```
