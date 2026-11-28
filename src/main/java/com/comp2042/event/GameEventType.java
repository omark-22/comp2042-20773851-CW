package com.comp2042.event;

/**
 * Enumerates domain events published by the game controller/model to registered observers.
 */
public enum GameEventType {
    /** A coin was collected and points/effects changed. */
    COIN_COLLECTED,
    /** The game entered or exited pause state. */
    STATE_CHANGED,
    /** The player completed the current level. */
    LEVEL_COMPLETED,
    /** The player achieved overall victory. */
    GAME_WON,
    /** The snake died and the run ended. */
    GAME_OVER,
    /** The game session was reset. */
    GAME_RESET
}
