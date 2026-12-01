# Nangor Blast

Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026, Kelompok B JK02.

## 1. Deskripsi Program

Nangor Blast adalah game Bomberman yang ditulis dengan Java. Pemain mengendalikan Deeper di map **Blue Resort**: memasang bomb, menghancurkan block, mengalahkan 5 Normal Enemy dan boss **Leviathan**, lalu mencapai pintu keluar sebelum nyawa atau waktu 300 detik habis.

Game dapat dimainkan dengan dua tampilan:

- **CLI** di terminal (tampilan utama).
- **GUI** Swing bergaya anime (bonus B01).

Mekanisme map Blue Resort: Water Tile memperlambat gerak 50%, dan Switch membuka atau menutup semua Gate sekaligus.

## 2. Kebutuhan

| Kebutuhan | Versi |
|---|---|
| Java (JDK) | 17 atau lebih baru |
| Gradle | Tidak perlu di-install, sudah ada Gradle Wrapper 9.8.1 (`gradlew`, `gradlew.bat`) |
| make | Untuk perintah `make` (Linux dan macOS) |
| JUnit | 5.10.2, diunduh otomatis oleh Gradle |
| JLine | 3.30.6, diunduh otomatis oleh Gradle, dipakai untuk input keyboard di Windows |

Build pertama membutuhkan internet untuk mengunduh Gradle dan library.

## 3. Cara Kompilasi dan Menjalankan

### Linux dan macOS

```bash
git clone https://github.com/dracofe/nangor-blast-b.git
cd nangor-blast-b
make build
make run
```

| Perintah | Fungsi |
|---|---|
| `make build` | Kompilasi dan menjalankan semua test |
| `make run` | Menjalankan game di terminal (CLI) |
| `make run-gui` | Menjalankan game di jendela GUI |
| `make run-instant` | GUI dengan Mode Instan (lihat bagian 5) |
| `make test` | Menjalankan test saja |
| `make clean` | Menghapus hasil build |

Tanpa make, perintah yang setara:

```bash
./gradlew build
./gradlew installDist
build/install/nangor-blast/bin/nangor-blast              # CLI
build/install/nangor-blast/bin/nangor-blast --gui        # GUI
build/install/nangor-blast/bin/nangor-blast --gui --instant
```

### Windows

Jalankan dari Windows Terminal atau PowerShell:

```bat
git clone https://github.com/dracofe/nangor-blast-b.git
cd nangor-blast-b
gradlew.bat build
gradlew.bat installDist
build\install\nangor-blast\bin\nangor-blast.bat
build\install\nangor-blast\bin\nangor-blast.bat --gui
```

### Catatan saat menjalankan

- **CLI harus dijalankan di terminal sungguhan.** `./gradlew run`, tombol Run di IDE, dan Debug Console tidak memberi akses keyboard, sehingga game berhenti dengan pesan "Terminal interaktif tidak ditemukan". Terminal bawaan VS Code bisa dipakai.
- **GUI** membaca keyboard dari jendelanya sendiri, jadi tidak membutuhkan terminal interaktif.
- Keluar dengan `Ctrl+C` di CLI menampilkan `make: *** Error 130`. Itu kode keluar normal, bukan error game.
- Jika VS Code menandai `org.jline` merah setelah pull, jalankan **Java: Reload Projects** dari Command Palette.
- Jika file `gradlew` tidak ada, `make build` dan `make run` mengompilasi langsung dengan `javac` ke `build/classes`, tanpa test dan tanpa JLine. Mode ini hanya untuk Linux dan macOS.

### Konfigurasi

Pengaturan ada di `config/game.properties`. Nilai yang kosong, bukan angka, atau ≤ 0 diganti nilai default.

