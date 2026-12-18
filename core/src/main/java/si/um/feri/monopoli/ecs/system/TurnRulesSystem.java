package si.um.feri.monopoli.ecs.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Array;

import si.um.feri.monopoli.common.GameManager;
import si.um.feri.monopoli.ecs.AudioHooks;
import si.um.feri.monopoli.ecs.ColorGroup;
import si.um.feri.monopoli.ecs.EntityFactory;
import si.um.feri.monopoli.ecs.Mappers;
import si.um.feri.monopoli.ecs.MonopolyState;
import si.um.feri.monopoli.ecs.TileType;
import si.um.feri.monopoli.ecs.TurnPhase;
import si.um.feri.monopoli.ecs.component.DiceComponent;
import si.um.feri.monopoli.ecs.component.PlayerComponent;
import si.um.feri.monopoli.ecs.component.PositionComponent;
import si.um.feri.monopoli.ecs.component.TileComponent;

/** Ashley system implementing all Monopoly rules: turns, dice outcomes, rent, cards, building, jail, bankruptcy. */
public class TurnRulesSystem extends EntitySystem {

    private static final Color GOLD = new Color(0.98f, 0.86f, 0.36f, 1f);
    private static final Color GREEN = new Color(0.45f, 0.95f, 0.56f, 1f);
    private static final Color RED = new Color(0.96f, 0.36f, 0.34f, 1f);
    private static final Color CYAN = new Color(0.42f, 0.88f, 0.98f, 1f);

    private final MonopolyState state;
    private final EntityFactory factory;
    private final AudioHooks audio;
    private MovementSystem movementSystem;

    private final Array<Integer> cardDeck = new Array<>();
    private int cardDeckPos = 0;

    public TurnRulesSystem(MonopolyState state, EntityFactory factory, AudioHooks audio) {
        this.state = state;
        this.factory = factory;
        this.audio = audio;
        initCardDeck();
    }

    public void setMovementSystem(MovementSystem movementSystem) {
        this.movementSystem = movementSystem;
    }

    private void initCardDeck() {
        cardDeck.clear();
        for (int i = 0; i < 10; i++) {
            cardDeck.add(i);
        }
        cardDeck.shuffle();
        cardDeckPos = 0;
    }

    @Override
    public void update(float deltaTime) {
        if (state.phase != TurnPhase.ROLLING_DICE || state.diceEntity == null) {
            return;
        }
        DiceComponent dice = Mappers.DICE.get(state.diceEntity);
        if (dice.resultReady) {
            dice.resultReady = false;
            resolveDiceRoll(dice);
        }
    }

    public boolean canRollDice() {
        return state.phase == TurnPhase.WAITING_FOR_ROLL && state.getCurrentPlayer() != null;
    }

    public void requestRollDice() {
        if (!canRollDice() || state.diceEntity == null) {
            return;
        }
        DiceComponent dice = Mappers.DICE.get(state.diceEntity);
        dice.rolling = true;
        dice.rollTimer = 0f;
        dice.swapTimer = 0f;
        dice.resultReady = false;

        state.phase = TurnPhase.ROLLING_DICE;
        state.lastCardTitle = "";
        state.lastCardText = "";
        state.markHudDirty();

        if (audio != null) {
            audio.playDiceRoll();
        }
    }

    public boolean canPayJailBail() {
        PlayerComponent p = state.getCurrentPlayer();
        return state.phase == TurnPhase.WAITING_FOR_ROLL
                && p != null && p.inJail && p.cash >= MonopolyState.JAIL_BAIL_COST;
    }

