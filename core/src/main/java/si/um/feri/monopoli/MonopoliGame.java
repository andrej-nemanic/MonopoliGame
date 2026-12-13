package si.um.feri.monopoli;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Logger;

import si.um.feri.monopoli.assets.AssetDescriptors;
import si.um.feri.monopoli.common.GameManager;
import si.um.feri.monopoli.screen.IntroScreen;

/** Main Game class managing shared resources (AssetManager, SpriteBatch) and screen transitions. */
public class MonopoliGame extends Game {

    private AssetManager assetManager;
    private SpriteBatch batch;

    @Override
    public void create() {
        Gdx.app.setLogLevel(Application.LOG_DEBUG);

        assetManager = new AssetManager();
        assetManager.getLogger().setLevel(Logger.DEBUG);

        batch = new SpriteBatch();

        setScreen(new IntroScreen(this));
    }

    @Override
    public void dispose() {
        super.dispose();
        assetManager.dispose();
        batch.dispose();
    }

    public AssetManager getAssetManager() {
        return assetManager;
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public void updateBackgroundMusic() {
        if (!assetManager.isLoaded(AssetDescriptors.MUSIC_BACKGROUND)) {
            return;
        }
        Music music = assetManager.get(AssetDescriptors.MUSIC_BACKGROUND);
        music.setLooping(true);
        music.setVolume(GameManager.INSTANCE.getMusicVolume());
        if (GameManager.INSTANCE.isMusicEnabled()) {
            if (!music.isPlaying()) {
                music.play();
            }
        } else {
            if (music.isPlaying()) {
                music.pause();
            }
        }
    }

    public void playClickSound() {
        if (!GameManager.INSTANCE.isSoundEnabled()) {
            return;
        }
        if (assetManager.isLoaded(AssetDescriptors.SOUND_CARD_FLIP)) {
            Sound sound = assetManager.get(AssetDescriptors.SOUND_CARD_FLIP);
            sound.play(GameManager.INSTANCE.getSoundVolume());
        }
    }

    public void playStepSound() {
        if (!GameManager.INSTANCE.isSoundEnabled()) {
            return;
        }
        if (assetManager.isLoaded(AssetDescriptors.SOUND_STEP)) {
            Sound sound = assetManager.get(AssetDescriptors.SOUND_STEP);
            sound.play(GameManager.INSTANCE.getSoundVolume());
        }
    }
}
