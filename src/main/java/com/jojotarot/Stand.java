package com.jojotarot;

public class Stand {

    // --- Atributos ---
    private String name;
    private String tarotCard;
    private String imagePath;
    private String description;
    private String abilities;
    private Rarity rarity;
    private String tarotCardImagePath; // <-- ¡NUEVO CAMPO!

    // --- Constructor (Actualizado) ---
    public Stand(String name, String tarotCard, String imagePath, String description, String abilities, Rarity rarity, String tarotCardImagePath) {
        this.name = name;
        this.tarotCard = tarotCard;
        this.imagePath = imagePath;
        this.description = description;
        this.abilities = abilities;
        this.rarity = rarity;
        this.tarotCardImagePath = tarotCardImagePath; // <-- ¡NUEVO CAMPO!
    }

    // --- Getters ---
    public String getName() { return name; }
    public String getTarotCard() { return tarotCard; }
    public String getImagePath() { return imagePath; }
    public String getDescription() { return description; }
    public String getAbilities() { return abilities; }
    public Rarity getRarity() { return rarity; }
    public String getTarotCardImagePath() { return tarotCardImagePath; } // <-- ¡NUEVO MÉTODO!
}
