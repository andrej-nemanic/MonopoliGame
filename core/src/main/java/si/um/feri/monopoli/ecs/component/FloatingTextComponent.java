package si.um.feri.monopoli.ecs.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.graphics.Color;

public class FloatingTextComponent implements Component {
    public String text = "";
    public final Color color = new Color(Color.WHITE);
    public float elapsed;
    public float duration = 1.4f;
    public float velocityY = 42f;
}
