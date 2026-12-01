# Log Activity Kelompok B JK02, Nangor Blast

Disusun dari riwayat commit repository `dracofe/nangor-blast-b`. Kode di dalam kurung adalah hash commit. Commit beruntun dengan tujuan yang sama digabung dalam satu baris.

## Muhammad Al Fachrezi / 18225112

| Waktu | Kegiatan | Hasil |
|---|---|---|
| 11 November 2026, 21:26 sampai 21:45 | Membuat repository, README awal, dan struktur folder (70bee88, b2e93ed, 8dce578, 416d562) | Repository dan kerangka folder tersedia |
| 12 November 2026, 17:24 sampai 21:12 | Melengkapi struktur folder dan membuat Makefile (465cf74, 0a77c15, 0871884) | Perintah build awal tersedia |
| 24 November 2026, 01:38 sampai 01:55 | Membuat diagram rancangan, konfigurasi Gradle, dan GameConfig (fba2921, 6429862, 65cb7c0) | Config dibaca dari `game.properties`; Makefile punya fallback `javac` |
| 28 November 2026, 13:38 sampai 13:54 | Menyesuaikan modul enemy dengan interface bersama dan membuat stub modul yang belum ada, lalu merge PR #2 (7837380, 8fa16bc, 86beef9) | Modul enemy dapat dikompilasi bersama modul lain |
| 28 November 2026, 16:36 sampai 16:39 | Membuat Gradle Wrapper, F00 GameInitializer dengan restart, EventBus, test, dan README, lalu merge PR #3 (cb77ce9, 3ea92ce, 88bc22f, 16d30b3, 8297f9c) | Game dapat diinisialisasi dan di-restart; test otomatis berjalan |
| 28 November 2026, 16:49 sampai 16:54 | Menyamakan GameContext dan GameConfig dengan class diagram, lalu merge PR #4 (bd3fa71, b9f4c37) | Skor dan sisa waktu tersimpan di GameContext |
| 29 November 2026, 21:24 sampai 21:26 | Memperbaiki `make run`, memperbarui README dan class diagram untuk integrasi engine, lalu merge PR #6 (4c1713f, 0adf76a) | Game dapat dijalankan dari Makefile |
| 30 November 2026, 22:54 sampai 23:01 | Merge PR #7, mengintegrasikan Player dengan map, engine, dan input, lalu merge PR #8 (06417ab, 15aaf5b, 856dee5) | Player dapat digerakkan di map asli |
| 1 Desember 2026, 00:28 sampai 00:30 | Merapikan kode, menyelesaikan bomb, ledakan, dan power-up, memperbarui dokumen, lalu merge PR #9 (ee65c4d, 36f466d, 54611cc, bcdaee1) | Permainan dapat dimainkan sampai menang |
| 1 Desember 2026, 23:49 | Membuat GUI Swing bergaya anime dan Mode Instan (1f3ce6d) | Game dapat dimainkan lewat jendela grafis |
| 2 Desember 2026, 00:01 | Merapikan README, struktur folder, class diagram, dan log activity (0ab0406) | Dokumentasi sesuai kode terbaru |

## Nabiro Alfonso / 18225116

| Waktu | Kegiatan | Hasil |
|---|---|---|
| 29 November 2026, 20:42 | Mengunggah implementasi F01 Player beserta GameWorld, MoveResult, Position, Direction, dan demo (84bbf2b) | Logika gerak, nyawa, kebal, dan respawn tersedia, lalu diintegrasikan ke package utama |

## Marvel Narrendra Hutauruk / 18225080

| Waktu | Kegiatan | Hasil |
|---|---|---|
| 22 November 2026, 23:37 | Membuat entitas dasar, Position, Direction, jenis bomb, power-up, dan exception map (3714a09) | Tipe dasar yang dipakai semua modul tersedia |
| 25 November 2026, 20:09 | Membuat GameMap, Tile, MapLoader, MapValidator, EnvironmentManager, MapMaker, dan jenis block (15ef2fb) | Map dapat dimuat, divalidasi, dan menjalankan mekanisme Blue Resort |
| 28 November 2026, 12:51 sampai 12:57 | Menyamakan kode dengan class diagram gabungan dan menambah CollisionChecker, Damageable, Entity, serta TypeAdapters, lalu merge PR #1 (3963013, fc0aa4b) | Interface bersama tersedia untuk modul lain |

## Mahesa Satria Prayata / 18223082

| Waktu | Kegiatan | Hasil |
|---|---|---|
| 27 November 2026, 08:35 sampai 08:50 | Membuat kelas dasar enemy, Damageable, collision checker, dan NormalEnemy dengan patrol (7659a27, a73556d) | Normal Enemy dapat berpatroli |
| 27 November 2026, 09:51 | Membuat ChaseBehavior dengan BFS dan kembali ke jalur patrol (511afd5) | Chase Enemy dapat mengejar player |
| 27 November 2026, 10:03 sampai 10:08 | Membuat EnemyFactory, EnemyManager, penanganan ledakan, damage sekali per ledakan, dan skor enemy (4692454, 9ca8efd) | Enemy dibuat dari titik spawn dan dapat dikalahkan |
| 27 November 2026, 13:01 sampai 14:11 | Membuat state machine boss, pola serangan, serangan Leviathan, peringatan, dan tile serangan (fb50290, e315fdf, c92002f) | Boss Leviathan menyerang dengan peringatan |

## Avicienna Alfarisi Ahmad R / 18225042

| Waktu | Kegiatan | Hasil |
|---|---|---|
| 29 November 2026, 15:03 sampai 15:10 | Mengunggah engine (GameEngine, GameLoop, GameTimer, ConcurrencyManager, sesi) dan state permainan (0ae27bb, 1c130d1, 34deea9, 4fd2297) | Game loop dan state menu, bermain, pause, serta game over tersedia |
| 29 November 2026, 15:18 sampai 15:21 | Mengunggah modul input keyboard (23df0b8, f81a34a, c405029) | Input keyboard real-time tersedia |
| 29 November 2026, 18:06 sampai 18:23 | Mengunggah tampilan CLI, GameView, WorldView, dan Renderable (fcd03ba, 9b0768d, f9f88df) | Map dan HUD dapat ditampilkan di terminal |
| 29 November 2026, 18:26 sampai 18:41 | Mengunggah test engine dan state (19d0ea0, 4c6ca67, e550fc9, 9a391a1, e2b7d3e, 21c21ee) | Test engine tersedia |
| 29 November 2026, 18:47 sampai 18:54 | Mengganti Main dengan entry point GameEngine dan menambah exception input dan state (b4c4988, 05632d0) | Program dimulai dari menu utama |
| 29 November 2026, 19:10 sampai 19:14 | Mengunggah test input, test CLI, dan kelas pendukung test (aa1551f, 50351d5, ba159d7, 1a6a286, cbbf04f, f417e52, 1f15ace, cb1165d, bbfe6db) | Test input dan tampilan tersedia |
| 29 November 2026, 19:19 | Memperbarui README (8fe8fd3) | NIM Person 4 tercantum di README |
