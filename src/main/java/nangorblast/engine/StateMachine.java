package nangorblast.engine;

import nangorblast.common.InvalidStateTransitionException;

import java.util.HashSet;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Mesin state generik: menyimpan state saat ini dan tabel transisi yang diizinkan.
 * Generics: bisa dipakai untuk enum apa pun, bukan hanya GameState.
 */
public class StateMachine<S extends Enum<S>> {
    private final Map<S, Set<S>> allowed;
    private volatile S current;

    public StateMachine(Class<S> type, S initial) {
        this.allowed = new EnumMap<>(type);
        this.current = Objects.requireNonNull(initial, "initial");
    }

    /** Mengizinkan transisi from -> setiap target. Mengembalikan this agar bisa dirangkai. */
    @SafeVarargs
    public final StateMachine<S> allow(S from, S... targets) {
        Set<S> set = allowed.computeIfAbsent(from, k -> new HashSet<>());
        for (S target : targets) {
            set.add(target);
        }
        return this;
    }

    public S current() {
        return current;
    }

    public boolean canTransitionTo(S target) {
        return allowed.getOrDefault(current, Set.of()).contains(target);
    }

    /** Pindah ke target. Mengembalikan state sebelumnya; melempar InvalidStateTransitionException jika tidak sah. */
    public S transitionTo(S target) {
        if (!canTransitionTo(target)) {
            throw new InvalidStateTransitionException(current, target);
        }
        S previous = current;
        current = target;
        return previous;
    }
}
