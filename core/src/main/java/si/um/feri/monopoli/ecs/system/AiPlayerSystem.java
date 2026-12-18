package si.um.feri.monopoli.ecs.system;

import com.badlogic.ashley.core.EntitySystem;

import si.um.feri.monopoli.ecs.Mappers;
import si.um.feri.monopoli.ecs.MonopolyState;
import si.um.feri.monopoli.ecs.TurnPhase;
import si.um.feri.monopoli.ecs.component.PlayerComponent;
import si.um.feri.monopoli.ecs.component.TileComponent;

/** Ashley system automating turns for AI-controlled Monopoly bots with natural pacing. */
public class AiPlayerSystem extends EntitySystem {

    private static final float ACTION_DELAY = 0.75f;

    private final MonopolyState state;
    private final TurnRulesSystem rules;
    private float thinkTimer;

    public AiPlayerSystem(MonopolyState state, TurnRulesSystem rules) {
        this.state = state;
        this.rules = rules;
    }

    @Override
    public void update(float deltaTime) {
        if (state.phase == TurnPhase.GAME_OVER
                || state.phase == TurnPhase.ROLLING_DICE
                || state.phase == TurnPhase.MOVING_TOKEN) {
            thinkTimer = 0f;
            return;
        }

        PlayerComponent current = state.getCurrentPlayer();
        if (current == null || !current.isAi) {
            thinkTimer = 0f;
            return;
        }
        if (current.bankrupt) {
            thinkTimer += deltaTime;
            if (thinkTimer >= ACTION_DELAY && state.phase == TurnPhase.TURN_END_READY) {
                thinkTimer = 0f;
                rules.endTurn();
            }
            return;
        }

        thinkTimer += deltaTime;
        if (thinkTimer < ACTION_DELAY) {
            return;
        }
        thinkTimer = 0f;

        switch (state.phase) {
            case WAITING_FOR_ROLL:
                if (current.inJail) {
                    if (rules.canUseJailCard()) {
                        rules.useGetOutOfJailCard();
                        return;
                    }
                    if (current.cash >= 300 && rules.canPayJailBail()) {
                        rules.payJailBail();
                        return;
                    }
                }
                rules.requestRollDice();
                break;

            case AWAITING_DECISION:
                TileComponent tile = state.getTile(current.tileIndex);
                if (rules.canBuyCurrentTile() && shouldAiBuy(current, tile)) {
                    rules.buyCurrentTile();
                } else {
                    rules.skipBuy();
                }
                break;

            case TURN_END_READY:
                // Try buyout if landing on a street that completes a monopoly and AI can afford it
                if (rules.canBuyoutTile(current.tileIndex)) {
                    TileComponent curTile = state.getTile(current.tileIndex);
                    if (wouldCompleteMonopoly(current.playerId, curTile)
                            && current.cash - rules.getBuyoutCost(curTile) >= 120) {
                        rules.buyoutTile(current.tileIndex);
                        return;
                    }
                }
                // Try unmortgaging if wealthy
                if (tryAiUnmortgage(current)) {
                    return;
                }
                // Try building houses/hotels on monopolies while keeping a cash buffer
                int buildable = rules.findFirstBuildableTile(current.playerId);
                if (buildable >= 0) {
                    TileComponent bt = state.getTile(buildable);
                    if (current.cash - bt.houseCost >= 120) {
                        rules.buildOnTile(buildable);
                        return;
                    }
                }
                rules.endTurn();
                break;

            default:
                break;
        }
    }

    private boolean shouldAiBuy(PlayerComponent ai, TileComponent tile) {
        int remainingAfter = ai.cash - tile.price;
        // Always buy if it completes a color monopoly and leaves at least 60 EUR
        if (wouldCompleteMonopoly(ai.playerId, tile) && remainingAfter >= 60) {
            return true;
        }
        // Buy stations or properties if keeping a reasonable cash cushion
        return remainingAfter >= 120 || (ai.cash >= tile.price && state.countOwnedProperties(ai.playerId) < 2);
    }

    private boolean wouldCompleteMonopoly(int playerId, TileComponent candidate) {
        if (candidate.colorGroup == null || candidate.colorGroup.cardRegionName == null) {
            return false;
        }
        for (int i = 0; i < state.tileEntities.size; i++) {
            TileComponent tc = Mappers.TILE.get(state.tileEntities.get(i));
            if (tc.colorGroup == candidate.colorGroup && tc.index != candidate.index) {
                if (tc.ownerPlayerId != playerId) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean tryAiUnmortgage(PlayerComponent ai) {
        for (int i = 0; i < state.tileEntities.size; i++) {
            if (rules.canUnmortgageTile(i)) {
                TileComponent tc = state.getTile(i);
                if (ai.cash - tc.getUnmortgageCost() >= 250) {
                    rules.unmortgageTile(i);
                    return true;
                }
            }
        }
        return false;
    }
}
