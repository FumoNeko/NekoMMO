package data;

public final class Treasure {
    public final String item;
    public final int amount;
    public final double chance;   // percent, so 0.05 means 0.05%
    public final int minLevel;

    public Treasure(String item, int amount, double chance, int minLevel) {
        this.item = item;
        this.amount = amount;
        this.chance = chance;
        this.minLevel = minLevel;
    }
}