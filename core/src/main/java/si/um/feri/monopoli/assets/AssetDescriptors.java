package si.um.feri.monopoli.assets;

import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;

public class AssetDescriptors {

    public static final AssetDescriptor<BitmapFont> UI_FONT =
        new AssetDescriptor<>(AssetPaths.UI_FONT, BitmapFont.class);

    public static final AssetDescriptor<Skin> UI_SKIN =
        new AssetDescriptor<>(AssetPaths.UI_SKIN, Skin.class);

    public static final AssetDescriptor<TextureAtlas> GAMEPLAY =
        new AssetDescriptor<>(AssetPaths.GAMEPLAY, TextureAtlas.class);

    public static final AssetDescriptor<Sound> SOUND_CARD_FLIP =
        new AssetDescriptor<>(AssetPaths.SOUND_CARD_FLIP, Sound.class);

    public static final AssetDescriptor<Sound> SOUND_STEP =
        new AssetDescriptor<>(AssetPaths.SOUND_STEP, Sound.class);

    public static final AssetDescriptor<Sound> SOUND_DICE_ROLL =
        new AssetDescriptor<>(AssetPaths.SOUND_DICE_ROLL, Sound.class);

    public static final AssetDescriptor<Sound> SOUND_CASH_WIN =
        new AssetDescriptor<>(AssetPaths.SOUND_CASH_WIN, Sound.class);

    public static final AssetDescriptor<Music> MUSIC_BACKGROUND =
        new AssetDescriptor<>(AssetPaths.MUSIC_BACKGROUND, Music.class);

    public static final AssetDescriptor<Music> MUSIC_GAMEPLAY =
        new AssetDescriptor<>(AssetPaths.MUSIC_GAMEPLAY, Music.class);

    public static final AssetDescriptor<ParticleEffect> PARTICLE_COINS =
        new AssetDescriptor<>(AssetPaths.PARTICLE_COINS, ParticleEffect.class);

    private AssetDescriptors() {
    }
}
