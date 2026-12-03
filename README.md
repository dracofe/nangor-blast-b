# Nangor Blast

Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026, Kelompok B JK02.

## 1. Deskripsi Program

Nangor Blast adalah game ala Bomberman yang kami tulis dengan Java. Kamu bermain sebagai Deeper di map **Blue Resort**. Pasang bomb untuk membuka jalan, kalahkan 5 Normal Enemy dan boss **Leviathan**, lalu masuk ke pintu keluar sebelum nyawa atau waktu 300 detik habis.

Ada dua cara memainkannya:

- **CLI**, langsung di terminal. Ini tampilan utamanya.
- **GUI**, jendela Swing dengan karakter bergaya anime (bonus B01).

Blue Resort punya dua mekanisme khusus. Water Tile membuat gerakan 50% lebih lambat, dan menginjak Switch akan membuka atau menutup semua Gate sekaligus.

## 2. Kebutuhan

| Kebutuhan | Versi |
|---|---|
| Java (JDK) | 17 atau lebih baru |
| Gradle | Tidak perlu di-install karena sudah ada Gradle Wrapper 9.8.1 (`gradlew`, `gradlew.bat`) |
| make | Untuk perintah `make` di Linux dan macOS |
| JUnit | 5.10.2, diunduh otomatis oleh Gradle |
| JLine | 3.30.6, diunduh otomatis oleh Gradle, dipakai untuk membaca keyboard di Windows |

Build pertama butuh koneksi internet karena Gradle perlu mengunduh dirinya sendiri dan library di atas.

## 3. Cara Kompilasi dan Menjalankan

### Linux dan macOS

```bash
git clone https://github.com/dracofe/nangor-blast-b.git
cd nangor-blast-b
make build
make run
```

`make build` mengompilasi program sekaligus menjalankan semua test. Setelah itu, `make run` membuka game di terminal.

| Perintah | Fungsi |
|---|---|
| `make build` | Kompilasi dan jalankan semua test |
| `make run` | Main di terminal (CLI) |
| `make run-gui` | Main di jendela GUI |
| `make test` | Jalankan test saja |
| `make clean` | Hapus hasil build |

Kalau tidak ada `make`, perintah Gradle-nya bisa dijalankan langsung:

```bash
./gradlew build
./gradlew installDist
build/install/nangor-blast/bin/nangor-blast              # CLI
build/install/nangor-blast/bin/nangor-blast --gui        # GUI
build/install/nangor-blast/bin/nangor-blast --gui --instant
```

### Windows

Buka Windows Terminal atau PowerShell, lalu jalankan:

```bat
git clone https://github.com/dracofe/nangor-blast-b.git
cd nangor-blast-b
gradlew.bat build
gradlew.bat installDist
build\install\nangor-blast\bin\nangor-blast.bat
build\install\nangor-blast\bin\nangor-blast.bat --gui
```

### Hal yang perlu diperhatikan

- **Versi CLI harus dijalankan dari terminal sungguhan.** `./gradlew run`, tombol Run di IDE, dan Debug Console tidak meneruskan input keyboard, jadi game akan berhenti dengan pesan "Terminal interaktif tidak ditemukan". Terminal bawaan VS Code tetap bisa dipakai.
- **Versi GUI** membaca keyboard dari jendelanya sendiri, jadi aman dijalankan dari mana saja.
- Setelah keluar dengan `Ctrl+C` di CLI, make akan menampilkan `make: *** Error 130`. Itu hanya kode keluar karena `Ctrl+C`, bukan tanda game error.
- Kalau VS Code menandai `org.jline` merah setelah pull, jalankan **Java: Reload Projects** dari Command Palette.
- Kalau file `gradlew` tidak ada, `make build` dan `make run` akan mengompilasi langsung dengan `javac` ke `build/classes`. Cara ini tidak menjalankan test, tidak memakai JLine, dan hanya bisa dipakai di Linux dan macOS.

### Konfigurasi

Pengaturan game ada di `config/game.properties`. Kalau sebuah nilai kosong, bukan angka, atau ≤ 0, program memakai nilai default.

| Key | Nilai di file | Keterangan |
|---|---|---|
| `player.lives` | 3 | Nyawa awal, maksimum 5 |
| `player.maxBombs` | 1 | Jumlah bomb yang bisa dipasang bersamaan, maksimum 3 |
| `player.bombRange` | 1 | Jangkauan ledakan awal, maksimum 5 |
| `game.timeLimitSec` | 300 | Batas waktu dalam detik |
| `game.tickRateMs` | 33 | Jeda antar-update game loop dalam milidetik (100 kalau key ini dihapus) |
| `game.instantBomb` | false | Mode Instan |
| `map.path` | `config/maps/default-map.txt` | File map yang dimuat |

Log permainan ditulis ke `nangor-blast.log` di folder project. Log sengaja tidak dicetak ke layar supaya tampilan terminal tidak rusak.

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

Kalahkan kelima Normal Enemy dan boss, lalu masuk ke pintu keluar `X`. Kamu kalah kalau nyawa habis atau waktu mencapai 0.

Boss tidak bisa dilukai setiap saat. Celahnya hanya 4 detik setelah boss selesai melakukan Tail Splash atau Tsunami, jadi siapkan bomb di dekatnya sebelum serangan itu berakhir.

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