| Key | Default | Keterangan |
|---|---|---|
| `player.lives` | 3 | Nyawa awal (maksimum 5) |
| `player.maxBombs` | 1 | Kapasitas bomb awal (maksimum 3) |
| `player.bombRange` | 1 | Jangkauan ledakan awal (maksimum 5) |
| `game.timeLimitSec` | 300 | Batas waktu dalam detik |
| `game.tickRateMs` | 33 | Selang update game loop dalam milidetik |
| `game.instantBomb` | false | Mode Instan |
| `map.path` | `config/maps/default-map.txt` | File map |

Log permainan ditulis ke `nangor-blast.log` di folder project, supaya tidak mengganggu tampilan terminal.

## 4. Cara Bermain

### Kontrol

| Aksi | Tombol |
|---|---|
| Gerak | `W` `A` `S` `D` atau tombol panah |
| Pasang bomb | `Spasi` atau `B` |
| Pilih Normal Bomb | `1` |
| Pilih Pumped Bomb | `2` atau `E` |
| Pilih Remote Bomb (butuh Remote Detonator) | `3` |
| Ledakkan semua Remote Bomb | `Q` |
| Pause atau lanjut | `P` |
| Pilih menu | `W`/`S` atau panah, lalu `Enter` |
| Keluar paksa | `Ctrl+C`, atau tutup jendela GUI |

### Tujuan

Kalahkan 5 Normal Enemy dan boss, lalu masuk ke pintu keluar `X`. Permainan kalah jika nyawa habis atau waktu mencapai 0. Boss hanya dapat dilukai selama 4 detik setelah serangan Tail Splash atau Tsunami selesai.

### Simbol di CLI

| Simbol | Arti | Simbol | Arti |
|---|---|---|---|
| `P` | Player | `#` | Indestructible Block |
| `E` | Normal Enemy | `D` | Destructible Block |
| `B` | Boss Leviathan | `R` | Reinforced Block |
| `o` `O` `Q` | Normal, Pumped, Remote Bomb | `W` | Water Tile |
| `*` | Explosion | `S` | Switch |
| `!` | Peringatan serangan boss | `G` / `g` | Gate tertutup / terbuka |
| `~` | Serangan boss aktif | `X` | Pintu keluar |
| `+` `f` `s` `r` `h` | Power-up Bomb Up, Fire Up, Speed Up, Remote Detonator, Heart | `.` | Jalan |

### Skor

Normal Enemy 100 poin, boss 500 poin. Saat menang ditambah 100 poin per sisa nyawa dan 10 poin per sisa detik.

## 5. Pembagian Tugas

| NIM | Nama | Role | Tugas |
|---|---|---|---|
| 18225116 | Nabiro Alfonso | Person 1: Player & Game Mechanics | F01 Player, F02 Bomb, F03 Explosion, F06 Power-Up |
| 18225080 | Marvel Narrendra Hutauruk | Person 2: Map & Environment | F04 Block, F07 Map dan mekanisme Blue Resort, validasi dan pemuatan map, B03 Map Maker |
| 18223082 | Mahesa Satria Prayata | Person 3: Enemy & Boss System | F05 Normal Enemy dan boss Leviathan, indikator serangan boss |
| 18225042 | Avicienna Alfarisi Ahmad R | Person 4: Game Engine & Concurrency | F08 Score dan timer, F09 Game Flow, game loop, input keyboard, tampilan CLI, concurrency |
| 18225112 | Muhammad Al Fachrezi | Person 5: Architecture, Integration & Testing | F00 inisialisasi dan restart, class diagram, antarmuka antarmodul, repository, Makefile, README, integrasi, test, dokumen, B01 GUI, B05 Design Pattern |

Dokumentasi dan debugging dikerjakan bersama seluruh anggota.

## 6. Daftar Fitur dan Status

### Fitur Wajib

| Kode | Fitur | PIC | Status |
|---|---|---|---|
| F00 | Inisialisasi dan Restart | Person 5 | Selesai |
| F01 | Player | Person 1 | Selesai |
| F02 | Bomb | Person 1 | Selesai |
| F03 | Explosion | Person 1 | Selesai |
| F04 | Block | Person 2 | Selesai |
| F05 | Enemy dan Boss | Person 3 | Selesai |
| F06 | Power-Up | Person 1 | Selesai |
| F07 | Map | Person 2 | Selesai |
| F08 | Score | Person 4 | Selesai |
| F09 | Game Flow | Person 4 | Selesai |

