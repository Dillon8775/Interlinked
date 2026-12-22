package net.dillon.interlinked.team;

import net.dillon.dillonlib.util.TickValue;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>Stores team data for interlinked.
 * <p>{@code name} - the name of the team
 * <p>{@code leader} - the leader of the team, who can control team settings
 * <p>{@code players} all players in the team
 * <p>{@code teleLink} determines if players should be teleported to team leader if they go so many blocks away
 * <p>{@code teleLinkDistance} the maximum distances that players can go away from the team leader before they are teleported to them (default = 300 blocks)
 * <p>{@code healthLink} links player health with team leader
 * <p>{@code heartPerPlayer} gives all players an extra heart based on team size
 * <p>{@code friendlyFire} prevents players on team from damaging each other</p>
 */
public class Team {
    private String teamName;
    private final List<String> players;

    private String teamLeader;
    private boolean swapLeaders;
    private int initialTicksUntilLeaderSwap = new TickValue(5).toTicksMinutes();
    private int ticksUntilLeaderSwap = initialTicksUntilLeaderSwap;
    private boolean teleLink;
    private int teleLinkDistance;
    private boolean healthLink;
    private boolean giveExtraHeartPerPlayer;
    private boolean friendlyFire;
    private boolean keepInventory;

    public Team(
            List<String> players,
            String teamName,
            String teamLeader,
            boolean swapLeaders,
            boolean teleLink,
            int teleportDistance,
            boolean healthLink,
            boolean giveExtraHeartPerPlayer,
            boolean friendlyFire,
            boolean keepInventory
    ) {
        this.players = new ArrayList<>(players);

        this.teamName = teamName;
        this.teamLeader = teamLeader;
        this.swapLeaders = swapLeaders;
        this.teleLink = teleLink;
        this.teleLinkDistance = teleportDistance;
        this.healthLink = healthLink;
        this.giveExtraHeartPerPlayer = giveExtraHeartPerPlayer;
        this.friendlyFire = friendlyFire;
        this.keepInventory = keepInventory;
    }

    public void setTeamName(String value) {
        teamName = value;
    }

    public void setTeamLeader(String value) {
        teamLeader = value;
    }

    public void setSwapLeaders(boolean value) {
        swapLeaders = value;
    }

    public void setInitialTicksUntilLeaderSwap(int value) {
        initialTicksUntilLeaderSwap = value;
        setTicksUntilLeadersSwap(value);
    }

    public void setTicksUntilLeadersSwap(int value) {
        ticksUntilLeaderSwap = value;
    }

    public void decrementTicksUntilLeadersSwap() {
        ticksUntilLeaderSwap--;
    }

    public void setTeleLink(boolean value) {
        teleLink = value;
    }

    public void setTeleLinkDistance(int value) {
        teleLinkDistance = value;
    }

    public void setHealthLink(boolean value) {
        healthLink = value;
    }

    public void setGiveExtraHeartPerPlayer(boolean value) {
        giveExtraHeartPerPlayer = value;
    }

    public void setFriendlyFire(boolean value) {
        friendlyFire = value;
    }

    public void setKeepInventory(boolean value) {
        keepInventory = value;
    }

    public List<String> getPlayers() {
        return players;
    }

    public String getTeamName() {
        return teamName;
    }

    public String getSafeTeamName() {
        return "\"" + teamName + "\"";
    }

    public String getTeamLeader() {
        return teamLeader;
    }

    public boolean shouldSwapLeaders() {
        return swapLeaders;
    }

    public int getInitialTicksUntilLeaderSwap() {
        return initialTicksUntilLeaderSwap;
    }

    public int getTicksUntilLeaderSwap() {
        return ticksUntilLeaderSwap;
    }

    public boolean isTeleLink() {
        return teleLink;
    }

    public int getTeleLinkDistance() {
        return teleLinkDistance;
    }

    public boolean isHealthLink() {
        return healthLink;
    }

    public boolean shouldGiveExtraHeartPerPlayer() {
        return giveExtraHeartPerPlayer;
    }

    public boolean isFriendlyFire() {
        return friendlyFire;
    }

    public boolean isKeepInventory() {
        return keepInventory;
    }
}