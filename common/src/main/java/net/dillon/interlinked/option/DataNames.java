package net.dillon.interlinked.option;

/**
 * Data names for teams.
 */
public enum DataNames {
    TEAM_NAME("teamName", "Team Name"),
    TEAM_LEADER("teamLeader", "Team Leader"),
    SWAP_LEADERS("swapLeaders", "Swap Leaders"),
    TIME_UNTIL_SWAP_LEADERS("timeUntilSwapLeaders", "Time Until Swap Leaders"),
    TELE_LINK("teleLink", "TeleLink"),
    TELE_LINK_DISTANCE("teleLinkDistance", "TeleLink Distance"),
    HEALTH_LINK("healthLink", "Health Link"),
    GIVE_EXTRA_HEART_PER_PLAYER("giveExtraHeartPerPlayer", "Give Extra Heart Per Player"),
    FRIENDLY_FIRE("friendlyFire", "Friendly Fire"),
    KEEP_INVENTORY("keepInventory", "Keep Inventory");

    private final String id;
    private final String name;

    DataNames(final String id, final String name) {
        this.id = id;
        this.name = name;
    }

    public static String stringArgument(DataNames dataName) {
        return dataName.getName() + " (string)";
    }

    public static String booleanArgument(DataNames dataName) {
        return dataName.getName() + "?";
    }

    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }
}