Setiap Normal Enemy bernilai 100 poin dan boss 500 poin. Kalau menang, kamu mendapat tambahan 100 poin untuk setiap sisa nyawa dan 10 poin untuk setiap sisa detik.

## 5. Pembagian Tugas

| NIM | Nama | Role | Tugas |
|---|---|---|---|
| 18225116 | Nabiro Alfonso | Person 1: Player & Game Mechanics | F01 Player, F02 Bomb, F03 Explosion, F06 Power-Up |
| 18225080 | Marvel Narrendra Hutauruk | Person 2: Map & Environment | F04 Block, F07 Map dan mekanisme Blue Resort, validasi dan pemuatan map, B03 Map Maker |
| 18223082 | Mahesa Satria Prayata | Person 3: Enemy & Boss System | F05 Normal Enemy dan boss Leviathan, indikator serangan boss |
| 18225042 | Avicienna Alfarisi Ahmad R | Person 4: Game Engine & Concurrency | F08 Score dan timer, F09 Game Flow, game loop, input keyboard, tampilan CLI, concurrency |
| 18225112 | Muhammad Al Fachrezi | Person 5: Architecture, Integration & Testing | F00 inisialisasi dan restart, class diagram, antarmuka antarmodul, repository, Makefile, README, integrasi, test, dokumen, B01 GUI, B05 Design Pattern |

Dokumentasi dan debugging kami kerjakan bersama.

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
| B03 | Map Maker | Person 2 | Proses (kelas `MapMaker` sudah ada, tetapi belum bisa dibuka dari menu) |
| B04 | Local Multiplayer | Person 1 dan Person 4 | Belum |
| B05 | Design Pattern tambahan | Person 5 | Selesai (5 pattern, lihat bagian 8) |
| BXX | Indikator serangan boss | Person 3 | Selesai |
| BXX | Mode Instan | Person 5 | Selesai |

Di **Mode Instan**, bomb langsung meledak tanpa menunggu fuse dan tidak melukai pemain yang memasangnya. Tombol `1`, `2`, dan `3` sekaligus memilih dan meledakkan bomb. Mode ini mati secara default, jadi permainan biasa tetap memakai fuse 3 detik dan 4,5 detik sesuai spesifikasi F02.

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

Class diagram bisa dibuka di [draw.io](https://app.diagrams.net).

### Alur antarmodul

Program dimulai dari `Main`, yang membuat `GameEngine`. Setiap kali permainan dimulai, engine meminta sesi baru ke `InitializerSessionFactory`. Untuk permainan pertama, factory memanggil `GameInitializer.initialize()`. Untuk Restart dan Main Lagi, factory memanggil `restart()`. Setelah itu `PlayerController.install` memasang aksi player, `BombManager`, dan `PowerUpManager` ke sesi tersebut.

Dalam satu sesi, semua modul memakai `GameContext` yang sama. Isinya map, player, enemy, bomb, explosion, skor, sisa waktu, dan satu `Lock` bersama. Thread mana pun yang membaca atau mengubah isi `GameContext` wajib memegang `getLock()` lebih dulu. `GameState` tidak disimpan di sana, melainkan di `StateMachine` milik `GameEngine`.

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

| Pattern | Alasan dipakai | Bagian kode |
|---|---|---|
| Strategy | Cara enemy bergerak, pola serangan boss, tampilan, dan sumber input bisa ditukar tanpa mengubah kelas yang memakainya | `MovementBehavior`; `AttackPattern`; `GameView`; `KeySource` |
| Simple Factory | Aturan membuat enemy dan bomb cukup ditulis di satu tempat | `EnemyFactory.createAll`; `BombFactory.create` |
| State | Menu, bermain, pause, dan game over masing-masing punya cara sendiri menangani input, update, dan tampilan | `GameStateHandler` dan empat state di `engine/state` |
| Observer | Kelas yang mengirim kejadian tidak perlu tahu siapa saja yang mendengarkan | `EventBus`, `GameInitializedEvent`, `SessionLogger`; `ExplosionListener` dari `BombManager` ke `EnemyManager` |
| Adapter | `Player` dan tampilan cukup mengenal interface kecil, tidak perlu tahu seluruh isi `GameContext` | `ContextGameWorld` ke `GameWorld`; `ContextWorldView` ke `WorldView` |

### Prinsip SOLID

| Prinsip | Penerapan |
|---|---|
| Single Responsibility | Memuat map (`MapLoader`), memvalidasi map (`MapValidator`), menyusun sesi (`GameInitializer`), menghitung area ledakan (`BlastCalculator`), dan menggambar (`TilePainter`, `CharacterPainter`) masing-masing punya kelas sendiri |
| Open/Closed | Serangan boss, perilaku enemy, atau jenis bomb baru cukup ditambahkan sebagai subclass atau implementasi baru, tanpa mengubah `BossEnemy`, `NormalEnemy`, atau `BombManager` |
| Liskov Substitution | `CLIView` dan `SwingView` bisa saling menggantikan sebagai `GameView` tanpa perlu mengubah `GameEngine` |
| Dependency Inversion | Logika enemy bergantung pada `CollisionChecker`, bukan langsung ke `GameMap`; `GameInitializer` menerima dependensinya lewat constructor; `GameEngine` hanya bergantung pada `SessionFactory`, `GameSession`, `GameView`, dan `KeySource` |
