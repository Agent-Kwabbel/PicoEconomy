package dev.picoeconomy.pay;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PendingPayments {
    public static final class Pending {
        public final UUID from, to;
        public final long amount;
        public final Instant expiresAt;
        public Pending(UUID from, UUID to, long amount, Instant expiresAt) {
            this.from = from; this.to = to; this.amount = amount; this.expiresAt = expiresAt;
        }
        public boolean expired() { return Instant.now().isAfter(expiresAt); }
    }

    private final Map<UUID, Pending> map = new ConcurrentHashMap<>();

    public void put(Pending p) { map.put(p.from, p); }
    public Pending get(UUID from) { return map.get(from); }
    public void clear(UUID from) { map.remove(from); }
}
