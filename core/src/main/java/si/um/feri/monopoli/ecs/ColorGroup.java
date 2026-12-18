package si.um.feri.monopoli.ecs;

import com.badlogic.gdx.graphics.Color;

import si.um.feri.monopoli.assets.RegionNames;

public enum ColorGroup {
    NONE(new Color(0.75f, 0.80f, 0.76f, 1f), null, "Special"),
    BROWN(new Color(0.55f, 0.32f, 0.14f, 1f), RegionNames.CARD_BROWN, "Brown"),
    CYAN(new Color(0.20f, 0.78f, 0.90f, 1f), RegionNames.CARD_CYAN, "Cyan"),
    PURPLE(new Color(0.58f, 0.22f, 0.68f, 1f), RegionNames.CARD_PURPLE, "Purple"),
    RED(new Color(0.84f, 0.18f, 0.18f, 1f), RegionNames.CARD_RED, "Red"),
    YELLOW(new Color(0.95f, 0.82f, 0.16f, 1f), RegionNames.CARD_YELLOW, "Yellow"),
    GREEN(new Color(0.14f, 0.62f, 0.24f, 1f), RegionNames.CARD_GREEN, "Green"),
    BLUE(new Color(0.10f, 0.34f, 0.76f, 1f), RegionNames.CARD_BLUE, "Blue"),
    STATION(new Color(0.24f, 0.29f, 0.34f, 1f), null, "Station");

    public final Color color;
    public final String cardRegionName;
    public final String label;

    ColorGroup(Color color, String cardRegionName, String label) {
        this.color = color;
        this.cardRegionName = cardRegionName;
        this.label = label;
    }
}
