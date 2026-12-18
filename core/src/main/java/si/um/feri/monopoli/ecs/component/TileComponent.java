package si.um.feri.monopoli.ecs.component;

import com.badlogic.ashley.core.Component;

import si.um.feri.monopoli.ecs.ColorGroup;
import si.um.feri.monopoli.ecs.TileType;

public class TileComponent implements Component {
    public int index;
    public String name;
    public TileType type;
    public ColorGroup colorGroup = ColorGroup.NONE;
    public int price;
    public int baseRent;
    public int houseCost;
    public int ownerPlayerId = -1;
    /** 0 = no houses, 1..4 = green houses, 5 = red hotel. */
    public int houses;
    public boolean mortgaged;
    /** 0 = bottom, 1 = left, 2 = top, 3 = right, -1 = corner. */
    public int side = -1;

    public boolean isBuyable() {
        return type == TileType.PROPERTY || type == TileType.STATION;
    }

    public int getMortgageValue() {
        return price / 2;
    }

    public int getUnmortgageCost() {
        return (int) Math.ceil(getMortgageValue() * 1.1f);
    }

    public int calculateRent(boolean ownerHasMonopoly, int ownedStationsCount) {
        if (mortgaged || ownerPlayerId < 0) {
            return 0;
        }
        if (type == TileType.STATION) {
            return ownedStationsCount >= 2 ? baseRent * 2 + 5 : baseRent;
        }
        if (type != TileType.PROPERTY) {
            return 0;
        }
        switch (houses) {
            case 0:
                return ownerHasMonopoly ? baseRent * 2 : baseRent;
            case 1:
                return baseRent * 3;
            case 2:
                return baseRent * 5;
            case 3:
                return baseRent * 8;
            case 4:
                return baseRent * 11;
            default: // 5 = hotel
                return baseRent * 15;
        }
    }
}
