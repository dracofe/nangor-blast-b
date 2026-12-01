# Log Activity Kelompok B JK02, Nangor Blast

Disusun dari riwayat commit repository `dracofe/nangor-blast-b`. Kode di dalam kurung adalah hash commit. Commit beruntun dengan tujuan yang sama digabung dalam satu baris.

## Muhammad Al Fachrezi / 18225112

| Waktu | Kegiatan | Hasil |
|---|---|---|
| 11 November 2026, 21:26 sampai 21:45 | Setup repository, README awal, dan folder structure (70bee88, b2e93ed, 8dce578, 416d562) | Repository dan folder structure tersedia |
| 12 November 2026, 17:24 sampai 21:12 | Melengkapi folder structure dan membuat Makefile (465cf74, 0a77c15, 0871884) | Build awal dengan Makefile tersedia |
| 24 November 2026, 01:38 sampai 01:55 | Membuat use case diagram, Gradle config, dan GameConfig (fba2921, 6429862, 65cb7c0) | Config dibaca dari `game.properties`; Makefile punya `javac` fallback |
| 28 November 2026, 13:38 sampai 13:54 | Menyesuaikan enemy module dengan shared interface dan membuat stub untuk module yang belum ada, lalu merge PR #2 (7837380, 8fa16bc, 86beef9) | Enemy module dapat di-compile bersama module lain |
| 28 November 2026, 16:36 sampai 16:39 | Membuat Gradle Wrapper, F00 GameInitializer dengan restart, EventBus, unit test, dan README, lalu merge PR #3 (cb77ce9, 3ea92ce, 88bc22f, 16d30b3, 8297f9c) | Game dapat di-initialize dan di-restart; unit test berjalan |
| 28 November 2026, 16:49 sampai 16:54 | Menyamakan GameContext dan GameConfig dengan class diagram, lalu merge PR #4 (bd3fa71, b9f4c37) | Score dan remaining time tersimpan di GameContext |
| 29 November 2026, 21:24 sampai 21:26 | Memperbaiki `make run`, update README dan class diagram untuk engine integration, lalu merge PR #6 (4c1713f, 0adf76a) | Game dapat di-run dari Makefile |
| 30 November 2026, 22:54 sampai 23:01 | Merge PR #7, integrasi Player dengan map, engine, dan input, lalu merge PR #8 (06417ab, 15aaf5b, 856dee5) | Player dapat bergerak di map asli |
| 1 Desember 2026, 00:28 sampai 00:30 | Refactor kode, menyelesaikan bomb, explosion, dan power-up, update dokumen, lalu merge PR #9 (ee65c4d, 36f466d, 54611cc, bcdaee1) | Game dapat dimainkan sampai WIN |
| 1 Desember 2026, 23:49 | Membuat GUI Swing bergaya anime dan Mode Instan (instant bomb) (1f3ce6d) | Game dapat dimainkan lewat GUI |
| 2 Desember 2026, 00:01 | Finalisasi README, folder structure, class diagram, dan log activity (0ab0406) | Dokumentasi sesuai kode terbaru |

## Nabiro Alfonso / 18225116

| Waktu | Kegiatan | Hasil |
|---|---|---|
| 29 November 2026, 20:42 | Upload implementasi F01 Player beserta GameWorld, MoveResult, Position, Direction, dan demo (84bbf2b) | Movement, nyawa, invulnerability, dan respawn tersedia, lalu diintegrasikan ke package utama |

## Marvel Narrendra Hutauruk / 18225080

| Waktu | Kegiatan | Hasil |
|---|---|---|
| 22 November 2026, 23:37 | Membuat base entity, Position, Direction, BombType, power-up, dan map exception (3714a09) | Base type untuk semua module tersedia |
| 25 November 2026, 20:09 | Membuat GameMap, Tile, MapLoader, MapValidator, EnvironmentManager, MapMaker, dan block type (15ef2fb) | Map dapat di-load, divalidasi, dan menjalankan mechanism Blue Resort |
| 28 November 2026, 12:51 sampai 12:57 | Menyamakan kode dengan integrated class diagram dan menambah CollisionChecker, Damageable, Entity, serta TypeAdapters, lalu merge PR #1 (3963013, fc0aa4b) | Shared interface tersedia untuk module lain |

## Mahesa Satria Prayata / 18223082

| Waktu | Kegiatan | Hasil |
|---|---|---|
| 27 November 2026, 08:35 sampai 08:50 | Membuat Enemy base class, Damageable, collision checker, dan NormalEnemy dengan patrol (7659a27, a73556d) | Normal Enemy dapat patrol |
| 27 November 2026, 09:51 | Membuat ChaseBehavior dengan BFS dan return to patrol (511afd5) | Chase Enemy dapat chase player |
| 27 November 2026, 10:03 sampai 10:08 | Membuat EnemyFactory, EnemyManager, explosion handling, hit-once damage, dan enemy score (4692454, 9ca8efd) | Enemy di-spawn dari spawn point dan dapat dikalahkan |
| 27 November 2026, 13:01 sampai 14:11 | Membuat boss state machine, attack pattern, attack Leviathan, warning, dan attack tile (fb50290, e315fdf, c92002f) | Boss Leviathan menyerang dengan warning |

## Avicienna Alfarisi Ahmad R / 18225042

| Waktu | Kegiatan | Hasil |
|---|---|---|
| 29 November 2026, 15:03 sampai 15:10 | Upload engine (GameEngine, GameLoop, GameTimer, ConcurrencyManager, session) dan game state (0ae27bb, 1c130d1, 34deea9, 4fd2297) | Game loop dan state MENU, PLAYING, PAUSED, WIN, LOSE tersedia |
| 29 November 2026, 15:18 sampai 15:21 | Upload keyboard input module (23df0b8, f81a34a, c405029) | Real-time keyboard input tersedia |
| 29 November 2026, 18:06 sampai 18:23 | Upload CLIView, GameView, WorldView, dan Renderable (fcd03ba, 9b0768d, f9f88df) | Map dan HUD tampil di terminal |
| 29 November 2026, 18:26 sampai 18:41 | Upload unit test engine dan state (19d0ea0, 4c6ca67, e550fc9, 9a391a1, e2b7d3e, 21c21ee) | Unit test engine tersedia |
| 29 November 2026, 18:47 sampai 18:54 | Mengganti demo Main dengan GameEngine entry point dan menambah input dan state exception (b4c4988, 05632d0) | Program dimulai dari main menu |
| 29 November 2026, 19:10 sampai 19:14 | Upload unit test input, CLIView, dan test support class (aa1551f, 50351d5, ba159d7, 1a6a286, cbbf04f, f417e52, 1f15ace, cb1165d, bbfe6db) | Unit test input dan view tersedia |
| 29 November 2026, 19:19 | Update README (8fe8fd3) | NIM Person 4 tercantum di README |
