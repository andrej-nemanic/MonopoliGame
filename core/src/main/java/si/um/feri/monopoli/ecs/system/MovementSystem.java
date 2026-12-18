package si.um.feri.monopoli.ecs.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;

import si.um.feri.monopoli.ecs.AudioHooks;
import si.um.feri.monopoli.ecs.EntityFactory;
import si.um.feri.monopoli.ecs.Mappers;
import si.um.feri.monopoli.ecs.MonopolyState;
import si.um.feri.monopoli.ecs.component.MovementComponent;
import si.um.feri.monopoli.ecs.component.PlayerComponent;
import si.um.feri.monopoli.ecs.component.PositionComponent;

/** Ashley system animating player tokens step-by-step around the board perimeter. */
public class MovementSystem extends IteratingSystem {

    private static final Color GOLD = new Color(0.98f, 0.86f, 0.36f, 1f);

    private final MonopolyState state;
    private final EntityFactory factory;
    private final AudioHooks audio;
    private final TurnRulesSystem turnRules;

    public MovementSystem(MonopolyState state, EntityFactory factory, AudioHooks audio, TurnRulesSystem turnRules) {
        super(Family.all(PlayerComponent.class, MovementComponent.class, PositionComponent.class).get());
        this.state = state;
        this.factory = factory;
        this.audio = audio;
        this.turnRules = turnRules;
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        MovementComponent mov = Mappers.MOVEMENT.get(entity);
        if (!mov.active) {
            return;
        }

        PlayerComponent player = Mappers.PLAYER.get(entity);
        PositionComponent pos = Mappers.POSITION.get(entity);

        mov.stepTimer += deltaTime;
        float alpha = MathUtils.clamp(mov.stepTimer / mov.stepDuration, 0f, 1f);
        float interp = Interpolation.smooth.apply(alpha);
        float jumpArc = MathUtils.sin(alpha * MathUtils.PI) * 14f;

        pos.x = MathUtils.lerp(mov.startX, mov.endX, interp);
        pos.y = MathUtils.lerp(mov.startY, mov.endY, interp) + jumpArc;

        if (alpha >= 1f) {
            player.tileIndex = mov.nextTileIndex;
            pos.x = mov.endX;
            pos.y = mov.endY;
            mov.remainingSteps--;
            state.selectedTileIndex = player.tileIndex;

            if (audio != null) {
                audio.playStep();
            }

            // Reward passing START during movement (landing on START also triggers here)
            if (mov.awardPassStart && player.tileIndex == MonopolyState.START_TILE_INDEX) {
                player.cash += MonopolyState.PASS_START_REWARD;
                state.addLog(player.name + " passed START (+" + MonopolyState.PASS_START_REWARD + " EUR)!");
                factory.spawnFloatingText(pos.x + pos.width / 2f, pos.y + pos.height + 10f,
                        "+" + MonopolyState.PASS_START_REWARD + " EUR", GOLD);
                factory.spawnCoinBurst(pos.x + pos.width / 2f, pos.y + pos.height / 2f);
                if (audio != null) {
                    audio.playCashWin();
                }
            }

            if (mov.remainingSteps > 0) {
                prepareNextStep(player, pos, mov);
            } else {
                mov.active = false;
                turnRules.onPlayerArrived(entity);
            }
        }
    }

    public void startMovement(Entity playerEntity, int steps, boolean awardPassStart) {
        PlayerComponent player = Mappers.PLAYER.get(playerEntity);
        PositionComponent pos = Mappers.POSITION.get(playerEntity);
        MovementComponent mov = Mappers.MOVEMENT.get(playerEntity);

        mov.remainingSteps = steps;
        mov.awardPassStart = awardPassStart;
        mov.active = true;
        prepareNextStep(player, pos, mov);
    }

    private void prepareNextStep(PlayerComponent player, PositionComponent pos, MovementComponent mov) {
        mov.stepTimer = 0f;
        mov.startX = pos.x;
        mov.startY = pos.y;
        mov.nextTileIndex = (player.tileIndex + 1) % MonopolyState.BOARD_TILE_COUNT;

        PositionComponent nextTilePos = Mappers.POSITION.get(state.getTileEntity(mov.nextTileIndex));
        PositionComponent target = new PositionComponent();
        target.width = pos.width;
        target.height = pos.height;
        EntityFactory.placeTokenAtTile(target, nextTilePos, player.playerId);
        mov.endX = target.x;
        mov.endY = target.y;
    }
}
