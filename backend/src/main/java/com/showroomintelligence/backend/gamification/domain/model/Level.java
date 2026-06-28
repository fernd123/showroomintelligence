package com.showroomintelligence.backend.gamification.domain.model;

/**
 * Nivel del visitante según su XP acumulado. Umbrales de negocio.
 */
public enum Level {
    NOVATO(0, "Novato"),
    EXPLORADOR(200, "Explorador"),
    CONOCEDOR(500, "Conocedor"),
    EXPERTO(1000, "Experto");

    private final int minXp;
    private final String label;

    Level(int minXp, String label) {
        this.minXp = minXp;
        this.label = label;
    }

    public int minXp() { return minXp; }
    public String label() { return label; }

    /** Nivel correspondiente a un XP dado. */
    public static Level forXp(int xp) {
        Level result = NOVATO;
        for (Level level : values()) {
            if (xp >= level.minXp) {
                result = level;
            }
        }
        return result;
    }

    /** XP para alcanzar el siguiente nivel, o -1 si ya es el máximo. */
    public int nextThreshold() {
        Level[] all = values();
        int idx = ordinal();
        return idx < all.length - 1 ? all[idx + 1].minXp : -1;
    }
}
