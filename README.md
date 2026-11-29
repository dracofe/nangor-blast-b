# nangor-blast-b

IF2010 KELOMPOK B JK02

Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026.

## 1. Deskripsi Program

Nangor Blast adalah game Bomberman berbasis CLI yang ditulis dengan Java. Game dimainkan oleh 1 pemain yang mengendalikan Deeper. Tujuannya mengalahkan semua Normal Enemy dan Boss, lalu mencapai pintu keluar.

Tipe map kelompok: **Blue Resort** (Water Tile, Switch, Gate). Boss: **Leviathan**.

## 2. Kebutuhan

| Kebutuhan | Versi |
|---|---|
| Java (JDK) | 17 atau lebih baru (kode dikompilasi dengan `--release 17`) |
| Gradle | Tidak perlu install, pakai Gradle Wrapper (`./gradlew`) versi 9.8.1 |
| JUnit | 5.10.2 (diunduh otomatis oleh Gradle) |
| Library CLI | [ISI: JLine / Lanterna, belum diputuskan] |

## 3. Cara Kompilasi dan Menjalankan

1. Clone repo dan masuk ke foldernya:
   ```bash
   git clone https://github.com/dracofe/nangor-blast-b.git
   cd nangor-blast-b
   ```
2. Build (kompilasi + test):
   ```bash
   make build      # setara: ./gradlew build
   ```
3. Jalankan:
   ```bash
   make run        # setara: ./gradlew run --console=plain -q
   ```
   Untuk sementara program hanya menjalankan inisialisasi (F00) dan mencetak kondisi awal map. Menu dan game loop menyusul dari modul Engine.
4. Jalankan test saja:
   ```bash
   make test       # setara: ./gradlew test
   ```
5. Bersihkan hasil build:
   ```bash
   make clean      # setara: ./gradlew clean
   ```

Di Windows, pakai `gradlew.bat` sebagai pengganti `./gradlew`.

Config ada di `config/game.properties`. Nilai yang kosong, bukan angka, atau ≤ 0 diganti nilai default, dan peringatannya dicetak di terminal. Map default ada di `config/maps/default-map.txt`.

### Kontrol Keyboard

| Aksi | Tombol |
|---|---|
| Gerak atas / bawah / kiri / kanan | [ISI] |
| Pasang bomb | [ISI] |
| Pilih Pumped Bomb | [ISI] |
| Detonate (Remote Bomb) | [ISI] |
| Pause | [ISI] |

## 4. Pembagian Tugas

| NIM | Nama | Role | Tugas |
|---|---|---|---|
| [NIM] | Nabiro Alfonso | Person 1: Player & Game Mechanics | F01 Player, F02 Bomb (Normal, Pumped, Remote), F03 Explosion, F06 Power-Up. Bonus B02 Bomb Kick, dukungan B04 |
| [NIM] | Marvel Narrendra Hutauruk | Person 2: Map & Environment | F04 Block, F07 Map (grid, tile, spawn, exit, mekanisme Blue Resort), validasi dan pemuatan map, collision tile. Bonus B03 Map Maker |
| [NIM] | Mahesa Satria Prayata | Person 3: Enemy & Boss System | F05 Normal Enemy (Patrol, Chase) dan Boss (fase, serangan, cooldown, kondisi rentan). Bonus kreativitas: indikator serangan boss |
| 18225042 | Avicienna Alfarisi Ahmad R | Person 4: Game Engine & Concurrency | F09 Game Flow (menu, state, pause, win/lose, game over), game loop, input keyboard, render CLI, F08 Score dan timer, concurrency. Bonus B01 GUI, dukungan B04 |
| 18225112 | Muhammad Al Fachrezi | Person 5: Architecture, Integration & Testing | F00 Game Initialization dan restart, class diagram dan antarmuka antarmodul, repository, Makefile, README, integrasi, unit/integration test, dokumen dan log activity. Bonus B05 Design Pattern tambahan |

Dokumentasi dan debugging dikerjakan bersama seluruh anggota.

## 5. Daftar Fitur dan Status

Status: Belum, Proses, atau Selesai. PIC masing-masing silakan update baris fiturnya.

