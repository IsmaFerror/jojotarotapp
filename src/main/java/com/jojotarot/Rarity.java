package com.jojotarot;

public enum Rarity {
    // Rareza(Nombre para mostrar, Peso/Tickets)
    COMUN("Común", 100),
    RARO("Raro", 50),
    EPICO("Épico", 20),
    LEGENDARIO("Legendario", 8);

    private final String displayName;
    private final int weight;

    Rarity(String displayName, int weight) {
        this.displayName = displayName;
        this.weight = weight;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getWeight() {
        return weight;
    }
}