package si.um.feri.monopoli.ecs.system;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.gdx.math.MathUtils;

import si.um.feri.monopoli.ecs.Mappers;
import si.um.feri.monopoli.ecs.component.DiceComponent;

/** Ashley system handling the dice rolling animation and final random outcome. */
public class DiceSystem extends IteratingSystem {

    public DiceSystem() {
        super(Family.all(DiceComponent.class).get());
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        DiceComponent dice = Mappers.DICE.get(entity);
        if (!dice.rolling) {
            return;
        }

        dice.rollTimer += deltaTime;
        dice.swapTimer += deltaTime;
        dice.spinAngle += 720f * deltaTime;

        if (dice.swapTimer >= 0.065f) {
            dice.swapTimer = 0f;
            dice.displayDie1 = MathUtils.random(1, 6);
            dice.displayDie2 = MathUtils.random(1, 6);
        }

        if (dice.rollTimer >= dice.rollDuration) {
            dice.rolling = false;
            dice.rollTimer = 0f;
            dice.spinAngle = 0f;
            dice.die1 = MathUtils.random(1, 6);
            dice.die2 = MathUtils.random(1, 6);
            dice.displayDie1 = dice.die1;
            dice.displayDie2 = dice.die2;
            dice.resultReady = true;
        }
    }
}
