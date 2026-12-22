package net.dillon.interlinked.team;

/**
 * Tracks if a player was saved by their totem.
 */
public interface Saved {
    void setSaved(boolean saved);
    boolean wasSaved();
}