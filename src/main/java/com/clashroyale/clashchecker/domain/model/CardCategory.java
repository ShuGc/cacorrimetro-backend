package com.clashroyale.clashchecker.domain.model;

public enum CardCategory {
    WIN_CONDITION("Win Condition", "🎯", "Carta principal para destruir torres"),
    SPELL_BIG("Hechizo Grande", "💥", "Hechizos de área grande"),
    SPELL_SMALL("Hechizo Pequeño", "⚡", "Hechizos pequeños y medianos"),
    ANTI_AIR("Antiárea", "🎈", "Defensa contra tropas aéreas"),
    BUILDING("Edificio", "🏰", "Torres y construcciones"),
    TANK("Tanque", "🛡️", "Absorbe daño"),
    SUPPORT("Soporte", "🤝", "Tropas de apoyo"),
    SWARM("Enjambre", "🐝", "Tropas numerosas de bajo costo");

    private final String displayName;
    private final String icon;
    private final String description;

    CardCategory(String displayName, String icon, String description) {
        this.displayName = displayName;
        this.icon = icon;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }

    public String getDescription() {
        return description;
    }
}
