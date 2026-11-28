package nangorblast;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Map dan config contoh yang dipakai bersama oleh beberapa test. */
public final class TestMaps {
    private TestMaps() {
    }

    /** Sama dengan config/maps/default-map.txt, tanpa komentar. */
    public static final String VALID = String.join("\n",
            "##############",
            "#P..D...DE.W.#",
            "#.#D#.#.#D#W.#",
            "#..E..D..E...#",
            "#D#.#S#.#.#.D#",
            "#..D..G..D.E.#",
            "#.#.#D#.#.#.##",
            "#.E.D..W..D..#",
            "#.#D#.#W#.#BX#",
            "##############");

    /** Ukuran dan simbol benar, tapi enemy cuma 4 (E di baris 2 kolom 9 diganti '.'). */
    public static final String FOUR_ENEMIES = VALID.replaceFirst("DE\\.W", "D..W");

    /** Menulis map ke file dan properties yang menunjuk ke map itu, lalu mengembalikan path properties. */
    public static Path writeConfig(Path dir, String mapText, String extraProperties) throws IOException {
        Path map = dir.resolve("map.txt");
        Files.writeString(map, mapText);
        Path props = dir.resolve("game.properties");
        Files.writeString(props, "map.path=" + map.toString().replace("\\", "/") + "\n" + extraProperties);
        return props;
    }
}
