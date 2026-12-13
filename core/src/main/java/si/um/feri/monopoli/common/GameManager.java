package si.um.feri.monopoli.common;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

import si.um.feri.monopoli.assets.RegionNames;

public class GameManager {

    public static final GameManager INSTANCE = new GameManager();

    private static final String PREFS_NAME = "monopoli_prefs";
    private static final String KEY_SOUND_ENABLED = "soundEnabled";
    private static final String KEY_MUSIC_ENABLED = "musicEnabled";
    private static final String KEY_SOUND_VOLUME = "soundVolume";
    private static final String KEY_MUSIC_VOLUME = "musicVolume";
    private static final String KEY_PLAYER_COUNT = "playerCount";
    private static final String KEY_SELECTED_TOKEN = "selectedToken";

    private Preferences prefs;

    private boolean soundEnabled = true;
    private boolean musicEnabled = true;
    private float soundVolume = 0.7f;
    private float musicVolume = 0.35f;
    private int playerCount = 2;
    private String selectedToken = RegionNames.TOKEN_FOX;
    private boolean initialized = false;

    private GameManager() {
    }

    private void ensureInitialized() {
        if (!initialized && Gdx.app != null) {
            prefs = Gdx.app.getPreferences(PREFS_NAME);
            soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true);
            musicEnabled = prefs.getBoolean(KEY_MUSIC_ENABLED, true);
            soundVolume = prefs.getFloat(KEY_SOUND_VOLUME, 0.7f);
            musicVolume = prefs.getFloat(KEY_MUSIC_VOLUME, 0.35f);
            playerCount = prefs.getInteger(KEY_PLAYER_COUNT, 2);
            if (playerCount < 2 || playerCount > 3) {
                playerCount = 2;
            }
            selectedToken = sanitizeToken(prefs.getString(KEY_SELECTED_TOKEN, RegionNames.TOKEN_FOX));
            initialized = true;
        }
    }

    private String sanitizeToken(String token) {
        if (RegionNames.TOKEN_FOX.equals(token)
                || RegionNames.TOKEN_CAT_1.equals(token)
                || RegionNames.TOKEN_CAT_2.equals(token)) {
            return token;
        }
        return RegionNames.TOKEN_FOX;
    }

    public boolean isSoundEnabled() {
        ensureInitialized();
        return soundEnabled;
    }

    public void setSoundEnabled(boolean soundEnabled) {
        ensureInitialized();
        this.soundEnabled = soundEnabled;
        if (prefs != null) {
            prefs.putBoolean(KEY_SOUND_ENABLED, soundEnabled);
            prefs.flush();
        }
    }

    public boolean isMusicEnabled() {
        ensureInitialized();
        return musicEnabled;
    }

    public void setMusicEnabled(boolean musicEnabled) {
        ensureInitialized();
        this.musicEnabled = musicEnabled;
        if (prefs != null) {
            prefs.putBoolean(KEY_MUSIC_ENABLED, musicEnabled);
            prefs.flush();
        }
    }

    public float getSoundVolume() {
        ensureInitialized();
        return soundVolume;
    }

    public void setSoundVolume(float soundVolume) {
        ensureInitialized();
        this.soundVolume = soundVolume;
        if (prefs != null) {
            prefs.putFloat(KEY_SOUND_VOLUME, soundVolume);
            prefs.flush();
        }
    }

    public float getMusicVolume() {
        ensureInitialized();
        return musicVolume;
    }

    public void setMusicVolume(float musicVolume) {
        ensureInitialized();
        this.musicVolume = musicVolume;
        if (prefs != null) {
            prefs.putFloat(KEY_MUSIC_VOLUME, musicVolume);
            prefs.flush();
        }
    }

    public int getPlayerCount() {
        ensureInitialized();
        return playerCount;
    }

    public void setPlayerCount(int playerCount) {
        ensureInitialized();
        this.playerCount = playerCount;
        if (prefs != null) {
            prefs.putInteger(KEY_PLAYER_COUNT, playerCount);
            prefs.flush();
        }
    }

    public String getSelectedToken() {
        ensureInitialized();
        return selectedToken;
    }

    public void setSelectedToken(String selectedToken) {
        ensureInitialized();
        this.selectedToken = selectedToken;
        if (prefs != null) {
            prefs.putString(KEY_SELECTED_TOKEN, selectedToken);
            prefs.flush();
        }
    }
}
