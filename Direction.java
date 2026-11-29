package game;

/** Arah gerak player (tipe atribut "direction"). */
public enum Direction {
    UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);

    public final int dx;
    public final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    /** Konversi tombol keyboard (W/A/S/D) ke arah. Mengembalikan null bila input tidak valid. */
    public static Direction fromKey(char key) {
        return switch (Character.toUpperCase(key)) {
            case 'W' -> UP;
            case 'A' -> LEFT;
            case 'S' -> DOWN;
            case 'D' -> RIGHT;
            default -> null;
        };
    }
}
