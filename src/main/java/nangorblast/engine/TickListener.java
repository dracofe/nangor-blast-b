package nangorblast.engine;

/** Dipanggil GameLoop setiap tick dengan selisih waktu (detik) sejak tick sebelumnya. */
@FunctionalInterface
public interface TickListener {
    void onTick(double deltaSeconds);
}