### Fitur Wajib

| Kode | Fitur | PIC | Status |
|---|---|---|---|
| F00 | Inisialisasi dan Restart | Person 5 | Proses (logika selesai dan teruji; tombol restart menunggu menu F09) |
| F01 | Player | Person 1 | Belum (masih stub) |
| F02 | Bomb | Person 1 | Belum (masih stub) |
| F03 | Explosion | Person 1 | Belum (masih stub) |
| F04 | Block | Person 2 | Proses |
| F05 | Enemy dan Boss | Person 3 | Proses |
| F06 | Power-Up | Person 1 | Proses |
| F07 | Map | Person 2 | Proses |
| F08 | Score | Person 4 | Belum (masih stub) |
| F09 | Game Flow (Menu, Game Process, Game Over, Pause) | Person 4 | Belum |

### Bonus

| Kode | Fitur | PIC | Status |
|---|---|---|---|
| B01 | GUI | Person 4 | Belum |
| B02 | Bomb Kick | Person 1 | Belum |
| B03 | Map Maker | Person 2 | Proses |
| B04 | Local Multiplayer | Person 1 dan Person 4 | Belum |
| B05 | Design Pattern tambahan | Person 5 | Proses (`EventBus`) |
| BXX | Indikator serangan boss | Person 3 | Proses |

## 6. Struktur Folder

```
nangor-blast-b/
├── src/main/java/nangorblast/
│   ├── Main.java                    # entry point
│   ├── common/                      # SHARED: tipe dan exception yang dipakai semua modul
│   │   ├── Position, Direction, GameEntity, Entity
│   │   ├── CollisionChecker, Damageable, TypeAdapters
│   │   └── GameException, GameInitializationException, MapLoadException, InvalidMapException
│   ├── core/                        # Person 5
│   │   ├── GameConfig               # baca config/game.properties
│   │   ├── GameContext              # state satu sesi (map, player, enemy, bomb, skor, lock)
│   │   └── GameInitializer          # F00 inisialisasi dan restart
│   ├── patterns/                    # Person 5 (B05)
│   │   ├── EventBus
│   │   └── GameInitializedEvent
│   ├── player/                      # Person 1
│   │   └── Player                   # (stub)
│   ├── bomb/                        # Person 1
│   │   ├── Bomb, Explosion, ExplosionListener   # (stub)
│   │   └── BombType
│   ├── powerup/                     # Person 1
│   │   ├── PowerUp
│   │   └── PowerUpType
│   ├── map/                         # Person 2
│   │   ├── GameMap, Tile, TileType, GateState
│   │   ├── MapLoader, MapValidator, MapMaker
│   │   ├── EnvironmentManager, MapCollisionChecker
│   │   └── block/
│   │       └── Block, IndestructibleBlock, DestructibleBlock, ReinforcedBlock
│   ├── enemy/                       # Person 3
│   │   ├── Enemy, NormalEnemy, EnemyFactory, EnemyManager
│   │   ├── MovementBehavior, PatrolBehavior, ChaseBehavior
│   │   ├── EnemyCollisionChecker, EnemySpawnException
│   │   └── boss/
│   │       ├── BossEnemy, Leviathan, BossState
│   │       ├── AttackPattern, TailSplash, BubbleAttack, AnglerSmash, Tsunami
│   │       └── BossAttack, AreaAttack, ProjectileAttack, Projectile
│   ├── engine/                      # Person 4
│   │   └── ScoreManager, Updatable  # (stub)
│   ├── view/gui/                    # Person 4 (B01), masih kosong
│   └── multiplayer/                 # B04, masih kosong
├── test/nangorblast/                # JUnit 5, struktur package sama dengan src
├── config/
│   ├── game.properties
│   └── maps/default-map.txt
├── doc/milestone1/
├── gradle/wrapper/, gradlew, gradlew.bat
├── build.gradle, settings.gradle
├── Makefile
└── README.md
```

### Antarmuka antarmodul

