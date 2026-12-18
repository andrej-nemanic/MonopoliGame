package si.um.feri.monopoli.ecs.component;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class TextureComponent implements Component {
    public TextureRegion region;
    public final Color tint = new Color(Color.WHITE);
    public int zIndex;
    public boolean visible = true;
}
