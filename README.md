# nangor-blast-b

IF2010 KELOMPOK B JK02

Tugas Besar IF2010 Pemrograman Berorientasi Objek 2026.

## 1. Deskripsi Program

Nangor Blast adalah game Bomberman berbasis CLI yang ditulis dengan Java. Game dimainkan oleh 1 pemain yang mengendalikan Deeper. Tujuannya mengalahkan semua Normal Enemy dan Boss, lalu mencapai pintu keluar.

Tipe map kelompok: [ISI TIPE MAP]

## 2. Kebutuhan

| Kebutuhan | Versi |
|---|---|
| Java (JDK) | [ISI] |
| Gradle | Pakai Gradle Wrapper (`./gradlew`), versi [ISI] |
| JLine / Lanterna | [ISI: library yang dipakai dan versinya] |
| SLF4J | [ISI] |

> Catatan: `build.gradle` belum ada di repo, jadi versi di atas belum bisa dipastikan.

## 3. Cara Kompilasi dan Menjalankan

> Catatan: `Makefile` dan konfigurasi Gradle belum ada di repo. Perintah di bawah adalah target yang direncanakan, sesuaikan kalau isi Makefile berbeda.

1. Clone repo dan masuk ke foldernya:
   ```bash
   git clone [ISI URL REPO]
   cd nangor-blast-b
   ```
2. Build:
   ```bash
   make build      # setara: ./gradlew build
   ```
3. Jalankan:
   ```bash
   make run        # setara: ./gradlew run [ISI: pastikan task run tersedia]
   ```
4. Bersihkan hasil build:
   ```bash
   make clean      # setara: ./gradlew clean
   ```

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
| [NIM] | [Nama] | Engine & Game Flow | Kelas dasar (Entity, Position, Direction, GameState), F00 Inisialisasi dan Restart, game loop dan concurrency, timer, F08 Score, F09 Game Over dan Pause, logging |
| [NIM] | [Nama] | Player, Bomb & Explosion | F01 Player, F02 Bomb (Normal, Pumped, Remote), F03 Explosion |
| [NIM] | [Nama] | Map, Block & Power-Up | F04 Block, F06 Power-Up, F07 Map loader dan validasi, mekanisme lingkungan map |
| [NIM] | [Nama] | Enemy & Boss | F05 Normal Enemy (patrol dan chase), Boss Enemy dan pola serangannya |
| 18225112 | Muhammad Al Fachrezi | Integrasi, UI & Config | Menu utama, input keyboard, Print Map dan HUD, Gradle, Makefile, README, Git workflow dan integrasi, custom exception, dokumen M1, buklet, log activity |

## 5. Daftar Fitur dan Status

Status: Belum, Proses, atau Selesai.

### Fitur Wajib

| Kode | Fitur | PIC | Status |
|---|---|---|---|
| F00 | Inisialisasi | Engine & Game Flow | Belum |
| F01 | Player | Player, Bomb & Explosion | Belum |
| F02 | Bomb | Player, Bomb & Explosion | Belum |
| F03 | Explosion | Player, Bomb & Explosion | Belum |
| F04 | Block | Map, Block & Power-Up | Belum |
| F05 | Enemy dan Boss | Enemy & Boss | Belum |
| F06 | Power-Up | Map, Block & Power-Up | Belum |
| F07 | Map | Map, Block & Power-Up | Belum |
| F08 | Score | Engine & Game Flow | Belum |
| F09 | Game Flow (Menu, Game Process, Game Over, Pause) | Engine & Game Flow, Integrasi, UI & Config (Menu) | Belum |

### Bonus

| Kode | Fitur | PIC | Status |
|---|---|---|---|
| B01 | [ISI] | [ISI] | Belum |
| B02 | [ISI] | [ISI] | Belum |
| B03 | [ISI] | [ISI] | Belum |
| B04 | [ISI] | [ISI] | Belum |
| B05 | [ISI] | [ISI] | Belum |

## 6. Struktur Folder

```
nangor-blast/
├── src/main/java/nangorblast/
│   ├── core/        (P1: engine, GameState, Position)
│   ├── entity/      (P2 & P4: Player, Bomb, Enemy, Boss)
│   ├── map/         (P3: Block, PowerUp, MapLoader)
│   └── ui/          (P5: menu, input, renderer)
├── config/          (contoh map .txt)
├── doc/             (PDF: pembagian tugas, class diagram)
├── build.gradle
├── Makefile
├── README.md
└── .gitignore
```

Keterangan PIC:
- P1: Engine & Game Flow
- P2: Player, Bomb & Explosion
- P3: Map, Block & Power-Up
- P4: Enemy & Boss
- P5: Integrasi, UI & Config

> Catatan: struktur di atas masih rencana, folder dan file-nya belum ada di repo.

## 7. Konsep OOP dan Design Pattern

| Konsep | Penerapan (kelas) |
|---|---|
| Inheritance | Belum |
| Abstract Class / Interface | Belum |
| Polymorphism | Belum |
| Generics | Belum |
| Exceptions | Belum |
| Collections | Belum |
| Concurrency | Belum |

| Design Pattern / Prinsip | Penerapan (kelas) |
|---|---|
| Design pattern | Belum |
| SOLID | Belum |
