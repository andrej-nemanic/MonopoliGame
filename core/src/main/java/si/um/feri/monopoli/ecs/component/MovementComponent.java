package si.um.feri.monopoli.ecs.component;

import com.badlogic.ashley.core.Component;

public class MovementComponent implements Component {
    public boolean active;
    public int remainingSteps;
    public int nextTileIndex;
    public float stepTimer;
    public float stepDuration = 0.22f;
    public float startX;
    public float startY;
    public float endX;
    public float endY;
    public boolean awardPassStart = true;
}
