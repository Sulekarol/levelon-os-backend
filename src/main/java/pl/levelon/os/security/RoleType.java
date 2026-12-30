package pl.levelon.os.security;

import java.util.Locale;
import java.util.Set;

public enum RoleType {
    BIURO,
    WLASCICIEL,
    WSPOLNIK,
    ADMIN;

    public static RoleType fromDb(String raw) {
        if (raw == null || raw.isBlank()) return null;
        return switch (raw.trim().toLowerCase(Locale.ROOT)) {
            case "biuro" -> BIURO;
            case "wlasciciel", "właściciel" -> WLASCICIEL;
            case "wspolnik", "wspólnik" -> WSPOLNIK;
            case "admin", "administrator" -> ADMIN;
            default -> throw new IllegalArgumentException("Nieznana rola: " + raw);
        };
    }

    public boolean canDeleteDraftOrders() {
        return Set.of(BIURO, WLASCICIEL, WSPOLNIK, ADMIN).contains(this);
    }
}
