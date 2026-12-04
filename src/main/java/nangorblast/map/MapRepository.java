package nangorblast.map;

import nangorblast.common.InvalidMapException;
import nangorblast.common.MapLoadException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Manages listing, loading, and saving custom and shipped maps under the project's map directory.
 */
public class MapRepository {
    public static final Path DEFAULT_MAPS_DIR = Path.of("config", "maps");
    public static final String DEFAULT_MAP_FILENAME = "default-map.txt";

    private final Path mapsDir;
    private final MapLoader loader;

    public record MapEntry(String name, Path path, boolean valid, String errorSummary) {
    }

    public MapRepository() {
        this(DEFAULT_MAPS_DIR, new MapLoader());
    }

    public MapRepository(Path mapsDir) {
        this(mapsDir, new MapLoader());
    }

    public MapRepository(Path mapsDir, MapLoader loader) {
        this.mapsDir = mapsDir != null ? mapsDir : DEFAULT_MAPS_DIR;
        this.loader = loader != null ? loader : new MapLoader();
    }

    public Path getMapsDir() {
        return mapsDir;
    }

    /**
     * Lists all .txt map files in the maps directory with default-map.txt first.
     */
    public List<MapEntry> listMaps() {
        List<MapEntry> entries = new ArrayList<>();
        if (!Files.isDirectory(mapsDir)) {
            return entries;
        }
        List<Path> files;
        try (Stream<Path> stream = Files.list(mapsDir)) {
            files = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().toLowerCase().endsWith(".txt"))
                    .sorted(Comparator
                            .comparing((Path p) -> !DEFAULT_MAP_FILENAME.equals(p.getFileName().toString()))
                            .thenComparing(p -> p.getFileName().toString().toLowerCase()))
                    .toList();
        } catch (IOException e) {
            return entries;
        }

        for (Path file : files) {
            String name = file.getFileName().toString();
            try {
                loader.loadFromFile(file);
                entries.add(new MapEntry(name, file, true, ""));
            } catch (MapLoadException | InvalidMapException e) {
                entries.add(new MapEntry(name, file, false, e.getMessage()));
            }
        }
        return entries;
    }

    /**
     * Sanitizes a user-supplied map name and resolves a .txt path inside the maps directory.
     */
    public Path resolveCustomMapPath(String rawName) {
        if (rawName == null) {
            throw new IllegalArgumentException("Map name cannot be null");
        }
        String trimmed = rawName.trim();
        if (trimmed.toLowerCase().endsWith(".txt")) {
            trimmed = trimmed.substring(0, trimmed.length() - 4);
        }
        String sanitized = trimmed.replaceAll("[^a-zA-Z0-9_-]", "");
        if (sanitized.isEmpty()) {
            throw new IllegalArgumentException("Map name must contain letters, digits, '-' or '_'");
        }
        return mapsDir.resolve(sanitized + ".txt");
    }

    /**
     * Generates the next unused custom map filename (custom-map-1.txt, custom-map-2.txt, ...).
     */
    public String nextAvailableCustomName() {
        int idx = 1;
        while (Files.exists(mapsDir.resolve("custom-map-" + idx + ".txt"))) {
            idx++;
        }
        return "custom-map-" + idx;
    }

    public GameMap loadForPlay(Path path) throws MapLoadException, InvalidMapException {
        return loader.loadFromFile(path);
    }

    public Path saveValidated(MapMaker maker, String mapName) throws IOException, InvalidMapException {
        Path target = resolveCustomMapPath(mapName);
        maker.saveToFile(target);
        return target;
    }
}
