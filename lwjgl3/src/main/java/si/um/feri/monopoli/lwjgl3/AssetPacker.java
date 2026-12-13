package si.um.feri.monopoli.lwjgl3;

import com.badlogic.gdx.tools.texturepacker.TexturePacker;
import java.io.File;

public class AssetPacker {

    private static final boolean DRAW_DEBUG_OUTLINE = false;

    private static final String RAW_ASSETS_PATH = "lwjgl3/assets-raw";
    private static final String ASSETS_PATH = "assets";

    public static void main(String[] args) {
        TexturePacker.Settings settings = new TexturePacker.Settings();
        settings.debug = DRAW_DEBUG_OUTLINE;
        settings.maxWidth = 2048;
        settings.maxHeight = 2048;
        settings.useIndexes = false;

        // Zapakira igralne slike v assets/gameplay/gameplay.atlas
        TexturePacker.process(
            settings,
            RAW_ASSETS_PATH + "/gameplay",
            ASSETS_PATH + "/gameplay",
            "gameplay"
        );

        // Zapakira UI slike v assets/ui/uiskin.atlas samo, če mapa skin ni prazna
        File skinDir = new File(RAW_ASSETS_PATH + "/skin");
        if (skinDir.exists() && skinDir.list() != null && skinDir.list().length > 0) {
            TexturePacker.process(
                settings,
                RAW_ASSETS_PATH + "/skin",
                ASSETS_PATH + "/ui",
                "uiskin"
            );
        }
    }
}