### Bonus

| Kode | Fitur | PIC | Status |
|---|---|---|---|
| B01 | GUI (Swing, gaya anime) | Person 5 | Selesai |
| B02 | Bomb Kick | Person 1 | Belum |
| B03 | Map Maker | Person 2 | Proses (kelas `MapMaker` ada, belum dapat diakses dari menu) |
| B04 | Local Multiplayer | Person 1 dan Person 4 | Belum |
| B05 | Design Pattern tambahan | Person 5 | Selesai (5 pattern, lihat bagian 8) |
| BXX | Indikator serangan boss | Person 3 | Selesai |
| BXX | Mode Instan | Person 5 | Selesai |

**Mode Instan** membuat bomb langsung meledak tanpa fuse dan tidak melukai pemasangnya. Tombol `1`, `2`, dan `3` memilih sekaligus meledakkan bomb. Mode ini mati secara default, sehingga permainan biasa tetap mengikuti fuse 3 dan 4,5 detik dari spesifikasi F02.

## 7. Struktur Folder

```
nangor-blast-b/
├── src/main/java/nangorblast/
│   ├── Main.java          entry point, memilih CLI atau GUI
│   ├── common/            tipe bersama dan exception
│   ├── core/              GameConfig, GameContext, GameInitializer, SessionLogger
│   ├── patterns/          EventBus dan GameInitializedEvent
│   ├── player/            Player, PlayerController, GameWorld
│   ├── bomb/              jenis bomb, BombManager, BlastCalculator, Explosion
│   ├── powerup/           PowerUp dan PowerUpManager
│   ├── map/               GameMap, Tile, MapLoader, MapValidator, EnvironmentManager, MapMaker
│   │   └── block/         jenis block
│   ├── enemy/             Enemy, NormalEnemy, perilaku patrol dan chase, EnemyManager
│   │   └── boss/          BossEnemy, Leviathan, pola dan serangan boss
│   ├── engine/            GameEngine, GameLoop, GameTimer, ScoreManager, sesi permainan
│   │   └── state/         state menu, bermain, pause, dan game over
│   ├── input/             InputHandler dan sumber keyboard (stty, JLine)
│   └── view/              GameView, CLIView, WorldView
│       └── gui/           tampilan Swing
├── test/nangorblast/      test JUnit 5, package sama dengan src
├── config/
│   ├── game.properties
│   └── maps/default-map.txt
├── doc/
│   ├── class-diagram.drawio
│   ├── log-activity.md, log-activity.pdf
│   └── milestone1/pembagian-tugas.pdf
├── gradle/wrapper/, gradlew, gradlew.bat
├── build.gradle, settings.gradle
├── Makefile
└── README.md
```

