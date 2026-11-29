package game;

/** Hasil percobaan gerak (F01.2.3: output & kondisi kegagalan). */
public enum MoveResult {
    MOVED,      // posisi berubah
    BLOCKED,    // tile tujuan terhalang / di luar map (posisi tetap)
    TOO_FAST,   // belum melewati durasi gerak sesuai speed
    DEAD        // player sudah kehabisan nyawa
}
