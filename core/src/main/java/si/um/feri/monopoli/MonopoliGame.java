package si.um.feri.monopoli;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Logger;

import si.um.feri.monopoli.assets.AssetDescriptors;
import si.um.feri.monopoli.common.GameManager;
import si.um.feri.monopoli.screen.IntroScreen;

/** Main Game class managing shared resources (AssetManager, SpriteBatch), audio, and screen transitions. */
public class MonopoliGame extends Game {

    public enum MusicTrack {
        NONE,
        MENU,
        GAMEPLAY
    }

    private AssetManager assetManager;
    private SpriteBatch batch;
    private MusicTrack currentTrack = MusicTrack.NONE;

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

    public void playMenuMusic() {
        currentTrack = MusicTrack.MENU;
        updateBackgroundMusic();
    }

    public void playGameplayMusic() {
        currentTrack = MusicTrack.GAMEPLAY;
        updateBackgroundMusic();
    }

    public void updateBackgroundMusic() {
        Music menuMusic = assetManager.isLoaded(AssetDescriptors.MUSIC_BACKGROUND)
                ? assetManager.get(AssetDescriptors.MUSIC_BACKGROUND)
                : null;
        Music gameplayMusic = assetManager.isLoaded(AssetDescriptors.MUSIC_GAMEPLAY)
                ? assetManager.get(AssetDescriptors.MUSIC_GAMEPLAY)
                : null;

        Music active = null;
        Music inactive = null;
        if (currentTrack == MusicTrack.MENU) {
            active = menuMusic;
            inactive = gameplayMusic;
        } else if (currentTrack == MusicTrack.GAMEPLAY) {
            active = gameplayMusic;
            inactive = menuMusic;
        } else {
            if (menuMusic != null && menuMusic.isPlaying()) {
                menuMusic.stop();
            }
            if (gameplayMusic != null && gameplayMusic.isPlaying()) {
                gameplayMusic.stop();
            }
            return;
        }

        if (inactive != null && inactive.isPlaying()) {
            inactive.stop();
        }

        if (active == null) {
            return;
        }

        active.setLooping(true);
        active.setVolume(GameManager.INSTANCE.getMusicVolume());
        if (GameManager.INSTANCE.isMusicEnabled()) {
            if (!active.isPlaying()) {
                active.play();
            }
        } else {
            if (active.isPlaying()) {
                active.pause();
            }
        }
    }

    public void playClickSound() {
        playSound(AssetDescriptors.SOUND_CARD_FLIP);
    }

    public void playStepSound() {
        playSound(AssetDescriptors.SOUND_STEP);
    }

    public void playDiceRollSound() {
        playSound(AssetDescriptors.SOUND_DICE_ROLL);
    }

    public void playCashWinSound() {
        playSound(AssetDescriptors.SOUND_CASH_WIN);
    }

    private void playSound(AssetDescriptor<Sound> descriptor) {
        if (!GameManager.INSTANCE.isSoundEnabled()) {
            return;
        }
        if (assetManager.isLoaded(descriptor)) {
            Sound sound = assetManager.get(descriptor);
            sound.play(GameManager.INSTANCE.getSoundVolume());
        }
    }
}