Class diagram dapat dibuka di [draw.io](https://app.diagrams.net).

### Alur antarmodul

`Main` membuat `GameEngine`, yang meminta sesi baru ke `InitializerSessionFactory`. Factory ini memanggil `GameInitializer.initialize()` untuk permainan pertama atau `restart()` untuk Restart dan Main Lagi, lalu `PlayerController.install` memasang aksi player, `BombManager`, dan `PowerUpManager` ke sesi.

Semua modul berbagi satu `GameContext` per sesi, berisi map, player, enemy, bomb, explosion, skor, sisa waktu, dan `Lock` bersama. Thread yang membaca atau mengubah isi `GameContext` harus memegang `getLock()`. `GameState` disimpan di `StateMachine` milik `GameEngine`.

## 8. Konsep OOP dan Design Pattern

| Konsep | Penerapan |
|---|---|
| Inheritance | `GameEntity` → `Enemy` → `NormalEnemy`, `BossEnemy` → `Leviathan`; `Bomb` → `TimedBomb` → `NormalBomb`, `PumpedBomb`, serta `RemoteBomb`; `Block` → 3 jenis block; `GameException` → exception turunan |
| Abstract Class / Interface | Abstract: `GameEntity`, `Block`, `Enemy`, `BossEnemy`, `Bomb`, `TimedBomb`, `AttackPattern`, `BossAttack`, `AbstractStateHandler`, `AbstractKeySource`. Interface: `CollisionChecker`, `Damageable`, `MovementBehavior`, `Updatable`, `GameStateHandler`, `GameView`, `KeySource`, `GameWorld`, `SessionFactory`, `GameSession`, `ExplosionListener` |
| Polymorphism | `GameView` dengan `CLIView` dan `SwingView`; `KeySource` dengan `StdinKeySource`, `JLineKeySource`, dan `SwingKeySource`; `Bomb.tick()` per jenis bomb; `Enemy.act()`; `Block.canBeDestroyedBy()`; `AttackPattern.createAttack()`; `GameStateHandler` per state |
| Generics | `EventBus.subscribe(Class<T>, Consumer<? super T>)`, `EnemyManager.getEnemiesOfType(Class<T>)`, `StateMachine<S extends Enum<S>>` |
| Exceptions | `GameException` (unchecked) dan turunannya; `GameInitializer` membungkus error map dan spawn menjadi `GameInitializationException` |
| Collections | `List`, `Set`, `Map`, `Deque`, `BlockingQueue` (BFS di `MapValidator` dan `ChaseBehavior`, antrean input, rantai ledakan) |
| Concurrency | Thread `GameLoop`, thread input, dan thread Swing terpisah; thread pool di `ConcurrencyManager`; `ReentrantLock` bersama di `GameContext`; `AtomicBoolean` dan `volatile` di `GameEngine`; `ConcurrentHashMap` dan `CopyOnWriteArrayList` di `EventBus`; GUI menggambar salinan immutable dari state game |

### Design Pattern (B05)

| Pattern | Alasan | Bagian kode |
|---|---|---|
| Strategy | Perilaku gerak, serangan, tampilan, dan sumber input dapat ditukar tanpa mengubah pemakainya | `MovementBehavior`; `AttackPattern`; `GameView`; `KeySource` |
| Simple Factory | Aturan pembuatan enemy dan bomb terkumpul di satu tempat | `EnemyFactory.createAll`; `BombFactory.create` |
| State | Tiap kondisi permainan punya input, update, dan tampilan sendiri | `GameStateHandler` dan empat state di `engine/state` |
| Observer | Pengirim kejadian tidak perlu mengenal penerimanya | `EventBus`, `GameInitializedEvent`, `SessionLogger`; `ExplosionListener` dari `BombManager` ke `EnemyManager` |
| Adapter | `Player` dan tampilan cukup mengenal interface kecil, bukan seluruh isi `GameContext` | `ContextGameWorld` ke `GameWorld`; `ContextWorldView` ke `WorldView` |

### Prinsip SOLID

| Prinsip | Penerapan |
|---|---|
| Single Responsibility | Memuat map (`MapLoader`), validasi (`MapValidator`), menyusun sesi (`GameInitializer`), menghitung area ledakan (`BlastCalculator`), dan menggambar (`TilePainter`, `CharacterPainter`) dipisah ke kelas sendiri |
| Open/Closed | Serangan boss, perilaku enemy, atau jenis bomb baru cukup ditambah sebagai subclass atau implementasi baru, tanpa mengubah `BossEnemy`, `NormalEnemy`, atau `BombManager` |
| Liskov Substitution | `CLIView` dan `SwingView` dapat saling menggantikan sebagai `GameView` tanpa mengubah `GameEngine` |
| Dependency Inversion | Logika enemy bergantung pada `CollisionChecker`, bukan `GameMap`; `GameInitializer` menerima dependensinya lewat constructor; `GameEngine` bergantung pada `SessionFactory`, `GameSession`, `GameView`, dan `KeySource` |
