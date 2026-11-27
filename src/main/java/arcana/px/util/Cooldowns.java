package arcana.px.util;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Cooldowns {
    private final Map<UUID, Long> until = new HashMap<>();

    public boolean ready(UUID id) {
        return remaining(id) <= 0;
    }

    public long remaining(UUID id) {
        Long end = until.get(id);
        return end == null ? 0 : end - System.currentTimeMillis();
    }

    public void start(UUID id, long millis) {
        until.put(id, System.currentTimeMillis() + millis);
    }

    public boolean tryStart(UUID id, long millis) {
        if (!ready(id)) {
            return false;
        }
        start(id, millis);
        return true;
    }
}
