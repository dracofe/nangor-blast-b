# nangor-blast-b

IF2010 KELOMPOK B JK02

Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026.

## 1. Deskripsi Program

Nangor Blast adalah game Bomberman berbasis CLI yang ditulis dengan Java, dengan tampilan GUI Swing sebagai bonus (B01). Game dimainkan oleh 1 pemain yang mengendalikan Deeper. Tujuannya mengalahkan semua Normal Enemy dan Boss, lalu mencapai pintu keluar.

Tipe map kelompok: **Blue Resort** (Water Tile, Switch, Gate). Boss: **Leviathan**.

## 2. Kebutuhan

| Kebutuhan | Versi |
|---|---|
| Java (JDK) | 17 atau lebih baru (kode dikompilasi dengan `--release 17`) |
| Gradle | Tidak perlu install, pakai Gradle Wrapper (`./gradlew`) versi 9.8.1 |
| JUnit | 5.10.2 (diunduh otomatis oleh Gradle) |
| Library CLI | Linux/macOS: raw mode `stty`. Windows: JLine 3.30.6 (diunduh otomatis oleh Gradle) |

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
   make run        # setara: ./gradlew installDist lalu build/install/nangor-blast/bin/nangor-blast
   ```
   Game harus dijalankan langsung di terminal. `./gradlew run` tidak bisa dipakai, karena proses Gradle tidak punya akses ke terminal sehingga game berhenti dengan pesan "Terminal interaktif tidak ditemukan". Hal yang sama terjadi di console bawaan IDE.
   Untuk tampilan GUI:
   ```bash
   make run-gui    # setara: ./gradlew installDist lalu build/install/nangor-blast/bin/nangor-blast --gui
   ```
   Mode Instan (kreativitas, BXX): bomb langsung meledak tanpa fuse dan tidak melukai pemasangnya. Tombol `1`, `2`, dan `3` memilih sekaligus meledakkan bomb.
   ```bash
   make run-instant    # setara: nangor-blast --gui --instant
   ```
   Mode ini juga bisa dinyalakan lewat `game.instantBomb=true` di `config/game.properties`. Nilai bawaannya `false`, sehingga permainan biasa mengikuti aturan fuse F02.

   GUI membaca keyboard dari jendelanya sendiri, jadi tidak membutuhkan terminal interaktif. Tombolnya sama dengan CLI, dan tombol arah dapat ditahan.
4. Jalankan test saja:
   ```bash
   make test       # setara: ./gradlew test
   ```
5. Bersihkan hasil build:
   ```bash
   make clean      # setara: ./gradlew clean
   ```

Di Windows, jalankan dari Windows Terminal atau PowerShell:

```bat
gradlew.bat installDist
build\install\nangor-blast\bin\nangor-blast.bat
build\install\nangor-blast\bin\nangor-blast.bat --gui
```

Config ada di `config/game.properties`. Nilai yang kosong, bukan angka, atau ≤ 0 diganti nilai default, dan peringatannya dicetak di terminal. Map default ada di `config/maps/default-map.txt`. Log permainan ditulis ke `nangor-blast.log` di folder project, supaya tidak mengganggu tampilan terminal.

### Kontrol Keyboard

| Aksi | Tombol |
|---|---|
| Gerak atas / bawah / kiri / kanan | `W` `S` `A` `D` atau tombol panah |
| Pasang bomb | `Spasi` atau `B` |
| Pilih Normal Bomb | `1` |
| Pilih Pumped Bomb | `2` atau `E` |
| Pilih Remote Bomb (setelah mendapat Remote Detonator) | `3` |
| Detonate (Remote Bomb) | `Q` |
| Pause / lanjut | `P` |
| Pilih menu | `W`/`S` atau panah, lalu `Enter` |
| Keluar paksa | `Ctrl+C` |

## 4. Pembagian Tugas

| NIM | Nama | Role | Tugas |
|---|---|---|---|
| 18225116 | Nabiro Alfonso | Person 1: Player & Game Mechanics | F01 Player, F02 Bomb (Normal, Pumped, Remote), F03 Explosion, F06 Power-Up. Bonus B02 Bomb Kick, dukungan B04 |
| 18225080 | Marvel Narrendra Hutauruk | Person 2: Map & Environment | F04 Block, F07 Map (grid, tile, spawn, exit, mekanisme Blue Resort), validasi dan pemuatan map, collision tile. Bonus B03 Map Maker |
| 18223082 | Mahesa Satria Prayata | Person 3: Enemy & Boss System | F05 Normal Enemy (Patrol, Chase) dan Boss (fase, serangan, cooldown, kondisi rentan). Bonus kreativitas: indikator serangan boss |
| 18225042 | Avicienna Alfarisi Ahmad R | Person 4: Game Engine & Concurrency | F09 Game Flow (menu, state, pause, win/lose, game over), game loop, input keyboard, render CLI, F08 Score dan timer, concurrency. Bonus B01 GUI, dukungan B04 |
| 18225112 | Muhammad Al Fachrezi | Person 5: Architecture, Integration & Testing | F00 Game Initialization dan restart, class diagram dan antarmuka antarmodul, repository, Makefile, README, integrasi, unit/integration test, dokumen dan log activity. Bonus B05 Design Pattern tambahan |

Dokumentasi dan debugging dikerjakan bersama seluruh anggota.

## 5. Daftar Fitur dan Status

Status: Belum, Proses, atau Selesai. PIC masing-masing silakan update baris fiturnya.

### Fitur Wajib

| Kode | Fitur | PIC | Status |
|---|---|---|---|
| F00 | Inisialisasi dan Restart | Person 5 | Selesai (restart lewat menu Pause dan Game Over) |
| F01 | Player | Person 1 | Selesai |
| F02 | Bomb | Person 1 | Selesai |
| F03 | Explosion | Person 1 | Selesai |
| F04 | Block | Person 2 | Proses |
| F05 | Enemy dan Boss | Person 3 | Proses |
| F06 | Power-Up | Person 1 | Selesai |
| F07 | Map | Person 2 | Proses |
| F08 | Score | Person 4 | Proses |
| F09 | Game Flow (Menu, Game Process, Game Over, Pause) | Person 4 | Proses |

### Bonus

| Kode | Fitur | PIC | Status |
|---|---|---|---|
| B01 | GUI | Person 4 (dikerjakan Person 5) | Selesai (Swing) |
| B02 | Bomb Kick | Person 1 | Belum |
| B03 | Map Maker | Person 2 | Proses |
| B04 | Local Multiplayer | Person 1 dan Person 4 | Belum |
| B05 | Design Pattern tambahan | Person 5 | Selesai (5 pattern, lihat bagian 7) |
| BXX | Indikator serangan boss | Person 3 | Proses |
| BXX | Mode Instan | Person 5 | Selesai |

## 6. Struktur Folder

```
nangor-blast-b/
├── src/main/java/nangorblast/
│   ├── Main.java                    # entry point
│   ├── common/                      # SHARED: tipe dan exception yang dipakai semua modul
│   │   ├── Position, Direction, GameEntity, Entity
│   │   ├── CollisionChecker, Damageable, TypeAdapters
│   │   ├── GameException, GameInitializationException, MapLoadException, InvalidMapException
│   │   └── InvalidInputException, InvalidStateTransitionException, TerminalNotSupportedException
│   ├── core/                        # Person 5
│   │   ├── GameConfig               # baca config/game.properties
│   │   ├── GameContext              # state satu sesi (map, player, enemy, bomb, skor, lock)
│   │   ├── GameInitializer          # F00 inisialisasi dan restart
│   │   └── SessionLogger            # subscriber EventBus, mencatat tiap sesi ke log
│   ├── patterns/                    # Person 5 (B05)
│   │   ├── EventBus
│   │   └── GameInitializedEvent
│   ├── player/                      # Person 1
│   │   ├── Player, PlayerController, MoveResult
│   │   └── GameWorld, ContextGameWorld
│   ├── bomb/                        # Person 1
│   │   ├── Bomb, TimedBomb, NormalBomb, PumpedBomb, RemoteBomb, BombType
│   │   ├── BombFactory, BombManager, BlastCalculator
│   │   └── Explosion, ExplosionListener
│   ├── powerup/                     # Person 1
│   │   ├── PowerUp, PowerUpManager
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
│   │   ├── GameEngine, GameLoop, GameTimer, ConcurrencyManager, StateMachine, GameState
│   │   ├── ScoreManager, Updatable, TickListener
│   │   ├── SessionFactory, InitializerSessionFactory, GameSession, ContextSession
│   │   ├── ContextWorldView, PlayerActionHandler, BasicPlayerActions
│   │   └── state/
│   │       └── GameStateHandler, AbstractStateHandler, MenuState, PlayingState, PausedState, GameOverState, MenuOption
│   ├── input/                       # Person 4
│   │   └── InputHandler, InputAction, Keys, KeySource, AbstractKeySource, StdinKeySource, JLineKeySource
│   ├── view/                        # Person 4
│   │   ├── GameView, CLIView, WorldView, Renderable
│   │   └── gui/                     # B01
│   │       └── SwingView, SwingKeySource, GamePanel, TilePainter, CharacterPainter, Screen, ScreenFactory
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

