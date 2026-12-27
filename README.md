# Neyy Stronghold 0.5.0

A client-only, touch-friendly stronghold triangulation helper for **Minecraft Java 1.21.1 + Fabric**. It is designed for MJLauncher on Android and does not require a server mod.

## Pakai di MojoLauncher

1. Taruh `neyy-stronghold-0.5.0.jar` dan Fabric API di folder `mods`.
2. Tambahkan tombol keycode `G` (panel) di editor kontrol, atau ketik `/ns`. Mode manual juga butuh `H`.
3. Mode otomatis: lempar Eye, tunggu 2 detik, geser, lempar lagi.
4. Mode manual: bidik tengah Eye, tekan `H`.

Koordinat memakai pola ring Minecraft. Belum ada koreksi biome dan stronghold terdekat seperti di Ninjabrain Bot.

## Catatan lemparan

Mode otomatis menyimpan tiap bacaan di `config/neyystronghold-throws.csv`. Kirim file itu beserta koordinat tangga yang ditemukan untuk mengukur galat sudut yang sebenarnya.
