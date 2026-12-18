package si.um.feri.monopoli.ecs.component;

import com.badlogic.ashley.core.Component;

public class DiceComponent implements Component {
    public int die1 = 1;
    public int die2 = 6;
    public int displayDie1 = 1;
    public int displayDie2 = 6;
    public boolean rolling;
    public float rollTimer;
    public float rollDuration = 0.65f;
    public float swapTimer;
    public float spinAngle;
    public boolean resultReady;

    public int getTotal() {
        return die1 + die2;
    }

    public boolean isDoubles() {
        return die1 == die2;
    }
}
