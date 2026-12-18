package si.um.feri.monopoli.common;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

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
    private static final String KEY_STARTING_CASH = "startingCash";
    private static final String KEY_AI_OPPONENTS = "aiOpponents";

    private static final String LEADERBOARD_FILE = "leaderboard.json";

    private Preferences prefs;
    private Json json;

    private boolean soundEnabled = true;
    private boolean musicEnabled = true;
    private float soundVolume = 0.7f;
    private float musicVolume = 0.35f;
    private int playerCount = 2;
    private String selectedToken = RegionNames.TOKEN_FOX;
    private int startingCash = 1500;
    private boolean aiOpponents = true;

    private LeaderboardData leaderboardData;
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
            startingCash = sanitizeStartingCash(prefs.getInteger(KEY_STARTING_CASH, 1500));
            aiOpponents = prefs.getBoolean(KEY_AI_OPPONENTS, true);

            json = new Json();
            json.setOutputType(JsonWriter.OutputType.json);
            json.setUsePrototypes(false);
            json.setElementType(LeaderboardData.class, "entries", LeaderboardEntry.class);

            loadLeaderboard();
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

    private int sanitizeStartingCash(int cash) {
        if (cash == 1000 || cash == 1500 || cash == 2000) {
            return cash;
        }
        return 1500;
    }

    // --- Preferences-backed settings ---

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
        this.selectedToken = sanitizeToken(selectedToken);
        if (prefs != null) {
            prefs.putString(KEY_SELECTED_TOKEN, this.selectedToken);
            prefs.flush();
        }
    }

    public int getStartingCash() {
        ensureInitialized();
        return startingCash;
    }

    public void setStartingCash(int startingCash) {
        ensureInitialized();
        this.startingCash = sanitizeStartingCash(startingCash);
        if (prefs != null) {
            prefs.putInteger(KEY_STARTING_CASH, this.startingCash);
            prefs.flush();
        }
    }

    public boolean isAiOpponents() {
        ensureInitialized();
        return aiOpponents;
    }

    public void setAiOpponents(boolean aiOpponents) {
        ensureInitialized();
        this.aiOpponents = aiOpponents;
        if (prefs != null) {
            prefs.putBoolean(KEY_AI_OPPONENTS, aiOpponents);
            prefs.flush();
        }
    }

    // --- JSON-backed leaderboard (separate file: leaderboard.json) ---

    public Array<LeaderboardEntry> getLeaderboardEntries() {
        ensureInitialized();
        if (leaderboardData == null || leaderboardData.entries == null) {
            leaderboardData = createDefaultLeaderboard();
        }
        return leaderboardData.entries;
    }

    public void addLeaderboardEntry(String playerName, int netWorth, int propertiesOwned, String tokenRegion) {
        ensureInitialized();
        if (leaderboardData == null || leaderboardData.entries == null) {
            leaderboardData = createDefaultLeaderboard();
        }
        String cleanName = (playerName != null && !playerName.trim().isEmpty()) ? playerName.trim() : "Player";
        leaderboardData.entries.add(new LeaderboardEntry(
                cleanName,
                Math.max(0, netWorth),
                Math.max(0, propertiesOwned),
                sanitizeToken(tokenRegion)
        ));
        leaderboardData.entries.sort();
        saveLeaderboard();
    }

    private void loadLeaderboard() {
        LeaderboardData loaded = null;
        FileHandle localFile = Gdx.files.local(LEADERBOARD_FILE);

        if (localFile.exists()) {
            loaded = parseLeaderboardFile(localFile);
        } else {
            FileHandle internalFile = Gdx.files.internal(LEADERBOARD_FILE);
            if (internalFile.exists()) {
                loaded = parseLeaderboardFile(internalFile);
            }
        }

        if (loaded == null || loaded.entries == null || loaded.entries.size == 0) {
            leaderboardData = createDefaultLeaderboard();
            saveLeaderboard();
        } else {
            for (int i = 0; i < loaded.entries.size; i++) {
                LeaderboardEntry entry = loaded.entries.get(i);
                entry.tokenRegion = sanitizeToken(entry.tokenRegion);
            }
            loaded.entries.sort();
            leaderboardData = loaded;
            if (!localFile.exists()) {
                saveLeaderboard();
            }
        }
    }

    private LeaderboardData parseLeaderboardFile(FileHandle file) {
        try {
            return json.fromJson(LeaderboardData.class, file);
        } catch (Exception e) {
            Gdx.app.error("GameManager", "Failed to read " + LEADERBOARD_FILE + ", using defaults.", e);
            return null;
        }
    }

    public void saveLeaderboard() {
        if (Gdx.files == null || json == null || leaderboardData == null) {
            return;
        }
        try {
            FileHandle localFile = Gdx.files.local(LEADERBOARD_FILE);
            localFile.writeString(json.prettyPrint(leaderboardData), false, "UTF-8");
        } catch (Exception e) {
            Gdx.app.error("GameManager", "Failed to save " + LEADERBOARD_FILE, e);
        }
    }

    private LeaderboardData createDefaultLeaderboard() {
        LeaderboardData data = new LeaderboardData();
        data.entries.add(new LeaderboardEntry("Luka Novak", 18450, 14, RegionNames.TOKEN_FOX));
        data.entries.add(new LeaderboardEntry("Ana Kovac", 16900, 13, RegionNames.TOKEN_CAT_1));
        data.entries.add(new LeaderboardEntry("Marko Horvat", 15750, 12, RegionNames.TOKEN_CAT_2));
        data.entries.add(new LeaderboardEntry("Nina Zupan", 14600, 11, RegionNames.TOKEN_FOX));
        data.entries.add(new LeaderboardEntry("Jan Vidmar", 13850, 11, RegionNames.TOKEN_CAT_1));
        data.entries.add(new LeaderboardEntry("Maja Kralj", 12900, 10, RegionNames.TOKEN_CAT_2));
        data.entries.add(new LeaderboardEntry("Tilen Kos", 12150, 9, RegionNames.TOKEN_FOX));
        data.entries.add(new LeaderboardEntry("Sara Mlakar", 11400, 9, RegionNames.TOKEN_CAT_1));
        data.entries.add(new LeaderboardEntry("Rok Bizjak", 10750, 8, RegionNames.TOKEN_CAT_2));
        data.entries.add(new LeaderboardEntry("Eva Kranjc", 10100, 8, RegionNames.TOKEN_FOX));
        data.entries.add(new LeaderboardEntry("Matic Golob", 9450, 7, RegionNames.TOKEN_CAT_1));
        data.entries.add(new LeaderboardEntry("Klara Rozman", 8800, 7, RegionNames.TOKEN_CAT_2));
        data.entries.add(new LeaderboardEntry("Nejc Turk", 8250, 6, RegionNames.TOKEN_FOX));
        data.entries.add(new LeaderboardEntry("Lara Vidic", 7700, 6, RegionNames.TOKEN_CAT_1));
        data.entries.add(new LeaderboardEntry("Zan Petek", 7150, 6, RegionNames.TOKEN_CAT_2));
        data.entries.add(new LeaderboardEntry("Tjasa Kolar", 6600, 5, RegionNames.TOKEN_FOX));
        data.entries.add(new LeaderboardEntry("David Koren", 6050, 5, RegionNames.TOKEN_CAT_1));
        data.entries.add(new LeaderboardEntry("Nika Hribar", 5500, 4, RegionNames.TOKEN_CAT_2));
        data.entries.add(new LeaderboardEntry("Anze Oblak", 4950, 4, RegionNames.TOKEN_FOX));
        data.entries.add(new LeaderboardEntry("Petra Zalar", 4400, 3, RegionNames.TOKEN_CAT_1));
        data.entries.add(new LeaderboardEntry("Timotej Knez", 3850, 3, RegionNames.TOKEN_CAT_2));
        data.entries.add(new LeaderboardEntry("Urska Sever", 3200, 2, RegionNames.TOKEN_FOX));
        data.entries.sort();
        return data;
    }
}