Semua modul berbagi satu `GameContext` per sesi. `GameInitializer.initialize()` dan `restart()` mengembalikan `GameContext` yang sudah berisi map, player di spawn, 5 normal enemy dan 1 boss (dipasang lewat `EnemyManager`), `ScoreManager`, skor 0 (`getScore`/`setScore`), sisa waktu sebesar `timeLimitSec` (`getRemainingTime`/`setRemainingTime`), serta `Lock` bersama. Thread yang membaca atau mengubah list di `GameContext` harus memegang `getLock()`.

Sesuai class diagram, skor dan sisa waktu disimpan di `GameContext`. `ScoreManager.addScore(ctx, points)` nantinya mengubah skor lewat `ctx.setScore(...)`. `GameState` (`getState`/`setState`) akan ditambahkan ke `GameContext` setelah enum-nya dibuat di modul Engine.

Key di `config/game.properties`: `player.lives`, `player.maxBombs`, `player.bombRange`, `game.timeLimitSec`, `game.tickRateMs`, `map.path`.

Kelas stub (Player, Bomb, Explosion, ExplosionListener, ScoreManager, Updatable) sudah dipakai modul lain. Saat menggantinya dengan implementasi asli, signature berikut harus tetap ada:

| Kelas | Dipakai oleh | Signature |
|---|---|---|
| `Player` | GameInitializer, EnemyManager | `Player(Position, int lives)`, `getLives()`, `takeDamage()`, `getPosition()`, `isActive()` |
| `Explosion` | EnemyManager | `getAffectedTiles()`, `getBombType()`, `isActive()` |
| `ExplosionListener` | EnemyManager | `onExplosion(Explosion)` |
| `ScoreManager` | GameInitializer, EnemyManager | `ScoreManager()`, `addScore(GameContext, int)`, `getScore()` |
| `Updatable` | Enemy, EnemyManager | `update(GameContext, double dt)` |

## 7. Konsep OOP dan Design Pattern

| Konsep | Penerapan (kelas) |
|---|---|
| Inheritance | `GameEntity` → `Enemy` → `NormalEnemy`, `BossEnemy` → `Leviathan`; `Block` → 3 jenis block; `GameException` → exception turunan |
| Abstract Class / Interface | Abstract: `GameEntity`, `Block`, `Enemy`, `BossEnemy`, `AttackPattern`, `BossAttack`. Interface: `CollisionChecker`, `Damageable`, `MovementBehavior`, `Updatable` |
| Polymorphism | `Enemy.act()` per jenis enemy, `Block.canBeDestroyedBy()` per jenis block, `AttackPattern.createAttack()` per serangan boss |
| Generics | `EventBus.subscribe(Class<T>, Consumer<? super T>)`, `EnemyManager.getEnemiesOfType(Class<T>)` |
| Exceptions | `GameException` (unchecked) dan turunannya; `GameInitializer` membungkus error map dan spawn ke `GameInitializationException` |
| Collections | `List`, `Set`, `Map`, `Queue` (BFS di `MapValidator`, `ChaseBehavior`) |
| Concurrency | `ReentrantLock` bersama di `GameContext` dan `EnemyManager`; `EventBus` pakai `ConcurrentHashMap` dan `CopyOnWriteArrayList` |

| Design Pattern / Prinsip | Penerapan (kelas) |
|---|---|
| Strategy | `MovementBehavior` dengan `PatrolBehavior` dan `ChaseBehavior`; `AttackPattern` dengan 4 serangan Leviathan |
| Factory | `EnemyFactory` membuat enemy dan rute patrol dari spawn map |
| Observer | `EventBus` dan `GameInitializedEvent` (B05); `ExplosionListener` (masih stub) |
| Single Responsibility | Memuat map (`MapLoader`), validasi (`MapValidator`), dan menyusun sesi (`GameInitializer`) dipisah ke kelas sendiri |
| Open/Closed | Serangan boss atau perilaku enemy baru cukup ditambah subclass `AttackPattern` atau implementasi `MovementBehavior`, tanpa mengubah `BossEnemy` atau `NormalEnemy` |
| Dependency Inversion | Logika enemy bergantung pada interface `CollisionChecker`, bukan `GameMap`; `GameInitializer` menerima `MapLoader`, `EnemyFactory`, dan `EventBus` lewat constructor |
