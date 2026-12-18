package si.um.feri.monopoli.ecs;

import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.utils.Array;

import si.um.feri.monopoli.ecs.component.PlayerComponent;
import si.um.feri.monopoli.ecs.component.TileComponent;

/** Shared Monopoly game state accessed by Ashley ECS systems and observed by the Scene2D HUD. */
public class MonopolyState {

    public static final int BOARD_TILE_COUNT = 24;
    public static final int START_TILE_INDEX = 0;
    public static final int JAIL_TILE_INDEX = 6;
    public static final int FREE_PARKING_TILE_INDEX = 12;
    public static final int GO_TO_JAIL_TILE_INDEX = 18;

    public static final int PASS_START_REWARD = 150;
    public static final int JAIL_BAIL_COST = 50;
    public static final int TAX_AMOUNT = 100;
    public static final int INITIAL_FREE_PARKING_POT = 100;

    public static final float BOARD_X = 20f;
    public static final float BOARD_Y = 20f;
    public static final float BOARD_SIZE = 600f;
    public static final float CORNER_SIZE = 92f;
    public static final float TILE_SPAN = (BOARD_SIZE - 2f * CORNER_SIZE) / 5f; // 83.2f

    public final Array<Entity> tileEntities = new Array<>(BOARD_TILE_COUNT);
    public final Array<Entity> playerEntities = new Array<>(3);
    public Entity diceEntity;

    public int currentPlayerIndex = 0;
    public TurnPhase phase = TurnPhase.WAITING_FOR_ROLL;
    public int freeParkingPot = INITIAL_FREE_PARKING_POT;
    public int turnNumber = 1;
    public int selectedTileIndex = 0;

    public String statusMessage = "Roll dice to start the game!";
    public String lastCardTitle = "";
    public String lastCardText = "";

    public final Array<String> eventLog = new Array<>();
    public Entity winnerEntity;
    public boolean winnerSavedToLeaderboard;

    private boolean hudDirty = true;

    public Entity getCurrentPlayerEntity() {
        if (playerEntities.size == 0) {
            return null;
        }
        return playerEntities.get(currentPlayerIndex);
    }

    public PlayerComponent getCurrentPlayer() {
        Entity e = getCurrentPlayerEntity();
        return e != null ? Mappers.PLAYER.get(e) : null;
    }

    public Entity getTileEntity(int index) {
        int wrapped = ((index % BOARD_TILE_COUNT) + BOARD_TILE_COUNT) % BOARD_TILE_COUNT;
        return tileEntities.get(wrapped);
    }

    public TileComponent getTile(int index) {
        return Mappers.TILE.get(getTileEntity(index));
    }

    public PlayerComponent getPlayerById(int playerId) {
        for (int i = 0; i < playerEntities.size; i++) {
            PlayerComponent pc = Mappers.PLAYER.get(playerEntities.get(i));
            if (pc.playerId == playerId) {
                return pc;
            }
        }
        return null;
    }

    public boolean playerHasMonopoly(int playerId, ColorGroup group) {
        if (playerId < 0 || group == null || group == ColorGroup.NONE || group == ColorGroup.STATION) {
            return false;
        }
        int totalInGroup = 0;
        int ownedInGroup = 0;
        for (int i = 0; i < tileEntities.size; i++) {
            TileComponent tc = Mappers.TILE.get(tileEntities.get(i));
            if (tc.colorGroup == group) {
                totalInGroup++;
                if (tc.ownerPlayerId == playerId && !tc.mortgaged) {
                    ownedInGroup++;
                }
            }
        }
        return totalInGroup > 0 && totalInGroup == ownedInGroup;
    }

    public int countOwnedStations(int playerId) {
        int count = 0;
        for (int i = 0; i < tileEntities.size; i++) {
            TileComponent tc = Mappers.TILE.get(tileEntities.get(i));
            if (tc.type == TileType.STATION && tc.ownerPlayerId == playerId && !tc.mortgaged) {
                count++;
            }
        }
        return count;
    }

    public int countOwnedProperties(int playerId) {
        int count = 0;
        for (int i = 0; i < tileEntities.size; i++) {
            TileComponent tc = Mappers.TILE.get(tileEntities.get(i));
            if (tc.isBuyable() && tc.ownerPlayerId == playerId) {
                count++;
            }
        }
        return count;
    }

    public int calculateNetWorth(int playerId) {
        PlayerComponent pc = getPlayerById(playerId);
        if (pc == null) {
            return 0;
        }
        int worth = pc.cash;
        for (int i = 0; i < tileEntities.size; i++) {
            TileComponent tc = Mappers.TILE.get(tileEntities.get(i));
            if (tc.ownerPlayerId == playerId) {
                worth += tc.mortgaged ? tc.getMortgageValue() : tc.price;
                worth += tc.houses * tc.houseCost;
            }
        }
        return Math.max(0, worth);
    }

    public int countActivePlayers() {
        int count = 0;
        for (int i = 0; i < playerEntities.size; i++) {
            if (!Mappers.PLAYER.get(playerEntities.get(i)).bankrupt) {
                count++;
            }
        }
        return count;
    }

    public void addLog(String message) {
        statusMessage = message;
        eventLog.insert(0, message);
        if (eventLog.size > 8) {
            eventLog.truncate(8);
        }
        markHudDirty();
    }

    public void markHudDirty() {
        hudDirty = true;
    }

    public boolean consumeHudDirty() {
        if (hudDirty) {
            hudDirty = false;
            return true;
        }
        return false;
    }
}
