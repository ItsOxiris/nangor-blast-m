# Nangor Blast (Kelompok M, K01)

Permainan aksi 2D bergaya Bomberman berbasis **Java Swing** untuk Tugas Besar IF2010 Pemrograman Berorientasi Objek. Pemain mengendalikan **Deeper** untuk mengalahkan seluruh Normal Enemy dan Boss, lalu mencapai pintu keluar sebelum waktu habis. Kelompok M mendapat **Map Tipe E: Black Fortress** (Switch, Gate, dan Laser Trap).

## Kebutuhan Sistem

- **JDK 21** atau lebih baru (teruji pada OpenJDK 25 LTS)
- **Gradle Wrapper** (`./gradlew`, sudah ada di repositori, tidak perlu install Gradle)
- Koneksi internet saat build pertama (mengunduh dependensi SLF4J dan JUnit)

## Kompilasi dan Menjalankan Program

Lewat `Makefile`:

```bash
make build   # kompilasi source code
make run     # jalankan game
make clean   # bersihkan hasil kompilasi
```

Atau langsung dengan Gradle Wrapper (di Windows pakai `gradlew.bat`):

```bash
./gradlew build
./gradlew run
```

Menjalankan dengan berkas map lain:

```bash
./gradlew run --args="config/maps/black_fortress.txt"
```

## Kontrol Permainan

| Tombol | Aksi |
| :--- | :--- |
| `W` `A` `S` `D` / Arrow Keys | Gerak 4 arah / navigasi menu |
| `B` atau `Space` | Pasang bom yang sedang dipilih |
| `E` | Ganti jenis bom (`NORMAL` → `PUMPED` → `REMOTE`) |
| `Q` | Meledakkan semua Remote Bomb aktif |
| `Esc` atau `P` | Pause / lanjutkan |
| `Enter` / klik mouse | Pilih tombol di Menu, Pause, dan Game Over |

## Struktur Repositori

```
src/nangorblast/
  block/    Block dan BlockFactory           (Razka)
  map/      GameMap, tile, mekanisme map     (Razka)
  enemy/    Normal Enemy, Cerberus, Altair   (Atha)
  player/   Player                           (Falzi)
  bomb/     Normal, Pumped, Remote Bomb, Explosion (Falzi)
  powerup/  Power-Up dan PowerUpFactory      (Falzi)
  engine/   Game, GameEngine, loop, state    (Harfhan)
  score/    ScoreManager, GameEventBus       (Harfhan)
  ui/       MainFrame dan panel Swing        (Harfhan)
  common/   Position, Direction, Grid, EntityRegistry
test/       pengujian JUnit (MapTest)
resources/  konfigurasi logger
config/maps/  berkas map (black_fortress.txt)
doc/        buklet, class diagram, pembagian tugas, log activity (PDF)
```

## Konsep OOP yang Diterapkan

| Konsep | Contoh di kode |
| :--- | :--- |
| Inheritance | `Bomb` → `TimedBomb` → `NormalBomb`/`PumpedBomb`; `Enemy` → `BossEnemy` → `Cerberus`/`Altair`; `PowerUp` dan subclass-nya |
| Abstract Class / Interface | `Bomb`, `Enemy`, `Tile`, `GameStateHandler`, `EnvironmentMechanism`, `GameView` |
| Polymorphism | `Bomb.explode()`, `Enemy.update()`, `PowerUp.applyPlayer()`, handler tiap state |
| Generics | `EntityRegistry<T>`, `Grid<T>` |
| Exceptions | `InvalidMapException` pada validasi map |
| Collections | `List`, `Map`, `Set`, `EnumMap`, `CopyOnWriteArrayList` |
| Concurrency | Loop terpisah per thread (`PlayerActionLoop`, `EnemyLoop`, `BombMapLoop`, `TimerLoop`, `UiSyncLoop`) dengan `PauseGate` |

**Design pattern:** State (`GameStateHandler`), Observer (`GameEventBus`/`GameEventListener`/`ScoreManager`), Factory (`BlockFactory`, `PowerUpFactory`), Template Method (`Bomb.explode()`), Strategy (`EnvironmentMechanism`).

## Pembagian Tugas

| NIM | Nama | Tanggung Jawab |
| :--- | :--- | :--- |
| `18225053` | Muhammad Razka Adhitya | F04 Block, F07 Map (Black Fortress) |
| `18224077` | Naufalziyadh Alif Bintang S | F01 Player, F02 Bomb, F03 Explosion, F06 Power-Up |
| `18225105` | Athaillah Akmalu Ramadhan | F05 Enemy (Normal Enemy, Cerberus, Altair) |
| `18223123` | Harfhan Ikhtiar Ahmad Ridzky | F00 Inisialisasi, F08 Score, F09 Game Flow, B01 GUI |

## Status Fitur

| Kode | Fitur | Status |
| :--- | :--- | :--- |
| `F00` | Inisialisasi, validasi map, restart | Selesai |
| `F01` | Player (gerak real-time, respawn, invulnerability) | Selesai |
| `F02` | Bomb (Normal, Pumped, Remote) | Selesai |
| `F03` | Explosion dan rantai ledakan | Selesai |
| `F04` | Block (Indestructible, Destructible, Reinforced) | Selesai |
| `F05` | Enemy (patrol/chase, Cerberus, Altair) | Selesai |
| `F06` | Power-Up (minimal 1 Remote Detonator) | Selesai |
| `F07` | Map Black Fortress (Switch, Gate, Laser 6 detik) | Selesai |
| `F08` | Score dan bonus kemenangan | Selesai |
| `F09` | Game flow, multithread loop, PauseGate | Selesai |
| `B01` | Bonus GUI (Java Swing) | Selesai |
| `B05` | Bonus 5 design pattern | Selesai |

## Dokumentasi

Buklet, class diagram, pembagian tugas, dan Log Activity ada di folder `doc/` serta di halaman Release GitHub.