    public void payJailBail() {
        if (!canPayJailBail()) {
            return;
        }
        Entity pe = state.getCurrentPlayerEntity();
        PlayerComponent p = Mappers.PLAYER.get(pe);
        PositionComponent pos = Mappers.POSITION.get(pe);

        p.cash -= MonopolyState.JAIL_BAIL_COST;
        state.freeParkingPot += MonopolyState.JAIL_BAIL_COST;
        p.inJail = false;
        p.jailTurns = 0;

        factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "-50 EUR (BAIL)", RED);
        state.addLog(p.name + " paid 50 EUR bail and left Jail.");
        if (audio != null) {
            audio.playCardFlip();
        }
    }

    public boolean canUseJailCard() {
        PlayerComponent p = state.getCurrentPlayer();
        return state.phase == TurnPhase.WAITING_FOR_ROLL
                && p != null && p.inJail && p.getOutOfJailCards > 0;
    }

    public void useGetOutOfJailCard() {
        if (!canUseJailCard()) {
            return;
        }
        Entity pe = state.getCurrentPlayerEntity();
        PlayerComponent p = Mappers.PLAYER.get(pe);
        PositionComponent pos = Mappers.POSITION.get(pe);

        p.getOutOfJailCards--;
        p.inJail = false;
        p.jailTurns = 0;

        factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "FREE!", GREEN);
        state.addLog(p.name + " used Get Out of Jail Free card!");
        if (audio != null) {
            audio.playCashWin();
        }
    }

    private void resolveDiceRoll(DiceComponent dice) {
        Entity playerEntity = state.getCurrentPlayerEntity();
        PlayerComponent p = Mappers.PLAYER.get(playerEntity);
        PositionComponent pos = Mappers.POSITION.get(playerEntity);

        int total = dice.getTotal();
        boolean doubles = dice.isDoubles();

        if (p.inJail) {
            if (doubles) {
                p.inJail = false;
                p.jailTurns = 0;
                p.extraRollEarned = false;
                p.consecutiveDoubles = 0;
                state.addLog(p.name + " rolled DOUBLES (" + dice.die1 + "+" + dice.die2 + ") and escaped Jail!");
                factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "ESCAPED!", GREEN);
                if (audio != null) {
                    audio.playCashWin();
                }
                startMove(playerEntity, total, true);
            } else {
                p.jailTurns++;
                if (p.jailTurns >= 3) {
                    p.inJail = false;
                    p.jailTurns = 0;
                    state.addLog(p.name + " served 3 turns, pays 50 EUR bail and moves " + total + ".");
                    if (chargePlayer(playerEntity, MonopolyState.JAIL_BAIL_COST, null, true)) {
                        startMove(playerEntity, total, true);
                    }
                } else {
                    state.addLog(p.name + " rolled " + dice.die1 + "+" + dice.die2 + " - stays in Jail (" + p.jailTurns + "/3).");
                    state.phase = TurnPhase.TURN_END_READY;
                    state.markHudDirty();
                }
            }
            return;
        }

        if (doubles) {
            p.consecutiveDoubles++;
            if (p.consecutiveDoubles >= 3) {
                p.consecutiveDoubles = 0;
                p.extraRollEarned = false;
                state.addLog(p.name + " rolled 3 DOUBLES in a row -> GO TO JAIL!");
                sendToJail(playerEntity);
                state.phase = TurnPhase.TURN_END_READY;
                state.markHudDirty();
                return;
            }
            p.extraRollEarned = true;
            state.addLog(p.name + " rolled DOUBLES (" + dice.die1 + "+" + dice.die2 + " = " + total + ")!");
            if (audio != null) {
                audio.playCashWin();
            }
        } else {
            p.consecutiveDoubles = 0;
            p.extraRollEarned = false;
            state.addLog(p.name + " rolled " + dice.die1 + " + " + dice.die2 + " = " + total + ".");
        }

        startMove(playerEntity, total, true);
    }

    private void startMove(Entity playerEntity, int steps, boolean awardPassStart) {
        state.phase = TurnPhase.MOVING_TOKEN;
        state.markHudDirty();
        movementSystem.startMovement(playerEntity, steps, awardPassStart);
    }

    public void onPlayerArrived(Entity playerEntity) {
        PlayerComponent p = Mappers.PLAYER.get(playerEntity);
        PositionComponent pos = Mappers.POSITION.get(playerEntity);
        TileComponent tile = state.getTile(p.tileIndex);
        state.selectedTileIndex = p.tileIndex;

        switch (tile.type) {
            case START:
                state.phase = TurnPhase.TURN_END_READY;
                state.markHudDirty();
                break;

            case JAIL:
                state.addLog(p.name + " is just visiting Jail.");
                state.phase = TurnPhase.TURN_END_READY;
                state.markHudDirty();
                break;

            case FREE_PARKING:
                int pot = state.freeParkingPot;
                if (pot > 0) {
                    p.cash += pot;
                    state.freeParkingPot = 0;
                    factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "+" + pot + " EUR!", GOLD);
                    factory.spawnCoinBurst(pos.x + 17f, pos.y + 17f);
                    if (audio != null) {
                        audio.playCashWin();
                    }
                    state.addLog(p.name + " won Free Parking pot: +" + pot + " EUR!");
                } else {
                    state.addLog(p.name + " rests at Free Parking (pot is 0 EUR).");
                }
                state.phase = TurnPhase.TURN_END_READY;
                state.markHudDirty();
                break;

            case GO_TO_JAIL:
                state.addLog(p.name + " landed on Police -> GO TO JAIL!");
                sendToJail(playerEntity);
                state.phase = TurnPhase.TURN_END_READY;
                state.markHudDirty();
                break;

            case TAX:
                state.addLog(p.name + " pays Bank Tax: " + MonopolyState.TAX_AMOUNT + " EUR.");
                if (chargePlayer(playerEntity, MonopolyState.TAX_AMOUNT, null, true)) {
                    state.phase = TurnPhase.TURN_END_READY;
                    state.markHudDirty();
                }
                break;

            case OPPORTUNITY:
                drawOpportunityCard(playerEntity);
                break;

            case PROPERTY:
            case STATION:
                resolvePropertyLanding(playerEntity, tile);
                break;
        }
    }

    private void resolvePropertyLanding(Entity playerEntity, TileComponent tile) {
        PlayerComponent p = Mappers.PLAYER.get(playerEntity);

        if (tile.ownerPlayerId < 0) {
            state.phase = TurnPhase.AWAITING_DECISION;
            if (p.cash >= tile.price) {
                state.addLog(p.name + " landed on " + tile.name + " (" + tile.price + " EUR) - Buy or Skip?");
            } else {
                state.addLog(p.name + " landed on " + tile.name + " (" + tile.price + " EUR) - not enough cash.");
            }
            state.markHudDirty();
            return;
        }

        if (tile.ownerPlayerId == p.playerId) {
            state.addLog(p.name + " landed on own property: " + tile.name + ".");
            state.phase = TurnPhase.TURN_END_READY;
            state.markHudDirty();
            return;
        }

        if (tile.mortgaged) {
            state.addLog(tile.name + " is mortgaged - no rent due.");
            state.phase = TurnPhase.TURN_END_READY;
            state.markHudDirty();
            return;
        }

        PlayerComponent owner = state.getPlayerById(tile.ownerPlayerId);
        boolean monopoly = state.playerHasMonopoly(tile.ownerPlayerId, tile.colorGroup);
        int ownedStations = state.countOwnedStations(tile.ownerPlayerId);
        int rent = tile.calculateRent(monopoly, ownedStations);

        state.addLog(p.name + " pays " + rent + " EUR rent to " + owner.name + " for " + tile.name + ".");
        if (chargePlayer(playerEntity, rent, owner, false)) {
            state.phase = TurnPhase.TURN_END_READY;
            state.markHudDirty();
        }
    }

    public int getBuyoutCost(TileComponent tile) {
        return (int) Math.ceil(tile.price * 1.5f);
    }

    /** Allows buying out an opponent's unimproved street (at 1.5x price) to break stalemates & form monopolies. */
    public boolean canBuyoutTile(int tileIndex) {
        if (state.phase != TurnPhase.TURN_END_READY) {
            return false;
        }
        PlayerComponent p = state.getCurrentPlayer();
        if (p == null || p.bankrupt || p.tileIndex != tileIndex) {
            return false;
        }
        TileComponent tile = state.getTile(tileIndex);
        if (tile.type != TileType.PROPERTY || tile.ownerPlayerId < 0 || tile.ownerPlayerId == p.playerId
                || tile.houses > 0 || tile.mortgaged) {
            return false;
        }
        return p.cash >= getBuyoutCost(tile);
    }

    public void buyoutTile(int tileIndex) {
        if (!canBuyoutTile(tileIndex)) {
            return;
        }
        Entity pe = state.getCurrentPlayerEntity();
        PlayerComponent p = Mappers.PLAYER.get(pe);
        PositionComponent pos = Mappers.POSITION.get(pe);
        TileComponent tile = state.getTile(tileIndex);
        PlayerComponent previousOwner = state.getPlayerById(tile.ownerPlayerId);

        int cost = getBuyoutCost(tile);
        p.cash -= cost;
        if (previousOwner != null) {
            previousOwner.cash += cost;
        }
        tile.ownerPlayerId = p.playerId;

        factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "BUYOUT -" + cost, GOLD);
        factory.spawnCoinBurst(pos.x + 17f, pos.y + 17f);
        if (audio != null) {
            audio.playCashWin();
        }
        state.addLog(p.name + " bought out " + tile.name + " from "
                + (previousOwner != null ? previousOwner.name : "opponent") + " for " + cost + " EUR!");
    }

    public boolean canBuyCurrentTile() {
        if (state.phase != TurnPhase.AWAITING_DECISION) {
            return false;
        }
        PlayerComponent p = state.getCurrentPlayer();
        if (p == null) {
            return false;
        }
        TileComponent tile = state.getTile(p.tileIndex);
        return tile.isBuyable() && tile.ownerPlayerId < 0 && p.cash >= tile.price;
    }

    public void buyCurrentTile() {
        if (!canBuyCurrentTile()) {
            return;
        }
        Entity pe = state.getCurrentPlayerEntity();
        PlayerComponent p = Mappers.PLAYER.get(pe);
        PositionComponent pos = Mappers.POSITION.get(pe);
        TileComponent tile = state.getTile(p.tileIndex);

        p.cash -= tile.price;
        tile.ownerPlayerId = p.playerId;

        factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "-" + tile.price + " EUR", GOLD);
        factory.spawnCoinBurst(pos.x + 17f, pos.y + 17f);
        if (audio != null) {
            audio.playCashWin();
        }

        if (tile.type == TileType.PROPERTY && state.playerHasMonopoly(p.playerId, tile.colorGroup)) {
            state.addLog(p.name + " bought " + tile.name + " and completed " + tile.colorGroup.label + " MONOPOLY!");
        } else {
            state.addLog(p.name + " bought " + tile.name + " for " + tile.price + " EUR.");
        }

        state.phase = TurnPhase.TURN_END_READY;
        state.markHudDirty();
    }

    public void skipBuy() {
        if (state.phase != TurnPhase.AWAITING_DECISION) {
            return;
        }
        PlayerComponent p = state.getCurrentPlayer();
        TileComponent tile = state.getTile(p.tileIndex);
        state.addLog(p.name + " passed on buying " + tile.name + ".");
        state.phase = TurnPhase.TURN_END_READY;
        state.markHudDirty();
    }

    public boolean canBuildOnTile(int tileIndex) {
        if (state.phase != TurnPhase.WAITING_FOR_ROLL && state.phase != TurnPhase.TURN_END_READY) {
            return false;
        }
        PlayerComponent p = state.getCurrentPlayer();
        if (p == null || p.bankrupt) {
            return false;
        }
        TileComponent tile = state.getTile(tileIndex);
        if (tile.type != TileType.PROPERTY || tile.ownerPlayerId != p.playerId || tile.mortgaged) {
            return false;
        }
        if (tile.houses >= 5 || p.cash < tile.houseCost) {
            return false;
        }
        if (!state.playerHasMonopoly(p.playerId, tile.colorGroup)) {
            return false;
        }
        // Even-building rule across the color group
        int minHouses = Integer.MAX_VALUE;
        for (int i = 0; i < state.tileEntities.size; i++) {
            TileComponent other = Mappers.TILE.get(state.tileEntities.get(i));
            if (other.colorGroup == tile.colorGroup) {
                minHouses = Math.min(minHouses, other.houses);
            }
        }
        return tile.houses <= minHouses;
    }

    public void buildOnTile(int tileIndex) {
        if (!canBuildOnTile(tileIndex)) {
            return;
        }
        PlayerComponent p = state.getCurrentPlayer();
        TileComponent tile = state.getTile(tileIndex);
        PositionComponent tilePos = Mappers.POSITION.get(state.getTileEntity(tileIndex));

        p.cash -= tile.houseCost;
        tile.houses++;

        String builtLabel = (tile.houses == 5) ? "HOTEL!" : ("HOUSE #" + tile.houses);
        factory.spawnFloatingText(tilePos.x + tilePos.width / 2f, tilePos.y + tilePos.height / 2f, builtLabel, GREEN);
        factory.spawnCoinBurst(tilePos.x + tilePos.width / 2f, tilePos.y + tilePos.height / 2f);
        if (audio != null) {
            audio.playCashWin();
        }
        state.addLog(p.name + " built " + (tile.houses == 5 ? "RED HOTEL" : "House #" + tile.houses)
                + " on " + tile.name + " (-" + tile.houseCost + " EUR).");
    }

    public boolean canMortgageTile(int tileIndex) {
        if (state.phase != TurnPhase.WAITING_FOR_ROLL && state.phase != TurnPhase.TURN_END_READY) {
            return false;
        }
        PlayerComponent p = state.getCurrentPlayer();
        if (p == null) {
            return false;
        }
        TileComponent tile = state.getTile(tileIndex);
        if (!tile.isBuyable() || tile.ownerPlayerId != p.playerId || tile.mortgaged || tile.houses > 0) {
            return false;
        }
        // Must have no houses in same color group
        if (tile.type == TileType.PROPERTY) {
            for (int i = 0; i < state.tileEntities.size; i++) {
                TileComponent other = Mappers.TILE.get(state.tileEntities.get(i));
                if (other.colorGroup == tile.colorGroup && other.houses > 0) {
                    return false;
                }
            }
        }
        return true;
    }

    public void mortgageTile(int tileIndex) {
        if (!canMortgageTile(tileIndex)) {
            return;
        }
        PlayerComponent p = state.getCurrentPlayer();
        TileComponent tile = state.getTile(tileIndex);
        PositionComponent tilePos = Mappers.POSITION.get(state.getTileEntity(tileIndex));

        int gain = tile.getMortgageValue();
        tile.mortgaged = true;
        p.cash += gain;

        factory.spawnFloatingText(tilePos.x + tilePos.width / 2f, tilePos.y + tilePos.height / 2f, "+" + gain + " EUR", CYAN);
        if (audio != null) {
            audio.playCardFlip();
        }
        state.addLog(p.name + " mortgaged " + tile.name + " (+" + gain + " EUR).");
    }

    public boolean canUnmortgageTile(int tileIndex) {
        if (state.phase != TurnPhase.WAITING_FOR_ROLL && state.phase != TurnPhase.TURN_END_READY) {
            return false;
        }
        PlayerComponent p = state.getCurrentPlayer();
        if (p == null) {
            return false;
        }
        TileComponent tile = state.getTile(tileIndex);
        return tile.isBuyable() && tile.ownerPlayerId == p.playerId && tile.mortgaged
                && p.cash >= tile.getUnmortgageCost();
    }

    public void unmortgageTile(int tileIndex) {
        if (!canUnmortgageTile(tileIndex)) {
            return;
        }
        PlayerComponent p = state.getCurrentPlayer();
        TileComponent tile = state.getTile(tileIndex);
        int cost = tile.getUnmortgageCost();
        p.cash -= cost;
        tile.mortgaged = false;
        if (audio != null) {
            audio.playCardFlip();
        }
        state.addLog(p.name + " unmortgaged " + tile.name + " (-" + cost + " EUR).");
    }

    public int findFirstBuildableTile(int playerId) {
        for (int i = 0; i < state.tileEntities.size; i++) {
            TileComponent tc = Mappers.TILE.get(state.tileEntities.get(i));
            if (tc.ownerPlayerId == playerId && canBuildOnTile(i)) {
                return i;
            }
        }
        return -1;
    }

    public boolean canEndTurn() {
        return state.phase == TurnPhase.TURN_END_READY;
    }

    public void endTurn() {
        if (state.phase != TurnPhase.TURN_END_READY) {
            return;
        }
        PlayerComponent current = state.getCurrentPlayer();
        if (current != null && !current.bankrupt && current.extraRollEarned) {
            current.extraRollEarned = false;
            state.phase = TurnPhase.WAITING_FOR_ROLL;
            state.addLog(current.name + " gets a bonus roll for DOUBLES!");
            return;
        }

        // Advance to next non-bankrupt player
        int count = state.playerEntities.size;
        for (int offset = 1; offset <= count; offset++) {
            int nextIdx = (state.currentPlayerIndex + offset) % count;
            PlayerComponent candidate = Mappers.PLAYER.get(state.playerEntities.get(nextIdx));
            if (!candidate.bankrupt) {
                state.currentPlayerIndex = nextIdx;
                state.turnNumber++;
                state.selectedTileIndex = candidate.tileIndex;
                state.phase = TurnPhase.WAITING_FOR_ROLL;
                state.addLog("Turn #" + state.turnNumber + ": " + candidate.name + "'s turn.");
                return;
            }
        }
    }

    private void drawOpportunityCard(Entity playerEntity) {
        PlayerComponent p = Mappers.PLAYER.get(playerEntity);
        PositionComponent pos = Mappers.POSITION.get(playerEntity);

        if (cardDeckPos >= cardDeck.size) {
            cardDeck.shuffle();
            cardDeckPos = 0;
        }
        int cardId = cardDeck.get(cardDeckPos++);
        if (audio != null) {
            audio.playCardFlip();
        }

        switch (cardId) {
            case 0:
                state.lastCardTitle = "BANK DIVIDEND";
                state.lastCardText = "Bank pays you a dividend of +150 EUR!";
                p.cash += 150;
                factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "+150 EUR", GOLD);
                factory.spawnCoinBurst(pos.x + 17f, pos.y + 17f);
                if (audio != null) audio.playCashWin();
                state.addLog("Card: " + p.name + " receives +150 EUR dividend!");
                state.phase = TurnPhase.TURN_END_READY;
                break;
            case 1:
                state.lastCardTitle = "SPEEDING FINE";
                state.lastCardText = "Pay speeding fine of 75 EUR to Free Parking pot.";
                state.addLog("Card: " + p.name + " pays 75 EUR speeding fine.");
                if (chargePlayer(playerEntity, 75, null, true)) {
                    state.phase = TurnPhase.TURN_END_READY;
                }
                break;
            case 2:
                state.lastCardTitle = "GET OUT OF JAIL FREE";
                state.lastCardText = "Keep this card to escape Jail for free!";
                p.getOutOfJailCards++;
                factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "+JAIL CARD!", CYAN);
                if (audio != null) audio.playCashWin();
                state.addLog("Card: " + p.name + " got a Get Out of Jail Free card!");
                state.phase = TurnPhase.TURN_END_READY;
                break;
            case 3:
                state.lastCardTitle = "ADVANCE TO START";
                state.lastCardText = "Move straight to START and collect +" + MonopolyState.PASS_START_REWARD + " EUR!";
                state.addLog("Card: " + p.name + " advances to START!");
                int stepsToStart = (MonopolyState.BOARD_TILE_COUNT - p.tileIndex) % MonopolyState.BOARD_TILE_COUNT;
                if (stepsToStart == 0) {
                    stepsToStart = MonopolyState.BOARD_TILE_COUNT;
                }
                startMove(playerEntity, stepsToStart, true);
                return;
            case 4:
                state.lastCardTitle = "BIRTHDAY GIFT";
                state.lastCardText = "Collect 50 EUR from every active opponent!";
                int totalGift = 0;
                for (int i = 0; i < state.playerEntities.size; i++) {
                    Entity otherE = state.playerEntities.get(i);
                    PlayerComponent other = Mappers.PLAYER.get(otherE);
                    if (!other.bankrupt && other.playerId != p.playerId) {
                        int paid = Math.min(other.cash, 50);
                        other.cash -= paid;
                        p.cash += paid;
                        totalGift += paid;
                    }
                }
                factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "+" + totalGift + " EUR", GOLD);
                factory.spawnCoinBurst(pos.x + 17f, pos.y + 17f);
                if (audio != null) audio.playCashWin();
                state.addLog("Card: " + p.name + " collected +" + totalGift + " EUR birthday gift!");
                state.phase = TurnPhase.TURN_END_READY;
                break;
            case 5:
                state.lastCardTitle = "PROPERTY REPAIRS";
                int repairFee = 0;
                for (int i = 0; i < state.tileEntities.size; i++) {
                    TileComponent tc = Mappers.TILE.get(state.tileEntities.get(i));
                    if (tc.ownerPlayerId == p.playerId) {
                        repairFee += (tc.houses == 5) ? 90 : tc.houses * 25;
                    }
                }
                if (repairFee == 0) {
                    repairFee = 40;
                }
                state.lastCardText = "Street maintenance fee: pay " + repairFee + " EUR.";
                state.addLog("Card: " + p.name + " pays " + repairFee + " EUR maintenance.");
                if (chargePlayer(playerEntity, repairFee, null, true)) {
                    state.phase = TurnPhase.TURN_END_READY;
                }
                break;
            case 6:
                state.lastCardTitle = "VISIT LJUBLJANA";
                state.lastCardText = "Advance directly to Ljubljana!";
                state.addLog("Card: " + p.name + " advances to Ljubljana!");
                int stepsToLj = (23 - p.tileIndex + MonopolyState.BOARD_TILE_COUNT) % MonopolyState.BOARD_TILE_COUNT;
                if (stepsToLj == 0) {
                    stepsToLj = MonopolyState.BOARD_TILE_COUNT;
                }
                startMove(playerEntity, stepsToLj, true);
                return;
            case 7:
                state.lastCardTitle = "GO TO JAIL";
                state.lastCardText = "Go directly to Jail. Do not pass START!";
                state.addLog("Card: " + p.name + " sent directly to Jail!");
                sendToJail(playerEntity);
                state.phase = TurnPhase.TURN_END_READY;
                break;
            case 8:
                state.lastCardTitle = "TAX REFUND";
                state.lastCardText = "Government tax refund: +120 EUR!";
                p.cash += 120;
                factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "+120 EUR", GOLD);
                factory.spawnCoinBurst(pos.x + 17f, pos.y + 17f);
                if (audio != null) audio.playCashWin();
                state.addLog("Card: " + p.name + " received +120 EUR tax refund!");
                state.phase = TurnPhase.TURN_END_READY;
                break;
            default:
                state.lastCardTitle = "TRAIN TICKET";
                state.lastCardText = "Ride to Slovenske zeleznice!";
                state.addLog("Card: " + p.name + " rides to Slov. zeleznice!");
                int stepsToStation = (5 - p.tileIndex + MonopolyState.BOARD_TILE_COUNT) % MonopolyState.BOARD_TILE_COUNT;
                if (stepsToStation == 0) {
                    stepsToStation = MonopolyState.BOARD_TILE_COUNT;
                }
                startMove(playerEntity, stepsToStation, true);
                return;
        }
        state.markHudDirty();
    }

    private void sendToJail(Entity playerEntity) {
        PlayerComponent p = Mappers.PLAYER.get(playerEntity);
        PositionComponent pos = Mappers.POSITION.get(playerEntity);
        PositionComponent jailPos = Mappers.POSITION.get(state.getTileEntity(MonopolyState.JAIL_TILE_INDEX));

        p.tileIndex = MonopolyState.JAIL_TILE_INDEX;
        p.inJail = true;
        p.jailTurns = 0;
        p.extraRollEarned = false;
        p.consecutiveDoubles = 0;

        EntityFactory.placeTokenAtTile(pos, jailPos, p.playerId);
        state.selectedTileIndex = MonopolyState.JAIL_TILE_INDEX;
        factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "JAIL!", RED);
        if (audio != null) {
            audio.playDiceRoll();
        }
    }

    /**
     * Charges a player. Auto-liquidates houses/mortgages if needed to prevent unfair bankruptcy.
     * Returns true if player survived, false if bankrupt (which may trigger GAME_OVER).
     */
    private boolean chargePlayer(Entity debtorEntity, int amount, PlayerComponent creditor, boolean toFreeParking) {
        PlayerComponent p = Mappers.PLAYER.get(debtorEntity);
        PositionComponent pos = Mappers.POSITION.get(debtorEntity);

        if (p.cash < amount) {
            autoLiquidateForDebt(p, amount);
        }

        if (p.cash >= amount) {
            p.cash -= amount;
            if (creditor != null) {
                creditor.cash += amount;
            } else if (toFreeParking) {
                state.freeParkingPot += amount;
            }
            factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "-" + amount + " EUR", RED);
            if (audio != null) {
                audio.playDiceRoll();
            }
            state.markHudDirty();
            return true;
        }

        // Player goes bankrupt
        int remaining = Math.max(0, p.cash);
        if (creditor != null) {
            creditor.cash += remaining;
        } else if (toFreeParking) {
            state.freeParkingPot += remaining;
        }
        p.cash = 0;
        p.bankrupt = true;
        p.extraRollEarned = false;

        // Return all properties to the bank
        for (int i = 0; i < state.tileEntities.size; i++) {
            TileComponent tc = Mappers.TILE.get(state.tileEntities.get(i));
            if (tc.ownerPlayerId == p.playerId) {
                tc.ownerPlayerId = -1;
                tc.houses = 0;
                tc.mortgaged = false;
            }
        }

        factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "BANKRUPT!", RED);
        state.addLog(p.name + " went BANKRUPT and is eliminated!");

        checkVictoryCondition();
        if (state.phase != TurnPhase.GAME_OVER) {
            state.phase = TurnPhase.TURN_END_READY;
        }
        state.markHudDirty();
        return false;
    }

    private void autoLiquidateForDebt(PlayerComponent p, int neededCash) {
        // 1. Sell houses first (50% refund)
        boolean soldSomething = true;
        while (p.cash < neededCash && soldSomething) {
            soldSomething = false;
            for (int i = 0; i < state.tileEntities.size && p.cash < neededCash; i++) {
                TileComponent tc = Mappers.TILE.get(state.tileEntities.get(i));
                if (tc.ownerPlayerId == p.playerId && tc.houses > 0) {
                    tc.houses--;
                    int refund = tc.houseCost / 2;
                    p.cash += refund;
                    soldSomething = true;
                    state.addLog(p.name + " sold a building on " + tc.name + " (+" + refund + " EUR).");
                }
            }
        }

        // 2. Mortgage properties (50% of price)
        for (int i = 0; i < state.tileEntities.size && p.cash < neededCash; i++) {
            TileComponent tc = Mappers.TILE.get(state.tileEntities.get(i));
            if (tc.ownerPlayerId == p.playerId && !tc.mortgaged && tc.houses == 0) {
                tc.mortgaged = true;
                int gain = tc.getMortgageValue();
                p.cash += gain;
                state.addLog(p.name + " auto-mortgaged " + tc.name + " (+" + gain + " EUR).");
            }
        }
    }

    private void checkVictoryCondition() {
        if (state.countActivePlayers() <= 1) {
            Entity survivor = null;
            for (int i = 0; i < state.playerEntities.size; i++) {
                Entity e = state.playerEntities.get(i);
                if (!Mappers.PLAYER.get(e).bankrupt) {
                    survivor = e;
                    break;
                }
            }
            state.winnerEntity = survivor;
            state.phase = TurnPhase.GAME_OVER;

            if (survivor != null) {
                PlayerComponent winner = Mappers.PLAYER.get(survivor);
                PositionComponent pos = Mappers.POSITION.get(survivor);
                int netWorth = state.calculateNetWorth(winner.playerId);
                int props = state.countOwnedProperties(winner.playerId);

                factory.spawnFloatingText(pos.x + 17f, pos.y + 42f, "WINNER!", GOLD);
                factory.spawnCoinBurst(MonopolyState.BOARD_X + MonopolyState.BOARD_SIZE / 2f,
                        MonopolyState.BOARD_Y + MonopolyState.BOARD_SIZE / 2f);
                if (audio != null) {
                    audio.playCashWin();
                }

                if (!state.winnerSavedToLeaderboard) {
                    state.winnerSavedToLeaderboard = true;
                    GameManager.INSTANCE.addLeaderboardEntry(winner.name, netWorth, props, winner.tokenRegion);
                }
                state.addLog("GAME OVER! " + winner.name + " WINS (" + netWorth + " EUR) - saved to leaderboard!");
            }
        }
    }
}
