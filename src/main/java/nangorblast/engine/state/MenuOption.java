package nangorblast.engine.state;

import nangorblast.common.InvalidInputException;

/** Pilihan menu utama (F09.1.1 & B03). */
public enum MenuOption {
    START_GAME("Start Game"),
    HOW_TO_PLAY("How to Play"),
    SELECT_MAP("Select Map"),
    MAP_MAKER("Map Maker"),
    EXIT("Exit");

    private final String label;

    MenuOption(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** @throws InvalidInputException jika indeks di luar pilihan yang tersedia */
    public static MenuOption fromIndex(int index) throws InvalidInputException {
        MenuOption[] all = values();
        if (index < 0 || index >= all.length) {
            throw new InvalidInputException("Pilihan menu tidak valid: " + index);
        }
        return all[index];
    }
}
