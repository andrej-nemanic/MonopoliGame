package si.um.feri.monopoli.ecs.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.graphics.Color;

public class PlayerComponent implements Component {
    public int playerId;
    public String name;
    public String tokenRegion;
    public final Color badgeColor = new Color(Color.WHITE);
    public int cash;
    public int tileIndex;
    public boolean isAi;
    public boolean inJail;
    public int jailTurns;
    public int getOutOfJailCards;
    public boolean bankrupt;
    public int consecutiveDoubles;
    public boolean extraRollEarned;
}
