package net.dillon.interlinked.option;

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
public class TeamData {
    public String name;
    public String leader;
    public List<String> players;
    public boolean teleLink;
    public int teleLinkDistance;
    public boolean healthLink;
    public boolean heartPerPlayer;
    public boolean friendlyFire;

    public TeamData(
            String name,
            String playerLeader,
            List<String> players,
            boolean teleLink,
            int teleportDistance,
            boolean healthLink,
            boolean heartPerPlayer,
            boolean friendlyFire
    ) {
       this.name = name;
       this.leader = playerLeader;
       this.players = new ArrayList<>(players);
       this.teleLink = teleLink;
       this.teleLinkDistance = teleportDistance;
       this.healthLink = healthLink;
       this.heartPerPlayer = heartPerPlayer;
       this.friendlyFire = friendlyFire;
    }

    public void setLeader(String value) {
        this.leader = value;
    }

    public void setTeleLink(boolean value) {
        this.teleLink = value;
    }

    public void setTeleLinkDistance(int value) {
        this.teleLinkDistance = value;
    }

    public void setHealthLink(boolean value) {
        this.healthLink = value;
    }

    public void setHeartPerPlayer(boolean value) {
        this.heartPerPlayer = value;
    }

    public void setFriendlyFire(boolean value) {
        this.friendlyFire = value;
    }
}