Alur start: `Main` → `GameEngine` → `InitializerSessionFactory` → `GameInitializer.initialize()` untuk permainan pertama, atau `restart()` untuk Restart dan Main Lagi. Hasilnya dibungkus `ContextSession`, yang menghubungkan engine ke `EnemyManager` (Person 3), `EnvironmentManager` (Person 2), dan aksi player (Person 1).

Semua modul berbagi satu `GameContext` per sesi. `GameInitializer.initialize()` dan `restart()` mengembalikan `GameContext` yang sudah berisi map, player di spawn, 5 normal enemy dan 1 boss (dipasang lewat `EnemyManager`), `ScoreManager`, skor 0 (`getScore`/`setScore`), sisa waktu sebesar `timeLimitSec` (`getRemainingTime`/`setRemainingTime`), serta `Lock` bersama. Thread yang membaca atau mengubah list di `GameContext` harus memegang `getLock()`.

Skor dan sisa waktu disimpan di `GameContext`: `ScoreManager.addScore(ctx, points)` dan `GameTimer` mengubahnya lewat `setScore` dan `setRemainingTime`. `GameState` disimpan di `StateMachine` milik `GameEngine`, bukan di `GameContext`, supaya state tidak tercatat di dua tempat.

Key di `config/game.properties`: `player.lives`, `player.maxBombs`, `player.bombRange`, `game.timeLimitSec`, `game.tickRateMs`, `game.instantBomb`, `map.path`.

