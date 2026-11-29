package game;

/** Posisi pada grid map (tipe atribut "position"). Immutable sehingga aman antar-thread. */
public record Position(int x, int y) {
    public Position translate(Direction d) {
        return new Position(x + d.dx, y + d.dy);
    }
}
