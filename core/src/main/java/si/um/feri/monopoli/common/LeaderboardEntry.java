package si.um.feri.monopoli.common;

public class LeaderboardEntry implements Comparable<LeaderboardEntry> {

    public String playerName;
    public int netWorth;
    public int propertiesOwned;
    public String tokenRegion;

    /** No-arg constructor required by libGDX Json deserialization. */
    public LeaderboardEntry() {
    }

    public LeaderboardEntry(String playerName, int netWorth, int propertiesOwned, String tokenRegion) {
        this.playerName = playerName;
        this.netWorth = netWorth;
        this.propertiesOwned = propertiesOwned;
        this.tokenRegion = tokenRegion;
    }

    @Override
    public int compareTo(LeaderboardEntry other) {
        int cmp = Integer.compare(other.netWorth, this.netWorth);
        if (cmp != 0) {
            return cmp;
        }
        cmp = Integer.compare(other.propertiesOwned, this.propertiesOwned);
        if (cmp != 0) {
            return cmp;
        }
        String a = this.playerName != null ? this.playerName : "";
        String b = other.playerName != null ? other.playerName : "";
        return a.compareToIgnoreCase(b);
    }
}