Kelas milik Person 1 sudah dipakai modul lain, jadi signature berikut harus tetap ada. `PlayerController.install` dipasang sebagai `configurer` di `InitializerSessionFactory`, lalu memasang `BombManager` dan `PowerUpManager` lewat `ContextSession.addMapUpdatable(...)`.

| Kelas | Dipakai oleh | Signature |
|---|---|---|
| `Player` | GameInitializer, EnemyManager | `Player(Position, int lives)`, `getLives()`, `takeDamage()`, `getPosition()`, `isActive()` |
| `Explosion` | EnemyManager | `getAffectedTiles()`, `getBombType()`, `isActive()` |
| `ExplosionListener` | EnemyManager | `onExplosion(Explosion)` |

## 7. Konsep OOP dan Design Pattern

| Konsep | Penerapan (kelas) |
|---|---|
| Inheritance | `GameEntity` → `Enemy` → `NormalEnemy`, `BossEnemy` → `Leviathan`; `Block` → 3 jenis block; `GameException` → exception turunan |
| Abstract Class / Interface | Abstract: `GameEntity`, `Block`, `Enemy`, `BossEnemy`, `AttackPattern`, `BossAttack`, `AbstractStateHandler`, `AbstractKeySource`. Interface: `CollisionChecker`, `Damageable`, `MovementBehavior`, `Updatable`, `GameStateHandler`, `GameView`, `KeySource`, `SessionFactory`, `GameSession` |
| Polymorphism | `GameView` dengan `CLIView` dan `SwingView`, `KeySource` per sumber input, `Enemy.act()` per jenis enemy, `Block.canBeDestroyedBy()` per jenis block, `AttackPattern.createAttack()` per serangan boss, `GameStateHandler` per state permainan |
| Generics | `EventBus.subscribe(Class<T>, Consumer<? super T>)`, `EnemyManager.getEnemiesOfType(Class<T>)`, `StateMachine<S extends Enum<S>>` |
| Exceptions | `GameException` (unchecked) dan turunannya; `GameInitializer` membungkus error map dan spawn ke `GameInitializationException` |
| Collections | `List`, `Set`, `Map`, `Queue` (BFS di `MapValidator`, `ChaseBehavior`) |
| Concurrency | Thread `GameLoop` terpisah dari thread input; thread pool di `ConcurrencyManager`; `ReentrantLock` bersama di `GameContext`; `AtomicBoolean` dan `volatile` di `GameEngine`; `EventBus` pakai `ConcurrentHashMap` dan `CopyOnWriteArrayList` |

### Design Pattern (B05)

| Pattern | Alasan | Bagian kode |
|---|---|---|
| Strategy | Perilaku gerak dan serangan dapat ditukar tanpa mengubah kelas enemy | `MovementBehavior` (`PatrolBehavior`, `ChaseBehavior`); `AttackPattern` (4 serangan Leviathan) |
| Simple Factory | Aturan pembuatan enemy dan bomb terkumpul di satu tempat | `EnemyFactory.createAll`; `BombFactory.create` |
| State | Tiap kondisi permainan punya input, update, dan tampilan sendiri | `GameStateHandler` dan empat state di `engine/state` |
| Observer | `GameInitializer` memberi tahu sesi baru tanpa mengenal penerimanya | `EventBus`, `GameInitializedEvent`, `SessionLogger`; `ExplosionListener` dari `BombManager` ke `EnemyManager` |
| Adapter | `Player` dan view cukup mengenal interface kecil, bukan seluruh isi `GameContext` | `ContextGameWorld` ke `GameWorld`; `ContextWorldView` ke `WorldView` |

### Prinsip SOLID

| Prinsip | Penerapan (kelas) |
|---|---|
| Single Responsibility | Memuat map (`MapLoader`), validasi (`MapValidator`), dan menyusun sesi (`GameInitializer`) dipisah ke kelas sendiri |
| Open/Closed | Serangan boss atau perilaku enemy baru cukup ditambah subclass `AttackPattern` atau implementasi `MovementBehavior`, tanpa mengubah `BossEnemy` atau `NormalEnemy` |
| Dependency Inversion | Logika enemy bergantung pada interface `CollisionChecker`, bukan `GameMap`; `GameInitializer` menerima `MapLoader`, `EnemyFactory`, dan `EventBus` lewat constructor; `GameEngine` bergantung pada `SessionFactory`, `GameSession`, `GameView`, dan `KeySource` |
